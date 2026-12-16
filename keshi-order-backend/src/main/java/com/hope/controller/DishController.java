package com.hope.controller;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.Result;
import com.hope.common.result.ResultCode;
import com.hope.service.DishBrowseService;
import com.hope.vo.DishBrowseVO;
import com.hope.vo.DishCategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户端 - 菜品浏览
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dish")
public class DishController {

    private final DishBrowseService dishBrowseService;

    /**
     * 店铺内的菜品分类（主食、饮料、小菜等）
     */
    @GetMapping("/category/list")
    public Result<List<DishCategoryVO>> categories(@RequestParam(required = false) Long shopId) {
        if (shopId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "店铺ID不能为空");
        }
        return Result.success(dishBrowseService.listCategories(shopId));
    }

    /**
     * 店铺内的上架菜品：图片、名称、单价、库存、简介
     * categoryId 可空，空=该店铺全部分类
     */
    @GetMapping("/list")
    public Result<List<DishBrowseVO>> list(@RequestParam(required = false) Long shopId,
                                           @RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) String keyword) {
        if (shopId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "店铺ID不能为空");
        }
        return Result.success(dishBrowseService.listDishes(shopId, categoryId, keyword));
    }

    /**
     * 菜品详情
     */
    @GetMapping("/{id}")
    public Result<DishBrowseVO> detail(@PathVariable Long id) {
        return Result.success(dishBrowseService.detail(id));
    }
}
