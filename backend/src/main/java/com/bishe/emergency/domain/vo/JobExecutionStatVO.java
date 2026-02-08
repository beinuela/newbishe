package com.bishe.emergency.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 浠诲姟鎵ц缁熻
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobExecutionStatVO {
    private Integer scanCount;
    private Integer outputCount;
}
