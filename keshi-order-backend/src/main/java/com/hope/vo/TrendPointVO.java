package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TrendPointVO {
    private LocalDate date;
    private Integer orderCount;
    private BigDecimal turnover;
}