package com.bishe.emergency.domain.vo;

import lombok.Data;

/**
 * ??????VO
 */
@Data
public class DeliveryTimeStatVO {
    private Integer avgMinutes; // ????????
    private Integer p50Minutes; // ????50????
    private Integer p90Minutes; // 90??
    private Integer sampleCount; // ????
}
