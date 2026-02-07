package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 库存实体
 */
@Data
public class Stock {
    private Long id;
    private Long warehouseId;
    private Long itemBatchId;
    private Integer qtyAvailable; // 可用数量
    private Integer qtyReserved; // 预占数量
    private LocalDateTime updatedAt;
}
