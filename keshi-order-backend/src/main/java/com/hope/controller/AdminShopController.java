package com.hope.controller;

import com.hope.common.result.PageResult;
import com.hope.common.result.Result;
import com.hope.dto.ShopPageDTO;
import com.hope.dto.ShopStatusDTO;
import com.hope.service.ShopService;
import com.hope.vo.ShopAdminVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/shop/")
@PreAuthorize("hasRole('ADMIN')")
public class AdminShopController {

    private final ShopService shopService;

    /**
     * 获取店铺列表
     * @param dto
     * @return PageResult<ShopAdminVO>>
     */
    @GetMapping("/page")
    public Result<PageResult<ShopAdminVO>> shopPage(ShopPageDTO dto) {
        PageResult<ShopAdminVO> pageResult =  shopService.adminShopPage(dto);
        return Result.success(pageResult);
    }

    /**
     * 获取店铺的详细信息
     * @return ShopAdminVO
     */
    @GetMapping("/{shopId}")
    public Result<ShopAdminVO> getShopDetail(@PathVariable Long shopId) {
        ShopAdminVO shopAdminVO = shopService.getAdminShopDetail(shopId);
        return Result.success(shopAdminVO);
    }

    /**
     * 更新店铺状态
     * @param shopStatusDTO
     * @return
     */
    @PutMapping("/status")
    public Result<?> updateShopStatus(@Validated @RequestBody ShopStatusDTO shopStatusDTO) {
        shopService.updateShopStatus(shopStatusDTO.getShopId(), shopStatusDTO.getShopStatus());
        return Result.success("店铺状态更新成功");
    }

    /**
     * 店铺删除
     * @param shopId
     * @return
     */
    @DeleteMapping("/{shopId}")
    public Result<?> deleteShop(@PathVariable Long shopId) {
        shopService.logicDeleteShop(shopId);
        return Result.success("店铺删除成功");
    }
}
