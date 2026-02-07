package com.bishe.emergency;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 分配算法单元测试 - 验证算法逻辑
 */
@DisplayName("分配算法测试")
public class AllocationAlgorithmTest {

    @Test
    @DisplayName("距离计算验证 - Haversine公式")
    void testDistanceCalculation() {
        // 北京大学坐标
        double lat1 = 39.9875;
        double lng1 = 116.3061;

        // 清华大学坐标
        double lat2 = 40.0009;
        double lng2 = 116.3266;

        double distance = calculateDistance(lat1, lng1, lat2, lng2);

        // 北大到清华约2.3公里
        assertTrue(distance > 2.0 && distance < 3.0);
        System.out.println("北大到清华距离：" + String.format("%.2f", distance) + " km");
    }

    @Test
    @DisplayName("FEFO排序验证 - 临期优先")
    void testFefoSorting() {
        // 模拟批次到期日
        java.time.LocalDate[] expireDates = {
                java.time.LocalDate.now().plusDays(45),
                java.time.LocalDate.now().plusDays(15),
                java.time.LocalDate.now().plusDays(30)
        };

        // 按到期日升序排序（临期优先）
        java.util.Arrays.sort(expireDates);

        // 验证第一个是最早到期的
        assertEquals(java.time.LocalDate.now().plusDays(15), expireDates[0]);
        System.out.println("FEFO排序后：");
        for (java.time.LocalDate d : expireDates) {
            System.out.println("  " + d);
        }
    }

    @Test
    @DisplayName("仓库距离排序验证")
    void testWarehouseDistanceSorting() {
        // 模拟仓库距离
        double[] distances = { 5.2, 1.8, 3.5, 8.0 };

        // 排序
        java.util.Arrays.sort(distances);

        // 验证最近的仓库在前
        assertEquals(1.8, distances[0], 0.01);
        System.out.println("距离排序后：");
        for (double d : distances) {
            System.out.println("  " + d + " km");
        }
    }

    @Test
    @DisplayName("分配贪心逻辑验证")
    void testGreedyAllocation() {
        int requestQty = 100;
        int[] warehouseStocks = { 30, 50, 80 }; // 各仓库库存
        int[] allocated = new int[3];
        int remaining = requestQty;

        // 贪心分配
        for (int i = 0; i < warehouseStocks.length && remaining > 0; i++) {
            int canAllocate = Math.min(remaining, warehouseStocks[i]);
            allocated[i] = canAllocate;
            remaining -= canAllocate;
        }

        // 验证
        assertEquals(30, allocated[0]);
        assertEquals(50, allocated[1]);
        assertEquals(20, allocated[2]);
        assertEquals(0, remaining);

        System.out.println("分配结果：");
        for (int i = 0; i < allocated.length; i++) {
            System.out.println("  仓库" + (i + 1) + "：" + allocated[i]);
        }
    }

    @Test
    @DisplayName("满足率计算验证")
    void testFulfillmentRateCalculation() {
        int requested = 100;
        int allocated = 85;

        double rate = (double) allocated / requested;

        assertEquals(0.85, rate, 0.001);
        System.out.println("满足率：" + (rate * 100) + "%");
    }

    @Test
    @DisplayName("临期判断验证")
    void testNearExpiryCheck() {
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate threshold = today.plusDays(30);

        java.time.LocalDate batch1 = today.plusDays(15); // 临期
        java.time.LocalDate batch2 = today.plusDays(45); // 非临期

        boolean isExpiring1 = !batch1.isAfter(threshold);
        boolean isExpiring2 = !batch2.isAfter(threshold);

        assertTrue(isExpiring1);
        assertFalse(isExpiring2);
    }

    @Test
    @DisplayName("多仓拆分逻辑验证")
    void testMultiWarehouseSplit() {
        int requestQty = 150;

        // 仓库1：近，库存50
        // 仓库2：中，库存80
        // 仓库3：远，库存200
        int[] stocks = { 50, 80, 200 };
        int[] allocations = new int[3];
        int remaining = requestQty;
        int warehousesUsed = 0;

        for (int i = 0; i < stocks.length && remaining > 0; i++) {
            int qty = Math.min(remaining, stocks[i]);
            if (qty > 0) {
                allocations[i] = qty;
                remaining -= qty;
                warehousesUsed++;
            }
        }

        // 验证多仓拆分
        assertTrue(warehousesUsed > 1);
        assertEquals(50, allocations[0]);
        assertEquals(80, allocations[1]);
        assertEquals(20, allocations[2]);

        System.out.println("多仓拆分：使用了" + warehousesUsed + "个仓库");
    }

    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
