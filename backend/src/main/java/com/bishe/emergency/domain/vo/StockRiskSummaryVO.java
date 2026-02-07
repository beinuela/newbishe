package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.util.List;

/**
 * 库存风险汇总VO
 */
@Data
public class StockRiskSummaryVO {
    /** 高风险物资数 */
    private Integer highRiskCount;
    /** 中风险物资数 */
    private Integer mediumRiskCount;
    /** 正常物资数 */
    private Integer normalCount;
    /** 详细列表 */
    private List<StockRiskItem> items;

    @Data
    public static class StockRiskItem {
        private Long itemId;
        private String itemName;
        private String unit;
        /** 总可用库存 */
        private Integer availableTotal;
        /** 总预占库存 */
        private Integer reservedTotal;
        /** 安全库存 */
        private Integer safetyStock;
        /** 风险等级: HIGH/MEDIUM/LOW */
        private String riskLevel;
        /** 风险描述 */
        private String riskMessage;
        /** 临期批次数 */
        private Integer expiringBatchCount;
    }
}
