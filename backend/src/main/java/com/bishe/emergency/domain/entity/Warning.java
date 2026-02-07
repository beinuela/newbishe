package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 预警实体
 */
@Data
public class Warning {
    private Long id;
    private String type; // LOW_STOCK/EXPIRE_SOON
    private Integer level; // 1高 2中 3低
    private Long warehouseId;
    private Long itemId;
    private Long itemBatchId;
    private String message;
    private String status; // OPEN/RESOLVED
    private String uniqKey;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private Long resolvedBy;
}
