package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 绯荤粺鎿嶄綔鏃ュ織瀹炰綋
 */
@Data
public class SysLog {
    private Long id;
    private Long userId;
    private String username;
    private String operation;
    private String method;
    private String params;
    private Long time;
    private String ip;
    private Integer status;
    private String errorMsg;
    private String result;
    private LocalDateTime createdAt;
}
