package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.domain.dto.LoginDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.LoginVO;
import com.bishe.emergency.domain.vo.UserVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.security.JwtTokenProvider;
import com.bishe.emergency.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 璁よ瘉鏈嶅姟瀹炵幇
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final SysUserMapper userMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));

            String token = tokenProvider.generateToken(authentication);

            SysUser user = userMapper.findByUsername(dto.getUsername());
            if (user.getStatus() != 1) {
                throw new BizException(ErrorCode.BIZ_4007);
            }

            List<String> roles = userMapper.findRoleCodesByUserId(user.getId());

            LoginVO vo = new LoginVO();
            vo.setToken(token);
            vo.setUserId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setRealName(user.getRealName());
            vo.setRoles(roles);
            return vo;
        } catch (AuthenticationException e) {
            throw new BizException(ErrorCode.BIZ_4006);
        }
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.BIZ_4005, "鐢ㄦ埛涓嶅瓨鍦?);
        }

        List<String> roles = userMapper.findRoleCodesByUserId(userId);

        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setStatus(user.getStatus());
        vo.setRoles(roles);
        return vo;
    }
}
