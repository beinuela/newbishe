package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配送任务实体
 */
@Data
public class DeliveryTask {
    private Long id;
    private Long requestId;
    private Long warehouseId; // 仓库ID（按仓库拆分任务时使用）
    private Long courierId;
    private String status; // CREATED/ASSIGNED/STARTED/DELIVERED/SIGNED
    private BigDecimal plannedDistanceKm;
    private Integer plannedEtaMin;
    private String routeJson;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime signedAt;
    private String signRemark;
    private LocalDateTime createdAt;
}
