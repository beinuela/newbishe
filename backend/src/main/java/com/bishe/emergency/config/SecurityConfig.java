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
 * Spring Security闁板秶鐤?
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
                // 缁備胶鏁SRF閿涘湞WT閺冪姷濮搁幀渚婄礆
                .csrf().disable()
                // 閸氼垳鏁ORS
                .cors().and()
                // 閺冪姷濮搁幀涓糴ssion
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                // 闁板秶鐤嗙拠閿嬬湴閹哄牊娼?
                .authorizeHttpRequests(auth -> auth
                        // 閺€鎹愵攽閻ц缍嶉幒銉ュ經
                        .antMatchers("/api/auth/**").permitAll()
                        // 閺€鎹愵攽鐠嬪啳鐦幒銉ュ經閿涘牅澶嶉弮璁圭礆
                        .antMatchers("/api/debug/**").permitAll()
                        // 閺€鎹愵攽闂堟瑦鈧浇绁┃?
                        .antMatchers("/", "/favicon.ico", "/**/*.html", "/**/*.css", "/**/*.js").permitAll()
                        // 閺€鎹愵攽Swagger閿涘牆顩ч弸婊€濞囬悽顭掔礆
                        .antMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // OPTIONS鐠囬攱鐪伴弨鎹愵攽
                        .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 閸忔湹绮拠閿嬬湴闂団偓鐟曚浇顓荤拠?
                        .anyRequest().authenticated())
                // 瀵倸鐖舵径鍕倞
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
                // 濞ｈ濮濲WT鏉╁洦鎶ら崳?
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

