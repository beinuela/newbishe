package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 璇勪及杩愯瀹炰綋 - 鐢ㄤ簬Baseline瀵规瘮璇勪及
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
