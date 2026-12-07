package com.hope.dto;

import lombok.Data;

@Data
public class UserPageDTO {
    Integer pageNum;
    Integer pageSize;
    String username;    // 账号模糊
    String nickname;    // 昵称模糊
    String phone;       // 手机号模糊
    Integer status;     // 0 禁用 1 正常
}
