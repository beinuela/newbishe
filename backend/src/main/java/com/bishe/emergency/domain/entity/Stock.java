package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 搴撳瓨瀹炰綋
 */
@Data
public class Stock {
    private Long id;
    private Long warehouseId;
    private Long itemBatchId;
    private Integer qtyAvailable; // 鍙敤鏁伴噺
    private Integer qtyReserved; // 棰勫崰鏁伴噺
    private LocalDateTime updatedAt;
}
