package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.domain.dto.StockInboundDTO;
import com.bishe.emergency.domain.dto.StockOutboundDTO;
import com.bishe.emergency.domain.entity.Allocation;
import com.bishe.emergency.domain.entity.AllocationItem;
import com.bishe.emergency.domain.entity.ItemBatch;
import com.bishe.emergency.domain.entity.Request;
import com.bishe.emergency.domain.entity.Stock;
import com.bishe.emergency.domain.entity.StockTxn;
import com.bishe.emergency.domain.enums.AllocationStatus;
import com.bishe.emergency.domain.enums.RequestStatus;
import com.bishe.emergency.domain.vo.StockVO;
import com.bishe.emergency.mapper.AllocationMapper;
import com.bishe.emergency.mapper.ItemMapper;
import com.bishe.emergency.mapper.RequestMapper;
import com.bishe.emergency.mapper.StockMapper;
import com.bishe.emergency.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 搴撳瓨鏈嶅姟瀹炵幇
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final StockMapper stockMapper;
    private final ItemMapper itemMapper;
    private final AllocationMapper allocationMapper;
    private final RequestMapper requestMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inbound(StockInboundDTO dto, Long operatorId) {
        ItemBatch batch = itemMapper.findBatchByItemAndNo(dto.getItemId(), dto.getBatchNo());
        if (batch == null) {
            batch = new ItemBatch();
            batch.setItemId(dto.getItemId());
            batch.setBatchNo(dto.getBatchNo());
            batch.setProductionDate(dto.getProductionDate());
            batch.setExpireDate(dto.getExpireDate());
            batch.setSupplier(dto.getSupplier());
            batch.setUnitCost(dto.getUnitCost());
            itemMapper.insertBatch(batch);
        }

        Stock stock = stockMapper.findByWarehouseAndBatch(dto.getWarehouseId(), batch.getId());
        if (stock == null) {
            stock = new Stock();
            stock.setWarehouseId(dto.getWarehouseId());
            stock.setItemBatchId(batch.getId());
            stock.setQtyAvailable(dto.getQty());
            stock.setQtyReserved(0);
            stockMapper.insert(stock);
        } else {
            stockMapper.increaseAvailable(stock.getId(), dto.getQty());
        }

        StockTxn txn = new StockTxn();
        txn.setWarehouseId(dto.getWarehouseId());
        txn.setItemBatchId(batch.getId());
        txn.setTxnType("IN");
        txn.setQty(dto.getQty());
        txn.setRefType("INBOUND");
        txn.setOperatorId(operatorId);
        txn.setRemark("鍏ュ簱");
        stockMapper.insertTxn(txn);
    }

    @Override
    public List<StockVO> listStock(Long warehouseId, Long itemId) {
        return stockMapper.findStocks(warehouseId, itemId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void release(Long requestId, Long operatorId) {
        log.info("Release reserved stock: requestId={}, operatorId={}", requestId, operatorId);

        Request request = requestMapper.findById(requestId);
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        List<StockTxn> outboundTxns = stockMapper.findTxnByRef("REQUEST_OUT", requestId);
        if (!outboundTxns.isEmpty()) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        if (!RequestStatus.PICKING.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        if (allocation == null) {
            log.info("No active allocation, skip release: requestId={}", requestId);
            return;
        }

        if (!AllocationStatus.CONFIRMED.name().equals(allocation.getStatus())) {
            log.info("Allocation is not CONFIRMED, skip release: allocationId={}, status={}",
                    allocation.getId(), allocation.getStatus());
            return;
        }

        List<AllocationItem> items = allocationMapper.findItemsByAllocationId(allocation.getId());
        for (AllocationItem ai : items) {
            Stock stock = stockMapper.findByWarehouseAndBatch(ai.getWarehouseId(), ai.getItemBatchId());
            if (stock == null) {
                continue;
            }

            int affected = stockMapper.releaseStock(stock.getId(), ai.getQtyAllocated());
            if (affected == 0) {
                log.warn("Release skipped due to insufficient reserved qty: stockId={}, qty={}",
                        stock.getId(), ai.getQtyAllocated());
                continue;
            }

            StockTxn txn = new StockTxn();
            txn.setWarehouseId(ai.getWarehouseId());
            txn.setItemBatchId(ai.getItemBatchId());
            txn.setTxnType("RELEASE");
            txn.setQty(ai.getQtyAllocated());
            txn.setRefType("REQUEST");
            txn.setRefId(requestId);
            txn.setOperatorId(operatorId);
            txn.setRemark("閲婃斁闇€姹傚崟棰勫崰搴撳瓨");
            stockMapper.insertTxn(txn);
        }

        allocationMapper.updateStatus(allocation.getId(), AllocationStatus.CANCELLED.name());
        requestMapper.updateStatus(requestId, RequestStatus.APPROVED.name());

        log.info("Release completed: requestId={}", requestId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void outbound(StockOutboundDTO dto, Long operatorId) {
        Long requestId = dto.getRequestId();
        log.info("Outbound stock: requestId={}, operatorId={}", requestId, operatorId);

        Request request = requestMapper.findById(requestId);
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }
        if (!RequestStatus.PICKING.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        List<StockTxn> existingTxns = stockMapper.findTxnByRef("REQUEST_OUT", requestId);
        if (!existingTxns.isEmpty()) {
            log.info("Outbound already processed, skip: requestId={}", requestId);
            return;
        }

        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        if (allocation == null || !AllocationStatus.CONFIRMED.name().equals(allocation.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        List<AllocationItem> items = allocationMapper.findItemsByAllocationId(allocation.getId());
        for (AllocationItem ai : items) {
            Stock stock = stockMapper.findByWarehouseAndBatch(ai.getWarehouseId(), ai.getItemBatchId());
            if (stock == null) {
                throw new BizException(ErrorCode.BIZ_4002, "Stock not available");
            }

            int affected = stockMapper.outboundStock(stock.getId(), ai.getQtyAllocated());
            if (affected == 0) {
                throw new BizException(ErrorCode.BIZ_4002, "Stock not available");
            }

            StockTxn txn = new StockTxn();
            txn.setWarehouseId(ai.getWarehouseId());
            txn.setItemBatchId(ai.getItemBatchId());
            txn.setTxnType("OUT");
            txn.setQty(ai.getQtyAllocated());
            txn.setRefType("REQUEST_OUT");
            txn.setRefId(requestId);
            txn.setOperatorId(operatorId);
            txn.setRemark(dto.getRemark() != null ? dto.getRemark() : "闇€姹傚崟鍑哄簱");
            stockMapper.insertTxn(txn);
        }

        log.info("Outbound completed: requestId={}, itemCount={}", requestId, items.size());
    }
}
