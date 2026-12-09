package com.hope.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MerchantAddDTO {
    @NotBlank
    String username;        // 商家登录账号，全局唯一

    @NotBlank
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{6,12}$",
            message = "密码必须包含大小写字母和数字，长度6-12位")
    String password;        // 初始密码，明文传入，后端 BCrypt 加密

    String nickname;        // 商家昵称
    String phone;           // 联系电话
    String avatar;          // 头像

    @NotBlank
    String shopName;        // 店铺名称

    String shopAvatar;      // 店铺头像

    @NotNull
    @DecimalMin(value = "0", message = "起送价不能为负数")
    BigDecimal startDeliveryPrice;      // 起送价，DECIMAL (10,2)，≥0

    @NotNull
    @DecimalMin(value = "0", message = "配送费不能为负数")
    BigDecimal deliveryFee;         // 配送费，DECIMAL (10,2)，≥0

    String shopIntro;          // 店铺简介
}
