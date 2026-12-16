package com.hope.controller;

import com.hope.common.result.Result;
import com.hope.common.util.SecurityUtil;
import com.hope.dto.AddressDTO;
import com.hope.dto.AvatarDTO;
import com.hope.dto.NicknameDTO;
import com.hope.service.UserProfileService;
import com.hope.vo.UserAddressVO;
import com.hope.vo.UserProfileVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户端 - 个人中心（资料 + 收货地址）
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserProfileService userProfileService;

    /**
     * 我的资料
     */
    @GetMapping("/profile")
    public Result<UserProfileVO> profile() {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userProfileService.getProfile(userId));
    }

    /**
     * 修改昵称
     */
    @PutMapping("/profile/nickname")
    public Result<UserProfileVO> updateNickname(@RequestBody @Valid NicknameDTO dto) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userProfileService.updateNickname(userId, dto.getNickname()));
    }

    /**
     * 修改头像（选择预设头像或填写图片 URL）
     */
    @PutMapping("/profile/avatar")
    public Result<UserProfileVO> updateAvatar(@RequestBody @Valid AvatarDTO dto) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userProfileService.updateAvatar(userId, dto.getAvatar()));
    }

    /**
     * 上传自定义头像（multipart/form-data，表单字段名 file）
     */
    @PostMapping(value = "/profile/avatar/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<UserProfileVO> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userProfileService.uploadAvatar(userId, file));
    }

    /**
     * 收货地址列表（默认地址排在最前）
     */
    @GetMapping("/address/list")
    public Result<List<UserAddressVO>> addressList() {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userProfileService.listAddress(userId));
    }

    /**
     * 新增收货地址
     */
    @PostMapping("/address")
    public Result<UserAddressVO> addAddress(@RequestBody @Valid AddressDTO dto) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userProfileService.addAddress(userId, dto));
    }

    /**
     * 修改收货地址
     */
    @PutMapping("/address/{id}")
    public Result<UserAddressVO> updateAddress(@PathVariable Long id,
                                               @RequestBody @Valid AddressDTO dto) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userProfileService.updateAddress(userId, id, dto));
    }

    /**
     * 删除收货地址
     */
    @DeleteMapping("/address/{id}")
    public Result<?> deleteAddress(@PathVariable Long id) {
        Long userId = SecurityUtil.getUserId();
        userProfileService.deleteAddress(userId, id);
        return Result.success(null);
    }

    /**
     * 设为默认地址
     */
    @PutMapping("/address/{id}/default")
    public Result<?> setDefaultAddress(@PathVariable Long id) {
        Long userId = SecurityUtil.getUserId();
        userProfileService.setDefaultAddress(userId, id);
        return Result.success(null);
    }
}
