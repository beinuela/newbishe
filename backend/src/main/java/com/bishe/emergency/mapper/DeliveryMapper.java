package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.DeliveryTask;
import com.bishe.emergency.domain.entity.DeliveryTrace;
import com.bishe.emergency.domain.vo.DeliveryTaskVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 配送Mapper
 */
@Mapper
public interface DeliveryMapper {

    DeliveryTask findById(@Param("id") Long id);

    DeliveryTask findByRequestId(@Param("requestId") Long requestId);

    DeliveryTaskVO findVOById(@Param("id") Long id);

    List<DeliveryTaskVO> findAll(@Param("status") String status, @Param("courierId") Long courierId);

    int insert(DeliveryTask task);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int updateCourier(@Param("id") Long id, @Param("courierId") Long courierId);

    int updateStarted(@Param("id") Long id);

    int updateFinished(@Param("id") Long id);

    int updateSigned(@Param("id") Long id, @Param("signRemark") String signRemark);

    int countByRequestId(@Param("requestId") Long requestId);

    int countByRequestIdAndStatus(@Param("requestId") Long requestId, @Param("status") String status);

    int countByRequestIdAndStatusIn(@Param("requestId") Long requestId, @Param("statuses") List<String> statuses);

    // 轨迹
    int insertTrace(DeliveryTrace trace);

    List<DeliveryTrace> findTracesByTaskId(@Param("taskId") Long taskId);

    List<DeliveryTask> findByRequestIdList(@Param("requestId") Long requestId);
}
