package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评估运行实体 - 用于Baseline对比评估
 */
@Data
public class EvaluationRun {
    private Long id;
    private Long requestId;
    private String algoType; // BASELINE_SINGLE_NEAREST / BASELINE_SINGLE_FEFO / SMART_MULTI_NEAR_FEFO
    private BigDecimal fulfillmentRate;
    private BigDecimal totalDistanceKm;
    private Integer warehousesUsed;
    private Integer nearExpiryQty;
    private String metricsJson;
    private String planJson;
    private String explainJson;
    private Long createdBy;
    private LocalDateTime createdAt;
}
