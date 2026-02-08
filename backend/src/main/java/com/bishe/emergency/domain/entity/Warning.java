package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 棰勮瀹炰綋
 */
@Data
public class Warning {
    private Long id;
    private String type; // LOW_STOCK/EXPIRE_SOON
    private Integer level; // 1楂?2涓?3浣?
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
