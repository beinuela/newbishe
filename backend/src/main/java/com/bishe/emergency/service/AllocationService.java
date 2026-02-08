package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.AllocationVO;

/**
 * 鍒嗛厤鏈嶅姟鎺ュ彛
 */
public interface AllocationService {

    /**
     * 杩愯鏅鸿兘鍒嗛厤绠楁硶
     */
    AllocationVO allocate(Long requestId);

    /**
     * 纭鍒嗛厤锛堥鍗犲簱瀛橈級
     */
    void confirm(Long requestId, Long operatorId);

    /**
     * 鑾峰彇鍒嗛厤缁撴灉
     */
    AllocationVO getByRequestId(Long requestId);
}
