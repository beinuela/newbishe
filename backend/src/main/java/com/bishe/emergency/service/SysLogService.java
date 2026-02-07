package com.bishe.emergency.service;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.domain.entity.SysLog;
import java.util.List;

public interface SysLogService {
    void saveLog(SysLog log);

    PageResult<SysLog> listLogs(String username,
                                String operation,
                                Integer status,
                                String startTime,
                                String endTime,
                                Integer pageNum,
                                Integer pageSize);
}
