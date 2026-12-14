package com.hope.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DishDTO {

    @NotNull(message = "请选择菜品分类")
    private Long categoryId;

    @NotBlank(message = "菜品名称不能为空")
    @Size(max = 100, message = "菜品名称不能超过100字")
    private String dishName;

    @Size(max = 255, message = "图片地址过长")
    private String dishImg;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    @Digits(integer = 8, fraction = 2, message = "价格最多两位小数")
    private BigDecimal price;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;

    @Size(max = 500, message = "简介不能超过500字")
    private String dishDesc;

    /** 上下架：0下架 1上架，不传默认 1 */
    private Integer isSale;
}