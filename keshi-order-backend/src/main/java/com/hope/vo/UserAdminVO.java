package com.hope.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserAdminVO {
    Long id;        // 普通用户id
    String username;    // 普通用户账号
    String nickname;    // 用户昵称
    String phone;       // 手机号
    String avatar;      // 头像
    Integer status;     // 状态 0 禁用 1 正常
    LocalDateTime createTime;   // 创建时间
    LocalDateTime lastLoginTime;    // 最后成功登录时间
    Integer addressCount; // 收货地址数量
    Integer orderCount;   // 历史订单数量
}
