package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.util.List;

/**
 * 登录响应VO
 */
@Data
public class LoginVO {
    private String token;
    private Long userId;
    private String username;
    private String realName;
    private List<String> roles;
}
