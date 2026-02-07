package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Allocation;
import com.bishe.emergency.domain.entity.AllocationItem;
import com.bishe.emergency.domain.vo.AllocationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 分配Mapper
 */
@Mapper
public interface AllocationMapper {

    Allocation findById(@Param("id") Long id);

    Allocation findByRequestId(@Param("requestId") Long requestId);

    Allocation findActiveByRequestId(@Param("requestId") Long requestId);

    AllocationVO findVOByRequestId(@Param("requestId") Long requestId);

    int insert(Allocation allocation);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int updateTotalDistanceKm(@Param("id") Long id, @Param("totalDistanceKm") java.math.BigDecimal totalDistanceKm);

    // 明细
    List<AllocationItem> findItemsByAllocationId(@Param("allocationId") Long allocationId);

    int insertItem(AllocationItem item);

    int deleteItemsByAllocationId(@Param("allocationId") Long allocationId);
}
