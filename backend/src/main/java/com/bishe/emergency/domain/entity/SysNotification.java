package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SysNotification {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String type; // SYSTEM, AUDIT, DELIVERY
    private Boolean isRead;
    private Long relatedId;
    private LocalDateTime createdAt;
}
