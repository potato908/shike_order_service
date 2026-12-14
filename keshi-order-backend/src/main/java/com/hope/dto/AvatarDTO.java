package com.hope.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改头像入参（头像为图片URL）
 */
@Data
public class AvatarDTO {

    @NotBlank(message = "头像地址不能为空")
    @Size(max = 255, message = "头像地址不能超过 255 字符")
    @Pattern(regexp = "^https?://.+", message = "请填写以 http/https 开头的图片地址")
    private String avatar;
}
