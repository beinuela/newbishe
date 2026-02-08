package com.bishe.emergency.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 定时任务运行日志
 */
@Data
public class JobRunLog {
    private Long id;
    private String jobName;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private Integer success;
    private Integer scanCount;
    private Integer outputCount;
    private String errorMsg;
    private String traceId;
    private LocalDateTime createdAt;
}
