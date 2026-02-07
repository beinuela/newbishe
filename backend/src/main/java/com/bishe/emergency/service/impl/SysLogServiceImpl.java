package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.PageQuery;
import com.bishe.emergency.domain.entity.SysLog;
import com.bishe.emergency.mapper.SysLogMapper;
import com.bishe.emergency.service.SysLogService;
import com.github.pagehelper.PageHelper;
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
    public PageResult<SysLog> listLogs(String username,
                                       String operation,
                                       Integer status,
                                       String startTime,
                                       String endTime,
                                       Integer pageNum,
                                       Integer pageSize) {
        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(pageNum);
        pageQuery.setPageSize(pageSize);
        pageQuery.validate();
        PageHelper.startPage(pageQuery.getPageNum(), pageQuery.getPageSize());
        List<SysLog> list = sysLogMapper.findAll(username, operation, status, startTime, endTime);
        return PageResult.of(list);
    }
}
