package com.bishe.emergency.domain.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Delivery task entity.
 */
@Data
public class DeliveryTask {
    private Long id;
    private Long requestId;
    private Long warehouseId;
    private Long courierId;
    private Long vehicleId;
    private String status;
    private BigDecimal plannedDistanceKm;
    private Integer plannedEtaMin;
    private Integer plannedLoad;
    private String routeJson;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime signedAt;
    private String signRemark;
    private LocalDateTime createdAt;
}
