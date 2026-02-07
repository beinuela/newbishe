package com.bishe.emergency.config;

import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.common.GlobalExceptionHandler;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.security.JwtAuthenticationFilter;
import com.bishe.emergency.config.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security閰嶇疆
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityProperties securityProperties;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 绂佺敤CSRF锛圝WT鏃犵姸鎬侊級
                .csrf().disable()
                // 鍚敤CORS
                .cors().and()
                // 鏃犵姸鎬丼ession
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                // 閰嶇疆璇锋眰鎺堟潈
                .authorizeHttpRequests(auth -> auth
                        // 鏀捐鐧诲綍鎺ュ彛
                        .antMatchers("/api/auth/**").permitAll()
                        // 鏀捐璋冭瘯鎺ュ彛锛堜复鏃讹級
                        .antMatchers("/api/debug/**").permitAll()
                        // 鏀捐闈欐€佽祫婧?
                        .antMatchers("/", "/favicon.ico", "/**/*.html", "/**/*.css", "/**/*.js").permitAll()
                        // 鏀捐Swagger锛堝鏋滀娇鐢級
                        .antMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // OPTIONS璇锋眰鏀捐
                        .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 鍏朵粬璇锋眰闇€瑕佽璇?
                        .anyRequest().authenticated())
                // 寮傚父澶勭悊
                .exceptionHandling()
                .authenticationEntryPoint((request, response, authException) -> {
                    GlobalExceptionHandler.writeJsonResponse(response, 401,
                            Result.error(ErrorCode.AUTH_401));
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    GlobalExceptionHandler.writeJsonResponse(response, 403,
                            Result.error(ErrorCode.AUTH_403));
                })
                .and()
                // 娣诲姞JWT杩囨护鍣?
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(securityProperties.getCors().getAllowedOrigins());
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

