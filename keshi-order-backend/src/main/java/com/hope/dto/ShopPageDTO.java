package com.hope.dto;

import lombok.Data;

@Data
public class ShopPageDTO {
    Integer pageNum;        // 页码
    Integer pageSize;       // 一页的条数
    String shopName;        // 店铺名
    Integer shopStatus;     // 平台状态 0 禁用 1 正常
    Integer businessStatus; // 营业状态 0 打烊 1 营业中
    Integer offset;         // 起始下标（后端使用）
}
