package com.bishe.emergency.domain.vo;

import lombok.Data;

/**
 * 闇€姹傚崟鏄庣粏VO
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
