package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Request audit DTO.
 */
@Data
@Schema(description = "RequestAuditDTO")
public class RequestAuditDTO {

    @Schema(description = "Request ID")
    private Long requestId;

    @Schema(description = "Action: APPROVE or REJECT")
    @NotBlank(message = "action cannot be blank")
    private String action;

    @Schema(description = "Audit comment")
    private String comment;
}
