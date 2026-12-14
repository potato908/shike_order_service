package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartVO {
    private List<CartShopVO> shopList;
    private BigDecimal totalGoodsAmount;
    private BigDecimal totalDeliveryFee;
    private BigDecimal totalPayAmount;

    public Integer getShopCount(){
        if(shopList == null){
            return 0;
        }
        return shopList.size();
    }
}
