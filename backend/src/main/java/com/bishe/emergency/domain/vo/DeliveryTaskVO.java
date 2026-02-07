package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 配送任务VO
 */
@Data
public class DeliveryTaskVO {
    private Long id;
    private Long requestId;
    private Long courierId;
    private String courierName;
    private String courierPhone;
    private String status;
    private String locationName;
    private String locationAddress;
    private Double plannedDistanceKm;
    private Integer plannedEtaMin;
    private String routeJson;

    // 坐标信息
    private Double originLat;
    private Double originLng;
    private Double destLat;
    private Double destLng;
    private String warehouseName;

    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime signedAt;
    private String signRemark;
    private LocalDateTime createdAt;
}
