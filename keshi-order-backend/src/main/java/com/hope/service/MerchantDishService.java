package com.hope.service;

import com.hope.common.result.PageResult;
import com.hope.dto.DishDTO;
import com.hope.vo.DishVO;

public interface MerchantDishService {

    PageResult<DishVO> page(Integer pageNum, Integer pageSize, Long categoryId,
                            String keyword, Integer isSale);

    DishVO detail(Long id);

    void create(DishDTO dto);

    void update(Long id, DishDTO dto);

    void changeStatus(Long id, Integer isSale);

    void changeStock(Long id, Integer stock);

    void delete(Long id);
}