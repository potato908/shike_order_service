package com.hope.controller;

import com.hope.common.result.PageResult;
import com.hope.common.result.Result;
import com.hope.dto.UserPageDTO;
import com.hope.dto.UserStatusDTO;
import com.hope.service.UserService;
import com.hope.vo.UserAdminVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/user")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    // 获取普通用户列表
    @GetMapping("/page")
    public Result<PageResult<UserAdminVO>> adminUserPage(UserPageDTO userPageDTO) {
        PageResult<UserAdminVO> pageResult = userService.adminUserPage(userPageDTO);
        return Result.success(pageResult);
    }

    // 获取用户的详细信息
    @GetMapping("/{userId}")
    public Result<?> adminGetUserDetail(@PathVariable Long userId) {
        UserAdminVO userAdminVO = userService.adminGetUserDetail(userId);
        return Result.success(userAdminVO);
    }

    // 更新普通用户的状态
    @PutMapping("/status")
    public Result<?> adminUpdateUserStatus(@Validated @RequestBody UserStatusDTO userStatusDTO) {
        userService.adminUpdateUserStatus(userStatusDTO.getUserId(), userStatusDTO.getStatus());
        return Result.success("状态更新成功");
    }
}
