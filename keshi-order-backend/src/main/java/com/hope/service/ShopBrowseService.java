package com.hope.service;

import com.hope.common.result.PageResult;
import com.hope.vo.ShopBrowseVO;

/**
 * 用户端 - 店铺浏览
 */
public interface ShopBrowseService {

    /**
     * 店铺列表（仅平台正常状态的店铺）
     *
     * @param pageNum        页码
     * @param pageSize       每页条数
     * @param keyword        店铺名称关键字，可空
     * @param businessStatus 营业状态 0打烊 1营业中，可空（空=全部）
     */
    PageResult<ShopBrowseVO> list(Integer pageNum, Integer pageSize,
                                  String keyword, Integer businessStatus);

    /**
     * 店铺详情（店铺介绍、营业状态等）
     */
    ShopBrowseVO detail(Long shopId);
}
