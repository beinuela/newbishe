package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 闇€姹傚崟VO
 */
@Data
public class RequestVO {
    private Long id;
    private Long requesterId;
    private String requesterName;
    private Long requesterLocationId;
    private String locationName;
    private String locationAddress;
    private Integer priority;
    private String status;
    private String note;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime allocatedAt;
    private LocalDateTime closedAt;
    private LocalDateTime createdAt;
    private List<RequestItemVO> items;
}
