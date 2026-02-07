package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.EvaluationResultVO;
import java.util.List;

/**
 * 评估服务接口 - Baseline对比评估
 */
public interface EvaluationService {

    /**
     * 运行一次评估
     * 
     * @param requestId 需求单ID
     * @param algoType  算法类型
     * @param save      是否保存到数据库
     * @return 评估结果
     */
    EvaluationResultVO evaluate(Long requestId, String algoType, boolean save);

    /**
     * 对比多个算法
     * 
     * @param requestId 需求单ID
     * @return 各算法评估结果列表
     */
    List<EvaluationResultVO> compareAll(Long requestId);

    /**
     * 获取需求单的历史评估记录
     */
    List<EvaluationResultVO> listRuns(Long requestId);

    /**
     * 获取单次评估详情
     */
    EvaluationResultVO getRunDetail(Long runId);
}
