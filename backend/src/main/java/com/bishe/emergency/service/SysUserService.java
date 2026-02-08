package com.bishe.emergency.service;

import com.bishe.emergency.domain.dto.UserDTO;
import com.bishe.emergency.domain.vo.UserVO;

import java.util.List;
import java.util.Map;

/**
 * 鐢ㄦ埛绠＄悊鏈嶅姟鎺ュ彛
 */
public interface SysUserService {

    List<UserVO> getAllUsers();

    UserVO getUserById(Long id);

    void createUser(UserDTO dto);

    void updateUser(UserDTO dto);

    void deleteUser(Long id);

    void updateStatus(Long id, Integer status);

    List<Map<String, Object>> getAllRoles();
}
