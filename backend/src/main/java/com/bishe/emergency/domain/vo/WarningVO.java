package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 预警VO
 */
@Data
public class WarningVO {
    private Long id;
    private String type;
    private Integer level;
    private Long warehouseId;
    private String warehouseName;
    private Long itemId;
    private String itemName;
    private Long itemBatchId;
    private String batchNo;
    private String message;
    private String status;
    private String uniqKey;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private Long resolvedBy;
    private String resolvedByName;

    /** 建议动作 */
    private String suggestedAction;
}
