package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取配送耗时统计
     */
    DeliveryTimeStatVO getDeliveryTimeStats(LocalDate startDate, LocalDate endDate);

    /**
     * 获取临期消耗率统计
     */
    ExpiryConsumptionVO getExpiryConsumption();

    /**
     * 推荐配送员
     */
    List<CourierRecommendVO> recommendCouriers(Long taskId);

    /**
     * 检测需求激增
     */
    JobExecutionStatVO detectDemandSurge();

    /**
     * 获取满足率统计
     */
    FulfillmentRateVO getFulfillmentRate(LocalDate startDate, LocalDate endDate);

    /**
     * 获取库存风险汇总
     */
    StockRiskSummaryVO getStockRiskSummary();

    /**
     * 获取物资消耗Top
     */
    ItemConsumptionVO getItemConsumptionTop(int limit, LocalDate startDate, LocalDate endDate);

    /**
     * 算法聚合对比统计
     */
    java.util.Map<String, Object> getAlgoCompareStats(LocalDate startDate, LocalDate endDate);
}
