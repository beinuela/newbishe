package com.bishe.emergency.algorithm;

import com.bishe.emergency.domain.entity.Request;
import com.bishe.emergency.domain.entity.RequestItem;
import com.bishe.emergency.domain.vo.AllocationExplainVO;
import com.bishe.emergency.domain.vo.EvaluationResultVO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Baseline绛栫暐1锛氫粎鏈€杩戜粨搴擄紝涓嶅仛FEFO(闅忔満/FIFO)
 */
@Component
public class BaselineSingleNearestStrategy implements AllocationStrategy {

    @Override
    public String getAlgoType() {
        return "BASELINE_SINGLE_NEAREST";
    }

    @Override
    public String getAlgoName() {
        return "鍩虹嚎-鍗曚粨鏈€杩?;
    }

    @Override
    public EvaluationResultVO simulate(
            Request request,
            List<RequestItem> requestItems,
            List<WarehouseWithDistance> warehouses,
            Map<String, StockSnapshot> stockSnapshot) {

        EvaluationResultVO result = new EvaluationResultVO();
        result.setRequestId(request.getId());
        result.setAlgoType(getAlgoType());
        result.setAlgoName(getAlgoName());

        // 鍙娇鐢ㄦ渶杩戠殑浠撳簱
        WarehouseWithDistance nearestWh = warehouses.isEmpty() ? null : warehouses.get(0);
        if (nearestWh == null) {
            return buildEmptyResult(result, requestItems);
        }

        List<EvaluationResultVO.PlanItem> planItems = new ArrayList<>();
        List<AllocationExplainVO.ItemExplain> itemExplains = new ArrayList<>();

        int totalRequested = 0;
        int totalAllocated = 0;
        int nearExpiryQty = 0;
        double maxDistance = 0;
        Set<Long> usedWarehouses = new HashSet<>();

        // 澶嶅埗搴撳瓨蹇収锛堟ā鎷熸墸鍑忥級
        Map<String, Integer> simStock = new HashMap<>();
        for (Map.Entry<String, StockSnapshot> e : stockSnapshot.entrySet()) {
            simStock.put(e.getKey(), e.getValue().availableQty);
        }

        for (RequestItem ri : requestItems) {
            int requested = ri.getQtyApproved() > 0 ? ri.getQtyApproved() : ri.getQtyRequested();
            totalRequested += requested;
            int remaining = requested;
            int allocated = 0;

            // 鑾峰彇鏈€杩戜粨搴撹鐗╄祫鐨勫簱瀛橈紙涓嶆帓搴忥紝闅忔満/FIFO锛?
            List<StockSnapshot> stocks = stockSnapshot.values().stream()
                    .filter(s -> s.warehouseId.equals(nearestWh.warehouse.getId())
                            && s.itemId.equals(ri.getItemId()))
                    .collect(Collectors.toList());

            for (StockSnapshot ss : stocks) {
                if (remaining <= 0)
                    break;
                String key = ss.warehouseId + ":" + ss.itemBatchId;
                int avail = simStock.getOrDefault(key, 0);
                int take = Math.min(remaining, avail);
                if (take > 0) {
                    simStock.put(key, avail - take);
                    remaining -= take;
                    allocated += take;
                    usedWarehouses.add(ss.warehouseId);
                    maxDistance = Math.max(maxDistance, nearestWh.distanceKm);

                    // 妫€鏌ユ槸鍚︿复鏈燂紙30澶╁唴锛?
                    if (ss.expireDate != null && ss.expireDate.isBefore(LocalDate.now().plusDays(30))) {
                        nearExpiryQty += take;
                    }

                    EvaluationResultVO.PlanItem pi = new EvaluationResultVO.PlanItem();
                    pi.setWarehouseId(ss.warehouseId);
                    pi.setWarehouseName(nearestWh.warehouse.getName());
                    pi.setItemId(ss.itemId);
                    pi.setBatchId(ss.itemBatchId);
                    pi.setBatchNo(ss.batchNo);
                    pi.setExpireDate(ss.expireDate != null ? ss.expireDate.toString() : null);
                    pi.setQty(take);
                    planItems.add(pi);
                }
            }

            totalAllocated += allocated;

            // 鐢熸垚瑙ｉ噴
            AllocationExplainVO.ItemExplain ie = new AllocationExplainVO.ItemExplain();
            ie.setItemId(ri.getItemId());
            ie.setRequestedQty(requested);
            ie.setAllocatedQty(allocated);
            List<String> reasons = new ArrayList<>();
            reasons.add("浠呬娇鐢ㄦ渶杩戜粨搴?);
            if (allocated < requested) {
                reasons.add("鍗曚粨搴撳瓨涓嶈冻锛岄儴鍒嗘弧瓒?);
            }
            ie.setReasons(reasons);
            ie.setReasonCodes(Arrays.asList("SINGLE_WH", allocated < requested ? "PARTIAL" : "FULL"));
            itemExplains.add(ie);
        }

        // 鏋勫缓鎸囨爣
        EvaluationResultVO.Metrics metrics = new EvaluationResultVO.Metrics();
        metrics.setFulfillmentRate(totalRequested > 0
                ? BigDecimal.valueOf(totalAllocated).divide(BigDecimal.valueOf(totalRequested), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        metrics.setEstimatedDistanceKm(BigDecimal.valueOf(maxDistance));
        metrics.setWarehousesUsed(usedWarehouses.size());
        metrics.setNearExpiryUsageQty(nearExpiryQty);
        metrics.setEstimatedDeliveryTimeMin((int) (maxDistance / 30 * 60) + 10);
        result.setMetrics(metrics);
        result.setPlanItems(planItems);

        // 鏋勫缓瑙ｉ噴
        AllocationExplainVO explain = new AllocationExplainVO();
        explain.setRequestId(request.getId());
        AllocationExplainVO.Summary summary = new AllocationExplainVO.Summary();
        summary.setFulfillmentRate(metrics.getFulfillmentRate());
        summary.setWarehousesUsed(metrics.getWarehousesUsed());
        summary.setEstimatedDistanceKm(metrics.getEstimatedDistanceKm());
        summary.setNearExpiryUsageQty(nearExpiryQty);
        explain.setSummary(summary);
        explain.setItemExplains(itemExplains);
        result.setExplain(explain);

        return result;
    }

    private EvaluationResultVO buildEmptyResult(EvaluationResultVO result, List<RequestItem> requestItems) {
        EvaluationResultVO.Metrics metrics = new EvaluationResultVO.Metrics();
        metrics.setFulfillmentRate(BigDecimal.ZERO);
        metrics.setEstimatedDistanceKm(BigDecimal.ZERO);
        metrics.setWarehousesUsed(0);
        metrics.setNearExpiryUsageQty(0);
        result.setMetrics(metrics);
        result.setPlanItems(Collections.emptyList());
        return result;
    }
}
