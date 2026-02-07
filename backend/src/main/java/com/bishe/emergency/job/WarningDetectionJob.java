package com.bishe.emergency.job;

import com.bishe.emergency.service.StatisticsService;
import com.bishe.emergency.service.WarningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 预警检测定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WarningDetectionJob {

    private final WarningService warningService;
    private final StatisticsService statisticsService;

    /**
     * 低库存检测 - 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void detectLowStock() {
        log.info("定时任务：开始低库存检测...");
        try {
            warningService.detectLowStock();
        } catch (Exception e) {
            log.error("低库存检测失败", e);
        }
    }

    /**
     * 临期检测 - 每天凌晨1点执行
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void detectExpiring() {
        log.info("定时任务：开始临期检测...");
        try {
            warningService.detectExpiring();
        } catch (Exception e) {
            log.error("临期检测失败", e);
        }
    }

    /**
     * 需求激增检测 - 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void detectDemandSurge() {
        log.info("定时任务：开始需求激增检测...");
        try {
            statisticsService.detectDemandSurge();
        } catch (Exception e) {
            log.error("需求激增检测失败", e);
        }
    }
}
