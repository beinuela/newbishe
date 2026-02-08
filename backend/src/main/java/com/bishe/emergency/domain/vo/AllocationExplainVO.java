package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 鍒嗛厤鏂规瑙ｉ噴VO - 鍙В閲婅緭鍑?
 */
@Data
public class AllocationExplainVO {
    private Long allocationId;
    private Long requestId;

    /** 姹囨€讳俊鎭?*/
    private Summary summary;

    /** 姣忎釜鐗╄祫鐨勫垎閰嶈В閲?*/
    private List<ItemExplain> itemExplains;

    /** 寤鸿鍔ㄤ綔 */
    private List<ActionSuggestion> actionSuggestions;

    @Data
    public static class Summary {
        /** 婊¤冻鐜?*/
        private BigDecimal fulfillmentRate;
        /** 浣跨敤浠撳簱鏁?*/
        private Integer warehousesUsed;
        /** 浼扮畻閰嶉€佽窛绂?*/
        private BigDecimal estimatedDistanceKm;
        /** 涓存湡娑堣€楁暟閲?*/
        private Integer nearExpiryUsageQty;
    }

    @Data
    public static class ItemExplain {
        private Long itemId;
        private String itemName;
        private Integer requestedQty;
        private Integer allocatedQty;
        /** 鍘熷洜缂栫爜鍒楄〃 */
        private List<String> reasonCodes;
        /** 鍙鐞嗙敱鍒楄〃 */
        private List<String> reasons;
    }

    @Data
    public static class ActionSuggestion {
        /** 寤鸿绫诲瀷: INBOUND/TRANSFER/PRIORITY_DELIVERY */
        private String type;
        /** 绾у埆: INFO/WARN/ERROR */
        private String level;
        /** 寤鸿鍐呭 */
        private String message;
    }
}
