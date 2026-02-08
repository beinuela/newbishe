package com.bishe.emergency.common;

import lombok.Getter;

/**
 * 閿欒鐮佹灇涓?
 */
@Getter
public enum ErrorCode {
    // 璁よ瘉鐩稿叧 401/403
    AUTH_401("AUTH_401", "鏈櫥褰曟垨Token宸茶繃鏈?),
    AUTH_403("AUTH_403", "鏃犳潈闄愯闂?),

    // 涓氬姟閿欒 4xxx
    BIZ_4001("BIZ_4001", "鐘舵€侀潪娉?),
    BIZ_4002("BIZ_4002", "搴撳瓨涓嶈冻"),
    BIZ_4003("BIZ_4003", "閲嶅鎿嶄綔"),
    BIZ_4004("BIZ_4004", "鍙傛暟鏍￠獙澶辫触"),
    BIZ_4005("BIZ_4005", "鏁版嵁涓嶅瓨鍦?),
    BIZ_4006("BIZ_4006", "鐢ㄦ埛鍚嶆垨瀵嗙爜閿欒"),
    BIZ_4007("BIZ_4007", "鐢ㄦ埛宸茶绂佺敤"),

    // 绯荤粺閿欒 5xx
    SYS_500("SYS_500", "绯荤粺寮傚父");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
