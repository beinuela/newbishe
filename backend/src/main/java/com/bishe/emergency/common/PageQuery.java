package com.bishe.emergency.common;

import lombok.Data;

/**
 * 鍒嗛〉鏌ヨ鍙傛暟
 */
@Data
public class PageQuery {

    /**
     * 褰撳墠椤电爜锛堜粠1寮€濮嬶級
     */
    private Integer pageNum = 1;

    /**
     * 姣忛〉澶у皬
     */
    private Integer pageSize = 10;

    /**
     * 楠岃瘉骞跺垵濮嬪寲鍒嗛〉鍙傛暟
     */
    public void validate() {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100; // 鏈€澶?00鏉?椤?
        }
    }
}
