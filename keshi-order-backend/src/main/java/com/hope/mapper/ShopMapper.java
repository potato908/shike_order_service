package com.hope.mapper;

import com.hope.domain.Shop;
import com.hope.dto.ShopPageDTO;
import com.hope.vo.ShopAdminVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ShopMapper {

    // ==================== 商家端 ====================

    /** 按商家账号查店铺（一个商家一个店） */
    Shop selectByMerchantUserId(@Param("merchantUserId") Long merchantUserId);

    /** 新增店铺（商家端开通与管理员新增商家共用） */
    int insertShop(Shop shop);

    /** 只更新店铺资料，不碰营业状态和审核状态 */
    int updateShop(Shop shop);

    int updateBusinessStatus(@Param("id") Long id,
                             @Param("businessStatus") Integer businessStatus);

    // ==================== 管理员端 ====================

    /** 通过店铺名查找店铺是否存在 */
    int countByShopName(String shopName);

    /** 关闭商家的店铺 */
    void closeShopByMerchantUserId(Long userId);

    /** 获取店铺列表 */
    List<ShopAdminVO> selectAdminShopPage(ShopPageDTO dto);

    /** 获取满足条件的店铺数 */
    Integer countAdminShopPage(ShopPageDTO dto);

    /** 根据id获取管理员端的店铺信息 */
    ShopAdminVO selectAdminShopDetailById(Long shopId);

    /** 根据id查询店铺对象 */
    Shop selectShopById(Long shopId);

    /** 根据id修改店铺状态 */
    void updateShopStatus(Long shopId, Integer shopStatus);

    /** 根据id删除店铺（逻辑删除） */
    void updateShopIsDeleted(Long shopId);
}