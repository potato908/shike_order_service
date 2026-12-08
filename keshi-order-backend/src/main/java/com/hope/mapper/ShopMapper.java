package com.hope.mapper;

import com.hope.domain.Shop;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShopMapper {


    int insertShop(Shop shop);


}