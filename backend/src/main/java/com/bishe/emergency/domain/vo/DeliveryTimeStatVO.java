package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 閰嶉€佽€楁椂缁熻VO
 */
@Data
public class DeliveryTimeStatVO {
    private Integer avgMinutes; // 骞冲潎鑰楁椂锛堝垎閽燂級
    private Integer p50Minutes; // 涓綅鏁帮紙50鍒嗕綅锛?
    private Integer p90Minutes; // 90鍒嗕綅
    private Integer sampleCount; // 鏍锋湰鏁伴噺
}
