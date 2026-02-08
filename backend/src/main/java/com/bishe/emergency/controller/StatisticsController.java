package com.bishe.emergency.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.bishe.emergency.common.Result;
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
 * 统计控制�?- 决策支持相关接口
 */
@Tag(name = "StatisticsController")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final WarningService warningService;

    /**
     * 配送耗时统计（含 P50/P90�?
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
     * 临期消耗率统计
     */
    @Operation(summary = "getExpiryConsumption")
    @GetMapping("/expiry-consumption")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<ExpiryConsumptionVO> getExpiryConsumption() {
        ExpiryConsumptionVO vo = statisticsService.getExpiryConsumption();
        return Result.success(vo);
    }

    /**
     * 手动触发需求激增检测（测试用）
     */
    @Operation(summary = "detectDemandSurge")
    @PostMapping("/detect-demand-surge")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<JobExecutionStatVO> detectDemandSurge() {
        JobExecutionStatVO stat = statisticsService.detectDemandSurge();
        return Result.success(stat);
    }

    /**
     * 满足率统�?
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
     * 库存风险汇�?
     */
    @Operation(summary = "getStockRiskSummary")
    @GetMapping("/stock-risk")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<StockRiskSummaryVO> getStockRiskSummary() {
        StockRiskSummaryVO vo = statisticsService.getStockRiskSummary();
        return Result.success(vo);
    }

    /**
     * 物资消耗Top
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
     * 算法聚合对比统计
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
     * 需求激增预警列表（兼容前端 /statistics/demand-surge 调用�?     */
    @Operation(summary = "getDemandSurgeWarnings")
    @GetMapping("/demand-surge")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<java.util.List<WarningVO>> getDemandSurgeWarnings() {
        // 仅返回激增类预警，默认取OPEN
        List<WarningVO> list = warningService.list("OPEN", "DEMAND_SURGE");
        return Result.success(list);
    }
}



