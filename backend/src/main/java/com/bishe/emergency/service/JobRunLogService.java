package com.bishe.emergency.service;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.domain.entity.JobRunLog;

/**
 * 瀹氭椂浠诲姟杩愯鏃ュ織鏈嶅姟
 */
public interface JobRunLogService {

    Long start(String jobName);

    void success(Long runId, Integer scanCount, Integer outputCount);

    void failure(Long runId, Throwable throwable);

    PageResult<JobRunLog> list(String jobName, Integer success, Integer pageNum, Integer pageSize);

    JobRunLog detail(Long id);
}
