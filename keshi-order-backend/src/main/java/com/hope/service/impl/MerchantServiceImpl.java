package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.PageResult;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SnowflakeUtil;
import com.hope.domain.Shop;
import com.hope.domain.User;
import com.hope.domain.UserRole;
import com.hope.dto.MerchantAddDTO;
import com.hope.dto.PageMerchantDTO;
import com.hope.mapper.RoleMapper;
import com.hope.mapper.ShopMapper;
import com.hope.mapper.UserMapper;
import com.hope.mapper.UserRoleMapper;
import com.hope.service.MerchantService;
import com.hope.vo.MerchantAddVO;
import com.hope.vo.MerchantVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final UserMapper userMapper;
    private final ShopMapper shopMapper;
    private final RoleMapper roleMapper;
    private final SnowflakeUtil snowflakeUtil;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleMapper userRoleMapper;

    @Override
    public MerchantVO getMerchantDetail(Long userId) {
        MerchantVO vo = userMapper.getMerchantDetailById(userId);
        if (vo == null) {
            throw new BusinessException(
                    ResultCode.MERCHANT_NOT_EXIST.getCode(),
                    ResultCode.MERCHANT_NOT_EXIST.getMessage()
            );
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantAddVO createMerchant(MerchantAddDTO merchantAddDTO) {
        // 用户名查重
        int countOfUser = userMapper.countByUsername(merchantAddDTO.getUsername());
        if (countOfUser == 1) {
            throw new BusinessException(
                    ResultCode.USERNAME_EXISTS.getCode(),
                    ResultCode.USERNAME_EXISTS.getMessage()
            );
        }

        // 店铺名重复校验
        int countOfShop = shopMapper.countByShopName(merchantAddDTO.getShopName());
        if (countOfShop == 1) {
            throw new BusinessException(
                    ResultCode.SHOP_NAME_EXISTS.getCode(),
                    ResultCode.SHOP_NAME_EXISTS.getMessage()
            );
        }

        // 查 `sys_role` where role_code='MERCHANT' 拿 role_id，查不到 → "商家角色未初始化，请先执行初始化 SQL"
        Long roleId = roleMapper.selectRoleIdByCode("MERCHANT");
        if (roleId == null) {
            throw new BusinessException(
                    ResultCode.ROLE_NOT_INIT.getCode(),
                    ResultCode.ROLE_NOT_INIT.getMessage()
            );
        }

        // 组装 User 和 UserRole
        User user = new User();
        UserRole userRole = new UserRole();

        Long userRoleId = snowflakeUtil.nextId();
        long userId = snowflakeUtil.nextId();
        String passwordHash = passwordEncoder.encode(merchantAddDTO.getPassword());

        user.setId(userId);
        user.setUsername(merchantAddDTO.getUsername());
        user.setNickname(merchantAddDTO.getNickname());
        user.setPhone(merchantAddDTO.getPhone());
        user.setAvatar(merchantAddDTO.getAvatar());
        user.setPassword(passwordHash);
        user.setStatus(1);
        user.setIsDeleted(0);

        userRole.setId(userRoleId);
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);

        // 插入 sys_user
        int countOfInsertUser = userMapper.insertUser(user);

        // 插入 sys_user_role
        int countOfUserRole = userRoleMapper.insertUserRole(userRole);

        // 组装 Shop
        Shop shop = new Shop();
        long shopId = snowflakeUtil.nextId();

        shop.setId(shopId);
        shop.setMerchantUserId(userId);
        shop.setBusinessStatus(0);
        shop.setIsDeleted(0);
        shop.setShopStatus(1);
        shop.setShopName(merchantAddDTO.getShopName());
        shop.setStartDeliveryPrice(merchantAddDTO.getStartDeliveryPrice());
        shop.setDeliveryFee(merchantAddDTO.getDeliveryFee());

        // 插入 shop
        int countOfInsertShop = shopMapper.insertShop(shop);

        if (countOfInsertUser != 1 || countOfUserRole != 1 || countOfInsertShop != 1) {
            throw new BusinessException(
                    ResultCode.INTERNAL_SERVER_ERROR.getCode(),
                    ResultCode.INTERNAL_SERVER_ERROR.getMessage()
            );
        }

        return new MerchantAddVO(userId, shopId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageResult<MerchantVO> pageMerchant(PageMerchantDTO pageMerchantDTO) {
        // 获取所有符合要求的商家信息
        Integer pageNum = pageMerchantDTO.getPageNum();
        Integer pageSize = pageMerchantDTO.getPageSize();

        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;

        // 计算偏移量
        Integer offset = (pageNum - 1) * pageSize;
        pageMerchantDTO.setOffset(offset);
        pageMerchantDTO.setPageSize(pageSize);

        List<MerchantVO> merchantList = userMapper.selectMerchantPage(pageMerchantDTO);

        // 获取符合所有条件的商家数
        Integer countOfMerchant = userMapper.countMerchantPage(pageMerchantDTO);

        merchantList = merchantList == null ? new ArrayList<>() : merchantList;
        Integer total = (countOfMerchant == null ? 0 : countOfMerchant);

        // 封装 PageResult
        PageResult<MerchantVO> pageResult = new PageResult<>();
        pageResult.setRecords(merchantList);
        pageResult.setTotal(total);;


        return pageResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMerchantStatus(Long userId, Integer status) {
        // 校验状态的合法性
        if (!Arrays.asList(0, 1).contains(status)) {
            throw new BusinessException(
                    ResultCode.PARAM_ERROR.getCode(),
                    "status只能为0或1"
            );
        }

        // 校验用户是否存在
        User userById = userMapper.selectUserByIdNotDeleted(userId);
        if (userById == null) {
            throw new BusinessException(
                    ResultCode.USER_NOT_EXIST.getCode(),
                    ResultCode.USER_NOT_EXIST.getMessage()
            );
        }

        // 校验该用户是否是商家（拥有 MERCHANT 角色）
        List<String> roles = userRoleMapper.listRoleCodeByUserId(userId);
        roles = roles == null ? new ArrayList<>() : roles;
        if (!roles.contains("MERCHANT")) {
            throw new BusinessException(
                    ResultCode.PARAM_ERROR.getCode(),
                    "该用户不是商家"
            );
        }

        // 更新账号状态
        userMapper.updateUserStatusById(userId , status);

        // 禁用账号：同步关闭店铺
        if (status == 0) {
            shopMapper.closeShopByMerchantUserId(userId);
        }
        // 启用账号：同步恢复店铺平台状态
        if (status == 1) {
            Shop shop = shopMapper.selectByMerchantUserId(userId);
            if (shop != null) {
                shopMapper.updateShopStatus(shop.getId(), 1);
            }
        }
    }
}
