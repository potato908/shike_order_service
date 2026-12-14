package com.hope.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 收货地址新增 / 修改入参
 */
@Data
public class AddressDTO {

    @NotBlank(message = "请填写收货人")
    @Size(max = 30, message = "收货人不能超过 30 字")
    private String receiverName;

    @NotBlank(message = "请填写联系电话")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请填写正确的 11 位手机号")
    private String receiverPhone;

    @NotBlank(message = "请填写详细地址")
    @Size(max = 200, message = "详细地址不能超过 200 字")
    private String addressDetail;

    /** 是否默认地址：0否 1是 */
    private Integer isDefault;
}
