package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.domain.dto.RequestAuditDTO;
import com.bishe.emergency.domain.dto.RequestCreateDTO;
import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.domain.entity.Request;
import com.bishe.emergency.domain.entity.RequestAudit;
import com.bishe.emergency.domain.entity.RequestItem;
import com.bishe.emergency.domain.enums.RequestStatus;
import com.bishe.emergency.domain.vo.RequestItemVO;
import com.bishe.emergency.domain.vo.RequestVO;
import com.bishe.emergency.event.RequestStatusChangedEvent;
import com.bishe.emergency.mapper.LocationMapper;
import com.bishe.emergency.mapper.RequestMapper;
import com.bishe.emergency.mapper.StockMapper;
import com.bishe.emergency.service.RequestService;
import com.github.pagehelper.PageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 闇€姹傛湇鍔″疄鐜?
 */
@Service
@RequiredArgsConstructor
public class RequestServiceImpl implements RequestService {

    private final RequestMapper requestMapper;
    private final LocationMapper locationMapper;
    private final StockMapper stockMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDraft(RequestCreateDTO dto, Long requesterId) {
        Location location = locationMapper.findById(dto.getRequesterLocationId());
        if (location == null) {
            throw new BizException(ErrorCode.BIZ_4004, "申领地点不存在");
        }
        if ("WAREHOUSE".equalsIgnoreCase(location.getType())) {
            throw new BizException(ErrorCode.BIZ_4004, "申领地点类型不合法");
        }

        // 鍒涘缓闇€姹傚崟
        Request request = new Request();
        request.setRequesterId(requesterId);
        request.setRequesterLocationId(dto.getRequesterLocationId());
        request.setPriority(dto.getPriority());
        request.setStatus(RequestStatus.DRAFT.name());
        request.setNote(dto.getNote());
        requestMapper.insert(request);

        // 娣诲姞鐗╄祫鏄庣粏
        for (RequestCreateDTO.RequestItemDTO itemDto : dto.getItems()) {
            Integer available = stockMapper.sumAvailableByItemId(itemDto.getItemId());
            if (available == null || available <= 0) {
                throw new BizException(ErrorCode.BIZ_4002, "存在无库存物资，无法提交该需求");
            }
            RequestItem item = new RequestItem();
            item.setRequestId(request.getId());
            item.setItemId(itemDto.getItemId());
            item.setQtyRequested(itemDto.getQtyRequested());
            item.setQtyApproved(0);
            item.setQtyAllocated(0);
            item.setQtyDelivered(0);
            requestMapper.insertItem(item);
        }

        return request.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long requestId, Long requesterId) {
        Request request = requestMapper.findById(requestId);
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Request not found");
        }

        // 鏍￠獙鏄惁涓烘湰浜?
        if (!request.getRequesterId().equals(requesterId)) {
            throw new BizException(ErrorCode.AUTH_403, "鏃犳潈鎿嶄綔姝ら渶姹傚崟");
        }

        // 鐘舵€佹牎楠岋細鍙兘浠嶥RAFT鎻愪氦
        if (!RequestStatus.DRAFT.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "褰撳墠鐘舵€佷笉鍏佽鎻愪氦锛屽綋鍓嶇姸鎬? " + request.getStatus());
        }

        requestMapper.updateStatusWithTime(requestId, RequestStatus.SUBMITTED.name(), "submittedAt");
    }

    @Override
    public PageResult<RequestVO> getMyRequests(Long requesterId, String status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        List<RequestVO> list = requestMapper.findByRequesterId(requesterId, status);
        for (RequestVO vo : list) {
            vo.setItems(requestMapper.findItemsByRequestId(vo.getId()));
        }
        return PageResult.of(list);
    }

    @Override
    public PageResult<RequestVO> getTodoForAuditor(String keyword, Integer priority, Integer pageNum,
            Integer pageSize) {
        PageHelper.startPage(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        List<RequestVO> list = requestMapper.findTodoForAuditor(keyword, priority);
        for (RequestVO vo : list) {
            vo.setItems(requestMapper.findItemsByRequestId(vo.getId()));
        }
        return PageResult.of(list);
    }

    @Override
    public PageResult<RequestVO> getByStatus(String status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        List<RequestVO> list = requestMapper.findByStatus(status);
        for (RequestVO vo : list) {
            vo.setItems(requestMapper.findItemsByRequestId(vo.getId()));
        }
        return PageResult.of(list);
    }

    @Override
    public RequestVO getDetail(Long requestId) {
        RequestVO vo = requestMapper.findVOById(requestId);
        if (vo == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Request not found");
        }
        vo.setItems(requestMapper.findItemsByRequestId(requestId));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(RequestAuditDTO dto, Long auditorId) {
        Request request = requestMapper.findById(dto.getRequestId());
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Request not found");
        }

        // 鐘舵€佹牎楠岋細鍙兘瀹℃壒SUBMITTED鐘舵€佺殑
        if (!RequestStatus.SUBMITTED.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "褰撳墠鐘舵€佷笉鍏佽瀹℃壒锛屽綋鍓嶇姸鎬? " + request.getStatus());
        }

        // 璁板綍瀹℃壒
        RequestAudit audit = new RequestAudit();
        audit.setRequestId(dto.getRequestId());
        audit.setAuditorId(auditorId);
        audit.setAction(dto.getAction());
        audit.setComment(dto.getComment());
        requestMapper.insertAudit(audit);

        // 鏇存柊鐘舵€?
        String oldStatus = request.getStatus();
        String newStatus;

        if ("APPROVE".equals(dto.getAction())) {
            List<RequestItemVO> itemVOs = requestMapper.findItemsByRequestId(dto.getRequestId());
            java.util.List<String> insufficients = new java.util.ArrayList<>();
            for (RequestItemVO itemVO : itemVOs) {
                Integer available = stockMapper.sumAvailableByItemId(itemVO.getItemId());
                int avail = available == null ? 0 : available;
                if (avail < itemVO.getQtyRequested()) {
                    insufficients.add(String.format("%s(申请:%d, 可用:%d)",
                            itemVO.getItemName(), itemVO.getQtyRequested(), avail));
                }
            }
            if (!insufficients.isEmpty()) {
                throw new BizException(ErrorCode.BIZ_4002,
                        "库存不足，无法审批通过：" + String.join("；", insufficients));
            }

            newStatus = RequestStatus.APPROVED.name();
            requestMapper.updateStatusWithTime(dto.getRequestId(), newStatus, "approvedAt");

            // 审批通过后，将批准数量设置为申请数量
            List<RequestItem> items = requestMapper.findItemEntitiesByRequestId(dto.getRequestId());
            for (RequestItem item : items) {
                item.setQtyApproved(item.getQtyRequested());
                requestMapper.updateItemApproved(item.getId(), item.getQtyRequested());
            }
        } else if ("REJECT".equals(dto.getAction())) {
            newStatus = RequestStatus.REJECTED.name();
            requestMapper.updateStatus(dto.getRequestId(), newStatus);
        } else {
            return;
        }

        // 鍙戝竷鐘舵€佸彉鏇翠簨浠?
        eventPublisher.publishEvent(new RequestStatusChangedEvent(
                dto.getRequestId(),
                request.getRequesterId(),
                oldStatus,
                newStatus,
                auditorId));
    }
}

