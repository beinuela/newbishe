package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * Stock outbound DTO.
 */
@Data
@Schema(description = "StockOutboundDTO")
public class StockOutboundDTO {

    @Schema(description = "Request ID")
    @NotNull(message = "requestId cannot be null")
    private Long requestId;

    @Schema(description = "Outbound remark")
    private String remark;
}
