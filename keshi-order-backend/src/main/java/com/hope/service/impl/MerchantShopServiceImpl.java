package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SecurityUtil;
import com.hope.common.util.SnowflakeUtil;
import com.hope.domain.Shop;
import com.hope.dto.ShopDTO;
import com.hope.mapper.ShopMapper;
import com.hope.service.MerchantShopService;
import com.hope.vo.ShopVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MerchantShopServiceImpl implements MerchantShopService {

    private final ShopMapper shopMapper;
    private final SnowflakeUtil snowflakeUtil;

    @Override
    public ShopVO getMyShop() {
        Long merchantUserId = SecurityUtil.getUserId();
        Shop shop = shopMapper.selectByMerchantUserId(merchantUserId);
        if (shop == null) {
            return null;
        }
        ShopVO shopVO = new ShopVO();
        BeanUtils.copyProperties(shop, shopVO);
        return shopVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createShop(ShopDTO shopDTO) {
        Long merchantUserId = SecurityUtil.getUserId();
        if (shopMapper.selectByMerchantUserId(merchantUserId) != null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "你已经有店铺了，不能重复开通");
        }

        Shop shop = new Shop();
        shop.setId(snowflakeUtil.nextId());
        shop.setMerchantUserId(merchantUserId);
        shop.setShopName(shopDTO.getShopName());
        shop.setShopAvatar(shopDTO.getShopAvatar());
        shop.setStartDeliveryPrice(shopDTO.getStartDeliveryPrice());
        shop.setDeliveryFee(shopDTO.getDeliveryFee());
        shop.setShopIntro(shopDTO.getShopIntro());
        shop.setBusinessStatus(0);      // 新店默认打烊
        shop.setShopStatus(1);
        shop.setIsDeleted(0);
        shop.setCreateTime(LocalDateTime.now());
        shop.setUpdateTime(LocalDateTime.now());

        if (shopMapper.insertShop(shop) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "店铺创建失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateShop(ShopDTO shopDTO) {
        Long merchantUserId = SecurityUtil.getUserId();
        Shop exist = shopMapper.selectByMerchantUserId(merchantUserId);
        if (exist == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "店铺不存在，请先开通");
        }

        Shop shop = new Shop();
        shop.setId(exist.getId());
        shop.setMerchantUserId(merchantUserId);
        shop.setShopName(shopDTO.getShopName());
        shop.setShopAvatar(shopDTO.getShopAvatar());
        shop.setStartDeliveryPrice(shopDTO.getStartDeliveryPrice());
        shop.setDeliveryFee(shopDTO.getDeliveryFee());
        shop.setShopIntro(shopDTO.getShopIntro());
        shop.setUpdateTime(LocalDateTime.now());

        if (shopMapper.updateShop(shop) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "店铺修改失败");
        }
    }

    @Override
    public void updateBusinessStatus(Integer businessStatus) {
        Long merchantUserId = SecurityUtil.getUserId();
        Shop exist = shopMapper.selectByMerchantUserId(merchantUserId);
        if (exist == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "店铺不存在，请先开通");
        }
        if (exist.getShopStatus() != null && exist.getShopStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "店铺已被平台禁用，无法营业");
        }

        shopMapper.updateBusinessStatus(exist.getId(), businessStatus);
    }
}