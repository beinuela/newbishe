package com.bishe.emergency;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 统计口径验证测试
 */
@DisplayName("统计口径验证测试")
public class StatisticsValidationTest {

    @Test
    @DisplayName("满足率计算验证")
    void testFulfillmentRateCalculation() {
        int totalRequested = 100;
        int totalDelivered = 85;

        double rate = (double) totalDelivered / totalRequested;

        assertEquals(0.85, rate, 0.001);
        System.out.println("满足率：" + (rate * 100) + "%");
    }

    @Test
    @DisplayName("配送耗时计算验证")
    void testDeliveryTimeCalculation() {
        // 模拟配送记录（分钟）
        int[] durations = { 30, 45, 25, 60, 35, 40, 55, 20, 50, 70 };

        // 计算平均值
        double avg = 0;
        for (int d : durations)
            avg += d;
        avg /= durations.length;

        assertEquals(43.0, avg, 0.1);

        // 排序后计算P50和P90
        java.util.Arrays.sort(durations);
        int p50Index = durations.length / 2;
        int p90Index = (int) Math.ceil(durations.length * 0.9) - 1;

        int p50 = durations[p50Index];
        int p90 = durations[p90Index];

        System.out.println("平均耗时：" + avg + " 分钟");
        System.out.println("P50耗时：" + p50 + " 分钟");
        System.out.println("P90耗时：" + p90 + " 分钟");
    }

    @Test
    @DisplayName("临期消耗率计算验证")
    void testExpiryConsumptionRateCalculation() {
        int expiringOutQty = 120; // 临期出库量
        int totalOutQty = 500; // 总出库量

        double rate = (double) expiringOutQty / totalOutQty;

        assertEquals(0.24, rate, 0.001);
        System.out.println("临期消耗率：" + (rate * 100) + "%");
    }

    @Test
    @DisplayName("需求激增检测计算验证")
    void testDemandSurgeDetection() {
        int recentQty = 150; // 最近3天需求量
        int prevQty = 80; // 前3天需求量

        double surgeRate = (recentQty - prevQty) / (double) prevQty;

        // 激增率 > 50% 且 最近需求量 >= 20 触发预警
        boolean shouldTrigger = surgeRate >= 0.5 && recentQty >= 20;

        assertTrue(shouldTrigger);
        assertEquals(0.875, surgeRate, 0.001);
        System.out.println("激增率：" + (surgeRate * 100) + "%");
        System.out.println("是否触发预警：" + shouldTrigger);
    }

    @Test
    @DisplayName("临期判断验证（30天内）")
    void testExpiryDateCheck() {
        LocalDate today = LocalDate.now();
        LocalDate expireDate1 = today.plusDays(15); // 15天后到期
        LocalDate expireDate2 = today.plusDays(45); // 45天后到期
        LocalDate threshold = today.plusDays(30); // 临期阈值

        boolean isExpiring1 = !expireDate1.isAfter(threshold);
        boolean isExpiring2 = !expireDate2.isAfter(threshold);

        assertTrue(isExpiring1); // 15天内应判定为临期
        assertFalse(isExpiring2); // 45天后不应判定为临期

        System.out.println("批次1（15天后到期）是否临期：" + isExpiring1);
        System.out.println("批次2（45天后到期）是否临期：" + isExpiring2);
    }

    @Test
    @DisplayName("距离计算验证（Haversine公式）")
    void testDistanceCalculation() {
        // 北京大学坐标
        double lat1 = 39.9875;
        double lng1 = 116.3061;

        // 清华大学坐标
        double lat2 = 40.0009;
        double lng2 = 116.3266;

        // Haversine公式
        double R = 6371; // 地球半径（公里）
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c;

        // 北大到清华约2.3公里
        assertTrue(distance > 2.0 && distance < 3.0);
        System.out.println("北大到清华距离：" + String.format("%.2f", distance) + " km");
    }
}
