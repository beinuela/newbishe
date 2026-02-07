package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.domain.entity.*;
import com.bishe.emergency.domain.vo.AllocationVO;
import com.bishe.emergency.domain.enums.RequestStatus;
import com.bishe.emergency.domain.enums.AllocationStatus;
import com.bishe.emergency.event.AllocationConfirmedEvent;
import com.bishe.emergency.event.RequestStatusChangedEvent;
import com.bishe.emergency.mapper.*;
import com.bishe.emergency.service.AllocationService;
import com.bishe.emergency.algorithm.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 鍒嗛厤鏈嶅姟瀹炵幇 - 鏍稿績鏅鸿兘鍒嗛厤绠楁硶
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocationServiceImpl implements AllocationService {

    private final AllocationMapper allocationMapper;
    private final RequestMapper requestMapper;
    private final StockMapper stockMapper;
    private final WarehouseMapper warehouseMapper;
    private final ItemMapper itemMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AllocationVO allocate(Long requestId) {
        Request request = requestMapper.findById(requestId);
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        // 鐘舵€佹牎楠岋細鍙兘瀵笰PPROVED鐘舵€佽繘琛屽垎閰?
        if (!RequestStatus.APPROVED.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        // 妫€鏌ユ槸鍚﹀凡鏈夋湁鏁堝垎閰嶏紝濡傛湁鍒欏厛鍒犻櫎
        Allocation existingAlloc = allocationMapper.findActiveByRequestId(requestId);
        if (existingAlloc != null) {
            if (AllocationStatus.CONFIRMED.name().equals(existingAlloc.getStatus())) {
                throw new BizException(ErrorCode.BIZ_4003, "宸茬‘璁ゅ垎閰嶏紝鏃犳硶閲嶆柊鍒嗛厤");
            }
            // 鍒犻櫎鏃х殑鍒嗛厤鏄庣粏
            allocationMapper.deleteItemsByAllocationId(existingAlloc.getId());
            allocationMapper.updateStatus(existingAlloc.getId(), AllocationStatus.CANCELLED.name());
        }

        // 鑾峰彇闇€姹傛柟浣嶇疆
        Location destLocation = warehouseMapper.findLocationById(request.getRequesterLocationId());

        // 鑾峰彇鎵€鏈変粨搴撳苟鎸夎窛绂绘帓搴?
        List<Warehouse> warehouses = warehouseMapper.findAll();
        List<WarehouseWithDistance> warehouseList = new ArrayList<>();
        for (Warehouse wh : warehouses) {
            Location whLoc = warehouseMapper.findLocationById(wh.getLocationId());
            double distance = DistanceCalculator.calculateDistance(
                    whLoc.getLatitude(), whLoc.getLongitude(),
                    destLocation.getLatitude(), destLocation.getLongitude());
            warehouseList.add(new WarehouseWithDistance(wh, distance));
        }
        // 鎸夎窛绂绘帓搴忥紙杩戜紭鍏堬級
        warehouseList.sort(Comparator.comparingDouble(w -> w.distance));

        // 鍒涘缓鍒嗛厤璁板綍
        Allocation allocation = new Allocation();
        allocation.setRequestId(requestId);
        allocation.setStatus(AllocationStatus.PLANNED.name());
        allocation.setTotalDistanceKm(BigDecimal.ZERO);
        allocationMapper.insert(allocation);

        double totalDistance = 0;
        Set<Long> usedWarehouseIds = new HashSet<>();
        List<RequestItem> items = requestMapper.findItemEntitiesByRequestId(requestId);

        // 瀵规瘡涓渶姹傜墿璧勮繘琛屽垎閰?
        for (RequestItem ri : items) {
            int remaining = ri.getQtyApproved() > 0 ? ri.getQtyApproved() : ri.getQtyRequested();
            int allocated = 0;

            for (WarehouseWithDistance whd : warehouseList) {
                if (remaining <= 0)
                    break;

                // 鑾峰彇浠撳簱涓鐗╄祫鐨勫簱瀛橈紙鎸夋湁鏁堟湡鎺掑簭锛屼复鏈熶紭鍏團EFO锛?
                List<Stock> stocks = stockMapper.findByWarehouseAndItem(whd.warehouse.getId(), ri.getItemId());

                for (Stock stock : stocks) {
                    if (remaining <= 0)
                        break;

                    int take = Math.min(remaining, stock.getQtyAvailable());
                    if (take > 0) {
                        if (usedWarehouseIds.add(whd.warehouse.getId())) {
                            totalDistance += whd.distance;
                        }
                        // 鍒涘缓鍒嗛厤鏄庣粏
                        AllocationItem ai = new AllocationItem();
                        ai.setAllocationId(allocation.getId());
                        ai.setRequestItemId(ri.getId());
                        ai.setWarehouseId(whd.warehouse.getId());
                        ai.setItemBatchId(stock.getItemBatchId());
                        ai.setQtyAllocated(take);
                        allocationMapper.insertItem(ai);

                        remaining -= take;
                        allocated += take;
                        // totalDistance updated when warehouse is first used
                    }
                }
            }

            // 鏇存柊闇€姹傛槑缁嗙殑鍒嗛厤鏁伴噺
            requestMapper.updateItemAllocated(ri.getId(), allocated);
        }

        // 鏇存柊鎬昏窛绂?
        allocation.setTotalDistanceKm(BigDecimal.valueOf(totalDistance));
        allocationMapper.updateTotalDistanceKm(allocation.getId(), allocation.getTotalDistanceKm());

        // 鏇存柊闇€姹傜姸鎬?
        requestMapper.updateStatusWithTime(requestId, RequestStatus.ALLOCATED.name(), "allocatedAt");

        log.info("鏅鸿兘鍒嗛厤瀹屾垚: requestId={}, totalDistance={}km", requestId, totalDistance);

        return getByRequestId(requestId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long requestId, Long operatorId) {
        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        if (allocation == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        // 骞傜瓑鎬ф鏌?
        if (AllocationStatus.CONFIRMED.name().equals(allocation.getStatus())) {
            log.info("鍒嗛厤宸茬‘璁わ紝璺宠繃閲嶅鎿嶄綔: allocationId={}", allocation.getId());
            return;
        }

        Request request = requestMapper.findById(requestId);
        if (!RequestStatus.ALLOCATED.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        // 棰勫崰搴撳瓨
        List<AllocationItem> items = allocationMapper.findItemsByAllocationId(allocation.getId());
        for (AllocationItem ai : items) {
            Stock stock = stockMapper.findByWarehouseAndBatch(ai.getWarehouseId(), ai.getItemBatchId());
            if (stock == null) {
                throw new BizException(ErrorCode.BIZ_4002, "Stock not available");
            }

            int affected = stockMapper.reserveStock(stock.getId(), ai.getQtyAllocated());
            if (affected == 0) {
                throw new BizException(ErrorCode.BIZ_4002, "Stock not available");
            }

            // 鍐欓鍗犳祦姘?
            StockTxn txn = new StockTxn();
            txn.setWarehouseId(ai.getWarehouseId());
            txn.setItemBatchId(ai.getItemBatchId());
            txn.setTxnType("RESERVE");
            txn.setQty(ai.getQtyAllocated());
            txn.setRefType("REQUEST");
            txn.setRefId(requestId);
            txn.setOperatorId(operatorId);
            txn.setRemark("鍒嗛厤纭棰勫崰");
            stockMapper.insertTxn(txn);
        }

        // 鏇存柊鍒嗛厤鐘舵€?
        allocationMapper.updateStatus(allocation.getId(), AllocationStatus.CONFIRMED.name());

        // 鏇存柊闇€姹傜姸鎬?
        String oldStatus = request.getStatus();
        requestMapper.updateStatus(requestId, RequestStatus.PICKING.name());

        // 鍙戝竷鍒嗛厤纭浜嬩欢
        eventPublisher.publishEvent(new AllocationConfirmedEvent(
                requestId,
                request.getRequesterId(),
                allocation.getId(),
                operatorId));

        // 鍙戝竷鐘舵€佸彉鏇翠簨浠?
        eventPublisher.publishEvent(new RequestStatusChangedEvent(
                requestId,
                request.getRequesterId(),
                oldStatus,
                RequestStatus.PICKING.name(),
                operatorId));

        log.info("鍒嗛厤纭瀹屾垚: requestId={}, allocationId={}", requestId, allocation.getId());
    }

    @Override
    public AllocationVO getByRequestId(Long requestId) {
        AllocationVO vo = allocationMapper.findVOByRequestId(requestId);
        if (vo != null) {
            List<AllocationItem> items = allocationMapper.findItemsByAllocationId(vo.getId());
            List<AllocationVO.AllocationItemVO> itemVOs = new ArrayList<>();
            for (AllocationItem ai : items) {
                AllocationVO.AllocationItemVO itemVO = new AllocationVO.AllocationItemVO();
                itemVO.setId(ai.getId());
                itemVO.setWarehouseId(ai.getWarehouseId());

                Warehouse wh = warehouseMapper.findById(ai.getWarehouseId());
                itemVO.setWarehouseName(wh != null ? wh.getName() : "");

                ItemBatch batch = itemMapper.findBatchById(ai.getItemBatchId());
                if (batch != null) {
                    itemVO.setItemBatchId(batch.getId());
                    itemVO.setBatchNo(batch.getBatchNo());
                    itemVO.setExpireDate(batch.getExpireDate());

                    Item item = itemMapper.findById(batch.getItemId());
                    if (item != null) {
                        itemVO.setItemId(item.getId());
                        itemVO.setItemName(item.getName());
                        itemVO.setUnit(item.getUnit());
                    }
                }

                itemVO.setQtyAllocated(ai.getQtyAllocated());
                itemVOs.add(itemVO);
            }
            vo.setItems(itemVOs);
        }
        return vo;
    }

    /**
     * 浠撳簱涓庤窛绂荤殑灏佽绫?
     */
    private static class WarehouseWithDistance {
        Warehouse warehouse;
        double distance;

        WarehouseWithDistance(Warehouse warehouse, double distance) {
            this.warehouse = warehouse;
            this.distance = distance;
        }
    }
}

