package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.util.List;

/**
 * 搴撳瓨椋庨櫓姹囨€籚O
 */
@Data
public class StockRiskSummaryVO {
    /** 楂橀闄╃墿璧勬暟 */
    private Integer highRiskCount;
    /** 涓闄╃墿璧勬暟 */
    private Integer mediumRiskCount;
    /** 姝ｅ父鐗╄祫鏁?*/
    private Integer normalCount;
    /** 璇︾粏鍒楄〃 */
    private List<StockRiskItem> items;

    @Data
    public static class StockRiskItem {
        private Long itemId;
        private String itemName;
        private String unit;
        /** 鎬诲彲鐢ㄥ簱瀛?*/
        private Integer availableTotal;
        /** 鎬婚鍗犲簱瀛?*/
        private Integer reservedTotal;
        /** 瀹夊叏搴撳瓨 */
        private Integer safetyStock;
        /** 椋庨櫓绛夌骇: HIGH/MEDIUM/LOW */
        private String riskLevel;
        /** 椋庨櫓鎻忚堪 */
        private String riskMessage;
        /** 涓存湡鎵规鏁?*/
        private Integer expiringBatchCount;
    }
}
