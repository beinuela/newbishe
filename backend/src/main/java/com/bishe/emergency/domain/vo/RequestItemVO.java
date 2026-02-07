package com.bishe.emergency.domain.vo;

import lombok.Data;

/**
 * 需求单明细VO
 */
@Data
public class RequestItemVO {
    private Long id;
    private Long itemId;
    private String itemName;
    private String unit;
    private Integer qtyRequested;
    private Integer qtyApproved;
    private Integer qtyAllocated;
    private Integer qtyDelivered;
}
