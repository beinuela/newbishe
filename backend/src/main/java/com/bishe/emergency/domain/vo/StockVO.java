package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.time.LocalDate;

/**
 * 搴撳瓨VO
 */
@Data
public class StockVO {
    private Long id;
    private Long warehouseId;
    private String warehouseName;
    private Long itemId;
    private String itemName;
    private String unit;
    private Long itemBatchId;
    private String batchNo;
    private LocalDate expireDate;
    private Integer qtyAvailable;
    private Integer qtyReserved;
}
