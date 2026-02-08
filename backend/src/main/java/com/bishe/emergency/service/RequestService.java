package com.bishe.emergency.service;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.domain.dto.RequestAuditDTO;
import com.bishe.emergency.domain.dto.RequestCreateDTO;
import com.bishe.emergency.domain.vo.RequestVO;

/**
 * 闇€姹傛湇鍔℃帴鍙?
 */
public interface RequestService {

    Long createDraft(RequestCreateDTO dto, Long requesterId);

    void submit(Long requestId, Long requesterId);

    PageResult<RequestVO> getMyRequests(Long requesterId, String status, Integer pageNum, Integer pageSize);

    PageResult<RequestVO> getTodoForAuditor(String keyword, Integer priority, Integer pageNum, Integer pageSize);

    PageResult<RequestVO> getByStatus(String status, Integer pageNum, Integer pageSize);

    RequestVO getDetail(Long requestId);

    void audit(RequestAuditDTO dto, Long auditorId);
}
