package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Location;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 地点Mapper
 */
@Mapper
public interface LocationMapper {

    List<Location> findAll();

    Location findById(@Param("id") Long id);

    List<Location> findRequesterLocations();
}
