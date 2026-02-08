package com.bishe.emergency.controller;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.entity.Item;
import com.bishe.emergency.domain.entity.ItemCategory;
import com.bishe.emergency.domain.vo.ItemVO;
import com.bishe.emergency.service.ItemService;
import com.github.pagehelper.PageHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * Admin item management controller.
 */
@Tag(name = "Admin Items")
@RestController
@RequestMapping("/api/admin/items")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ItemAdminController {

    private final ItemService itemService;

    @Operation(summary = "List items")
    @GetMapping
    public Result<PageResult<ItemVO>> list(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ItemVO> list = itemService.listItems(categoryId, keyword);
        return Result.success(PageResult.of(list));
    }

    @Operation(summary = "Save item")
    @PostMapping
    @Log("Save item")
    public Result<Void> save(@RequestBody @Valid Item item) {
        itemService.saveItem(item);
        return Result.success();
    }

    @Operation(summary = "Disable item")
    @DeleteMapping("/{id}")
    @Log("Disable item")
    public Result<Void> delete(@PathVariable Long id) {
        itemService.deleteItem(id);
        return Result.success();
    }

    @Operation(summary = "List item categories")
    @GetMapping("/categories")
    public Result<List<ItemCategory>> categoryList() {
        return Result.success(itemService.getAllCategories());
    }

    @Operation(summary = "Save item category")
    @PostMapping("/categories")
    @Log("Save item category")
    public Result<Void> saveCategory(@RequestBody @Valid ItemCategory category) {
        itemService.saveCategory(category);
        return Result.success();
    }

    @Operation(summary = "Delete item category")
    @DeleteMapping("/categories/{id}")
    @Log("Delete item category")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        itemService.deleteCategory(id);
        return Result.success();
    }
}
