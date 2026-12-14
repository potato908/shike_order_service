package com.hope.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class CartAddDTO {
    @NotNull(message = "菜品id不能为空")
    private Long dishId;

    @NotNull(message = "选购数量不能为空")
    private Integer dishNum;
}
