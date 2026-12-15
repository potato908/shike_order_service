package com.hope.controller;

import com.hope.common.result.PageResult;
import com.hope.common.result.Result;
import com.hope.service.ShopBrowseService;
import com.hope.vo.ShopBrowseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端 - 店铺浏览
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shop")
public class ShopController {

    private final ShopBrowseService shopBrowseService;

    /**
     * 店铺列表：店铺名称、头像、起送价、配送费
     * businessStatus 可空（空=全部），0打烊 1营业中
     */
    @GetMapping("/list")
    public Result<PageResult<ShopBrowseVO>> list(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer businessStatus) {
        return Result.success(shopBrowseService.list(pageNum, pageSize, keyword, businessStatus));
    }

    /**
     * 店铺详情：店铺介绍、营业状态
     */
    @GetMapping("/{id}")
    public Result<ShopBrowseVO> detail(@PathVariable Long id) {
        return Result.success(shopBrowseService.detail(id));
    }
}
