package com.bishe.emergency.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 涓氬姟閰嶇疆灞炴€?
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
         * 閰嶉€侀€熷害 (km/h)
         */
        private Integer speedKmPerHour = 30;

        /**
         * 鍥哄畾寤惰繜鏃堕棿 (鍒嗛挓)
         */
        private Integer fixedDelayMin = 10;
    }

    @Data
    public static class AllocationConfig {
        /**
         * 涓存湡鍒ゅ畾澶╂暟
         */
        private Integer nearExpiryDays = 30;
    }

    @Data
    public static class CleanupConfig {
        /**
         * 鏃ュ織淇濈暀澶╂暟
         */
        private Integer logRetentionDays = 90;

        /**
         * 閫氱煡淇濈暀澶╂暟
         */
        private Integer notificationRetentionDays = 30;
    }
}
