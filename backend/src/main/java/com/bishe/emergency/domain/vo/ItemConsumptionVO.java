package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.util.List;

/**
 * 鐗╄祫娑堣€楃粺璁O
 */
@Data
public class ItemConsumptionVO {
    private List<ConsumptionItem> items;

    @Data
    public static class ConsumptionItem {
        private Long itemId;
        private String itemName;
        private String unit;
        /** 娑堣€楁€婚噺 */
        private Integer totalConsumed;
        /** 闇€姹傛鏁?*/
        private Integer requestCount;
    }
}
