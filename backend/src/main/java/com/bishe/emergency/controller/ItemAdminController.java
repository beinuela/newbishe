package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.entity.Item;
import com.bishe.emergency.domain.entity.ItemCategory;
import com.bishe.emergency.domain.vo.ItemVO;
import com.bishe.emergency.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.bishe.emergency.common.annotation.Log;
import javax.validation.Valid;
import java.util.List;

/**
 * 物资管理控制器 (后台)
 */
@RestController
@RequestMapping("/api/admin/items")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ItemAdminController {

    private final ItemService itemService;

    @GetMapping
    public Result<List<ItemVO>> list(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return Result.success(itemService.listItems(categoryId, keyword));
    }

    @PostMapping
    @Log("保存物资")
    public Result<Void> save(@RequestBody @Valid Item item) {
        itemService.saveItem(item);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Log("删除物资")
    public Result<Void> delete(@PathVariable Long id) {
        itemService.deleteItem(id);
        return Result.success();
    }

    @GetMapping("/categories")
    public Result<List<ItemCategory>> categoryList() {
        return Result.success(itemService.getAllCategories());
    }

    @PostMapping("/categories")
    @Log("保存分类")
    public Result<Void> saveCategory(@RequestBody @Valid ItemCategory category) {
        itemService.saveCategory(category);
        return Result.success();
    }

    @DeleteMapping("/categories/{id}")
    @Log("删除分类")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        itemService.deleteCategory(id);
        return Result.success();
    }
}
