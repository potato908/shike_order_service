package com.hope.controller;

import com.hope.common.result.Result;
import com.hope.dto.BusinessStatusDTO;
import com.hope.dto.ShopDTO;
import com.hope.service.MerchantShopService;
import com.hope.vo.ShopVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant/shop")
public class MerchantShopController {

    private final MerchantShopService merchantShopService;

    /** 我的店铺（没有则 data 为 null） */
    @GetMapping
    public Result<ShopVO> myShop() {
        return Result.success(merchantShopService.getMyShop());
    }

    /** 首次开通店铺 */
    @PostMapping
    public Result<?> create(@Validated @RequestBody ShopDTO shopDTO) {
        merchantShopService.createShop(shopDTO);
        return Result.success("店铺开通成功");
    }

    /** 修改店铺资料 */
    @PutMapping
    public Result<?> update(@Validated @RequestBody ShopDTO shopDTO) {
        merchantShopService.updateShop(shopDTO);
        return Result.success("店铺信息已更新");
    }

    /** 切换营业状态 */
    @PutMapping("/business-status")
    public Result<?> businessStatus(@Validated @RequestBody BusinessStatusDTO dto) {
        merchantShopService.updateBusinessStatus(dto.getBusinessStatus());
        return Result.success();
    }
}