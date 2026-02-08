package com.bishe.emergency.common.aspect;

import com.bishe.emergency.common.SecurityUtils;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.entity.SysLog;
import com.bishe.emergency.service.SysLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

@Aspect
@Component
public class LogAspect {

    @Autowired
    private SysLogService sysLogService;

    @Autowired
    private ObjectMapper objectMapper;

    @Around("@annotation(com.bishe.emergency.common.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = null;
        Throwable exception = null;
        try {
        // log line omitted for encoding safety
            result = point.proceed();
            return result;
        } catch (Throwable e) {
            exception = e;
            throw e;
        } finally {
        // log line omitted for encoding safety
            long time = System.currentTimeMillis() - beginTime;
        // log line omitted for encoding safety
            saveSysLog(point, time, result, exception);
        }
    }

    private void saveSysLog(ProceedingJoinPoint joinPoint, long time, Object result, Throwable exception) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        SysLog sysLog = new SysLog();
        Log logAnnotation = method.getAnnotation(Log.class);
        if (logAnnotation != null) {
        // log line omitted for encoding safety
            sysLog.setOperation(logAnnotation.value());
        }

        // log line omitted for encoding safety
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = signature.getName();
        sysLog.setMethod(className + "." + methodName + "()");

        // log line omitted for encoding safety
        Object[] args = joinPoint.getArgs();
        try {
            String params = objectMapper.writeValueAsString(args);
            sysLog.setParams(params);
        } catch (Exception e) {
            sysLog.setParams("鐟欙絾鐎介崣鍌涙殶婢惰精瑙?);
        }
        
        // log line omitted for encoding safety
        if (exception != null) {
            sysLog.setStatus(0); // 0鐞涖劎銇氭径杈Е
            sysLog.setErrorMsg(exception.getMessage());
        } else {
            sysLog.setStatus(1); // 1鐞涖劎銇氶幋鎰
            try {
        // log line omitted for encoding safety
                String resultJson = objectMapper.writeValueAsString(result);
                if (resultJson.length() > 2000) {
                    resultJson = resultJson.substring(0, 2000) + "...";
                }
                sysLog.setResult(resultJson);
            } catch (Exception e) {
        // log line omitted for encoding safety
            }
        }

        // log line omitted for encoding safety
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
        // log line omitted for encoding safety
            sysLog.setIp(SecurityUtils.getIpAddr(request));
        }

        // log line omitted for encoding safety
        sysLog.setUsername(SecurityUtils.getCurrentUsername());
        sysLog.setTime(time);

        // log line omitted for encoding safety
        sysLogService.saveLog(sysLog);
    }
}