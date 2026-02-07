package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 临期消耗率统计VO
 */
@Data
public class ExpiryConsumptionVO {
    private Integer expiringOutQty; // 临期批次出库数量
    private Integer totalOutQty; // 总出库数量
    private BigDecimal consumptionRate; // 消耗率（百分比）
    private Integer expiringBatchCount; // 当前临期批次数
}
