package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 瀹℃壒璁板綍瀹炰綋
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
