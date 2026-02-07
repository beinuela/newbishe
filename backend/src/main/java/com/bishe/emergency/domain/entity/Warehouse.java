package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 仓库实体
 */
@Data
public class Warehouse {
    private Long id;
    private String name;
    private Long locationId;
    private String contactName;
    private String contactPhone;
    private Integer status; // 1启用 0禁用
    private LocalDateTime createdAt;
}
