package com.bishe.emergency.domain.entity;

import lombok.Data;

/**
 * 闇€姹傚崟鏄庣粏瀹炰綋
 */
@Data
public class RequestItem {
    private Long id;
    private Long requestId;
    private Long itemId;
    private Integer qtyRequested; // 鐢宠鏁伴噺
    private Integer qtyApproved; // 鎵瑰噯鏁伴噺
    private Integer qtyAllocated; // 鍒嗛厤鏁伴噺
    private Integer qtyDelivered; // 宸查€佽揪鏁伴噺
}
