package com.bishe.emergency.service.impl;

import com.bishe.emergency.algorithm.DistanceCalculator;
import com.bishe.emergency.domain.entity.*;
import com.bishe.emergency.domain.vo.CourierRecommendVO;
import com.bishe.emergency.domain.vo.DeliveryTimeStatVO;
import com.bishe.emergency.domain.vo.ExpiryConsumptionVO;
import com.bishe.emergency.domain.vo.FulfillmentRateVO;
import com.bishe.emergency.domain.vo.JobExecutionStatVO;
import com.bishe.emergency.domain.vo.StockRiskSummaryVO;
import com.bishe.emergency.domain.vo.ItemConsumptionVO;
import com.bishe.emergency.event.WarningCreatedEvent;
import com.bishe.emergency.mapper.*;
import com.bishe.emergency.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ??????
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final StatisticsMapper statisticsMapper;
    private final DeliveryMapper deliveryMapper;
    private final SysUserMapper userMapper;
    private final WarehouseMapper warehouseMapper;
    private final RequestMapper requestMapper;
    private final WarningMapper warningMapper;
    private final ItemMapper itemMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public DeliveryTimeStatVO getDeliveryTimeStats(LocalDate startDate, LocalDate endDate) {
        List<Integer> durations = statisticsMapper.findDeliveryDurations(startDate, endDate);

        DeliveryTimeStatVO vo = new DeliveryTimeStatVO();
        vo.setSampleCount(durations.size());

        if (durations.isEmpty()) {
            vo.setAvgMinutes(0);
            vo.setP50Minutes(0);
            vo.setP90Minutes(0);
            return vo;
        }

        // ??????
        double avg = durations.stream().mapToInt(Integer::intValue).average().orElse(0);
        vo.setAvgMinutes((int) Math.round(avg));

        // ??????(P50)
        int p50Index = durations.size() / 2;
        vo.setP50Minutes(durations.get(p50Index));

        // ?? P90
        int p90Index = (int) Math.ceil(durations.size() * 0.9) - 1;
        vo.setP90Minutes(durations.get(Math.min(p90Index, durations.size() - 1)));

        return vo;
    }

    @Override
    public ExpiryConsumptionVO getExpiryConsumption() {
        ExpiryConsumptionVO vo = new ExpiryConsumptionVO();

        Integer expiringOut = statisticsMapper.sumExpiringOutQty(30);
        Integer totalOut = statisticsMapper.sumTotalOutQty(30);
        Integer expiringBatches = statisticsMapper.countExpiringBatches(30);

        vo.setExpiringOutQty(expiringOut != null ? expiringOut : 0);
        vo.setTotalOutQty(totalOut != null ? totalOut : 0);
        vo.setExpiringBatchCount(expiringBatches != null ? expiringBatches : 0);

        // ?????
        if (vo.getTotalOutQty() > 0) {
            BigDecimal rate = BigDecimal.valueOf(vo.getExpiringOutQty())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(vo.getTotalOutQty()), 2, RoundingMode.HALF_UP);
            vo.setConsumptionRate(rate);
        } else {
            vo.setConsumptionRate(BigDecimal.ZERO);
        }

        return vo;
    }

    @Override
    public List<CourierRecommendVO> recommendCouriers(Long taskId) {
        // 1. ?????????
        DeliveryTask task = deliveryMapper.findById(taskId);
        if (task == null) {
            return Collections.emptyList();
        }

        // 2. ?????????????
        Request request = requestMapper.findById(task.getRequestId());
        Location destLocation = warehouseMapper.findLocationById(request.getRequesterLocationId());

        // 3. ???????
        List<SysUser> allUsers = userMapper.findAll();
        List<SysUser> couriers = allUsers.stream()
                .filter(u -> {
                    List<String> roles = userMapper.findRoleCodesByUserId(u.getId());
                    return roles.contains("COURIER");
                })
                .collect(Collectors.toList());

        // 4. ???????????
        List<CourierRecommendVO> recommendations = new ArrayList<>();

        // ?????????????????????
        List<Warehouse> warehouses = warehouseMapper.findAll();
        Warehouse defaultWarehouse = warehouses.isEmpty() ? null : warehouses.get(0);

        for (SysUser courier : couriers) {
            CourierRecommendVO vo = new CourierRecommendVO();
            vo.setCourierId(courier.getId());
            vo.setName(courier.getRealName());

            // ????????
            Integer pendingCount = statisticsMapper.countPendingTasks(courier.getId());
            vo.setPendingCount(pendingCount != null ? pendingCount : 0);

            // ????????????????????????
            double distanceKm = 0;
            if (defaultWarehouse != null && destLocation != null) {
                Location whLocation = warehouseMapper.findLocationByWarehouseId(defaultWarehouse.getId());
                if (whLocation != null && whLocation.getLatitude() != null && destLocation.getLatitude() != null) {
                    distanceKm = DistanceCalculator.calculateDistance(
                            whLocation.getLatitude().doubleValue(),
                            whLocation.getLongitude().doubleValue(),
                            destLocation.getLatitude().doubleValue(),
                            destLocation.getLongitude().doubleValue());
                }
            }
            vo.setDistanceKm(Math.round(distanceKm * 100.0) / 100.0);

            // ??????????
            int locationAgeMin = 999; // ??????????
            double freshScore = 0.4; // ???????
            CourierLocation cl = userMapper.findCourierLocation(courier.getId());
            if (cl != null && cl.getUpdatedAt() != null) {
                long minutes = java.time.Duration.between(cl.getUpdatedAt(), java.time.LocalDateTime.now()).toMinutes();
                locationAgeMin = (int) Math.min(minutes, 999);
                if (minutes <= 10) {
                    freshScore = 1.0;
                } else if (minutes <= 30) {
                    freshScore = 0.7;
                } else {
                    freshScore = 0.4;
                }
            }
            vo.setLocationAgeMin(locationAgeMin);

            // ?????score = 0.55 * ???? + 0.35 * ??????+ 0.10 * ??????
            double distanceScore = 1.0 / (1.0 + distanceKm);
            double workloadScore = 1.0 / (1.0 + vo.getPendingCount());
            double score = (0.55 * distanceScore + 0.35 * workloadScore + 0.10 * freshScore) * 100;
            vo.setScore(Math.round(score * 10.0) / 10.0);

            // ???????????
            List<String> reasons = new ArrayList<>();
            if (vo.getPendingCount() == 0) {
                reasons.add("??????????????");
            } else if (vo.getPendingCount() <= 2) {
                reasons.add("?????????");
            }
            if (distanceKm < 3) {
                reasons.add("??????");
            }
            if (locationAgeMin <= 10) {
                reasons.add("????????");
            } else if (locationAgeMin >= 999) {
                reasons.add("??????????????????????????");
            } else if (locationAgeMin > 30) {
                reasons.add("????????????????");
            }
            vo.setReasons(reasons);

            recommendations.add(vo);
        }

        // 5. ?????????? Top 5
        return recommendations.stream()
                .sorted(Comparator.comparingDouble(CourierRecommendVO::getScore).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    @Override
    public JobExecutionStatVO detectDemandSurge() {
        log.info("?????????..");

        LocalDate today = LocalDate.now();
        LocalDate recentStart = today.minusDays(3);
        LocalDate prevStart = today.minusDays(6);
        LocalDate prevEnd = today.minusDays(3);

        // ???????
        List<Map<String, Object>> recentData = statisticsMapper.sumRequestQtyByItem(recentStart, today);
        // ??????
        List<Map<String, Object>> prevData = statisticsMapper.sumRequestQtyByItem(prevStart, prevEnd);

        // ????Map ????
        Map<Long, Long> prevMap = prevData.stream()
                .collect(Collectors.toMap(
                        m -> ((Number) m.get("itemId")).longValue(),
                        m -> ((Number) m.get("totalQty")).longValue()));
        int createdCount = 0;

        for (Map<String, Object> recent : recentData) {
            Long itemId = ((Number) recent.get("itemId")).longValue();
            Long recentQty = ((Number) recent.get("totalQty")).longValue();
            Long prevQty = prevMap.getOrDefault(itemId, 0L);

            // ?????
            double surgeRate = prevQty > 0 ? (double) (recentQty - prevQty) / prevQty : 0;

            // ?????surge_rate >= 50% ??recentQty >= 20
            if (surgeRate >= 0.5 && recentQty >= 20) {
                String uniqKey = "DEMAND_SURGE_" + itemId + "_" + today;

                // ???????
                Warning existing = warningMapper.findByUniqKeyAndStatus(uniqKey, "OPEN");
                if (existing == null) {
                    Item item = itemMapper.findById(itemId);
                    String itemName = item != null ? item.getName() : "??#" + itemId;

                    Warning warning = new Warning();
                    warning.setType("DEMAND_SURGE");
                    warning.setLevel(2);
                    warning.setItemId(itemId);
                    warning.setMessage(String.format("??[%s]???? %.0f%%???3????: %d",
                            itemName, surgeRate * 100, recentQty));
                    warning.setStatus("OPEN");
                    warning.setUniqKey(uniqKey);
                    warningMapper.insert(warning);
                    createdCount++;
                    eventPublisher.publishEvent(new WarningCreatedEvent(
                            warning.getId(),
                            warning.getType(),
                            warning.getLevel(),
                            warning.getMessage(),
                            null,
                            itemId));
                }
            }
        }

        log.info("??????????????: {}", createdCount);
        return new JobExecutionStatVO(recentData.size(), createdCount);
    }

    @Override
    public FulfillmentRateVO getFulfillmentRate(LocalDate startDate, LocalDate endDate) {
        FulfillmentRateVO vo = new FulfillmentRateVO();
        vo.setStartDate(startDate);
        vo.setEndDate(endDate);

        // ????????????
        Map<String, Object> stats = statisticsMapper.findFulfillmentStats(startDate, endDate);
        if (stats != null) {
            vo.setTotalRequested(
                    stats.get("totalRequested") != null ? ((Number) stats.get("totalRequested")).intValue() : 0);
            vo.setTotalDelivered(
                    stats.get("totalDelivered") != null ? ((Number) stats.get("totalDelivered")).intValue() : 0);
            vo.setCompletedOrders(
                    stats.get("completedOrders") != null ? ((Number) stats.get("completedOrders")).intValue() : 0);
            vo.setTotalOrders(stats.get("totalOrders") != null ? ((Number) stats.get("totalOrders")).intValue() : 0);
        } else {
            vo.setTotalRequested(0);
            vo.setTotalDelivered(0);
            vo.setCompletedOrders(0);
            vo.setTotalOrders(0);
        }

        // ??????
        if (vo.getTotalRequested() > 0) {
            BigDecimal rate = BigDecimal.valueOf(vo.getTotalDelivered())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(vo.getTotalRequested()), 2, RoundingMode.HALF_UP);
            vo.setFulfillmentRate(rate);
        } else {
            vo.setFulfillmentRate(BigDecimal.ZERO);
        }

        return vo;
    }

    @Override
    public StockRiskSummaryVO getStockRiskSummary() {
        StockRiskSummaryVO vo = new StockRiskSummaryVO();
        List<StockRiskSummaryVO.StockRiskItem> items = new ArrayList<>();

        // ????????????
        List<Map<String, Object>> stockData = statisticsMapper.findStockRiskData();
        int highRisk = 0, mediumRisk = 0, normal = 0;

        for (Map<String, Object> row : stockData) {
            StockRiskSummaryVO.StockRiskItem item = new StockRiskSummaryVO.StockRiskItem();
            item.setItemId(((Number) row.get("itemId")).longValue());
            item.setItemName((String) row.get("itemName"));
            item.setUnit((String) row.get("unit"));
            item.setAvailableTotal(((Number) row.get("availableTotal")).intValue());
            item.setReservedTotal(
                    row.get("reservedTotal") != null ? ((Number) row.get("reservedTotal")).intValue() : 0);
            item.setSafetyStock(row.get("safetyStock") != null ? ((Number) row.get("safetyStock")).intValue() : 0);
            item.setExpiringBatchCount(
                    row.get("expiringCount") != null ? ((Number) row.get("expiringCount")).intValue() : 0);

            // ??????
            if (item.getSafetyStock() > 0) {
                if (item.getAvailableTotal() < item.getSafetyStock() / 2) {
                    item.setRiskLevel("HIGH");
                    item.setRiskMessage("??????");
                    highRisk++;
                } else if (item.getAvailableTotal() < item.getSafetyStock()) {
                    item.setRiskLevel("MEDIUM");
                    item.setRiskMessage("????????");
                    mediumRisk++;
                } else {
                    item.setRiskLevel("LOW");
                    item.setRiskMessage("????");
                    normal++;
                }
            } else {
                item.setRiskLevel("LOW");
                item.setRiskMessage("????");
                normal++;
            }

            items.add(item);
        }

        vo.setHighRiskCount(highRisk);
        vo.setMediumRiskCount(mediumRisk);
        vo.setNormalCount(normal);
        vo.setItems(items);

        return vo;
    }

    @Override
    public ItemConsumptionVO getItemConsumptionTop(int limit, LocalDate startDate, LocalDate endDate) {
        ItemConsumptionVO vo = new ItemConsumptionVO();
        List<ItemConsumptionVO.ConsumptionItem> items = new ArrayList<>();

        List<Map<String, Object>> data = statisticsMapper.findItemConsumptionTop(limit, startDate, endDate);
        for (Map<String, Object> row : data) {
            ItemConsumptionVO.ConsumptionItem item = new ItemConsumptionVO.ConsumptionItem();
            item.setItemId(((Number) row.get("itemId")).longValue());
            item.setItemName((String) row.get("itemName"));
            item.setUnit((String) row.get("unit"));
            item.setTotalConsumed(((Number) row.get("totalConsumed")).intValue());
            item.setRequestCount(((Number) row.get("requestCount")).intValue());
            items.add(item);
        }

        vo.setItems(items);
        return vo;
    }

    @Override
    public Map<String, Object> getAlgoCompareStats(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> result = new HashMap<>();

        // ?evaluation_run??????????
        List<Map<String, Object>> algoStats = statisticsMapper.findAlgoCompareStats(startDate, endDate);

        List<Map<String, Object>> comparison = new ArrayList<>();
        for (Map<String, Object> row : algoStats) {
            Map<String, Object> item = new HashMap<>();
            item.put("algoType", row.get("algoType"));
            item.put("algoName", getAlgoName((String) row.get("algoType")));
            item.put("runCount", row.get("runCount"));
            item.put("avgFulfillmentRate", row.get("avgFulfillmentRate"));
            item.put("avgDistanceKm", row.get("avgDistanceKm"));
            item.put("avgWarehousesUsed", row.get("avgWarehousesUsed"));
            item.put("avgNearExpiryQty", row.get("avgNearExpiryQty"));
            comparison.add(item);
        }

        result.put("comparison", comparison);
        result.put("startDate", startDate);
        result.put("endDate", endDate);

        return result;
    }

    private String getAlgoName(String algoType) {
        if (algoType == null)
            return "??";
        switch (algoType) {
            case "BASELINE_SINGLE_NEAREST":
                return "??-????";
            case "BASELINE_SINGLE_FEFO":
                return "??-??FEFO";
            case "SMART_MULTI_NEAR_FEFO":
                return "??-??????";
            default:
                return algoType;
        }
    }
}
