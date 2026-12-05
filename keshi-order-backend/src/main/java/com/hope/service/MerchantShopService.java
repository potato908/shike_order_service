package com.hope.service;

import com.hope.dto.ShopDTO;
import com.hope.vo.ShopVO;

public interface MerchantShopService {

    /** 查询当前商家自己的店铺，没有返回 null */
    ShopVO getMyShop();

    /** 首次开通店铺 */
    void createShop(ShopDTO shopDTO);

    /** 修改店铺资料 */
    void updateShop(ShopDTO shopDTO);

    /** 切换营业状态 0/1 */
    void updateBusinessStatus(Integer businessStatus);
}