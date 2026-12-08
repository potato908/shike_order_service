package com.hope.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShopStatusDTO {
    @NotNull(message = "店铺id不能为空")
    Long shopId;    // 店铺 ID

    @NotNull(message = "店铺状态不能为空")
    Integer shopStatus;     // 0 禁用 1 正常
}
