package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户端 - 菜品浏览 VO（只返回已上架、未删除的菜品）
 */
@Data
public class DishBrowseVO {

    private Long id;
    private Long shopId;
    private Long categoryId;
    private String categoryName;
    private String dishName;
    private String dishImg;
    private BigDecimal price;
    private Integer stock;
    private String dishDesc;
    /** 0下架 1上架（用户端只会返回 1） */
    private Integer isSale;
}
