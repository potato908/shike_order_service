package com.hope.service;

import com.hope.dto.DishCategoryDTO;
import com.hope.vo.DishCategoryVO;

import java.util.List;

public interface MerchantDishCategoryService {

    List<DishCategoryVO> list();

    void create(DishCategoryDTO dto);

    void update(Long id, DishCategoryDTO dto);

    void delete(Long id);
}