package com.bishe.emergency.service;

import com.bishe.emergency.domain.dto.LoginDTO;
import com.bishe.emergency.domain.vo.LoginVO;
import com.bishe.emergency.domain.vo.UserVO;

/**
 * 璁よ瘉鏈嶅姟鎺ュ彛
 */
public interface AuthService {

    LoginVO login(LoginDTO dto);

    UserVO getCurrentUser(Long userId);
}
