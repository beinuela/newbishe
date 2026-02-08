package com.bishe.emergency.service;

import com.bishe.emergency.domain.entity.Item;
import com.bishe.emergency.domain.entity.ItemCategory;
import com.bishe.emergency.domain.vo.ItemVO;

import java.util.List;

/**
 * 鐗╄祫绠＄悊鏈嶅姟鎺ュ彛
 */
public interface ItemService {

    List<ItemVO> listItems(Long categoryId, String keyword);

    Item getItemById(Long id);

    void saveItem(Item item);

    void deleteItem(Long id);

    // 鍒嗙被绠＄悊
    List<ItemCategory> getAllCategories();

    void saveCategory(ItemCategory category);

    void deleteCategory(Long id);
}
