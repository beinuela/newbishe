package com.bishe.emergency.service;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.domain.entity.JobRunLog;

/**
 * 定时任务运行日志服务
 */
public interface JobRunLogService {

    Long start(String jobName);

    void success(Long runId, Integer scanCount, Integer outputCount);

    void failure(Long runId, Throwable throwable);

    PageResult<JobRunLog> list(String jobName, Integer success, Integer pageNum, Integer pageSize);

    JobRunLog detail(Long id);
}
