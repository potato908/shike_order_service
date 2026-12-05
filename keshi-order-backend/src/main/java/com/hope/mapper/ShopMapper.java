package com.hope.mapper;

import com.hope.domain.Shop;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ShopMapper {

    /** 按商家账号查店铺（一个商家一个店） */
    Shop selectByMerchantUserId(@Param("merchantUserId") Long merchantUserId);

    int insertShop(Shop shop);

    /** 只更新店铺资料，不碰营业状态和审核状态 */
    int updateShop(Shop shop);

    int updateBusinessStatus(@Param("id") Long id,
                             @Param("businessStatus") Integer businessStatus);
}