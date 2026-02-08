package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.domain.dto.UserDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.UserVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 鐢ㄦ埛绠＄悊鏈嶅姟瀹炵幇
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserVO> getAllUsers() {
        List<SysUser> users = userMapper.findAll();
        return users.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = userMapper.findById(id);
        if (user == null) {
            throw new BizException(ErrorCode.BIZ_4005, "鐢ㄦ埛涓嶅瓨鍦?);
        }
        return convertToVO(user);
    }

    @Override
    @Transactional
    public void createUser(UserDTO dto) {
        // 妫€鏌ョ敤鎴峰悕閲嶅
        if (userMapper.findByUsername(dto.getUsername()) != null) {
            throw new BizException(ErrorCode.BIZ_4001, "鐢ㄦ埛鍚嶅凡瀛樺湪");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        // 榛樿瀵嗙爜鎴栬緭鍏ュ瘑鐮?
        String password = dto.getPassword() != null ? dto.getPassword() : "123456";
        user.setPasswordHash(passwordEncoder.encode(password));

        userMapper.insert(user);

        // 鍒嗛厤瑙掕壊
        if (dto.getRoles() != null) {
            updateRoles(user.getId(), dto.getRoles());
        }
    }

    @Override
    @Transactional
    public void updateUser(UserDTO dto) {
        SysUser user = userMapper.findById(dto.getId());
        if (user == null) {
            throw new BizException(ErrorCode.BIZ_4005, "鐢ㄦ埛涓嶅瓨鍦?);
        }

        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus());

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
            userMapper.updatePassword(user.getId(), user.getPasswordHash());
        }

        userMapper.update(user);

        // 鏇存柊瑙掕壊
        if (dto.getRoles() != null) {
            userMapper.deleteUserRolesByUserId(user.getId());
            updateRoles(user.getId(), dto.getRoles());
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        SysUser user = userMapper.findById(id);
        if (user == null) {
            throw new BizException(ErrorCode.BIZ_4005, "鐢ㄦ埛涓嶅瓨鍦?);
        }
        userMapper.updateStatus(id, 0);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        userMapper.updateStatus(id, status);
    }

    @Override
    public List<Map<String, Object>> getAllRoles() {
        return userMapper.findAllRoles();
    }

    private void updateRoles(Long userId, List<String> roleCodes) {
        for (String code : roleCodes) {
            Long roleId = userMapper.findRoleIdByCode(code);
            if (roleId != null) {
                userMapper.insertUserRole(userId, roleId);
            }
        }
    }

    private UserVO convertToVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setStatus(user.getStatus());
        vo.setRoles(userMapper.findRoleCodesByUserId(user.getId()));
        return vo;
    }
}
