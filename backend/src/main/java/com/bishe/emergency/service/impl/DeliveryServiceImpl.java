package com.bishe.emergency.service.impl;

import com.bishe.emergency.algorithm.DistanceCalculator;
import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.config.BusinessProperties;
import com.bishe.emergency.domain.dto.StockOutboundDTO;
import com.bishe.emergency.domain.entity.Allocation;
import com.bishe.emergency.domain.entity.AllocationItem;
import com.bishe.emergency.domain.entity.DeliveryTask;
import com.bishe.emergency.domain.entity.DeliveryTrace;
import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.domain.entity.Request;
import com.bishe.emergency.domain.entity.StockTxn;
import com.bishe.emergency.domain.entity.Vehicle;
import com.bishe.emergency.domain.entity.Warehouse;
import com.bishe.emergency.domain.enums.DeliveryStatus;
import com.bishe.emergency.domain.enums.RequestStatus;
import com.bishe.emergency.domain.vo.DeliveryTaskVO;
import com.bishe.emergency.event.DeliveryStatusChangedEvent;
import com.bishe.emergency.mapper.AllocationMapper;
import com.bishe.emergency.mapper.DeliveryMapper;
import com.bishe.emergency.mapper.RequestMapper;
import com.bishe.emergency.mapper.StockMapper;
import com.bishe.emergency.mapper.VehicleMapper;
import com.bishe.emergency.mapper.WarehouseMapper;
import com.bishe.emergency.service.DeliveryService;
import com.bishe.emergency.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryMapper deliveryMapper;
    private final RequestMapper requestMapper;
    private final AllocationMapper allocationMapper;
    private final StockMapper stockMapper;
    private final WarehouseMapper warehouseMapper;
    private final VehicleMapper vehicleMapper;
    private final StockService stockService;
    private final ApplicationEventPublisher eventPublisher;
    private final BusinessProperties businessProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFromRequest(Long requestId) {
        Request request = requestMapper.findById(requestId);
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        if (!RequestStatus.PICKING.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        List<DeliveryTask> existingTasks = deliveryMapper.findByRequestIdList(requestId);
        if (!existingTasks.isEmpty()) {
            return existingTasks.get(0).getId();
        }

        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        if (allocation == null) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        List<AllocationItem> items = allocationMapper.findItemsByAllocationId(allocation.getId());
        Map<Long, List<AllocationItem>> warehouseGroups = items.stream()
                .collect(Collectors.groupingBy(AllocationItem::getWarehouseId));

        Long firstTaskId = null;
        for (Map.Entry<Long, List<AllocationItem>> entry : warehouseGroups.entrySet()) {
            Long warehouseId = entry.getKey();
            List<AllocationItem> warehouseItems = entry.getValue();

            int plannedLoad = warehouseItems.stream()
                    .map(AllocationItem::getQtyAllocated)
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();

            Vehicle vehicle = vehicleMapper.findAvailableForLoad(warehouseId, plannedLoad);
            if (vehicle == null) {
                throw new BizException(ErrorCode.BIZ_4001,
                        String.format("No available vehicle can carry load %d for warehouse %d", plannedLoad,
                                warehouseId));
            }

            DeliveryTask task = new DeliveryTask();
            task.setRequestId(requestId);
            task.setWarehouseId(warehouseId);
            task.setVehicleId(vehicle.getId());
            task.setStatus(DeliveryStatus.CREATED.name());
            task.setPlannedLoad(plannedLoad);

            Location requesterLoc = warehouseMapper.findLocationById(request.getRequesterLocationId());
            Warehouse wh = warehouseMapper.findById(warehouseId);
            Location whLoc = wh != null ? warehouseMapper.findLocationById(wh.getLocationId()) : null;

            double distance = DistanceCalculator.calculateDistance(
                    whLoc != null ? whLoc.getLatitude() : null,
                    whLoc != null ? whLoc.getLongitude() : null,
                    requesterLoc != null ? requesterLoc.getLatitude() : null,
                    requesterLoc != null ? requesterLoc.getLongitude() : null);
            task.setPlannedDistanceKm(BigDecimal.valueOf(distance));

            if (businessProperties.getDelivery().getSpeedKmPerHour() > 0) {
                int etaMin = (int) (distance / businessProperties.getDelivery().getSpeedKmPerHour() * 60)
                        + businessProperties.getDelivery().getFixedDelayMin();
                task.setPlannedEtaMin(etaMin);
            }

            deliveryMapper.insert(task);

            if (firstTaskId == null) {
                firstTaskId = task.getId();
            }

            writeTrace(task.getId(), DeliveryStatus.CREATED.name(), null,
                    String.format("Delivery task created, vehicle=%s", vehicle.getPlateNo()));
            log.info("Create delivery task: taskId={}, warehouseId={}, plannedLoad={}, vehicleId={}",
                    task.getId(), warehouseId, plannedLoad, vehicle.getId());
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
        writeTrace(taskId, DeliveryStatus.ASSIGNED.name(), courierId, "ASSIGN_COURIER");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void start(Long taskId, Long operatorId) {
        log.info("Start delivery: taskId={}, operatorId={}", taskId, operatorId);
        DeliveryTask task = deliveryMapper.findById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        if (DeliveryStatus.STARTED.name().equals(task.getStatus())
                || DeliveryStatus.DELIVERED.name().equals(task.getStatus())
                || DeliveryStatus.SIGNED.name().equals(task.getStatus())) {
            log.info("Delivery already started/finished, skip: taskId={}", taskId);
            return;
        }

        if (!DeliveryStatus.CREATED.name().equals(task.getStatus())
                && !DeliveryStatus.ASSIGNED.name().equals(task.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        Request request = requestMapper.findById(task.getRequestId());
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        List<StockTxn> outboundTxns = stockMapper.findTxnByRef("REQUEST_OUT", task.getRequestId());
        if (outboundTxns.isEmpty()) {
            StockOutboundDTO outboundDTO = new StockOutboundDTO();
            outboundDTO.setRequestId(task.getRequestId());
            outboundDTO.setRemark("AUTO_OUTBOUND_ON_START");
            stockService.outbound(outboundDTO, operatorId);
        }

        String oldStatus = task.getStatus();
        deliveryMapper.updateStarted(taskId);
        if (!RequestStatus.DELIVERING.name().equals(request.getStatus())) {
            requestMapper.updateStatus(task.getRequestId(), RequestStatus.DELIVERING.name());
        }
        writeTrace(taskId, DeliveryStatus.STARTED.name(), operatorId, "DELIVERY_STARTED");

        eventPublisher.publishEvent(new DeliveryStatusChangedEvent(
                taskId,
                task.getRequestId(),
                request.getRequesterId(),
                oldStatus,
                DeliveryStatus.STARTED.name(),
                operatorId));

        log.info("Delivery started: taskId={}", taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(Long taskId, Long operatorId) {
        DeliveryTask task = deliveryMapper.findById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        if (DeliveryStatus.DELIVERED.name().equals(task.getStatus())
                || DeliveryStatus.SIGNED.name().equals(task.getStatus())) {
            log.info("Delivery already finished, skip: taskId={}", taskId);
            return;
        }

        if (!DeliveryStatus.STARTED.name().equals(task.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        Request request = requestMapper.findById(task.getRequestId());
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }
        String oldStatus = task.getStatus();

        deliveryMapper.updateFinished(taskId);
        if (areAllTasksInStatuses(task.getRequestId(),
                Arrays.asList(DeliveryStatus.DELIVERED.name(), DeliveryStatus.SIGNED.name()))) {
            requestMapper.updateStatus(task.getRequestId(), RequestStatus.DELIVERED.name());
        }
        writeTrace(taskId, DeliveryStatus.DELIVERED.name(), operatorId, "DELIVERED");

        eventPublisher.publishEvent(new DeliveryStatusChangedEvent(
                taskId,
                task.getRequestId(),
                request.getRequesterId(),
                oldStatus,
                DeliveryStatus.DELIVERED.name(),
                operatorId));

        log.info("Delivery finished: taskId={}", taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sign(Long taskId, String signRemark, Long signerId) {
        DeliveryTask task = deliveryMapper.findById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        if (DeliveryStatus.SIGNED.name().equals(task.getStatus())) {
            log.info("Already signed, skip: taskId={}", taskId);
            return;
        }

        if (!DeliveryStatus.DELIVERED.name().equals(task.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        Request request = requestMapper.findById(task.getRequestId());
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }
        if (!Objects.equals(request.getRequesterId(), signerId)) {
            throw new BizException(ErrorCode.AUTH_403, "Forbidden");
        }

        String oldStatus = task.getStatus();
        deliveryMapper.updateSigned(taskId, signRemark);
        writeTrace(taskId, DeliveryStatus.SIGNED.name(), signerId, signRemark);

        Allocation allocation = allocationMapper.findActiveByRequestId(task.getRequestId());
        if (allocation == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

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

        eventPublisher.publishEvent(new DeliveryStatusChangedEvent(
                taskId,
                task.getRequestId(),
                request.getRequesterId(),
                oldStatus,
                DeliveryStatus.SIGNED.name(),
                signerId));

        log.info("Sign completed: taskId={}", taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signByRequestId(Long requestId, String signRemark, Long signerId) {
        Request request = requestMapper.findById(requestId);
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }
        if (!Objects.equals(request.getRequesterId(), signerId)) {
            throw new BizException(ErrorCode.AUTH_403, "Forbidden");
        }

        List<DeliveryTask> tasks = deliveryMapper.findByRequestIdList(requestId);
        if (tasks.isEmpty()) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        boolean allDeliveredOrSigned = tasks.stream().allMatch(task ->
                DeliveryStatus.DELIVERED.name().equals(task.getStatus())
                        || DeliveryStatus.SIGNED.name().equals(task.getStatus()));
        if (!allDeliveredOrSigned) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        for (DeliveryTask task : tasks) {
            if (DeliveryStatus.DELIVERED.name().equals(task.getStatus())) {
                sign(task.getId(), signRemark, signerId);
            }
        }

        log.info("Sign by request completed: requestId={}", requestId);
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
