package com.bishe.emergency.common;

import lombok.Getter;

/**
 * 閿欒鐮佹灇涓?
 */
@Getter
public enum ErrorCode {
    // 认证相关 401/403
    AUTH_401("AUTH_401", "未登录或Token已过期"),
    AUTH_403("AUTH_403", "无权限访问"),

    // 业务错误 4xxx
    BIZ_4001("BIZ_4001", "状态非法"),
    BIZ_4002("BIZ_4002", "库存不足"),
    BIZ_4003("BIZ_4003", "重复操作"),
    BIZ_4004("BIZ_4004", "参数校验失败"),
    BIZ_4005("BIZ_4005", "数据不存在"),
    BIZ_4006("BIZ_4006", "用户名或密码错误"),
    BIZ_4007("BIZ_4007", "用户已被禁用"),

    // 系统错误 5xx
    SYS_500("SYS_500", "系统异常");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
