package com.hope.dto;

import lombok.Data;

@Data
public class PageMerchantDTO {
    Integer pageNum;        // 页码
    Integer pageSize;       // 每页条数
    String username;        // 账号模糊查询
    String nickname;        // 昵称模糊查询
    String phone;           // 手机号模糊查询
    Integer status;         // 账号状态 0 禁用 1 正常
    Integer shopStatus;     // 店铺平台状态 0 禁用 1 正常
    Integer businessStatus;     // 营业状态 0 打烊 1 营业中
    Integer offset;     // 起始下标（后端使用）
}
