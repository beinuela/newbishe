package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.WarningVO;
import com.bishe.emergency.domain.vo.JobExecutionStatVO;
import java.util.List;

/**
 * 棰勮鏈嶅姟鎺ュ彛
 */
public interface WarningService {

    /**
     * 妫€娴嬩綆搴撳瓨棰勮
     */
    JobExecutionStatVO detectLowStock();

    /**
     * 妫€娴嬩复鏈熼璀?     */
    JobExecutionStatVO detectExpiring();

    /**
     * 鑾峰彇棰勮鍒楄〃
     */
    List<WarningVO> list(String status, String type);

    /**
     * 澶勭悊棰勮
     */
    void resolve(Long warningId, Long operatorId);
}
