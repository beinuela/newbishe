package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 浠撳簱瀹炰綋
 */
@Data
public class Warehouse {
    private Long id;
    private String name;
    private Long locationId;
    private String contactName;
    private String contactPhone;
    private Integer status; // 1鍚敤 0绂佺敤
    private LocalDateTime createdAt;
}
