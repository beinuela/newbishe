package com.bishe.emergency.common;

import com.github.pagehelper.PageInfo;
import lombok.Data;

import java.util.List;

/**
 * 鍒嗛〉缁撴灉灏佽
 */
@Data
public class PageResult<T> {

    /**
     * 鎬昏褰曟暟
     */
    private Long total;

    /**
     * 鏁版嵁鍒楄〃
     */
    private List<T> list;

    /**
     * 褰撳墠椤电爜
     */
    private Integer pageNum;

    /**
     * 缁熶竴椤电爜瀛楁锛堜笌 pageNum 鍚屽€硷級
     */
    private Integer page;

    /**
     * 姣忛〉澶у皬
     */
    private Integer pageSize;

    /**
     * 鎬婚〉鏁?
     */
    private Integer pages;

    /**
     * 鏄惁鏈変笅涓€椤?
     */
    private Boolean hasNextPage;

    /**
     * 浠嶱ageInfo鏋勫缓PageResult
     */
    public static <T> PageResult<T> of(PageInfo<T> pageInfo) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageInfo.getPageNum());
        result.setPage(pageInfo.getPageNum());
        result.setPageSize(pageInfo.getPageSize());
        result.setPages(pageInfo.getPages());
        result.setHasNextPage(pageInfo.isHasNextPage());
        return result;
    }

    /**
     * 浠庡垪琛ㄦ瀯寤篜ageResult
     */
    public static <T> PageResult<T> of(List<T> list) {
        PageInfo<T> pageInfo = new PageInfo<>(list);
        return of(pageInfo);
    }
}
