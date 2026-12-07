package com.hope.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MerchantStatusDTO {
    @NotNull(message = "userId不能为空")
    Long userId;

    @NotNull(message = "status不能为空")
    Integer status;
}
