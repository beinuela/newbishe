package com.bishe.emergency.domain.entity;

import lombok.Data;

/**
 * 分配明细实体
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
