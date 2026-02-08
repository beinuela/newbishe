package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 鍒嗛厤缁撴灉VO
 */
@Data
public class AllocationVO {
    private Long id;
    private Long requestId;
    private String status;
    private Double totalDistanceKm;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;
    private List<AllocationItemVO> items;

    @Data
    public static class AllocationItemVO {
        private Long id;
        private Long warehouseId;
        private String warehouseName;
        private Long itemId;
        private String itemName;
        private String unit;
        private Long itemBatchId;
        private String batchNo;
        private LocalDate expireDate;
        private Integer qtyAllocated;
    }
}
