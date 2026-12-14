package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SnowflakeUtil;
import com.hope.domain.Dish;
import com.hope.domain.ShoppingCart;
import com.hope.dto.CartAddDTO;
import com.hope.dto.CartUpdateDTO;
import com.hope.mapper.DishMapper;
import com.hope.mapper.ShoppingCartMapper;
import com.hope.service.ShoppingCartService;
import com.hope.vo.CartItemVO;
import com.hope.vo.CartShopVO;
import com.hope.vo.CartVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Resource
    private ShoppingCartMapper shoppingCartMapper;

    @Resource
    private SnowflakeUtil snowflakeUtil;

    @Resource
    private DishMapper dishMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long userId, CartAddDTO dto) {
        Long dishId = dto.getDishId();
        Integer addNum = dto.getDishNum();
        if(addNum <= 0 || addNum>99){
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "数量必须1~99之间");
        }

        // 新增：查询菜品，拿到 shopId
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "菜品不存在");
        }
        Long shopId = dish.getShopId();

        ShoppingCart existCart = shoppingCartMapper.selectByUserAndDish(userId, dishId);
        if(existCart != null){
            int newNum = existCart.getDishNum() + addNum;
            if(newNum>99){
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "购物车该菜品最多99份");
            }
            int affect = shoppingCartMapper.updateNum(existCart.getId(),userId,newNum);
            if(affect <=0){
                throw new BusinessException(ResultCode.FAIL.getCode(), "修改购物车失败");
            }
        }else{
            ShoppingCart cart = new ShoppingCart();
            //雪花生成主键，不使用数据库自增
            cart.setId(snowflakeUtil.nextId());
            cart.setUserId(userId);
            //todo 调试临时写死shopId=1L，后续替换为调用DishMapper查询菜品获取shopId
//            cart.setShopId(1L);
            cart.setShopId(shopId);
            cart.setDishId(dishId);
            cart.setDishNum(addNum);
            // 补上时间
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            shoppingCartMapper.insert(cart);
        }
    }

    @Override
    public CartVO listCart(Long userId) {
        List<CartItemVO> rawList = shoppingCartMapper.selectCartByUserId(userId);
        CartVO cartVO = new CartVO();
        Map<Long, List<CartItemVO>> groupMap = new HashMap<>();
        for(CartItemVO item : rawList){
            groupMap.computeIfAbsent(item.getShopId(),k->new ArrayList<>()).add(item);
        }

        List<CartShopVO> shopVoList = new ArrayList<>();
        BigDecimal totalGoods = BigDecimal.ZERO;
        BigDecimal totalDelivery = BigDecimal.ZERO;

        for(Map.Entry<Long,List<CartItemVO>> entry : groupMap.entrySet()){
            CartShopVO shopVO = new CartShopVO();
            List<CartItemVO> itemList = entry.getValue();
            CartItemVO firstItem = itemList.get(0);
            shopVO.setShopId(firstItem.getShopId());
            shopVO.setShopName(firstItem.getDishName());
            shopVO.setShopAvatar(firstItem.getDishImg());

            BigDecimal shopGoodsAmount = BigDecimal.ZERO;
            for(CartItemVO item : itemList){
                BigDecimal sub = item.getPrice().multiply(new BigDecimal(item.getDishNum()));
                sub = sub.setScale(2,BigDecimal.ROUND_HALF_UP);
                item.setSubAmount(sub);
                item.setValid(true);
                item.setInvalidReason(null);
                shopGoodsAmount = shopGoodsAmount.add(sub);
            }
            shopGoodsAmount = shopGoodsAmount.setScale(2,BigDecimal.ROUND_HALF_UP);
            shopVO.setGoodsAmount(shopGoodsAmount);

            // todo：后续改为从shop表查询真实deliveryFee
            BigDecimal deliveryFee = new BigDecimal("3.00");
            deliveryFee = deliveryFee.setScale(2,BigDecimal.ROUND_HALF_UP);
            shopVO.setDeliveryFee(deliveryFee);

            BigDecimal shopPay = shopGoodsAmount.add(deliveryFee).setScale(2,BigDecimal.ROUND_HALF_UP);
            shopVO.setPayAmount(shopPay);
            shopVO.setItemList(itemList);
            shopVoList.add(shopVO);

            totalGoods = totalGoods.add(shopGoodsAmount);
            totalDelivery = totalDelivery.add(deliveryFee);
        }

        totalGoods = totalGoods.setScale(2,BigDecimal.ROUND_HALF_UP);
        totalDelivery = totalDelivery.setScale(2,BigDecimal.ROUND_HALF_UP);
        BigDecimal totalPay = totalGoods.add(totalDelivery).setScale(2,BigDecimal.ROUND_HALF_UP);

        cartVO.setShopList(shopVoList);
        cartVO.setTotalGoodsAmount(totalGoods);
        cartVO.setTotalDeliveryFee(totalDelivery);
        cartVO.setTotalPayAmount(totalPay);
        return cartVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNum(Long userId, CartUpdateDTO dto) {
        if(dto.getDishNum() <=0 || dto.getDishNum()>99){
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "数量范围1~99");
        }
        int rows = shoppingCartMapper.updateNum(dto.getId(),userId,dto.getDishNum());
        if(rows <= 0){
            throw new BusinessException(ResultCode.FAIL.getCode(), "修改失败，无权限或者记录不存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeItem(Long userId, Long cartId) {
        shoppingCartMapper.deleteByIdAndUserId(cartId,userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeBatch(Long userId, List<Long> ids) {
        shoppingCartMapper.deleteBatch(ids,userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeShopCart(Long userId, Long shopId) {
        shoppingCartMapper.deleteByShopId(shopId,userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearAll(Long userId) {
        shoppingCartMapper.deleteAllByUserId(userId);
    }

    @Override
    public Integer getTotalCount(Long userId) {
        return shoppingCartMapper.selectTotalCount(userId);
    }
}
