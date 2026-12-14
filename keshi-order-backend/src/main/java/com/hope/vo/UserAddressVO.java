package com.hope.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收货地址
 */
@Data
public class UserAddressVO {

    private Long id;
    private String receiverName;
    private String receiverPhone;
    private String addressDetail;
    private Integer isDefault;
    private LocalDateTime createTime;
}
