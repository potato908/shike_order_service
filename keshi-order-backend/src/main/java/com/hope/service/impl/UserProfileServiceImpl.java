package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SnowflakeUtil;
import com.hope.config.FileUploadConfig;
import com.hope.domain.User;
import com.hope.domain.UserAddress;
import com.hope.dto.AddressDTO;
import com.hope.mapper.UserAddressMapper;
import com.hope.mapper.UserProfileMapper;
import com.hope.service.UserProfileService;
import com.hope.vo.UserAddressVO;
import com.hope.vo.UserProfileVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class UserProfileServiceImpl implements UserProfileService {

    /** 头像图片最大 2MB */
    private static final long MAX_AVATAR_SIZE = 2L * 1024 * 1024;

    /** 自定义头像的访问前缀，与 FileUploadConfig 中的映射保持一致 */
    private static final String AVATAR_URL_PREFIX = "/api/files/avatar/";

    @Resource
    private UserProfileMapper userProfileMapper;

    @Resource
    private UserAddressMapper userAddressMapper;

    @Resource
    private SnowflakeUtil snowflakeUtil;

    @Resource
    private FileUploadConfig fileUploadConfig;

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
        User user = requireUser(userId);
        if (userProfileMapper.updateAvatar(userId, avatar) <= 0) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "头像修改失败");
        }
        // 换成预设头像后，之前上传的图片文件不再使用，顺手清理
        deleteUploadedAvatarQuietly(user.getAvatar());
        return getProfile(userId);
    }

    @Override
    public UserProfileVO uploadAvatar(Long userId, MultipartFile file) {
        User user = requireUser(userId);
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "请选择要上传的头像图片");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "头像图片不能超过 2MB");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            log.warn("读取上传头像失败", e);
            throw new BusinessException(ResultCode.FAIL.getCode(), "头像图片读取失败，请重试");
        }

        // 只信任文件头，不信任客户端传来的文件名和 Content-Type
        String extension = detectImageExtension(content);
        if (extension == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "仅支持 JPG / PNG / GIF / WEBP 格式的图片");
        }

        String fileName = snowflakeUtil.nextId() + "." + extension;
        Path avatarDir = fileUploadConfig.getAvatarDir();
        Path target = avatarDir.resolve(fileName).normalize();
        if (!target.startsWith(avatarDir)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文件保存路径不合法");
        }

        try {
            Files.write(target, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException e) {
            log.error("保存头像文件失败：{}", target, e);
            throw new BusinessException(ResultCode.FAIL.getCode(), "头像图片保存失败，请重试");
        }

        String avatarUrl = AVATAR_URL_PREFIX + fileName;
        if (userProfileMapper.updateAvatar(userId, avatarUrl) <= 0) {
            deleteQuietly(target);
            throw new BusinessException(ResultCode.FAIL.getCode(), "头像修改失败");
        }

        deleteUploadedAvatarQuietly(user.getAvatar());
        return getProfile(userId);
    }

    /**
     * 通过文件头魔数识别图片格式，返回扩展名；不是受支持的图片返回 null
     */
    private String detectImageExtension(byte[] content) {
        if (content.length >= 3
                && (content[0] & 0xFF) == 0xFF
                && (content[1] & 0xFF) == 0xD8
                && (content[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (content.length >= 8
                && (content[0] & 0xFF) == 0x89
                && content[1] == 'P' && content[2] == 'N' && content[3] == 'G'
                && (content[4] & 0xFF) == 0x0D && (content[5] & 0xFF) == 0x0A
                && (content[6] & 0xFF) == 0x1A && (content[7] & 0xFF) == 0x0A) {
            return "png";
        }
        if (content.length >= 6
                && content[0] == 'G' && content[1] == 'I' && content[2] == 'F' && content[3] == '8'
                && (content[4] == '7' || content[4] == '9') && content[5] == 'a') {
            return "gif";
        }
        if (content.length >= 12
                && content[0] == 'R' && content[1] == 'I' && content[2] == 'F' && content[3] == 'F'
                && content[8] == 'W' && content[9] == 'E' && content[10] == 'B' && content[11] == 'P') {
            return "webp";
        }
        return null;
    }

    /**
     * 删除用户此前上传的头像文件（仅处理本系统上传的相对路径，预设头像不受影响）
     */
    private void deleteUploadedAvatarQuietly(String avatar) {
        if (avatar == null || !avatar.startsWith(AVATAR_URL_PREFIX)) {
            return;
        }
        String fileName = avatar.substring(AVATAR_URL_PREFIX.length());
        if (fileName.isEmpty() || fileName.contains("/") || fileName.contains("\\")) {
            return;
        }
        Path avatarDir = fileUploadConfig.getAvatarDir();
        Path old = avatarDir.resolve(fileName).normalize();
        if (!old.startsWith(avatarDir)) {
            return;
        }
        deleteQuietly(old);
    }

    private void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.warn("删除头像文件失败：{}", path, e);
        }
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
