package com.hope.service;

import com.hope.common.result.PageResult;
import com.hope.dto.UserPageDTO;
import com.hope.vo.UserAdminVO;
import jakarta.validation.constraints.NotNull;

public interface UserService {

    /**
     * 获取普通用户列表
     * @param userPageDTO
     * @return PageResult<UserAdminVO>
     */
    PageResult<UserAdminVO> adminUserPage(UserPageDTO userPageDTO);

    /**
     * 根据指定id获取普通用户的详细详细
     * @param userId
     * @return
     */
    UserAdminVO adminGetUserDetail(Long userId);

    /**
     * 更新普通用户的状态
     * @param userId
     * @param status
     */
    void adminUpdateUserStatus(Long userId, Integer status);
}
