package com.bishe.emergency.service;

import com.bishe.emergency.domain.entity.SysLog;
import java.util.List;

public interface SysLogService {
    void saveLog(SysLog log);

    List<SysLog> listLogs(String username, String operation);
}
