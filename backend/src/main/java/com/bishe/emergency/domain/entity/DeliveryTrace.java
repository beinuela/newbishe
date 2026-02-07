package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 配送轨迹实体
 */
@Data
public class DeliveryTrace {
    private Long id;
    private Long taskId;
    private String status;
    private Long operatorId;
    private String remark;
    private LocalDateTime createdAt;
}
