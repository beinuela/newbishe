package com.bishe.emergency.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务执行统计
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobExecutionStatVO {
    private Integer scanCount;
    private Integer outputCount;
}
