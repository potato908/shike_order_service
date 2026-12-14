package com.hope.controller;

import com.hope.common.result.Result;
import com.hope.common.util.SecurityUtil;
import com.hope.dto.CartAddDTO;
import com.hope.dto.CartUpdateDTO;
import com.hope.service.ShoppingCartService;
import com.hope.vo.CartVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
public class ShoppingCartController {

    @Resource
    private ShoppingCartService shoppingCartService;

    /**
     * 连通测试接口，正式上线务必删除此接口
     */
    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.success("ok");
    }

    /**
     * 添加购物车
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody @Valid CartAddDTO cartAddDTO) {
        // =========调试临时写死用户ID，上线注释下面一行，打开SecurityUtil=========
//        Long userId = 1L;
        Long userId = SecurityUtil.getUserId();
        shoppingCartService.add(userId, cartAddDTO);
        return Result.success();
    }

    /**
     * 查询购物车列表（按店铺分组）
     */
    @GetMapping("/list")
    public Result<CartVO> list() {
//        Long userId = 1L;
        Long userId = SecurityUtil.getUserId();
        CartVO cartVO = shoppingCartService.listCart(userId);
        return Result.success(cartVO);
    }

    /**
     * 修改购物车商品数量
     */
    @PutMapping("/num")
    public Result<?> updateNum(@RequestBody @Valid CartUpdateDTO dto) {
//        Long userId = 1L;
        Long userId = SecurityUtil.getUserId();
        shoppingCartService.updateNum(userId, dto);
        return Result.success();
    }

    /**
     * 删除单条购物车项
     */
    @DeleteMapping("/item/{id}")
    public Result<?> deleteItem(@PathVariable Long id) {
//        Long userId = 1L;
        Long userId = SecurityUtil.getUserId();
        shoppingCartService.removeItem(userId, id);
        return Result.success();
    }

    /**
     * 批量删除购物车项
     * @param ids 逗号分隔id字符串，例：1,2,3
     */
    @DeleteMapping("/batch")
    public Result<?> batchDelete(@RequestParam String ids) {
//        Long userId = 1L;
        Long userId = SecurityUtil.getUserId();
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
        shoppingCartService.removeBatch(userId, idList);
        return Result.success();
    }

    /**
     * 删除指定店铺下全部购物车商品
     */
    @DeleteMapping("/shop/{shopId}")
    public Result<?> deleteShopCart(@PathVariable Long shopId) {
//        Long userId = 1L;
        Long userId = SecurityUtil.getUserId();
        shoppingCartService.removeShopCart(userId, shopId);
        return Result.success();
    }

    /**
     * 清空当前用户全部购物车
     */
    @DeleteMapping("/all")
    public Result<?> clearAll() {
//        Long userId = 1L;
        Long userId = SecurityUtil.getUserId();
        shoppingCartService.clearAll(userId);
        return Result.success();
    }

    /**
     * 获取购物车商品总数量（角标数字）
     */
    @GetMapping("/count")
    public Result<Integer> getCount() {
//        Long userId = 1L;
        Long userId = SecurityUtil.getUserId();
        Integer count = shoppingCartService.getTotalCount(userId);
        return Result.success(count);
    }
}
