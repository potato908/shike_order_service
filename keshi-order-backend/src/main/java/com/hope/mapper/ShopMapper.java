package com.hope.mapper;

import com.hope.domain.Shop;
import com.hope.dto.ShopPageDTO;
import com.hope.vo.ShopAdminVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ShopMapper {
    /**
     * 通过店铺名查找店铺是否存在
     * @param shopName
     * @return count
     */
    int countByShopName(String shopName);

    /** 按商家账号查店铺（一个商家一个店） */
    Shop selectByMerchantUserId(@Param("merchantUserId") Long merchantUserId);


    /**
     * 新增店铺
     * @param shop
     * @return count
     */
    int insertShop(Shop shop);

    /**
     * 根据id修改店铺的状态
     * @param userId
     */
    void closeShopByMerchantUserId(@Param("userId") Long userId);

    /**
     * 获取店铺列表
     * @param dto
     * @return List<ShopAdminVO>
     */
    List<ShopAdminVO> selectAdminShopPage(ShopPageDTO dto);

    /**
     * 获取满足条件的店铺数
     * @param dto
     * @return count
     */
    Integer countAdminShopPage(ShopPageDTO dto);

    /**
     * 根据id获取管理员端的店铺信息
     * @param shopId
     * @return
     */
    ShopAdminVO selectAdminShopDetailById(Long shopId);

    /**
     * 根据id查询店铺对象
     * @param shopId
     * @return
     */
    Shop selectShopById(Long shopId);

    /**
     * 根据id修改店铺状态
     * @param shopId
     * @param shopStatus
     */
    void updateShopStatus(@Param("shopId") Long shopId, @Param("shopStatus") Integer shopStatus);

    /**
     * 根据id删除店铺
     * @param shopId
     */
    void updateShopIsDeleted(@Param("shopId") Long shopId);

    /**
     * 修改店铺信息
     * @param shop
     * @return
     */
    int updateShop(Shop shop);


    int updateBusinessStatus(@Param("id") Long id,
                             @Param("businessStatus") Integer businessStatus);
}
