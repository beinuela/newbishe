package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 配送耗时统计VO
 */
@Data
public class DeliveryTimeStatVO {
    private Integer avgMinutes; // 平均耗时（分钟）
    private Integer p50Minutes; // 中位数（50分位）
    private Integer p90Minutes; // 90分位
    private Integer sampleCount; // 样本数量
}
