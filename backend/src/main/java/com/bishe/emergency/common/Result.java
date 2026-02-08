package com.bishe.emergency.common;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 缁熶竴鍝嶅簲缁撴灉
 */
@Data
public class Result<T> {
    private String code;
    private String message;
    private T data;
    private String traceId;
    private LocalDateTime timestamp;

    public Result() {
        this.traceId = TraceIdHolder.getOrCreate();
        this.timestamp = LocalDateTime.now();
    }

    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode("200");
        result.setMessage("鎿嶄綔鎴愬姛");
        return result;
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = success();
        result.setData(data);
        return result;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = success();
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(String code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> error(ErrorCode errorCode) {
        return error(errorCode.getCode(), errorCode.getMessage());
    }

    public static <T> Result<T> error(ErrorCode errorCode, String message) {
        return error(errorCode.getCode(), message);
    }
}
