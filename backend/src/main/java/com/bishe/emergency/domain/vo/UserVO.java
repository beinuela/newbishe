package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.util.List;

/**
 * 鐢ㄦ埛淇℃伅VO
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private Integer status;
    private List<String> roles;
}
