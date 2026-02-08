package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 缁崵绮洪幙宥勭稊閺冦儱绻旂€圭偘缍?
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
