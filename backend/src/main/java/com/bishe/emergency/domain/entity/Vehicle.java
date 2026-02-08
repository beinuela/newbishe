package com.bishe.emergency.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Delivery vehicle entity.
 */
@Data
public class Vehicle {
    private Long id;
    private Long warehouseId;
    private String name;
    private String plateNo;
    private Integer capacity;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
