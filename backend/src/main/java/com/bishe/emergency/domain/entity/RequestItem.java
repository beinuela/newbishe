package com.bishe.emergency.domain.entity;

import lombok.Data;

/**
 * 需求单明细实体
 */
@Data
public class RequestItem {
    private Long id;
    private Long requestId;
    private Long itemId;
    private Integer qtyRequested; // 申请数量
    private Integer qtyApproved; // 批准数量
    private Integer qtyAllocated; // 分配数量
    private Integer qtyDelivered; // 已送达数量
}
