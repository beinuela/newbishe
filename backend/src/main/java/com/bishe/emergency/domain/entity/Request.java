package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 闇€姹傚崟瀹炰綋
 */
@Data
public class Request {
    private Long id;
    private Long requesterId;
    private Long requesterLocationId;
    private Integer priority; // 1楂?2涓?3浣?
    private String status; // DRAFT/SUBMITTED/APPROVED/REJECTED/ALLOCATED/PICKING/DELIVERING/DELIVERED/SIGNED/CLOSED
    private String note;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime allocatedAt;
    private LocalDateTime closedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
