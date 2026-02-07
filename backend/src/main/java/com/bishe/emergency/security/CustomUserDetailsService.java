package com.bishe.emergency.security;

import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户详情服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("==== 开始加载用户: {} ====", username);

        SysUser user = userMapper.findByUsername(username);
        log.info("查询结果 - 用户对象: {}", user);

        if (user == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        log.info("用户ID: {}, 用户名: {}, 密码哈希: {}", user.getId(), user.getUsername(), user.getPasswordHash());
        log.info("用户状态: {}", user.getStatus());

        // 查询用户角色
        List<String> roles = userMapper.findRoleCodesByUserId(user.getId());
        log.info("用户角色: {}", roles);

        // 转换为GrantedAuthority，添加ROLE_前缀
        List<GrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());

        return new User(
                user.getUsername(),
                user.getPasswordHash(),
                user.getStatus() == 1, // enabled
                true, // accountNonExpired
                true, // credentialsNonExpired
                true, // accountNonLocked
                authorities);
    }
}
