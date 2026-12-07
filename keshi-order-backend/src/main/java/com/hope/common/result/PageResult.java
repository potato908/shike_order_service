package com.hope.common.result;

import lombok.Data;

import java.util.List;

@Data
public class PageResult<T> {
    private List<T> records;
    private Integer total;     // 符合条件的数据总条数
}