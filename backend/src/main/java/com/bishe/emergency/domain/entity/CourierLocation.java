package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 閰嶉€佸憳浣嶇疆瀹炰綋
 */
@Data
public class CourierLocation {
    private Long id;
    private Long courierId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime updatedAt;
}
