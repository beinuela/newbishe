package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评估结果VO - Baseline对比用
 */
@Data
public class EvaluationResultVO {
    private Long runId;
    private Long requestId;
    private String algoType;
    private String algoName; // 算法中文名称

    /** 指标 */
    private Metrics metrics;

    /** 分配计划 */
    private List<PlanItem> planItems;

    /** 解释说明 */
    private AllocationExplainVO explain;

    private LocalDateTime createdAt;

    @Data
    public static class Metrics {
        /** 满足率 */
        private BigDecimal fulfillmentRate;
        /** 估算配送距离 */
        private BigDecimal estimatedDistanceKm;
        /** 使用仓库数 */
        private Integer warehousesUsed;
        /** 临期批次消耗数量 */
        private Integer nearExpiryUsageQty;
        /** 估算配送时间(分钟) */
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
