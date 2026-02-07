package com.bishe.emergency.service;

import com.bishe.emergency.domain.dto.LoginDTO;
import com.bishe.emergency.domain.vo.LoginVO;
import com.bishe.emergency.domain.vo.UserVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    LoginVO login(LoginDTO dto);

    UserVO getCurrentUser(Long userId);
}
