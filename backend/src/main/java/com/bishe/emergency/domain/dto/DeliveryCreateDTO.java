package com.bishe.emergency.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 创建配送任务请求体
 */
@Data
public class DeliveryCreateDTO {

    @NotNull(message = "requestId cannot be null")
    private Long requestId;
}
