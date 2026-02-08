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
        log.info("瀹氭椂浠诲姟锛氬紑濮嬩綆搴撳瓨妫€娴?..");
        try {
            JobExecutionStatVO stat = warningService.detectLowStock();
            jobRunLogService.success(runId, stat.getScanCount(), stat.getOutputCount());
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("浣庡簱瀛樻娴嬪け璐?, e);
        }
    }

    /**
     * 涓存湡妫€娴?- 姣忓ぉ鍑屾櫒1鐐规墽琛?
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void detectExpiring() {
        Long runId = jobRunLogService.start("WARNING_DETECT_EXPIRING");
        log.info("瀹氭椂浠诲姟锛氬紑濮嬩复鏈熸娴?..");
        try {
            JobExecutionStatVO stat = warningService.detectExpiring();
            jobRunLogService.success(runId, stat.getScanCount(), stat.getOutputCount());
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("涓存湡妫€娴嬪け璐?, e);
        }
    }

    /**
     * 闇€姹傛縺澧炴娴?- 姣忓ぉ鍑屾櫒2鐐规墽琛?
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void detectDemandSurge() {
        Long runId = jobRunLogService.start("STAT_DETECT_DEMAND_SURGE");
        log.info("瀹氭椂浠诲姟锛氬紑濮嬮渶姹傛縺澧炴娴?..");
        try {
            JobExecutionStatVO stat = statisticsService.detectDemandSurge();
            jobRunLogService.success(runId, stat.getScanCount(), stat.getOutputCount());
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("闇€姹傛縺澧炴娴嬪け璐?, e);
        }
    }
}
