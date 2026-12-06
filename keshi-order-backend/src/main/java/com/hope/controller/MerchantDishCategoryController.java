package com.hope.controller;

import com.hope.common.result.Result;
import com.hope.dto.DishCategoryDTO;
import com.hope.service.MerchantDishCategoryService;
import com.hope.vo.DishCategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant/dish/category")
public class MerchantDishCategoryController {

    private final MerchantDishCategoryService categoryService;

    @GetMapping("/list")
    public Result<List<DishCategoryVO>> list() {
        return Result.success(categoryService.list());
    }

    @PostMapping
    public Result<?> create(@Validated @RequestBody DishCategoryDTO dto) {
        categoryService.create(dto);
        return Result.success("分类创建成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Validated @RequestBody DishCategoryDTO dto) {
        categoryService.update(id, dto);
        return Result.success("分类修改成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success("分类删除成功");
    }
}