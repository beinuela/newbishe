package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 绯荤粺鐢ㄦ埛瀹炰綋
 */
@Data
public class SysUser {
    private Long id;
    private String username;
    private String passwordHash;
    private String realName;
    private String phone;
    private Integer status; // 1鍚敤 0绂佺敤
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
