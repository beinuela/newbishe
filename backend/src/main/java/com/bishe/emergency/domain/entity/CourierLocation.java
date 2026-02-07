package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配送员位置实体
 */
@Data
public class CourierLocation {
    private Long id;
    private Long courierId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime updatedAt;
}
