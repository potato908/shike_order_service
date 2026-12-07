package com.hope.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {

    /**
     * 查询指定id店铺的订单数
     * @param shopId
     * @return
     */
    public long countOrderByShopId(Long shopId);
}
