package com.bishe.emergency.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 审批DTO
 */
@Data
public class RequestAuditDTO {
    // requestId 从 URL 路径参数获取，不需要在请求体中验证
    private Long requestId;

    @NotBlank(message = "审批动作不能为空")
    private String action; // APPROVE/REJECT

    private String comment;
}
