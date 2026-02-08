package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * User create/update DTO.
 */
@Data
@Schema(description = "UserDTO")
public class UserDTO {

    @Schema(description = "User ID")
    private Long id;

    @Schema(description = "Username")
    @NotBlank(message = "username cannot be blank")
    private String username;

    @Schema(description = "Password")
    private String password;

    @Schema(description = "Real name")
    @NotBlank(message = "realName cannot be blank")
    private String realName;

    @Schema(description = "Phone")
    private String phone;

    @Schema(description = "Status")
    private Integer status;

    @Schema(description = "Role code list")
    private List<String> roles;
}
