package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统用户实体
 */
@Data
public class SysUser {
    private Long id;
    private String username;
    private String passwordHash;
    private String realName;
    private String phone;
    private Integer status; // 1启用 0禁用
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
