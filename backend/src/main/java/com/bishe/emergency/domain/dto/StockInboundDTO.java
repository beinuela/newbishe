package com.bishe.emergency.domain.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 库存入库DTO
 */
@Data
public class StockInboundDTO {
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    @NotNull(message = "物资ID不能为空")
    private Long itemId;

    @NotBlank(message = "批次号不能为空")
    private String batchNo;

    private LocalDate productionDate;

    private LocalDate expireDate;

    private String supplier;

    private BigDecimal unitCost;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    private Integer qty;
}
