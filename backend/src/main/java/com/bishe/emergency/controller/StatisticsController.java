package com.bishe.emergency.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.vo.CourierRecommendVO;
import com.bishe.emergency.domain.vo.DeliveryTimeStatVO;
import com.bishe.emergency.domain.vo.ExpiryConsumptionVO;
import com.bishe.emergency.domain.vo.FulfillmentRateVO;
import com.bishe.emergency.domain.vo.JobExecutionStatVO;
import com.bishe.emergency.domain.vo.StockRiskSummaryVO;
import com.bishe.emergency.domain.vo.ItemConsumptionVO;
import com.bishe.emergency.domain.vo.WarningVO;
import com.bishe.emergency.service.StatisticsService;
import com.bishe.emergency.service.WarningService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 缁熻鎺у埗鍣?- 鍐崇瓥鏀寔鐩稿叧鎺ュ彛
 */
@Tag(name = "StatisticsController")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final WarningService warningService;

    /**
     * 閰嶉€佽€楁椂缁熻锛堝惈 P50/P90锛?
     */
    @Operation(summary = "getDeliveryTimeStats")
    @GetMapping("/delivery-time")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<DeliveryTimeStatVO> getDeliveryTimeStats(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        DeliveryTimeStatVO vo = statisticsService.getDeliveryTimeStats(startDate, endDate);
        return Result.success(vo);
    }

    /**
     * 涓存湡娑堣€楃巼缁熻
     */
    @Operation(summary = "getExpiryConsumption")
    @GetMapping("/expiry-consumption")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<ExpiryConsumptionVO> getExpiryConsumption() {
        ExpiryConsumptionVO vo = statisticsService.getExpiryConsumption();
        return Result.success(vo);
    }

    /**
     * 鎵嬪姩瑙﹀彂闇€姹傛縺澧炴娴嬶紙娴嬭瘯鐢級
     */
    @Operation(summary = "detectDemandSurge")
    @PostMapping("/detect-demand-surge")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<JobExecutionStatVO> detectDemandSurge() {
        JobExecutionStatVO stat = statisticsService.detectDemandSurge();
        return Result.success(stat);
    }

    /**
     * 婊¤冻鐜囩粺璁?
     */
    @Operation(summary = "getFulfillmentRate")
    @GetMapping("/fulfillment-rate")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<FulfillmentRateVO> getFulfillmentRate(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        FulfillmentRateVO vo = statisticsService.getFulfillmentRate(startDate, endDate);
        return Result.success(vo);
    }

    /**
     * 搴撳瓨椋庨櫓姹囨€?
     */
    @Operation(summary = "getStockRiskSummary")
    @GetMapping("/stock-risk")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<StockRiskSummaryVO> getStockRiskSummary() {
        StockRiskSummaryVO vo = statisticsService.getStockRiskSummary();
        return Result.success(vo);
    }

    /**
     * 鐗╄祫娑堣€桾op
     */
    @Operation(summary = "getItemConsumptionTop")
    @GetMapping("/item-consumption")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<ItemConsumptionVO> getItemConsumptionTop(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        ItemConsumptionVO vo = statisticsService.getItemConsumptionTop(limit, startDate, endDate);
        return Result.success(vo);
    }

    /**
     * 绠楁硶鑱氬悎瀵规瘮缁熻
     */
    @Operation(summary = "getAlgoCompareStats")
    @GetMapping("/algo-compare")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<java.util.Map<String, Object>> getAlgoCompareStats(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        java.util.Map<String, Object> result = statisticsService.getAlgoCompareStats(startDate, endDate);
        return Result.success(result);
    }

    /**
     * 闇€姹傛縺澧為璀﹀垪琛紙鍏煎鍓嶇 /statistics/demand-surge 璋冪敤锛?     */
    @Operation(summary = "getDemandSurgeWarnings")
    @GetMapping("/demand-surge")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<java.util.List<WarningVO>> getDemandSurgeWarnings() {
        // 浠呰繑鍥炴縺澧炵被棰勮锛岄粯璁ゅ彇OPEN
        List<WarningVO> list = warningService.list("OPEN", "DEMAND_SURGE");
        return Result.success(list);
    }
}



