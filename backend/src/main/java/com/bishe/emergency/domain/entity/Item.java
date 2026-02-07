package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 物资实体
 */
@Data
public class Item {
    private Long id;
    private Long categoryId;
    private String name;
    private String unit; // 单位：瓶/箱/个...
    private String spec; // 规格
    private Integer safetyStock; // 安全库存
    private String remark;
    private Integer status; // 1启用 0禁用
    private LocalDateTime createdAt;
}
