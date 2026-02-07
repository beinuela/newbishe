package com.bishe.emergency.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 安全相关配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    private Cors cors = new Cors();

    @Data
    public static class Cors {
        /**
         * 允许的来源列表
         */
        private List<String> allowedOrigins = new ArrayList<>();
    }
}
