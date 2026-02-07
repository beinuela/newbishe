package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 需求单实体
 */
@Data
public class Request {
    private Long id;
    private Long requesterId;
    private Long requesterLocationId;
    private Integer priority; // 1高 2中 3低
    private String status; // DRAFT/SUBMITTED/APPROVED/REJECTED/ALLOCATED/PICKING/DELIVERING/DELIVERED/SIGNED/CLOSED
    private String note;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime allocatedAt;
    private LocalDateTime closedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
