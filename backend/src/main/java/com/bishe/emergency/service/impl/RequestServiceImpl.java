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
 * 闂団偓濮瑰倹婀囬崝鈥崇杽閻?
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
            throw new BizException(ErrorCode.BIZ_4004, "鐢抽鍦扮偣涓嶅瓨鍦?);
        }
        if ("WAREHOUSE".equalsIgnoreCase(location.getType())) {
            throw new BizException(ErrorCode.BIZ_4004, "鐢抽鍦扮偣绫诲瀷涓嶅悎娉?);
        }

        // 閸掓稑缂撻棁鈧Ч鍌氬礋
        Request request = new Request();
        request.setRequesterId(requesterId);
        request.setRequesterLocationId(dto.getRequesterLocationId());
        request.setPriority(dto.getPriority());
        request.setStatus(RequestStatus.DRAFT.name());
        request.setNote(dto.getNote());
        requestMapper.insert(request);

        // 濞ｈ濮為悧鈺勭カ閺勫海绮?        for (RequestCreateDTO.RequestItemDTO itemDto : dto.getItems()) {
            Integer available = stockMapper.sumAvailableByItemId(itemDto.getItemId());
            if (available == null || available <= 0) {
                throw new BizException(ErrorCode.BIZ_4002, "瀛樺湪鏃犲簱瀛樼墿璧勶紝鏃犳硶鎻愪氦璇ラ渶姹?);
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

        // 閺嶏繝鐛欓弰顖氭儊娑撶儤婀版禍?
        if (!request.getRequesterId().equals(requesterId)) {
            throw new BizException(ErrorCode.AUTH_403, "閺冪姵娼堥幙宥勭稊濮濄倝娓跺Ч鍌氬礋");
        }

        // 閻樿埖鈧焦鐗庢宀嬬窗閸欘亣鍏樻禒宥AFT閹绘劒姘?
        if (!RequestStatus.DRAFT.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "瑜版挸澧犻悩鑸碘偓浣风瑝閸忎浇顔忛幓鎰唉閿涘苯缍嬮崜宥囧Ц閹? " + request.getStatus());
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

        // 閻樿埖鈧焦鐗庢宀嬬窗閸欘亣鍏樼€光剝澹扴UBMITTED閻樿埖鈧胶娈?
        if (!RequestStatus.SUBMITTED.name().equals(request.getStatus())) {
            throw new BizException(ErrorCode.BIZ_4001, "瑜版挸澧犻悩鑸碘偓浣风瑝閸忎浇顔忕€光剝澹掗敍灞界秼閸撳秶濮搁幀? " + request.getStatus());
        }

        // 鐠佹澘缍嶇€光剝澹?
        RequestAudit audit = new RequestAudit();
        audit.setRequestId(dto.getRequestId());
        audit.setAuditorId(auditorId);
        audit.setAction(dto.getAction());
        audit.setComment(dto.getComment());
        requestMapper.insertAudit(audit);

        // 閺囧瓨鏌婇悩鑸碘偓?
        String oldStatus = request.getStatus();
        String newStatus;

        if ("APPROVE".equals(dto.getAction())) {
            List<RequestItemVO> itemVOs = requestMapper.findItemsByRequestId(dto.getRequestId());
            java.util.List<String> insufficients = new java.util.ArrayList<>();
            for (RequestItemVO itemVO : itemVOs) {
                Integer available = stockMapper.sumAvailableByItemId(itemVO.getItemId());
                int avail = available == null ? 0 : available;
                if (avail < itemVO.getQtyRequested()) {
                    insufficients.add(String.format("%s(鐢宠:%d, 鍙敤:%d)",
                            itemVO.getItemName(), itemVO.getQtyRequested(), avail));
                }
            }
            if (!insufficients.isEmpty()) {
                throw new BizException(ErrorCode.BIZ_4002,
                        "搴撳瓨涓嶈冻锛屾棤娉曞鎵归€氳繃锛? + String.join("锛?, insufficients));
            }

            newStatus = RequestStatus.APPROVED.name();
            requestMapper.updateStatusWithTime(dto.getRequestId(), newStatus, "approvedAt");

            // 瀹℃壒閫氳繃鍚庯紝灏嗘壒鍑嗘暟閲忚缃负鐢宠鏁伴噺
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

        // 閸欐垵绔烽悩鑸碘偓浣稿綁閺囩繝绨ㄦ禒?
        eventPublisher.publishEvent(new RequestStatusChangedEvent(
                dto.getRequestId(),
                request.getRequesterId(),
                oldStatus,
                newStatus,
                auditorId));
    }
}

