package com.bishe.emergency.service.impl;

import com.bishe.emergency.algorithm.DistanceCalculator;
import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.config.BusinessProperties;
import com.bishe.emergency.domain.entity.*;
import com.bishe.emergency.domain.vo.DeliveryTaskVO;
import com.bishe.emergency.domain.enums.DeliveryStatus;
import com.bishe.emergency.domain.enums.RequestStatus;
import com.bishe.emergency.event.DeliveryStatusChangedEvent;
import com.bishe.emergency.mapper.*;
import com.bishe.emergency.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 配送服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryMapper deliveryMapper;
    private final RequestMapper requestMapper;
    private final AllocationMapper allocationMapper;
    private final StockMapper stockMapper;
    private final WarehouseMapper warehouseMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final BusinessProperties businessProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFromRequest(Long requestId) {
        Request request = requestMapper.findById(requestId);
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        // 检查状态
        if (!RequestStatus.PICKING.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        // 检查是否已有配送任务
        List<DeliveryTask> existingTasks = deliveryMapper.findByRequestIdList(requestId);
        if (!existingTasks.isEmpty()) {
            return existingTasks.get(0).getId();
        }

        // 获取分配信息
        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        if (allocation == null) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        List<AllocationItem> items = allocationMapper.findItemsByAllocationId(allocation.getId());

        // 按仓库分组
        Map<Long, List<AllocationItem>> warehouseGroups = items.stream()
                .collect(Collectors.groupingBy(AllocationItem::getWarehouseId));

        Long firstTaskId = null;
        for (Map.Entry<Long, List<AllocationItem>> entry : warehouseGroups.entrySet()) {
            Long warehouseId = entry.getKey();
            List<AllocationItem> warehouseItems = entry.getValue();

            DeliveryTask task = new DeliveryTask();
            task.setRequestId(requestId);
            task.setWarehouseId(warehouseId);
            task.setStatus(DeliveryStatus.CREATED.name());

            // 仓库到需求点的距离与预计时长
            Location requesterLoc = warehouseMapper.findLocationById(request.getRequesterLocationId());
            Warehouse wh = warehouseMapper.findById(warehouseId);
            Location whLoc = wh != null ? warehouseMapper.findLocationById(wh.getLocationId()) : null;

            double distance = DistanceCalculator.calculateDistance(
                    whLoc != null ? whLoc.getLatitude() : null,
                    whLoc != null ? whLoc.getLongitude() : null,
                    requesterLoc != null ? requesterLoc.getLatitude() : null,
                    requesterLoc != null ? requesterLoc.getLongitude() : null);
            task.setPlannedDistanceKm(java.math.BigDecimal.valueOf(distance));

            if (businessProperties.getDelivery().getSpeedKmPerHour() > 0) {
                int etaMin = (int) (distance / businessProperties.getDelivery().getSpeedKmPerHour() * 60)
                        + businessProperties.getDelivery().getFixedDelayMin();
                task.setPlannedEtaMin(etaMin);
            }

            deliveryMapper.insert(task);

            if (firstTaskId == null) {
                firstTaskId = task.getId();
            }

            writeTrace(task.getId(), DeliveryStatus.CREATED.name(), null, "Delivery task created (split by warehouse)");
            log.info("Create delivery task: taskId={}, warehouseId={}, itemCount={}", task.getId(), warehouseId,
                    warehouseItems.size());
        }

        return firstTaskId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignCourier(Long taskId, Long courierId) {
        DeliveryTask task = deliveryMapper.findById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        deliveryMapper.updateCourier(taskId, courierId);
        writeTrace(taskId, DeliveryStatus.ASSIGNED.name(), courierId, "分配配送员");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void start(Long taskId, Long operatorId) {
        log.info("开始配送：taskId={}, operatorId={}", taskId, operatorId);
        DeliveryTask task = deliveryMapper.findById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.BIZ_4005, "配送任务不存在");
        }

        // 幂等性检查
        if (DeliveryStatus.STARTED.name().equals(task.getStatus())
                || DeliveryStatus.DELIVERED.name().equals(task.getStatus())
                || DeliveryStatus.SIGNED.name().equals(task.getStatus())) {
            log.info("配送已开始或已完成，跳过: taskId={}", taskId);
            return;
        }

        // 状态校验
        if (!DeliveryStatus.CREATED.name().equals(task.getStatus())
                && !DeliveryStatus.ASSIGNED.name().equals(task.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "当前状态无法开始配送: " + task.getStatus());
        }

        // 出库（扣减预占库存）
        Request request = requestMapper.findById(task.getRequestId());
        if (request == null) {
            log.error("配送开始失败：任务 {} 关联的需求 {} 不存在", taskId, task.getRequestId());
            throw new BizException(ErrorCode.BIZ_4005, "关联需求不存在");
        }

        Allocation allocation = allocationMapper.findActiveByRequestId(task.getRequestId());
        if (allocation != null) {
            List<AllocationItem> items = allocationMapper.findItemsByAllocationId(allocation.getId());
            for (AllocationItem ai : items) {
                // 只处理本任务所属仓库的项目
                if (!ai.getWarehouseId().equals(task.getWarehouseId())) {
                    continue;
                }

                Stock stock = stockMapper.findByWarehouseAndBatch(ai.getWarehouseId(), ai.getItemBatchId());
                if (stock == null) {
                    log.error("库存查询失败：仓库 {}, 批次 {}", ai.getWarehouseId(), ai.getItemBatchId());
                    throw new BizException(ErrorCode.BIZ_4002, "库存异常（未找到库存记录）");
                }

                int affected = stockMapper.outboundStock(stock.getId(), ai.getQtyAllocated());
                if (affected == 0) {
                    log.error("出库失败：库存不足或预占不足. StockId={}, Required={}", stock.getId(), ai.getQtyAllocated());
                    throw new BizException(ErrorCode.BIZ_4002, "库存不足或预占不足，无法出库");
                }

                // 写出库流水
                StockTxn txn = new StockTxn();
                txn.setWarehouseId(ai.getWarehouseId());
                txn.setItemBatchId(ai.getItemBatchId());
                txn.setTxnType("OUT");
                txn.setQty(ai.getQtyAllocated());
                txn.setRefType("REQUEST");
                txn.setRefId(task.getRequestId());
                txn.setOperatorId(operatorId);
                txn.setRemark("配送出库");
                stockMapper.insertTxn(txn);
            }
        }

        String oldStatus = task.getStatus();
        deliveryMapper.updateStarted(taskId);
        if (!RequestStatus.DELIVERING.name().equals(request.getStatus())) {
            requestMapper.updateStatus(task.getRequestId(), RequestStatus.DELIVERING.name());
        }
        writeTrace(taskId, DeliveryStatus.STARTED.name(), operatorId, "配送已开始");

        // 发布配送状态变更事件
        eventPublisher.publishEvent(new DeliveryStatusChangedEvent(
                taskId,
                task.getRequestId(),
                request.getRequesterId(),
                oldStatus,
                DeliveryStatus.STARTED.name(),
                operatorId));

        log.info("配送开始成功: taskId={}", taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(Long taskId, Long operatorId) {
        DeliveryTask task = deliveryMapper.findById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        // 幂等性检查
        if (DeliveryStatus.DELIVERED.name().equals(task.getStatus())
                || DeliveryStatus.SIGNED.name().equals(task.getStatus())) {
            log.info("配送已完成，跳过: taskId={}", taskId);
            return;
        }

        if (!DeliveryStatus.STARTED.name().equals(task.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        Request request = requestMapper.findById(task.getRequestId());
        String oldStatus = task.getStatus();

        deliveryMapper.updateFinished(taskId);
        if (areAllTasksInStatuses(task.getRequestId(),
                Arrays.asList(DeliveryStatus.DELIVERED.name(), DeliveryStatus.SIGNED.name()))) {
            requestMapper.updateStatus(task.getRequestId(), RequestStatus.DELIVERED.name());
        }
        writeTrace(taskId, DeliveryStatus.DELIVERED.name(), operatorId, "送达");

        // 发布配送状态变更事件
        eventPublisher.publishEvent(new DeliveryStatusChangedEvent(
                taskId,
                task.getRequestId(),
                request.getRequesterId(),
                oldStatus,
                DeliveryStatus.DELIVERED.name(),
                operatorId));

        log.info("配送完成: taskId={}", taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sign(Long taskId, String signRemark, Long signerId) {
        DeliveryTask task = deliveryMapper.findById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        // 幂等性检查
        if (DeliveryStatus.SIGNED.name().equals(task.getStatus())) {
            log.info("已签收，跳过: taskId={}", taskId);
            return;
        }

        if (!DeliveryStatus.DELIVERED.name().equals(task.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        Request request = requestMapper.findById(task.getRequestId());
        String oldStatus = task.getStatus();

        deliveryMapper.updateSigned(taskId, signRemark);
        writeTrace(taskId, DeliveryStatus.SIGNED.name(), signerId, signRemark);

        Allocation allocation = allocationMapper.findActiveByRequestId(task.getRequestId());
        if (allocation == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        // 更新送达数量（按任务所属仓库累加）
        List<AllocationItem> allocItems = allocationMapper.findItemsByAllocationId(allocation.getId());
        Map<Long, Integer> deliveredByItem = new HashMap<>();
        for (AllocationItem ai : allocItems) {
            if (!ai.getWarehouseId().equals(task.getWarehouseId())) {
                continue;
            }
            deliveredByItem.merge(ai.getRequestItemId(), ai.getQtyAllocated(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> entry : deliveredByItem.entrySet()) {
            requestMapper.updateItemDeliveredIncrement(entry.getKey(), entry.getValue());
        }

        if (areAllTasksInStatus(task.getRequestId(), DeliveryStatus.SIGNED.name())) {
            requestMapper.updateStatusWithTime(task.getRequestId(), RequestStatus.CLOSED.name(), "closedAt");
        }

        // 发布配送状态变更事件
        eventPublisher.publishEvent(new DeliveryStatusChangedEvent(
                taskId,
                task.getRequestId(),
                request.getRequesterId(),
                oldStatus,
                DeliveryStatus.SIGNED.name(),
                signerId));

        log.info("签收完成: taskId={}", taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signByRequestId(Long requestId, String signRemark, Long signerId) {
        // 通过需求单ID查找所有配送任务
        List<DeliveryTask> tasks = deliveryMapper.findByRequestIdList(requestId);
        if (tasks.isEmpty()) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        // 签收所有相关的配送任务
        for (DeliveryTask task : tasks) {
            if (DeliveryStatus.DELIVERED.name().equals(task.getStatus())) {
                // 只签收已送达的任务
                sign(task.getId(), signRemark, signerId);
            }
        }

        log.info("通过需求单ID签收完成: requestId={}", requestId);
    }

    @Override
    public List<DeliveryTaskVO> list(String status, Long courierId) {
        return deliveryMapper.findAll(status, courierId);
    }

    @Override
    public DeliveryTaskVO getDetail(Long taskId) {
        return deliveryMapper.findVOById(taskId);
    }

    private boolean areAllTasksInStatuses(Long requestId, List<String> statuses) {
        int total = deliveryMapper.countByRequestId(requestId);
        if (total == 0) {
            return false;
        }
        int matched = deliveryMapper.countByRequestIdAndStatusIn(requestId, statuses);
        return total == matched;
    }

    private boolean areAllTasksInStatus(Long requestId, String status) {
        int total = deliveryMapper.countByRequestId(requestId);
        if (total == 0) {
            return false;
        }
        int matched = deliveryMapper.countByRequestIdAndStatus(requestId, status);
        return total == matched;
    }

    private void writeTrace(Long taskId, String status, Long operatorId, String remark) {
        DeliveryTrace trace = new DeliveryTrace();
        trace.setTaskId(taskId);
        trace.setStatus(status);
        trace.setOperatorId(operatorId);
        trace.setRemark(remark);
        deliveryMapper.insertTrace(trace);
    }
}
