package com.bishe.emergency.controller;

import com.bishe.emergency.domain.entity.SysLog;
import com.bishe.emergency.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/logs")
public class SysLogController {

    @Autowired
    private SysLogService sysLogService;

    @GetMapping("/list")
    public List<SysLog> list(@RequestParam(required = false) String username,
            @RequestParam(required = false) String operation) {
        return sysLogService.listLogs(username, operation);
    }
}
