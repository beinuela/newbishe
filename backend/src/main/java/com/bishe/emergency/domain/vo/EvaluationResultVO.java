package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 璇勪及缁撴灉VO - Baseline瀵规瘮鐢?
 */
@Data
public class EvaluationResultVO {
    private Long runId;
    private Long requestId;
    private String algoType;
    private String algoName; // 绠楁硶涓枃鍚嶇О

    /** 鎸囨爣 */
    private Metrics metrics;

    /** 鍒嗛厤璁″垝 */
    private List<PlanItem> planItems;

    /** 瑙ｉ噴璇存槑 */
    private AllocationExplainVO explain;

    private LocalDateTime createdAt;

    @Data
    public static class Metrics {
        /** 婊¤冻鐜?*/
        private BigDecimal fulfillmentRate;
        /** 浼扮畻閰嶉€佽窛绂?*/
        private BigDecimal estimatedDistanceKm;
        /** 浣跨敤浠撳簱鏁?*/
        private Integer warehousesUsed;
        /** 涓存湡鎵规娑堣€楁暟閲?*/
        private Integer nearExpiryUsageQty;
        /** 浼扮畻閰嶉€佹椂闂?鍒嗛挓) */
        private Integer estimatedDeliveryTimeMin;
    }

    @Data
    public static class PlanItem {
        private Long warehouseId;
        private String warehouseName;
        private Long itemId;
        private String itemName;
        private Long batchId;
        private String batchNo;
        private String expireDate;
        private Integer qty;
    }
}
