package com.bishe.emergency.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

/**
 * 库存出库DTO
 */
@Data
public class StockOutboundDTO {

    @NotNull(message = "需求单ID不能为空")
    private Long requestId;

    /** 备注 */
    private String remark;
}
