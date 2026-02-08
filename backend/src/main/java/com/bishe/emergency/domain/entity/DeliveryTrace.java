package com.bishe.emergency.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 閰嶉€佽建杩瑰疄浣?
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
