package com.bishe.emergency.service.impl;

import com.bishe.emergency.domain.entity.SysLog;
import com.bishe.emergency.mapper.SysLogMapper;
import com.bishe.emergency.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SysLogServiceImpl implements SysLogService {

    @Autowired
    private SysLogMapper sysLogMapper;

    @Override
    public void saveLog(SysLog log) {
        sysLogMapper.insert(log);
    }

    @Override
    public List<SysLog> listLogs(String username, String operation) {
        return sysLogMapper.findAll(username, operation);
    }
}
