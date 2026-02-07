package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 分配结果实体
 */
@Data
public class Allocation {
    private Long id;
    private Long requestId;
    private String status; // PLANNED/CONFIRMED/CANCELLED
    private BigDecimal totalDistanceKm;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;
}
