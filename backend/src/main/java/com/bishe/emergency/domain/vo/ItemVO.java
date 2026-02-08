package com.bishe.emergency.domain.vo;

import lombok.Data;

/**
 * 鐗╄祫VO
 */
@Data
public class ItemVO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String unit;
    private String spec;
    private Integer safetyStock;
    private String remark;
    private Integer status;
}
