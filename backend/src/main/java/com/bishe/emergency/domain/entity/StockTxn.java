package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 搴撳瓨娴佹按瀹炰綋
 */
@Data
public class StockTxn {
    private Long id;
    private Long warehouseId;
    private Long itemBatchId;
    private String txnType; // IN/OUT/RESERVE/RELEASE/ADJUST
    private Integer qty;
    private String refType; // REQUEST/DELIVERY/ADJUST
    private Long refId;
    private Long operatorId;
    private String remark;
    private LocalDateTime createdAt;
}
