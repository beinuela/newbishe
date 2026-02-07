package com.bishe.emergency;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 并发测试 - 防超卖验证
 */
@DisplayName("并发防超卖测试")
public class ConcurrencyTest {

    /**
     * 模拟库存预占条件更新
     */
    static class StockReserver {
        private int available;
        private int reserved;
        private final Object lock = new Object();

        public StockReserver(int available) {
            this.available = available;
            this.reserved = 0;
        }

        /**
         * 条件更新预占（模拟SQL: UPDATE stock SET available=available-x, reserved=reserved+x
         * WHERE available >= x）
         */
        public boolean reserve(int qty) {
            synchronized (lock) {
                if (available >= qty) {
                    available -= qty;
                    reserved += qty;
                    return true;
                }
                return false;
            }
        }

        public int getAvailable() {
            return available;
        }

        public int getReserved() {
            return reserved;
        }
    }

    @Test
    @DisplayName("单线程预占测试")
    void testSingleThreadReserve() {
        StockReserver stock = new StockReserver(100);

        assertTrue(stock.reserve(50));
        assertEquals(50, stock.getAvailable());
        assertEquals(50, stock.getReserved());

        assertTrue(stock.reserve(30));
        assertEquals(20, stock.getAvailable());
        assertEquals(80, stock.getReserved());

        // 超卖应失败
        assertFalse(stock.reserve(50));
        assertEquals(20, stock.getAvailable());
        assertEquals(80, stock.getReserved());
    }

    @RepeatedTest(5)
    @DisplayName("多线程并发预占测试 - 验证不超卖")
    void testConcurrentReserve() throws Exception {
        final int INITIAL_STOCK = 100;
        final int THREAD_COUNT = 20;
        final int RESERVE_QTY = 10;

        StockReserver stock = new StockReserver(INITIAL_STOCK);
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch latch = new CountDownLatch(THREAD_COUNT);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                try {
                    if (stock.reserve(RESERVE_QTY)) {
                        successCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        // 验证：成功次数 * 预占数量 = 已预占数量
        assertEquals(successCount.get() * RESERVE_QTY, stock.getReserved());

        // 验证：available + reserved = 初始库存
        assertEquals(INITIAL_STOCK, stock.getAvailable() + stock.getReserved());

        // 验证：available >= 0（不超卖）
        assertTrue(stock.getAvailable() >= 0);

        System.out.println("并发测试结果：");
        System.out.println("线程数：" + THREAD_COUNT);
        System.out.println("成功预占次数：" + successCount.get());
        System.out.println("剩余库存：" + stock.getAvailable());
        System.out.println("已预占库存：" + stock.getReserved());
    }

    @Test
    @DisplayName("高并发竞争测试")
    void testHighConcurrencyRace() throws Exception {
        final int INITIAL_STOCK = 50;
        final int THREAD_COUNT = 100;
        final int RESERVE_QTY = 1;

        StockReserver stock = new StockReserver(INITIAL_STOCK);
        ExecutorService executor = Executors.newFixedThreadPool(50);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(THREAD_COUNT);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // 等待同时开始
                    if (stock.reserve(RESERVE_QTY)) {
                        successCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown(); // 同时开始
        endLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        // 验证：成功次数应等于初始库存（每次预占1个）
        assertEquals(INITIAL_STOCK, successCount.get());
        assertEquals(0, stock.getAvailable());
        assertEquals(INITIAL_STOCK, stock.getReserved());

        System.out.println("高并发竞争测试结果：");
        System.out.println("成功预占次数：" + successCount.get() + " / " + THREAD_COUNT);
    }
}
