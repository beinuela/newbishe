package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 审批记录实体
 */
@Data
public class RequestAudit {
    private Long id;
    private Long requestId;
    private Long auditorId;
    private String action; // APPROVE/REJECT
    private String comment;
    private LocalDateTime createdAt;
}
