package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 缁熻鏈嶅姟鎺ュ彛
 */
public interface StatisticsService {

    /**
     * 鑾峰彇閰嶉€佽€楁椂缁熻
     */
    DeliveryTimeStatVO getDeliveryTimeStats(LocalDate startDate, LocalDate endDate);

    /**
     * 鑾峰彇涓存湡娑堣€楃巼缁熻
     */
    ExpiryConsumptionVO getExpiryConsumption();

    /**
     * 鎺ㄨ崘閰嶉€佸憳
     */
    List<CourierRecommendVO> recommendCouriers(Long taskId);

    /**
     * 妫€娴嬮渶姹傛縺澧?     */
    JobExecutionStatVO detectDemandSurge();

    /**
     * 鑾峰彇婊¤冻鐜囩粺璁?
     */
    FulfillmentRateVO getFulfillmentRate(LocalDate startDate, LocalDate endDate);

    /**
     * 鑾峰彇搴撳瓨椋庨櫓姹囨€?
     */
    StockRiskSummaryVO getStockRiskSummary();

    /**
     * 鑾峰彇鐗╄祫娑堣€桾op
     */
    ItemConsumptionVO getItemConsumptionTop(int limit, LocalDate startDate, LocalDate endDate);

    /**
     * 绠楁硶鑱氬悎瀵规瘮缁熻
     */
    java.util.Map<String, Object> getAlgoCompareStats(LocalDate startDate, LocalDate endDate);
}
