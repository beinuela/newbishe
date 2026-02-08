package com.bishe.emergency.job;

import com.bishe.emergency.config.BusinessProperties;
import com.bishe.emergency.mapper.SysLogMapper;
import com.bishe.emergency.mapper.SysNotificationMapper;
import com.bishe.emergency.service.JobRunLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 瀹氭椂娓呯悊浠诲姟
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CleanupScheduledJob {

    private final SysLogMapper logMapper;
    private final SysNotificationMapper notificationMapper;
    private final BusinessProperties businessProperties;
    private final JobRunLogService jobRunLogService;

    /**
     * 娓呯悊杩囨湡鏃ュ織
     * 姣忓ぉ鍑屾櫒2鐐规墽琛?
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldLogs() {
        Long runId = jobRunLogService.start("CLEANUP_SYS_LOG");
        try {
            int retentionDays = businessProperties.getCleanup().getLogRetentionDays();
            int deleted = logMapper.deleteOldLogs(retentionDays);
            jobRunLogService.success(runId, null, deleted);
            log.info("瀹氭椂娓呯悊浠诲姟锛氬垹闄や簡{}鏉¤秴杩噞}澶╃殑绯荤粺鏃ュ織", deleted, retentionDays);
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("娓呯悊绯荤粺鏃ュ織澶辫触", e);
        }
    }

    /**
     * 娓呯悊杩囨湡閫氱煡
     * 姣忓ぉ鍑屾櫒3鐐规墽琛?
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupOldNotifications() {
        Long runId = jobRunLogService.start("CLEANUP_NOTIFICATION");
        try {
            int retentionDays = businessProperties.getCleanup().getNotificationRetentionDays();
            int deleted = notificationMapper.deleteOldNotifications(retentionDays);
            jobRunLogService.success(runId, null, deleted);
            log.info("瀹氭椂娓呯悊浠诲姟锛氬垹闄や簡{}鏉¤秴杩噞}澶╀笖宸茶鐨勯€氱煡", deleted, retentionDays);
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("娓呯悊閫氱煡璁板綍澶辫触", e);
        }
    }
}
