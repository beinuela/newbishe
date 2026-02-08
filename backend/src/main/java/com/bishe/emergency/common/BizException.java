package com.bishe.emergency.common;

import lombok.Getter;

/**
 * 涓氬姟寮傚父
 */
@Getter
public class BizException extends RuntimeException {
    private final String code;
    private final String message;

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }

    public BizException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
        this.message = message;
    }

    public BizException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
}
