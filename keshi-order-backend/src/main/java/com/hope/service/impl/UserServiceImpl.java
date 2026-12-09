package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.PageResult;
import com.hope.common.result.ResultCode;
import com.hope.domain.User;
import com.hope.dto.UserPageDTO;
import com.hope.mapper.UserMapper;
import com.hope.service.UserService;
import com.hope.vo.UserAdminVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public PageResult<UserAdminVO> adminUserPage(UserPageDTO userPageDTO) {
        // 计算起始下标
        Integer pageNum = userPageDTO.getPageNum();
        Integer pageSize = userPageDTO.getPageSize();

        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;

        userPageDTO.setPageSize(pageSize);

        Integer offset = (pageNum - 1) * pageSize;

        // 获取用户列表
        List<UserAdminVO> records =  userMapper.selectAdminUserPage(userPageDTO, offset);

        // 获取符合要求的总用户数
        Integer total = userMapper.countAdminUserPage(userPageDTO);

        // 封装 PageResult
        PageResult<UserAdminVO> pageResult = new PageResult<>();
        pageResult.setRecords(records);
        pageResult.setTotal(total);
        pageResult.setPageNum(pageNum);
        pageResult.setPageSize(pageSize);

        return pageResult;
    }

    @Override
    public UserAdminVO adminGetUserDetail(Long userId) {
        // 校验用户存在、是普通用户（USER角色）、未逻辑删除
        // 查询用户基础信息 + 统计收货地址数量、订单数量
        UserAdminVO userAdminVO = userMapper.selectAdminUserDetailById(userId);
        if (userAdminVO == null) {
            throw new BusinessException(
                    ResultCode.USER_NOT_EXIST.getCode(),
                    ResultCode.USER_NOT_EXIST.getMessage()
            );
        }
        return userAdminVO;
    }

    @Override
    public void adminUpdateUserStatus(Long userId, Integer status) {
        // 校验status的合法性
        if (!Arrays.asList(0, 1).contains(status)) {
            throw new BusinessException(
                    ResultCode.PARAM_ERROR.getCode(),
                    "状态参数不对"
            );
        }

        // 校验用户是否存在
        UserAdminVO userAdminVO = userMapper.selectAdminUserDetailById(userId);
        if (userAdminVO == null) {
            throw new BusinessException(
                    ResultCode.USER_NOT_EXIST.getCode(),
                    ResultCode.USER_NOT_EXIST.getMessage()
            );
        }

        // 更新用户状态
        userMapper.updateUserStatusByAdmin(userId, status);
    }
}
