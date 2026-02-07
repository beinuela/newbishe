package com.bishe.emergency.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 业务配置属性
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "business")
public class BusinessProperties {

    private DeliveryConfig delivery = new DeliveryConfig();
    private AllocationConfig allocation = new AllocationConfig();
    private CleanupConfig cleanup = new CleanupConfig();

    @Data
    public static class DeliveryConfig {
        /**
         * 配送速度 (km/h)
         */
        private Integer speedKmPerHour = 30;

        /**
         * 固定延迟时间 (分钟)
         */
        private Integer fixedDelayMin = 10;
    }

    @Data
    public static class AllocationConfig {
        /**
         * 临期判定天数
         */
        private Integer nearExpiryDays = 30;
    }

    @Data
    public static class CleanupConfig {
        /**
         * 日志保留天数
         */
        private Integer logRetentionDays = 90;

        /**
         * 通知保留天数
         */
        private Integer notificationRetentionDays = 30;
    }
}
