package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.DeliveryTaskVO;
import java.util.List;

/**
 * 配送服务接口
 */
public interface DeliveryService {

    Long createFromRequest(Long requestId);

    void assignCourier(Long taskId, Long courierId);

    void start(Long taskId, Long operatorId);

    void finish(Long taskId, Long operatorId);

    void sign(Long taskId, String signRemark, Long signerId);

    /**
     * 通过需求单ID进行签收
     */
    void signByRequestId(Long requestId, String signRemark, Long signerId);

    List<DeliveryTaskVO> list(String status, Long courierId);

    DeliveryTaskVO getDetail(Long taskId);
}
