package com.bishe.emergency.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 瀹氭椂浠诲姟杩愯鏃ュ織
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
