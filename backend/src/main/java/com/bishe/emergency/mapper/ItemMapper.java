package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Item;
import com.bishe.emergency.domain.entity.ItemBatch;
import com.bishe.emergency.domain.entity.ItemCategory;
import com.bishe.emergency.domain.vo.ItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 鐗╄祫Mapper
 */
@Mapper
public interface ItemMapper {

    List<ItemVO> findAll(@Param("categoryId") Long categoryId, @Param("keyword") String keyword);

    List<ItemVO> findInStock(@Param("categoryId") Long categoryId, @Param("keyword") String keyword);

    Item findById(@Param("id") Long id);

    int insert(Item item);

    int update(Item item);

    int deleteById(@Param("id") Long id);

    // 鍒嗙被
    List<ItemCategory> findAllCategories();

    ItemCategory findCategoryById(@Param("id") Long id);

    int insertCategory(ItemCategory category);

    int updateCategory(ItemCategory category);

    int deleteCategoryById(@Param("id") Long id);

    int countByCategoryId(@Param("categoryId") Long categoryId);

    // 鎵规
    ItemBatch findBatchById(@Param("id") Long id);

    ItemBatch findBatchByItemAndNo(@Param("itemId") Long itemId, @Param("batchNo") String batchNo);

    int insertBatch(ItemBatch batch);

    List<ItemBatch> findBatchesByItemId(@Param("itemId") Long itemId);
}
