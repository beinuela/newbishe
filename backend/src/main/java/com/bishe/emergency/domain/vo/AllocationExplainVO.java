package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 分配方案解释VO - 可解释输出
 */
@Data
public class AllocationExplainVO {
    private Long allocationId;
    private Long requestId;

    /** 汇总信息 */
    private Summary summary;

    /** 每个物资的分配解释 */
    private List<ItemExplain> itemExplains;

    /** 建议动作 */
    private List<ActionSuggestion> actionSuggestions;

    @Data
    public static class Summary {
        /** 满足率 */
        private BigDecimal fulfillmentRate;
        /** 使用仓库数 */
        private Integer warehousesUsed;
        /** 估算配送距离 */
        private BigDecimal estimatedDistanceKm;
        /** 临期消耗数量 */
        private Integer nearExpiryUsageQty;
    }

    @Data
    public static class ItemExplain {
        private Long itemId;
        private String itemName;
        private Integer requestedQty;
        private Integer allocatedQty;
        /** 原因编码列表 */
        private List<String> reasonCodes;
        /** 可读理由列表 */
        private List<String> reasons;
    }

    @Data
    public static class ActionSuggestion {
        /** 建议类型: INBOUND/TRANSFER/PRIORITY_DELIVERY */
        private String type;
        /** 级别: INFO/WARN/ERROR */
        private String level;
        /** 建议内容 */
        private String message;
    }
}
