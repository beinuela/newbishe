package com.bishe.emergency.domain.entity;

import lombok.Data;

/**
 * 鍒嗛厤鏄庣粏瀹炰綋
 */
@Data
public class AllocationItem {
    private Long id;
    private Long allocationId;
    private Long requestItemId;
    private Long warehouseId;
    private Long itemBatchId;
    private Integer qtyAllocated;
}
