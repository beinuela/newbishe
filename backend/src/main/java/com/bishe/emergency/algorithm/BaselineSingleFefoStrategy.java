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
 * Baseline绛栫暐2锛氫粎鏈€杩戜粨搴?+ FEFO
 */
@Component
public class BaselineSingleFefoStrategy implements AllocationStrategy {

    @Override
    public String getAlgoType() {
        return "BASELINE_SINGLE_FEFO";
    }

    @Override
    public String getAlgoName() {
        return "鍩虹嚎-鍗曚粨FEFO";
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

        WarehouseWithDistance nearestWh = warehouses.isEmpty() ? null : warehouses.get(0);
        if (nearestWh == null) {
            return buildEmptyResult(result);
        }

        List<EvaluationResultVO.PlanItem> planItems = new ArrayList<>();
        List<AllocationExplainVO.ItemExplain> itemExplains = new ArrayList<>();

        int totalRequested = 0;
        int totalAllocated = 0;
        int nearExpiryQty = 0;
        double maxDistance = 0;
        Set<Long> usedWarehouses = new HashSet<>();

        Map<String, Integer> simStock = new HashMap<>();
        for (Map.Entry<String, StockSnapshot> e : stockSnapshot.entrySet()) {
            simStock.put(e.getKey(), e.getValue().availableQty);
        }

        for (RequestItem ri : requestItems) {
            int requested = ri.getQtyApproved() > 0 ? ri.getQtyApproved() : ri.getQtyRequested();
            totalRequested += requested;
            int remaining = requested;
            int allocated = 0;

            // 鑾峰彇鏈€杩戜粨搴撹鐗╄祫鐨勫簱瀛橈紝鎸夊埌鏈熸棩鎺掑簭锛團EFO锛?
            List<StockSnapshot> stocks = stockSnapshot.values().stream()
                    .filter(s -> s.warehouseId.equals(nearestWh.warehouse.getId())
                            && s.itemId.equals(ri.getItemId()))
                    .sorted(Comparator.comparing(s -> s.expireDate != null ? s.expireDate : LocalDate.MAX))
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

            AllocationExplainVO.ItemExplain ie = new AllocationExplainVO.ItemExplain();
            ie.setItemId(ri.getItemId());
            ie.setRequestedQty(requested);
            ie.setAllocatedQty(allocated);
            List<String> reasons = new ArrayList<>();
            reasons.add("浠呬娇鐢ㄦ渶杩戜粨搴?);
            reasons.add("FEFO涓存湡浼樺厛");
            if (allocated < requested) {
                reasons.add("鍗曚粨搴撳瓨涓嶈冻锛岄儴鍒嗘弧瓒?);
            }
            ie.setReasons(reasons);
            ie.setReasonCodes(Arrays.asList("SINGLE_WH", "FEFO", allocated < requested ? "PARTIAL" : "FULL"));
            itemExplains.add(ie);
        }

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

    private EvaluationResultVO buildEmptyResult(EvaluationResultVO result) {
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
