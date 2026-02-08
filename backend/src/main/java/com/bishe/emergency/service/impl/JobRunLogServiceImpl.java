package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.common.PageQuery;
import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.domain.entity.JobRunLog;
import com.bishe.emergency.mapper.JobRunLogMapper;
import com.bishe.emergency.service.JobRunLogService;
import com.github.pagehelper.PageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobRunLogServiceImpl implements JobRunLogService {

    private static final int ERROR_MSG_MAX_LEN = 900;

    private final JobRunLogMapper jobRunLogMapper;

    @Override
    public Long start(String jobName) {
        JobRunLog log = new JobRunLog();
        log.setJobName(jobName);
        log.setStartedAt(LocalDateTime.now());
        log.setSuccess(null);
        log.setTraceId(UUID.randomUUID().toString().replace("-", ""));
        jobRunLogMapper.insert(log);
        return log.getId();
    }

    @Override
    public void success(Long runId, Integer scanCount, Integer outputCount) {
        jobRunLogMapper.markSuccess(runId, scanCount, outputCount);
    }

    @Override
    public void failure(Long runId, Throwable throwable) {
        String message = throwable == null ? "UNKNOWN_ERROR" : throwable.getMessage();
        if (message == null || message.trim().isEmpty()) {
            message = throwable == null ? "UNKNOWN_ERROR" : throwable.getClass().getSimpleName();
        }
        if (message.length() > ERROR_MSG_MAX_LEN) {
            message = message.substring(0, ERROR_MSG_MAX_LEN);
        }
        jobRunLogMapper.markFailure(runId, message);
    }

    @Override
    public PageResult<JobRunLog> list(String jobName, Integer success, Integer pageNum, Integer pageSize) {
        PageQuery query = new PageQuery();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.validate();
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        List<JobRunLog> list = jobRunLogMapper.findList(jobName, success);
        return PageResult.of(list);
    }

    @Override
    public JobRunLog detail(Long id) {
        JobRunLog log = jobRunLogMapper.findById(id);
        if (log == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Resource not found");
        }
        return log;
    }
}
