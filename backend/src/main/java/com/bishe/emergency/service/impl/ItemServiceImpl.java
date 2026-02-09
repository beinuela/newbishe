package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.domain.entity.Item;
import com.bishe.emergency.domain.entity.ItemCategory;
import com.bishe.emergency.domain.vo.ItemVO;
import com.bishe.emergency.mapper.ItemMapper;
import com.bishe.emergency.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 鐗╄祫绠＄悊鏈嶅姟瀹炵幇
 */
@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;

    @Override
    public List<ItemVO> listItems(Long categoryId, String keyword) {
        return itemMapper.findInStock(categoryId, keyword);
    }

    @Override
    public Item getItemById(Long id) {
        return itemMapper.findById(id);
    }

    @Override
    public void saveItem(Item item) {
        if (item.getId() != null) {
            itemMapper.update(item);
        } else {
            item.setStatus(1);
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteItem(Long id) {
        itemMapper.deleteById(id);
    }

    @Override
    public List<ItemCategory> getAllCategories() {
        return itemMapper.findAllCategories();
    }

    @Override
    public void saveCategory(ItemCategory category) {
        if (category.getId() != null) {
            itemMapper.updateCategory(category);
        } else {
            itemMapper.insertCategory(category);
        }
    }

    @Override
    public void deleteCategory(Long id) {
        int refs = itemMapper.countByCategoryId(id);
        if (refs > 0) {
            throw new BizException(ErrorCode.BIZ_4001, "Category is referenced by item");
        }
        itemMapper.deleteCategoryById(id);
    }
}
