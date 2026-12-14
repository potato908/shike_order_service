package com.hope.service;

import com.hope.common.result.PageResult;
import com.hope.dto.MerchantAddDTO;
import com.hope.dto.MerchantStatusDTO;
import com.hope.dto.PageMerchantDTO;
import com.hope.vo.MerchantAddVO;
import com.hope.vo.MerchantVO;

public interface MerchantService {

    /**
     * 获取商家的信息
     * @param userId
     * @return
     */
    MerchantVO getMerchantDetail(Long userId);

    /**
     * 新增商家账号
     * @param merchantAddDTO
     * @return MerchantVO
     */
    MerchantAddVO createMerchant(MerchantAddDTO merchantAddDTO);

    /**
     * 分页查询商家信息
     * @param pageMerchantDTO
     * @return PageResult
     */
    PageResult<MerchantVO> pageMerchant(PageMerchantDTO pageMerchantDTO);

    /**
     * 修改商家账号状态
     * @param userId
     * @param status
     */
    void updateMerchantStatus(Long userId, Integer status);
}
