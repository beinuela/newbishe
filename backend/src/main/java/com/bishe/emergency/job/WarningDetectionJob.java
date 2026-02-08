package com.bishe.emergency.job;

import com.bishe.emergency.domain.vo.JobExecutionStatVO;
import com.bishe.emergency.service.JobRunLogService;
import com.bishe.emergency.service.StatisticsService;
import com.bishe.emergency.service.WarningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 棰勮妫€娴嬪畾鏃朵换鍔?
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WarningDetectionJob {

    private final WarningService warningService;
    private final StatisticsService statisticsService;
    private final JobRunLogService jobRunLogService;

    /**
     * 浣庡簱瀛樻娴?- 姣忓皬鏃舵墽琛屼竴娆?
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void detectLowStock() {
        Long runId = jobRunLogService.start("WARNING_DETECT_LOW_STOCK");
        log.info("定时任务：开始低库存检测...");
        try {
            JobExecutionStatVO stat = warningService.detectLowStock();
            jobRunLogService.success(runId, stat.getScanCount(), stat.getOutputCount());
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("低库存检测失败", e);
        }
    }

    /**
     * 临期检测 - 每天凌晨1点执行
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void detectExpiring() {
        Long runId = jobRunLogService.start("WARNING_DETECT_EXPIRING");
        log.info("定时任务：开始临期检测...");
        try {
            JobExecutionStatVO stat = warningService.detectExpiring();
            jobRunLogService.success(runId, stat.getScanCount(), stat.getOutputCount());
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("临期检测失败", e);
        }
    }

    /**
     * 需求激增检测 - 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void detectDemandSurge() {
        Long runId = jobRunLogService.start("STAT_DETECT_DEMAND_SURGE");
        log.info("定时任务：开始需求激增检测...");
        try {
            JobExecutionStatVO stat = statisticsService.detectDemandSurge();
            jobRunLogService.success(runId, stat.getScanCount(), stat.getOutputCount());
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("需求激增检测失败", e);
        }
    }
}
