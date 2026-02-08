package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDate;

/**
 * 璇勪及鏄庣粏瀹炰綋
 */
@Data
public class EvaluationItem {
    private Long id;
    private Long runId;
    private Long warehouseId;
    private Long itemId;
    private Long itemBatchId;
    private Integer qty;
    private LocalDate expireDate;
}
