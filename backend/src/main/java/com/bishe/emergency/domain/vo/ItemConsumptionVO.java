package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.util.List;

/**
 * 物资消耗统计VO
 */
@Data
public class ItemConsumptionVO {
    private List<ConsumptionItem> items;

    @Data
    public static class ConsumptionItem {
        private Long itemId;
        private String itemName;
        private String unit;
        /** 消耗总量 */
        private Integer totalConsumed;
        /** 需求次数 */
        private Integer requestCount;
    }
}
