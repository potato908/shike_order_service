package com.hope.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    /** 总条数：故意用 Integer，避免被 Long→String 规则转成字符串 */
    private Integer total;
    private Integer pageNum;
    private Integer pageSize;
    private List<T> list;
}