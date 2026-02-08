package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Warning;
import com.bishe.emergency.domain.vo.WarningVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 棰勮Mapper
 */
@Mapper
public interface WarningMapper {

    Warning findById(@Param("id") Long id);

    List<WarningVO> findAll(@Param("status") String status, @Param("type") String type);

    List<WarningVO> findList(@Param("status") String status, @Param("type") String type);

    Warning findOpenByUniqKey(@Param("uniqKey") String uniqKey);

    int insert(Warning warning);

    int updateResolved(@Param("id") Long id, @Param("resolvedBy") Long resolvedBy);

    void resolve(@Param("id") Long id, @Param("operatorId") Long operatorId);

    Warning findByUniqKeyAndStatus(@Param("uniqKey") String uniqKey, @Param("status") String status);
}
