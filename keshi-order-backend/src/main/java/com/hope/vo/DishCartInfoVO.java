package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 加购时用到的菜品 + 店铺快照信息（只读，来自 Mapper 联表查询）
 */
@Data
public class DishCartInfoVO {

    /* ---------------- 菜品 ------------- */
    private Long dishId;
    private String dishName;
    private String dishImg;
    private BigDecimal price;
    private Integer stock;
    /** 是否上架：0下架 1上架 */
    private Integer isSale;
    /** 逻辑删除：0未删 1已删 */
    private Integer isDeleted;

    /* ---------------- 店铺 ------------- */
    private Long shopId;
    private String shopName;
    private String shopAvatar;
    /** 平台审核状态：0禁用 1正常 */
    private Integer shopStatus;
    /** 营业状态：0打烊 1营业中 */
    private Integer businessStatus;
}
