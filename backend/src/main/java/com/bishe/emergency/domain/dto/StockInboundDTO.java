package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Stock inbound DTO.
 */
@Data
@Schema(description = "StockInboundDTO")
public class StockInboundDTO {

    @Schema(description = "Warehouse ID")
    @NotNull(message = "warehouseId cannot be null")
    private Long warehouseId;

    @Schema(description = "Item ID")
    @NotNull(message = "itemId cannot be null")
    private Long itemId;

    @Schema(description = "Batch number")
    @NotBlank(message = "batchNo cannot be blank")
    private String batchNo;

    @Schema(description = "Production date")
    private LocalDate productionDate;

    @Schema(description = "Expire date")
    private LocalDate expireDate;

    @Schema(description = "Supplier")
    private String supplier;

    @Schema(description = "Unit cost")
    private BigDecimal unitCost;

    @Schema(description = "Inbound quantity")
    @NotNull(message = "qty cannot be null")
    @Min(value = 1, message = "qty must be greater than 0")
    private Integer qty;
}
