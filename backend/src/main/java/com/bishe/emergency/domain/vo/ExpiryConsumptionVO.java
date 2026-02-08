package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 涓存湡娑堣€楃巼缁熻VO
 */
@Data
public class ExpiryConsumptionVO {
    private Integer expiringOutQty; // 涓存湡鎵规鍑哄簱鏁伴噺
    private Integer totalOutQty; // 鎬诲嚭搴撴暟閲?
    private BigDecimal consumptionRate; // 娑堣€楃巼锛堢櫨鍒嗘瘮锛?
    private Integer expiringBatchCount; // 褰撳墠涓存湡鎵规鏁?
}
