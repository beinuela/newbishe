package com.bishe.emergency.algorithm;

import com.bishe.emergency.config.BusinessProperties;
import com.bishe.emergency.domain.entity.Request;
import com.bishe.emergency.domain.entity.RequestItem;
import com.bishe.emergency.domain.vo.AllocationExplainVO;
import com.bishe.emergency.domain.vo.EvaluationResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 鏅鸿兘绛栫暐锛氬浠?+ 璺濈浼樺厛 + FEFO
 */
@Component
@RequiredArgsConstructor
public class SmartMultiNearFefoStrategy implements AllocationStrategy {

    private final BusinessProperties businessProperties;

    @Override
    public String getAlgoType() {
        return "SMART_MULTI_NEAR_FEFO";
    }

    @Override
    public String getAlgoName() {
        return "鏅鸿兘-澶氫粨涓存湡浼樺厛";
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

        if (warehouses.isEmpty()) {
            return buildEmptyResult(result);
        }

        List<EvaluationResultVO.PlanItem> planItems = new ArrayList<>();
        List<AllocationExplainVO.ItemExplain> itemExplains = new ArrayList<>();
        List<AllocationExplainVO.ActionSuggestion> suggestions = new ArrayList<>();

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
            List<String> reasons = new ArrayList<>();
            List<String> reasonCodes = new ArrayList<>();

            // 鎸変粨搴撹窛绂婚亶鍘嗭紙杩戜紭鍏堬級
            for (int whIdx = 0; whIdx < warehouses.size() && remaining > 0; whIdx++) {
                WarehouseWithDistance whd = warehouses.get(whIdx);

                // 鑾峰彇璇ヤ粨搴撹鐗╄祫鐨勫簱瀛橈紝鎸夊埌鏈熸棩鎺掑簭锛團EFO锛?
                List<StockSnapshot> stocks = stockSnapshot.values().stream()
                        .filter(s -> s.warehouseId.equals(whd.warehouse.getId())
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
                        maxDistance = Math.max(maxDistance, whd.distanceKm);

                        // 浣跨敤閰嶇疆鐨勪复鏈熷垽瀹氬ぉ鏁?
                        if (ss.expireDate != null && ss.expireDate.isBefore(
                                LocalDate.now().plusDays(businessProperties.getAllocation().getNearExpiryDays()))) {
                            nearExpiryQty += take;
                        }

                        EvaluationResultVO.PlanItem pi = new EvaluationResultVO.PlanItem();
                        pi.setWarehouseId(ss.warehouseId);
                        pi.setWarehouseName(whd.warehouse.getName());
                        pi.setItemId(ss.itemId);
                        pi.setBatchId(ss.itemBatchId);
                        pi.setBatchNo(ss.batchNo);
                        pi.setExpireDate(ss.expireDate != null ? ss.expireDate.toString() : null);
                        pi.setQty(take);
                        planItems.add(pi);

                        // 璁板綍鐞嗙敱
                        if (whIdx == 0 && !reasonCodes.contains("NEAR")) {
                            reasons.add(String.format("杩戜粨浼樺厛锛?s锛?.1fkm锛?, whd.warehouse.getName(), whd.distanceKm));
                            reasonCodes.add("NEAR");
                        }
                        if (ss.expireDate != null && ss.expireDate.isBefore(LocalDate.now().plusDays(30))
                                && !reasonCodes.contains("FEFO")) {
                            reasons.add(String.format("FEFO锛氭壒娆?s灏嗕簬%s鍒版湡锛屼紭鍏堟秷鑰?, ss.batchNo, ss.expireDate));
                            reasonCodes.add("FEFO");
                        }
                    }
                }

                if (whIdx > 0 && usedWarehouses.size() > 1 && !reasonCodes.contains("MULTI_WH")) {
                    reasons.add("澶氫粨琛ヨ冻鍓╀綑闇€姹?);
                    reasonCodes.add("MULTI_WH");
                }
            }

            totalAllocated += allocated;

            if (allocated < requested) {
                reasons.add("搴撳瓨涓嶈冻锛岄儴鍒嗘弧瓒?);
                reasonCodes.add("PARTIAL");

                // 鐢熸垚琛ヨ揣寤鸿
                AllocationExplainVO.ActionSuggestion suggestion = new AllocationExplainVO.ActionSuggestion();
                suggestion.setType("INBOUND");
                suggestion.setLevel("WARN");
                suggestion.setMessage(String.format("鐗╄祫搴撳瓨涓嶈冻锛屽缓璁ˉ璐р墺%d浠?, requested - allocated));
                suggestions.add(suggestion);
            }

            AllocationExplainVO.ItemExplain ie = new AllocationExplainVO.ItemExplain();
            ie.setItemId(ri.getItemId());
            ie.setRequestedQty(requested);
            ie.setAllocatedQty(allocated);
            ie.setReasons(reasons);
            ie.setReasonCodes(reasonCodes);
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
        explain.setActionSuggestions(suggestions);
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
