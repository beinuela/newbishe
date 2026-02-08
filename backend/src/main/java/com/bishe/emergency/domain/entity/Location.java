package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 鍦扮偣瀹炰綋
 */
@Data
public class Location {
    private Long id;
    private String name;
    private String type; // DORM/BUILDING/COMMUNITY/OTHER
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime createdAt;
}
