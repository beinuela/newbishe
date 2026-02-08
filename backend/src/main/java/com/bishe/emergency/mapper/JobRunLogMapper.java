package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.JobRunLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 瀹氭椂浠诲姟杩愯鏃ュ織Mapper
 */
@Mapper
public interface JobRunLogMapper {

    int insert(JobRunLog log);

    int markSuccess(@Param("id") Long id,
            @Param("scanCount") Integer scanCount,
            @Param("outputCount") Integer outputCount);

    int markFailure(@Param("id") Long id,
            @Param("errorMsg") String errorMsg);

    List<JobRunLog> findList(@Param("jobName") String jobName, @Param("success") Integer success);

    JobRunLog findById(@Param("id") Long id);
}
