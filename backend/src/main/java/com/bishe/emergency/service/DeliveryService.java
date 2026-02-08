package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.DeliveryTaskVO;
import java.util.List;

/**
 * 閰嶉€佹湇鍔℃帴鍙?
 */
public interface DeliveryService {

    Long createFromRequest(Long requestId);

    void assignCourier(Long taskId, Long courierId);

    void start(Long taskId, Long operatorId);

    void finish(Long taskId, Long operatorId);

    void sign(Long taskId, String signRemark, Long signerId);

    /**
     * 閫氳繃闇€姹傚崟ID杩涜绛炬敹
     */
    void signByRequestId(Long requestId, String signRemark, Long signerId);

    List<DeliveryTaskVO> list(String status, Long courierId);

    DeliveryTaskVO getDetail(Long taskId);
}
