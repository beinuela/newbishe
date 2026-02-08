package com.bishe.emergency.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Delivery task VO.
 */
@Data
public class DeliveryTaskVO {
    private Long id;
    private Long requestId;
    private Long courierId;
    private String courierName;
    private String courierPhone;
    private Long vehicleId;
    private String vehicleName;
    private String vehiclePlateNo;
    private Integer vehicleCapacity;
    private String status;
    private String locationName;
    private String locationAddress;
    private Double plannedDistanceKm;
    private Integer plannedEtaMin;
    private Integer plannedLoad;
    private String routeJson;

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
