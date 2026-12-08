package com.hope.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RefuseDTO {

    @NotBlank(message = "拒单原因不能为空")
    @Size(max = 255, message = "拒单原因不能超过255字")
    private String refuseReason;
}