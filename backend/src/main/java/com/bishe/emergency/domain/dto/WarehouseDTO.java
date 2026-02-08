package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * Warehouse create/update DTO.
 */
@Data
@Schema(description = "WarehouseDTO")
public class WarehouseDTO {

    @Schema(description = "Warehouse ID")
    private Long id;

    @Schema(description = "Warehouse name")
    @NotBlank(message = "name cannot be blank")
    private String name;

    @Schema(description = "Contact name")
    private String contactName;

    @Schema(description = "Contact phone")
    private String contactPhone;

    @Schema(description = "Status")
    private Integer status;

    @Schema(description = "Location ID")
    private Long locationId;

    @Schema(description = "Address")
    private String address;

    @Schema(description = "Latitude")
    private BigDecimal latitude;

    @Schema(description = "Longitude")
    private BigDecimal longitude;
}
