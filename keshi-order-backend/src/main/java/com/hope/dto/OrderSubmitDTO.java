package com.hope.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 提交订单入参（预览复用同一结构）
 */
@Data
public class OrderSubmitDTO {

    @NotNull(message = "请选择店铺")
    private Long shopId;

    @NotNull(message = "请选择收货地址")
    private Long addressId;

    /** 下单备注，选填 */
    private String remark;

    @NotEmpty(message = "请选择要下单的菜品")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {
        @NotNull(message = "菜品id不能为空")
        private Long dishId;

        @NotNull(message = "菜品数量不能为空")
        @Min(value = 1, message = "菜品数量至少为 1")
        private Integer dishNum;
    }
}
