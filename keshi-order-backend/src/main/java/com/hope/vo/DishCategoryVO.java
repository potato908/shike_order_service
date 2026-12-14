package com.hope.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DishCategoryVO {
    private Long id;
    private String categoryName;
    private Integer sort;
    /** 该分类下的菜品数量 */
    private Integer dishCount;
    private LocalDateTime createTime;
}