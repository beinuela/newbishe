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
 * 定时清理任务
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
     * 清理过期日志
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldLogs() {
        Long runId = jobRunLogService.start("CLEANUP_SYS_LOG");
        try {
            int retentionDays = businessProperties.getCleanup().getLogRetentionDays();
            int deleted = logMapper.deleteOldLogs(retentionDays);
            jobRunLogService.success(runId, null, deleted);
            log.info("定时清理任务：删除了{}条超过{}天的系统日志", deleted, retentionDays);
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("清理系统日志失败", e);
        }
    }

    /**
     * 清理过期通知
     * 每天凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupOldNotifications() {
        Long runId = jobRunLogService.start("CLEANUP_NOTIFICATION");
        try {
            int retentionDays = businessProperties.getCleanup().getNotificationRetentionDays();
            int deleted = notificationMapper.deleteOldNotifications(retentionDays);
            jobRunLogService.success(runId, null, deleted);
            log.info("定时清理任务：删除了{}条超过{}天且已读的通知", deleted, retentionDays);
        } catch (Exception e) {
            jobRunLogService.failure(runId, e);
            log.error("清理通知记录失败", e);
        }
    }
}
