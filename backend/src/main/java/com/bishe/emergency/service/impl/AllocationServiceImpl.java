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
 * 閸掑棝鍘ら張宥呭鐎圭偟骞?- 閺嶇绺鹃弲楦垮厴閸掑棝鍘ょ粻妤佺《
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

        // 閻樿埖鈧焦鐗庢宀嬬窗閸欘亣鍏樼€电PPROVED閻樿埖鈧浇绻樼悰灞藉瀻闁?
        if (!RequestStatus.APPROVED.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        // 濡偓閺屻儲妲搁崥锕€鍑￠張澶嬫箒閺佸牆鍨庨柊宥忕礉婵″倹婀侀崚娆忓帥閸掔娀娅?
        Allocation existingAlloc = allocationMapper.findActiveByRequestId(requestId);
        if (existingAlloc != null) {
            if (AllocationStatus.CONFIRMED.name().equals(existingAlloc.getStatus())) {
                throw new BizException(ErrorCode.BIZ_4003, "瀹歌尙鈥樼拋銈呭瀻闁板稄绱濋弮鐘崇《闁插秵鏌婇崚鍡涘帳");
            }
            // 閸掔娀娅庨弮褏娈戦崚鍡涘帳閺勫海绮?
            allocationMapper.deleteItemsByAllocationId(existingAlloc.getId());
            allocationMapper.updateStatus(existingAlloc.getId(), AllocationStatus.CANCELLED.name());
        }

        // 閼惧嘲褰囬棁鈧Ч鍌涙煙娴ｅ秶鐤?
        Location destLocation = warehouseMapper.findLocationById(request.getRequesterLocationId());

        // 閼惧嘲褰囬幍鈧張澶夌波鎼存挸鑻熼幐澶庣獩缁傜粯甯撴惔?
        List<Warehouse> warehouses = warehouseMapper.findAll();
        List<WarehouseWithDistance> warehouseList = new ArrayList<>();
        for (Warehouse wh : warehouses) {
            Location whLoc = warehouseMapper.findLocationById(wh.getLocationId());
            double distance = DistanceCalculator.calculateDistance(
                    whLoc.getLatitude(), whLoc.getLongitude(),
                    destLocation.getLatitude(), destLocation.getLongitude());
            warehouseList.add(new WarehouseWithDistance(wh, distance));
        }
        // 閹稿绐涚粋缁樺笓鎼村骏绱欐潻鎴滅喘閸忓牞绱?
        warehouseList.sort(Comparator.comparingDouble(w -> w.distance));

        // 閸掓稑缂撻崚鍡涘帳鐠佹澘缍?
        Allocation allocation = new Allocation();
        allocation.setRequestId(requestId);
        allocation.setStatus(AllocationStatus.PLANNED.name());
        allocation.setTotalDistanceKm(BigDecimal.ZERO);
        allocationMapper.insert(allocation);

        double totalDistance = 0;
        Set<Long> usedWarehouseIds = new HashSet<>();
        List<RequestItem> items = requestMapper.findItemEntitiesByRequestId(requestId);

        // 鐎佃鐦℃稉顏堟付濮瑰倻澧跨挧鍕箻鐞涘苯鍨庨柊?
        for (RequestItem ri : items) {
            int remaining = ri.getQtyApproved() == null ? 0 : Math.max(ri.getQtyApproved(), 0);
            int allocated = 0;

            for (WarehouseWithDistance whd : warehouseList) {
                if (remaining <= 0)
                    break;

                // 閼惧嘲褰囨禒鎾崇氨娑擃叀顕氶悧鈺勭カ閻ㄥ嫬绨辩€涙﹫绱欓幐澶嬫箒閺佸牊婀￠幒鎺戠碍閿涘奔澶嶉張鐔剁喘閸忓湗EFO閿?
                List<Stock> stocks = stockMapper.findByWarehouseAndItem(whd.warehouse.getId(), ri.getItemId());

                for (Stock stock : stocks) {
                    if (remaining <= 0)
                        break;

                    int take = Math.min(remaining, stock.getQtyAvailable());
                    if (take > 0) {
                        if (usedWarehouseIds.add(whd.warehouse.getId())) {
                            totalDistance += whd.distance;
                        }
                        // 閸掓稑缂撻崚鍡涘帳閺勫海绮?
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

            // 閺囧瓨鏌婇棁鈧Ч鍌涙缂佸棛娈戦崚鍡涘帳閺佷即鍣?
            requestMapper.updateItemAllocated(ri.getId(), allocated);
        }

        // 閺囧瓨鏌婇幀鏄忕獩缁?
        allocation.setTotalDistanceKm(BigDecimal.valueOf(totalDistance));
        allocationMapper.updateTotalDistanceKm(allocation.getId(), allocation.getTotalDistanceKm());

        // 閺囧瓨鏌婇棁鈧Ч鍌滃Ц閹?
        requestMapper.updateStatusWithTime(requestId, RequestStatus.ALLOCATED.name(), "allocatedAt");

        log.info("閺呴缚鍏橀崚鍡涘帳鐎瑰本鍨? requestId={}, totalDistance={}km", requestId, totalDistance);

        return getByRequestId(requestId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long requestId, Long operatorId) {
        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        if (allocation == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }

        // 楠炲倻鐡戦幀褎顥呴弻?
        if (AllocationStatus.CONFIRMED.name().equals(allocation.getStatus())) {
            log.info("閸掑棝鍘ゅ鑼€樼拋銈忕礉鐠哄疇绻冮柌宥咁槻閹垮秳缍? allocationId={}", allocation.getId());
            return;
        }

        Request request = requestMapper.findById(requestId);
        if (!RequestStatus.ALLOCATED.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "Invalid status");
        }

        // 妫板嫬宕版惔鎾崇摠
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

            // 閸愭瑩顣╅崡鐘崇ウ濮?
            StockTxn txn = new StockTxn();
            txn.setWarehouseId(ai.getWarehouseId());
            txn.setItemBatchId(ai.getItemBatchId());
            txn.setTxnType("RESERVE");
            txn.setQty(ai.getQtyAllocated());
            txn.setRefType("REQUEST");
            txn.setRefId(requestId);
            txn.setOperatorId(operatorId);
            txn.setRemark("閸掑棝鍘ょ涵顔款吇妫板嫬宕?);
            stockMapper.insertTxn(txn);
        }

        // 閺囧瓨鏌婇崚鍡涘帳閻樿埖鈧?
        allocationMapper.updateStatus(allocation.getId(), AllocationStatus.CONFIRMED.name());

        // 閺囧瓨鏌婇棁鈧Ч鍌滃Ц閹?
        String oldStatus = request.getStatus();
        requestMapper.updateStatus(requestId, RequestStatus.PICKING.name());

        // 閸欐垵绔烽崚鍡涘帳绾喛顓绘禍瀣╂
        eventPublisher.publishEvent(new AllocationConfirmedEvent(
                requestId,
                request.getRequesterId(),
                allocation.getId(),
                operatorId));

        // 閸欐垵绔烽悩鑸碘偓浣稿綁閺囩繝绨ㄦ禒?
        eventPublisher.publishEvent(new RequestStatusChangedEvent(
                requestId,
                request.getRequesterId(),
                oldStatus,
                RequestStatus.PICKING.name(),
                operatorId));

        log.info("閸掑棝鍘ょ涵顔款吇鐎瑰本鍨? requestId={}, allocationId={}", requestId, allocation.getId());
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
     * 娴犳挸绨辨稉搴ょ獩缁傝崵娈戠亸浣筋棅缁?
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

