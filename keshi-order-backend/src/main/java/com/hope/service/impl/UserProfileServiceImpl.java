package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SnowflakeUtil;
import com.hope.domain.User;
import com.hope.domain.UserAddress;
import com.hope.dto.AddressDTO;
import com.hope.mapper.UserAddressMapper;
import com.hope.mapper.UserProfileMapper;
import com.hope.service.UserProfileService;
import com.hope.vo.UserAddressVO;
import com.hope.vo.UserProfileVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    @Resource
    private UserProfileMapper userProfileMapper;

    @Resource
    private UserAddressMapper userAddressMapper;

    @Resource
    private SnowflakeUtil snowflakeUtil;

    @Override
    public UserProfileVO getProfile(Long userId) {
        return toProfileVO(requireUser(userId));
    }

    @Override
    public UserProfileVO updateNickname(Long userId, String nickname) {
        requireUser(userId);
        if (userProfileMapper.updateNickname(userId, nickname) <= 0) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "昵称修改失败");
        }
        return getProfile(userId);
    }

    @Override
    public UserProfileVO updateAvatar(Long userId, String avatar) {
        requireUser(userId);
        if (userProfileMapper.updateAvatar(userId, avatar) <= 0) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "头像修改失败");
        }
        return getProfile(userId);
    }

    @Override
    public List<UserAddressVO> listAddress(Long userId) {
        return userAddressMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAddressVO addAddress(Long userId, AddressDTO dto) {
        boolean firstAddress = userAddressMapper.countByUserId(userId) == 0;
        // 第一条地址自动设为默认
        int isDefault = firstAddress ? 1 : (dto.getIsDefault() != null && dto.getIsDefault() == 1 ? 1 : 0);
        if (isDefault == 1) {
            userAddressMapper.clearDefault(userId);
        }

        UserAddress address = new UserAddress();
        address.setId(snowflakeUtil.nextId());
        address.setUserId(userId);
        address.setReceiverName(dto.getReceiverName());
        address.setReceiverPhone(dto.getReceiverPhone());
        address.setAddressDetail(dto.getAddressDetail());
        address.setIsDefault(isDefault);
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());
        address.setIsDeleted(0);
        userAddressMapper.insert(address);

        return toAddressVO(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAddressVO updateAddress(Long userId, Long addressId, AddressDTO dto) {
        UserAddress exist = requireMyAddress(userId, addressId);

        int isDefault = dto.getIsDefault() != null && dto.getIsDefault() == 1 ? 1 : 0;
        if (exist.getIsDefault() != null && exist.getIsDefault() == 1 && isDefault == 0) {
            // 不允许取消唯一一条默认地址，保持默认，避免出现「没有默认地址」
            long otherDefault = userAddressMapper.selectByUserId(userId).stream()
                    .filter(a -> !a.getId().equals(addressId) && a.getIsDefault() != null && a.getIsDefault() == 1)
                    .count();
            if (otherDefault == 0) {
                isDefault = 1;
            }
        }
        if (isDefault == 1) {
            userAddressMapper.clearDefault(userId);
        }

        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setUserId(userId);
        address.setReceiverName(dto.getReceiverName());
        address.setReceiverPhone(dto.getReceiverPhone());
        address.setAddressDetail(dto.getAddressDetail());
        address.setIsDefault(isDefault);
        if (userAddressMapper.update(address) <= 0) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "地址修改失败");
        }

        return toAddressVO(userAddressMapper.selectById(addressId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long addressId) {
        UserAddress exist = requireMyAddress(userId, addressId);
        if (userAddressMapper.softDelete(addressId, userId) <= 0) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "地址删除失败");
        }
        // 删掉的是默认地址时，自动把最新的一条接为默认
        if (exist.getIsDefault() != null && exist.getIsDefault() == 1) {
            userAddressMapper.setFirstAsDefault(userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        requireMyAddress(userId, addressId);
        userAddressMapper.clearDefault(userId);
        userAddressMapper.setDefault(addressId, userId);
    }

    private User requireUser(Long userId) {
        User user = userProfileMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户不存在或已注销");
        }
        return user;
    }

    private UserAddress requireMyAddress(Long userId, Long addressId) {
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null || (address.getIsDeleted() != null && address.getIsDeleted() == 1)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "收货地址不存在");
        }
        if (!userId.equals(address.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权操作该地址");
        }
        return address;
    }

    private UserProfileVO toProfileVO(User user) {
        UserProfileVO vo = new UserProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(user.getPhone());
        return vo;
    }

    private UserAddressVO toAddressVO(UserAddress address) {
        UserAddressVO vo = new UserAddressVO();
        vo.setId(address.getId());
        vo.setReceiverName(address.getReceiverName());
        vo.setReceiverPhone(address.getReceiverPhone());
        vo.setAddressDetail(address.getAddressDetail());
        vo.setIsDefault(address.getIsDefault());
        vo.setCreateTime(address.getCreateTime());
        return vo;
    }
}
