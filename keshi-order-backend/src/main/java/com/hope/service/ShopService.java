package com.hope.service;

import com.hope.common.result.PageResult;
import com.hope.dto.ShopPageDTO;
import com.hope.vo.ShopAdminVO;
import jakarta.validation.constraints.NotNull;

public interface ShopService {

    /**
     * 获取店铺列表
     * @param dto
     * @return PageResult<ShopAdminVO>
     */
    PageResult<ShopAdminVO> adminShopPage(ShopPageDTO dto);

    /**
     * 根据id获取店铺的详细信息
     * @param shopId
     * @return
     */
    ShopAdminVO getAdminShopDetail(Long shopId);

    /**
     * 根据id更新店铺状态
     * @param shopId
     * @param shopStatus
     */
    void updateShopStatus(Long shopId, Integer shopStatus);

    /**
     * 根据id删除店铺（逻辑）
     * @param shopId
     */
    void logicDeleteShop(Long shopId);
}
