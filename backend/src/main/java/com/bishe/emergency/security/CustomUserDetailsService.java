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
 * 鐢ㄦ埛璇︽儏鏈嶅姟瀹炵幇
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("==== 寮€濮嬪姞杞界敤鎴? {} ====", username);

        SysUser user = userMapper.findByUsername(username);
        log.info("鏌ヨ缁撴灉 - 鐢ㄦ埛瀵硅薄: {}", user);

        if (user == null) {
            log.warn("鐢ㄦ埛涓嶅瓨鍦? {}", username);
            throw new UsernameNotFoundException("鐢ㄦ埛涓嶅瓨鍦? " + username);
        }

        log.info("鐢ㄦ埛ID: {}, 鐢ㄦ埛鍚? {}, 瀵嗙爜鍝堝笇: {}", user.getId(), user.getUsername(), user.getPasswordHash());
        log.info("鐢ㄦ埛鐘舵€? {}", user.getStatus());

        // 鏌ヨ鐢ㄦ埛瑙掕壊
        List<String> roles = userMapper.findRoleCodesByUserId(user.getId());
        log.info("鐢ㄦ埛瑙掕壊: {}", roles);

        // 杞崲涓篏rantedAuthority锛屾坊鍔燫OLE_鍓嶇紑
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
