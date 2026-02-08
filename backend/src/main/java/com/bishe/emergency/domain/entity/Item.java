package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 鐗╄祫瀹炰綋
 */
@Data
public class Item {
    private Long id;
    private Long categoryId;
    private String name;
    private String unit; // 鍗曚綅锛氱摱/绠?涓?..
    private String spec; // 瑙勬牸
    private Integer safetyStock; // 瀹夊叏搴撳瓨
    private String remark;
    private Integer status; // 1鍚敤 0绂佺敤
    private LocalDateTime createdAt;
}
