package com.hope.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopDTO {

    @NotBlank(message = "店铺名称不能为空")
    @Size(max = 100, message = "店铺名称不能超过100字")
    private String shopName;

    private String shopAvatar;

    @NotNull(message = "起送价不能为空")
    @DecimalMin(value = "0", message = "起送价不能为负")
    @Digits(integer = 8, fraction = 2, message = "起送价格式不正确")
    private BigDecimal startDeliveryPrice;

    @NotNull(message = "配送费不能为空")
    @DecimalMin(value = "0", message = "配送费不能为负")
    @Digits(integer = 8, fraction = 2, message = "配送费格式不正确")
    private BigDecimal deliveryFee;

    @Size(max = 500, message = "店铺简介不能超过500字")
    private String shopIntro;
}