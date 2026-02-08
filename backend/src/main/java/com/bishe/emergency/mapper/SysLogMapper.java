package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.SysLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 鎿嶄綔鏃ュ織Mapper
 */
@Mapper
public interface SysLogMapper {
    int insert(SysLog log);

    List<SysLog> findAll(@Param("username") String username,
                         @Param("operation") String operation,
                         @Param("status") Integer status,
                         @Param("startTime") String startTime,
                         @Param("endTime") String endTime);

    @Delete("DELETE FROM sys_log WHERE created_at < DATE_SUB(NOW(), INTERVAL #{retentionDays} DAY)")
    int deleteOldLogs(@Param("retentionDays") int retentionDays);
}
