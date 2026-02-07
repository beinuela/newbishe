package com.bishe.emergency.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 仓库及地点创建/修改DTO
 */
@Data
public class WarehouseDTO {
    private Long id;

    @NotBlank(message = "仓库名称不能为空")
    private String name;

    private String contactName;
    private String contactPhone;
    private Integer status;

    // 地点信息
    private Long locationId;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
}
