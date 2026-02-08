package com.bishe.emergency.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 瀹夊叏鐩稿叧閰嶇疆
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    private Cors cors = new Cors();

    @Data
    public static class Cors {
        /**
         * 鍏佽鐨勬潵婧愬垪琛?         */
        private List<String> allowedOrigins = new ArrayList<>();
    }
}
