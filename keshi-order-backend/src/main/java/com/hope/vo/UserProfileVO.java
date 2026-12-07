package com.hope.vo;

import lombok.Data;

/**
 * 个人中心 - 用户资料
 */
@Data
public class UserProfileVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
}
