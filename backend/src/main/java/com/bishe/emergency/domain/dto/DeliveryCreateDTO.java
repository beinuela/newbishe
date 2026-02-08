package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * Delivery create DTO.
 */
@Data
@Schema(description = "DeliveryCreateDTO")
public class DeliveryCreateDTO {

    @Schema(description = "Request ID")
    @NotNull(message = "requestId cannot be null")
    private Long requestId;
}
