package com.hope.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果
 * 字段名沿用管理员端约定：records / total
 * 补充 pageNum / pageSize，供商家端、用户端分页器使用
 * 构造顺序：records, total, pageNum, pageSize
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private List<T> records;
    private Integer total;     // 符合条件的数据总条数
    private Integer pageNum;
    private Integer pageSize;
}