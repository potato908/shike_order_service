package com.hope.service;

import com.hope.dto.AddressDTO;
import com.hope.vo.UserAddressVO;
import com.hope.vo.UserProfileVO;

import java.util.List;

/**
 * 个人中心
 */
public interface UserProfileService {

    UserProfileVO getProfile(Long userId);

    UserProfileVO updateNickname(Long userId, String nickname);

    UserProfileVO updateAvatar(Long userId, String avatar);

    List<UserAddressVO> listAddress(Long userId);

    UserAddressVO addAddress(Long userId, AddressDTO dto);

    UserAddressVO updateAddress(Long userId, Long addressId, AddressDTO dto);

    void deleteAddress(Long userId, Long addressId);

    void setDefaultAddress(Long userId, Long addressId);
}
