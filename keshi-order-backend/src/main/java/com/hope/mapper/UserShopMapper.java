package com.hope.mapper;

import com.hope.domain.Shop;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户端下单需要读取店铺的起送价/配送费，ShopMapper 只按商家查询，
 * 这里补充按店铺ID取与批量取。
 */
@Mapper
public interface UserShopMapper {

    Shop selectById(@Param("id") Long id);

    List<Shop> selectByIds(@Param("ids") List<Long> ids);

    /** 用户端店铺列表：只查平台正常、未删除的店铺 */
    List<Shop> selectBrowseList(@Param("keyword") String keyword,
                                @Param("businessStatus") Integer businessStatus,
                                @Param("offset") int offset,
                                @Param("pageSize") int pageSize);

    /** 用户端店铺列表总数 */
    int countBrowseList(@Param("keyword") String keyword,
                        @Param("businessStatus") Integer businessStatus);
}
