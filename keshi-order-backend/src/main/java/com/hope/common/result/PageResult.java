package com.hope.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
    private List<T> records;
    private Integer total;     // 符合条件的数据总条数
    private Integer pageNum;
    private Integer pageSize;
}