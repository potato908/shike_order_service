package com.hope.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 订单评价入参
 */
@Data
public class OrderEvaluateDTO {

    @NotNull(message = "请选择星级")
    @Min(value = 1, message = "星级最低 1 星")
    @Max(value = 5, message = "星级最高 5 星")
    private Integer starLevel;

    @Size(max = 500, message = "评价内容不能超过 500 字")
    private String evaluateContent;
}
