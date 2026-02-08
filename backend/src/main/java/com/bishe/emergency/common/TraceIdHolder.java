package com.bishe.emergency.common;

import org.slf4j.MDC;

import java.util.UUID;

/**
 * TraceId 宸ュ叿
 */
public final class TraceIdHolder {

    public static final String TRACE_ID_KEY = "traceId";

    private TraceIdHolder() {
    }

    public static String getOrCreate() {
        String traceId = MDC.get(TRACE_ID_KEY);
        if (traceId == null || traceId.trim().isEmpty()) {
            traceId = UUID.randomUUID().toString().replace("-", "");
            MDC.put(TRACE_ID_KEY, traceId);
        }
        return traceId;
    }

    public static String get() {
        return MDC.get(TRACE_ID_KEY);
    }
}
