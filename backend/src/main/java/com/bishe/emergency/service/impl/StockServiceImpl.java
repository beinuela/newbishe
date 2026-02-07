package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.domain.dto.StockInboundDTO;
import com.bishe.emergency.domain.dto.StockOutboundDTO;
import com.bishe.emergency.domain.entity.*;
import com.bishe.emergency.domain.vo.StockVO;
import com.bishe.emergency.domain.enums.RequestStatus;
import com.bishe.emergency.domain.enums.AllocationStatus;
import com.bishe.emergency.mapper.*;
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
        // 鏌ユ壘鎴栧垱寤烘壒娆?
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

        // 鏌ユ壘鎴栧垱寤哄簱瀛樿褰?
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

        // 鍐欏叆搴撴祦姘?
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
        log.info("鎵ц搴撳瓨閲婃斁: requestId={}, operatorId={}", requestId, operatorId);

        // 鏌ユ壘鍒嗛厤璁板綍
        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        if (allocation == null) {
            log.info("鏈壘鍒伴渶瑕侀噴鏀剧殑鍒嗛厤璁板綍: requestId={}", requestId);
            return;
        }

        // 骞傜瓑妫€鏌ワ細鍙兘閲婃斁CONFIRMED鐘舵€?
        if (!AllocationStatus.CONFIRMED.name().equals(allocation.getStatus())) {
            log.info("鍒嗛厤鐘舵€佷笉鏄疌ONFIRMED锛岃烦杩囬噴鏀? status={}", allocation.getStatus());
            return;
        }

        // 鑾峰彇鍒嗛厤鏄庣粏骞堕€愭潯閲婃斁棰勫崰
        List<AllocationItem> items = allocationMapper.findItemsByAllocationId(allocation.getId());
        for (AllocationItem ai : items) {
            // 鏌ユ壘搴撳瓨璁板綍
            Stock stock = stockMapper.findByWarehouseAndBatch(ai.getWarehouseId(), ai.getItemBatchId());
            if (stock == null)
                continue;

            // 閲婃斁棰勫崰锛坮eserved鈫抋vailable锛?
            int affected = stockMapper.releaseStock(stock.getId(), ai.getQtyAllocated());
            if (affected == 0) {
                log.warn("閲婃斁搴撳瓨澶辫触锛屽彲鑳藉凡琚噴鏀? stockId={}, qty={}", stock.getId(), ai.getQtyAllocated());
                continue;
            }

            // 鍐橰ELEASE娴佹按
            StockTxn txn = new StockTxn();
            txn.setWarehouseId(ai.getWarehouseId());
            txn.setItemBatchId(ai.getItemBatchId());
            txn.setTxnType("RELEASE");
            txn.setQty(ai.getQtyAllocated());
            txn.setRefType("REQUEST");
            txn.setRefId(requestId);
            txn.setOperatorId(operatorId);
            txn.setRemark("鍙栨秷/閲婃斁棰勫崰");
            stockMapper.insertTxn(txn);
        }

        // 鏇存柊鍒嗛厤鐘舵€佷负CANCELLED
        allocationMapper.updateStatus(allocation.getId(), AllocationStatus.CANCELLED.name());

        // 鏇存柊闇€姹傚崟鐘舵€佸洖APPROVED锛堝彲閲嶆柊鍒嗛厤锛?
        requestMapper.updateStatus(requestId, RequestStatus.APPROVED.name());

        log.info("搴撳瓨閲婃斁瀹屾垚: requestId={}", requestId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void outbound(StockOutboundDTO dto, Long operatorId) {
        Long requestId = dto.getRequestId();
        log.info("鎵ц鍑哄簱: requestId={}, operatorId={}", requestId, operatorId);

        // 骞傜瓑妫€鏌ワ細妫€鏌ユ槸鍚﹀凡鏈塐UT娴佹按
        List<StockTxn> existingTxns = stockMapper.findTxnByRef("REQUEST_OUT", requestId);
        if (!existingTxns.isEmpty()) {
            log.info("宸插瓨鍦ㄥ嚭搴撴祦姘达紝璺宠繃閲嶅鍑哄簱: requestId={}", requestId);
            return;
        }

        // 鏌ユ壘鍒嗛厤璁板綍
        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        if (allocation == null || !AllocationStatus.CONFIRMED.name().equals(allocation.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        // 鑾峰彇鍒嗛厤鏄庣粏骞堕€愭潯鍑哄簱
        List<AllocationItem> items = allocationMapper.findItemsByAllocationId(allocation.getId());
        for (AllocationItem ai : items) {
            // 鏌ユ壘搴撳瓨璁板綍
            Stock stock = stockMapper.findByWarehouseAndBatch(ai.getWarehouseId(), ai.getItemBatchId());
            if (stock == null) {
                throw new BizException(ErrorCode.BIZ_4002, "Stock not available");
            }

            // 鍑哄簱锛坮eserved鍑忓皯锛?
            int affected = stockMapper.outboundStock(stock.getId(), ai.getQtyAllocated());
            if (affected == 0) {
                throw new BizException(ErrorCode.BIZ_4002, "Stock not available");
            }

            // 鍐橭UT娴佹按
            StockTxn txn = new StockTxn();
            txn.setWarehouseId(ai.getWarehouseId());
            txn.setItemBatchId(ai.getItemBatchId());
            txn.setTxnType("OUT");
            txn.setQty(ai.getQtyAllocated());
            txn.setRefType("REQUEST_OUT");
            txn.setRefId(requestId);
            txn.setOperatorId(operatorId);
            txn.setRemark(dto.getRemark() != null ? dto.getRemark() : "鍑哄簱");
            stockMapper.insertTxn(txn);
        }

        log.info("鍑哄簱瀹屾垚: requestId={}, itemCount={}", requestId, items.size());
    }
}

