package com.hope.controller;

import com.hope.common.result.PageResult;
import com.hope.common.result.Result;
import com.hope.dto.DishDTO;
import com.hope.dto.DishStockDTO;
import com.hope.service.MerchantDishService;
import com.hope.vo.DishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant/dish")
@PreAuthorize("hasRole('MERCHANT')")
public class MerchantDishController {

    private final MerchantDishService dishService;

    @GetMapping("/list")
    public Result<PageResult<DishVO>> list(@RequestParam(required = false) Integer pageNum,
                                           @RequestParam(required = false) Integer pageSize,
                                           @RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer isSale) {
        return Result.success(dishService.page(pageNum, pageSize, categoryId, keyword, isSale));
    }

    @GetMapping("/{id}")
    public Result<DishVO> detail(@PathVariable Long id) {
        return Result.success(dishService.detail(id));
    }

    @PostMapping
    public Result<?> create(@Validated @RequestBody DishDTO dto) {
        dishService.create(dto);
        return Result.success("菜品创建成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Validated @RequestBody DishDTO dto) {
        dishService.update(id, dto);
        return Result.success("菜品修改成功");
    }

    @PutMapping("/{id}/status")
    public Result<?> changeStatus(@PathVariable Long id, @RequestParam Integer isSale) {
        dishService.changeStatus(id, isSale);
        return Result.success("上下架状态已更新");
    }

    @PutMapping("/{id}/stock")
    public Result<?> changeStock(@PathVariable Long id, @Validated @RequestBody DishStockDTO dto) {
        dishService.changeStock(id, dto.getStock());
        return Result.success("库存已更新");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        dishService.delete(id);
        return Result.success("菜品删除成功");
    }
}