package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Request;
import com.bishe.emergency.domain.entity.RequestAudit;
import com.bishe.emergency.domain.entity.RequestItem;
import com.bishe.emergency.domain.vo.RequestItemVO;
import com.bishe.emergency.domain.vo.RequestVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 闇€姹傚崟Mapper
 */
@Mapper
public interface RequestMapper {

    RequestVO findVOById(@Param("id") Long id);

    Request findById(@Param("id") Long id);

    List<RequestVO> findByRequesterId(@Param("requesterId") Long requesterId, @Param("status") String status);

    List<RequestVO> findByStatus(@Param("status") String status);

    List<RequestVO> findTodoForAuditor(@Param("keyword") String keyword, @Param("priority") Integer priority);

    int insert(Request request);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int updateStatusWithTime(@Param("id") Long id, @Param("status") String status,
            @Param("timeField") String timeField);

    int countByRequesterLocationId(@Param("locationId") Long locationId);

    // 鏄庣粏
    List<RequestItemVO> findItemsByRequestId(@Param("requestId") Long requestId);

    List<RequestItem> findItemEntitiesByRequestId(@Param("requestId") Long requestId);

    RequestItem findItemById(@Param("id") Long id);

    int insertItem(RequestItem item);

    int updateItemApproved(@Param("id") Long id, @Param("qtyApproved") Integer qtyApproved);

    int updateItemAllocated(@Param("id") Long id, @Param("qtyAllocated") Integer qtyAllocated);

    int updateItemDelivered(@Param("id") Long id, @Param("qtyDelivered") Integer qtyDelivered);

    int updateItemDeliveredIncrement(@Param("id") Long id, @Param("qtyDelta") Integer qtyDelta);

    // 瀹℃壒
    int insertAudit(RequestAudit audit);

    List<RequestAudit> findAuditsByRequestId(@Param("requestId") Long requestId);
}
