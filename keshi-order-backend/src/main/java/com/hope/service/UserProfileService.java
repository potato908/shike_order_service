package com.hope.service;

import com.hope.dto.AddressDTO;
import com.hope.vo.UserAddressVO;
import com.hope.vo.UserProfileVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 个人中心
 */
public interface UserProfileService {

    UserProfileVO getProfile(Long userId);

    UserProfileVO updateNickname(Long userId, String nickname);

    UserProfileVO updateAvatar(Long userId, String avatar);

    /**
     * 上传自定义头像，保存图片并更新用户头像
     */
    UserProfileVO uploadAvatar(Long userId, MultipartFile file);

    List<UserAddressVO> listAddress(Long userId);

    UserAddressVO addAddress(Long userId, AddressDTO dto);

    UserAddressVO updateAddress(Long userId, Long addressId, AddressDTO dto);

    void deleteAddress(Long userId, Long addressId);

    void setDefaultAddress(Long userId, Long addressId);
}
