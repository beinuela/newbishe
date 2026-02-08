package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.EvaluationResultVO;
import java.util.List;

/**
 * 璇勪及鏈嶅姟鎺ュ彛 - Baseline瀵规瘮璇勪及
 */
public interface EvaluationService {

    /**
     * 杩愯涓€娆¤瘎浼?
     * 
     * @param requestId 闇€姹傚崟ID
     * @param algoType  绠楁硶绫诲瀷
     * @param save      鏄惁淇濆瓨鍒版暟鎹簱
     * @return 璇勪及缁撴灉
     */
    EvaluationResultVO evaluate(Long requestId, String algoType, boolean save);

    /**
     * 瀵规瘮澶氫釜绠楁硶
     * 
     * @param requestId 闇€姹傚崟ID
     * @return 鍚勭畻娉曡瘎浼扮粨鏋滃垪琛?
     */
    List<EvaluationResultVO> compareAll(Long requestId);

    /**
     * 鑾峰彇闇€姹傚崟鐨勫巻鍙茶瘎浼拌褰?
     */
    List<EvaluationResultVO> listRuns(Long requestId);

    /**
     * 鑾峰彇鍗曟璇勪及璇︽儏
     */
    EvaluationResultVO getRunDetail(Long runId);
}
