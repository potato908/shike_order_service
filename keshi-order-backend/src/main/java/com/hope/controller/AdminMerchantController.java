package com.hope.controller;

import com.hope.common.result.PageResult;
import com.hope.common.result.Result;
import com.hope.dto.MerchantAddDTO;
import com.hope.dto.MerchantStatusDTO;
import com.hope.dto.PageMerchantDTO;
import com.hope.mapper.UserMapper;
import com.hope.service.MerchantService;
import com.hope.vo.MerchantAddVO;
import com.hope.vo.MerchantVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/merchant")
@PreAuthorize("hasRole('ADMIN')")
public class AdminMerchantController {

    private final MerchantService merchantService;
    private final UserMapper userMapper;

    // 新增商家账号（同时分配店铺）
    @PostMapping("/add")
    public Result<?> addMerchant(@Validated @RequestBody MerchantAddDTO merchantAddDTO) {
        MerchantAddVO merchantAddVO = merchantService.createMerchant(merchantAddDTO);
        return Result.success(merchantAddVO);
    }

    /**
     * 获取商家列表的信息
     * @param pageMerchantDTO
     * @return 指定页的商家列表信息
     */
    @GetMapping("/page")
    public Result<PageResult<MerchantVO>> pageMerchant(PageMerchantDTO pageMerchantDTO) {
        PageResult<MerchantVO> pageResults = merchantService.pageMerchant(pageMerchantDTO);
        return Result.success(pageResults);
    }

    /**
     * 获取商家详情
     * @param userId
     * @return MerchantVO
     */
    @GetMapping("/{userId}")
    public Result<MerchantVO> getMerchantDetail(@PathVariable Long userId) {
        MerchantVO merchantVo = merchantService.getMerchantDetail(userId);
        return Result.success(merchantVo);
    }

    /**
     * 启用 / 禁用商家账号
     * @param merchantStatusDTO
     * @return
     */
    @PutMapping("/status")
    public Result<?> updateMerchantStatus(@Validated @RequestBody MerchantStatusDTO merchantStatusDTO) {
        merchantService.updateMerchantStatus(merchantStatusDTO.getUserId(), merchantStatusDTO.getStatus());
        return Result.success("状态更新成功");
    }
}
