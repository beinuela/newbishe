package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 鐗╄祫鎵规瀹炰綋
 */
@Data
public class ItemBatch {
    private Long id;
    private Long itemId;
    private String batchNo;
    private LocalDate productionDate;
    private LocalDate expireDate;
    private String supplier;
    private BigDecimal unitCost;
    private LocalDateTime createdAt;
}
