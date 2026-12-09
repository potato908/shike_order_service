package com.hope.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserStatusDTO {
    @NotNull(message = "用户id不能为空")
    Long userId;      // 用户 ID

    @NotNull(message = "状态不能为空")
    Integer status;     // 0 禁用 1 正常
}
