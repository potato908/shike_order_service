package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SnowflakeUtil;
import com.hope.domain.Dish;
import com.hope.domain.Order;
import com.hope.domain.OrderDetail;
import com.hope.domain.OrderEvaluate;
import com.hope.domain.Shop;
import com.hope.domain.UserAddress;
import com.hope.dto.OrderEvaluateDTO;
import com.hope.dto.OrderSubmitDTO;
import com.hope.mapper.UserShopMapper;
import com.hope.mapper.UserAddressMapper;
import com.hope.mapper.UserDishMapper;
import com.hope.mapper.UserOrderDetailMapper;
import com.hope.mapper.UserOrderEvaluateMapper;
import com.hope.mapper.UserOrderMapper;
import com.hope.mapper.ShoppingCartMapper;
import com.hope.service.UserOrderService;
import com.hope.vo.UserEvaluateVO;
import com.hope.vo.UserOrderItemVO;
import com.hope.vo.UserOrderVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class UserOrderServiceImpl implements UserOrderService {

    /** 订单状态：1待商家接单 2商家已接单 3配送中 4已完成 5已取消 */
    private static final int STATUS_WAIT_ACCEPT = 1;
    private static final int STATUS_FINISHED = 4;
    private static final int STATUS_CANCELED = 5;

    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Resource
    private UserOrderMapper userOrderMapper;

    @Resource
    private UserOrderDetailMapper userOrderDetailMapper;

    @Resource
    private UserOrderEvaluateMapper userOrderEvaluateMapper;

    @Resource
    private UserAddressMapper userAddressMapper;

    @Resource
    private UserDishMapper userDishMapper;

    @Resource
    private UserShopMapper userShopMapper;

    @Resource
    private ShoppingCartMapper shoppingCartMapper;

    @Resource
    private SnowflakeUtil snowflakeUtil;

    @Override
    public UserOrderVO preview(Long userId, OrderSubmitDTO dto) {
        CalcResult calc = calcOrder(userId, dto, true);
        UserOrderVO vo = new UserOrderVO();
        vo.setShopId(calc.shop.getId());
        vo.setShopName(calc.shop.getShopName());
        vo.setShopAvatar(calc.shop.getShopAvatar());
        vo.setTotalAmount(calc.totalAmount);
        vo.setDeliveryFee(calc.deliveryFee);
        vo.setPayAmount(calc.totalAmount.add(calc.deliveryFee));
        vo.setAddressId(calc.address.getId());
        vo.setReceiverName(calc.address.getReceiverName());
        vo.setReceiverPhone(calc.address.getReceiverPhone());
        vo.setAddressDetail(calc.address.getAddressDetail());
        vo.setRemark(dto.getRemark());
        vo.setItems(calc.items);
        vo.setTotalNum(calc.totalNum);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserOrderVO submit(Long userId, OrderSubmitDTO dto) {
        CalcResult calc = calcOrder(userId, dto, true);

        // 扣库存：条件更新失败说明库存已被别人抢走
        for (OrderSubmitDTO.Item item : dto.getItems()) {
            if (userDishMapper.deductStock(item.getDishId(), item.getDishNum()) <= 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                        "「" + calc.dishNameMap.get(item.getDishId()) + "」库存不足");
            }
        }

        BigDecimal deliveryFee = calc.deliveryFee;
        BigDecimal payAmount = calc.totalAmount.add(deliveryFee);

        Order order = new Order();
        order.setId(snowflakeUtil.nextId());
        order.setOrderNo(LocalDateTime.now().format(ORDER_NO_FORMAT)
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000)));
        order.setUserId(userId);
        order.setShopId(calc.shop.getId());
        order.setAddressId(calc.address.getId());
        order.setTotalAmount(calc.totalAmount);
        order.setDeliveryFee(deliveryFee);
        order.setPayAmount(payAmount);
        order.setPayStatus(0);
        order.setOrderStatus(STATUS_WAIT_ACCEPT);
        order.setRemark(dto.getRemark());
        order.setCreateTime(LocalDateTime.now());
        userOrderMapper.insertOrder(order);

        List<OrderDetail> details = calc.items.stream().map(item -> {
            OrderDetail detail = new OrderDetail();
            detail.setId(snowflakeUtil.nextId());
            detail.setOrderId(order.getId());
            detail.setDishId(item.getDishId());
            detail.setDishName(item.getDishName());
            detail.setDish_img(item.getDishImg());
            detail.setDish_price(item.getDishPrice());
            detail.setDishNum(item.getDishNum());
            detail.setSubAmount(item.getSubAmount());
            return detail;
        }).collect(Collectors.toList());
        userOrderDetailMapper.insertBatch(details);

        // 下单成功后清掉该店铺的购物车
        shoppingCartMapper.deleteByShopId(calc.shop.getId(), userId);

        return detail(userId, order.getId());
    }

    @Override
    public UserOrderVO pay(Long userId, Long orderId) {
        requireMyOrder(userId, orderId);
        if (userOrderMapper.pay(userId, orderId) <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该订单当前状态不可支付");
        }
        return detail(userId, orderId);
    }

    @Override
    public List<UserOrderVO> listMyOrders(Long userId, Integer orderStatus) {
        List<UserOrderVO> orders = userOrderMapper.selectMyOrders(userId, orderStatus);
        if (orders.isEmpty()) {
            return orders;
        }
        List<Long> orderIds = orders.stream().map(UserOrderVO::getId).collect(Collectors.toList());

        Map<Long, List<UserOrderItemVO>> itemMap = userOrderDetailMapper.selectByOrderIds(orderIds).stream()
                .collect(Collectors.groupingBy(UserOrderItemVO::getOrderId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, UserEvaluateVO> evaluateMap = userOrderEvaluateMapper.selectByOrderIds(orderIds).stream()
                .collect(Collectors.toMap(UserEvaluateVO::getOrderId, e -> e, (a, b) -> a));

        for (UserOrderVO order : orders) {
            List<UserOrderItemVO> items = itemMap.getOrDefault(order.getId(), Collections.emptyList());
            order.setItems(items);
            order.setTotalNum(items.stream().mapToInt(UserOrderItemVO::getDishNum).sum());
            order.setOrderStatusText(statusText(order.getOrderStatus()));
            UserEvaluateVO evaluate = evaluateMap.get(order.getId());
            order.setEvaluated(evaluate != null);
            order.setEvaluate(evaluate);
        }
        return orders;
    }

    @Override
    public UserOrderVO detail(Long userId, Long orderId) {
        UserOrderVO order = userOrderMapper.selectMyOrderDetail(userId, orderId);
        if (order == null) {
            requireMyOrder(userId, orderId);
            throw new BusinessException(ResultCode.FAIL.getCode(), "订单不存在");
        }
        List<UserOrderItemVO> items = userOrderDetailMapper.selectByOrderId(orderId);
        order.setItems(items);
        order.setTotalNum(items.stream().mapToInt(UserOrderItemVO::getDishNum).sum());
        order.setOrderStatusText(statusText(order.getOrderStatus()));
        UserEvaluateVO evaluate = userOrderEvaluateMapper.selectByOrderId(orderId);
        order.setEvaluated(evaluate != null);
        order.setEvaluate(evaluate);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserOrderVO cancel(Long userId, Long orderId) {
        UserOrderVO order = detail(userId, orderId);
        if (order.getOrderStatus() == null || order.getOrderStatus() != STATUS_WAIT_ACCEPT) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "当前订单状态不可取消，只有待商家接单的订单才能取消");
        }
        if (userOrderMapper.cancel(userId, orderId) <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "当前订单状态不可取消，只有待商家接单的订单才能取消");
        }
        // 取消订单回补库存
        for (UserOrderItemVO item : order.getItems()) {
            userDishMapper.restoreStock(item.getDishId(), item.getDishNum());
        }
        return detail(userId, orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserEvaluateVO evaluate(Long userId, Long orderId, OrderEvaluateDTO dto) {
        UserOrderVO order = detail(userId, orderId);
        if (order.getOrderStatus() == null || order.getOrderStatus() != STATUS_FINISHED) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "只有已完成的订单才能评价");
        }
        if (userOrderEvaluateMapper.selectByOrderId(orderId) != null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该订单已经评价过了");
        }

        OrderEvaluate evaluate = new OrderEvaluate();
        evaluate.setId(snowflakeUtil.nextId());
        evaluate.setOrderId(orderId);
        evaluate.setShopId(order.getShopId());
        evaluate.setUser_id(userId);
        evaluate.setStarLevel(dto.getStarLevel());
        evaluate.setEvaluateContent(dto.getEvaluateContent());
        evaluate.setCreateTime(LocalDateTime.now());
        userOrderEvaluateMapper.insert(evaluate);

        return userOrderEvaluateMapper.selectByOrderId(orderId);
    }

    @Override
    public UserEvaluateVO getEvaluate(Long userId, Long orderId) {
        requireMyOrder(userId, orderId);
        return userOrderEvaluateMapper.selectByOrderId(orderId);
    }

    /** 订单必须存在且属于当前用户，否则 403 */
    private void requireMyOrder(Long userId, Long orderId) {
        if (userOrderMapper.selectMyOrderDetail(userId, orderId) != null) {
            return;
        }
        Long owner = userOrderMapper.selectOrderOwner(orderId);
        if (owner != null) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权查看该订单");
        }
        throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "订单不存在");
    }

    /**
     * 统一算价逻辑。checkStock=true 时校验上架状态与库存（提交订单场景）。
     */
    private CalcResult calcOrder(Long userId, OrderSubmitDTO dto, boolean checkStock) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "请选择要下单的菜品");
        }

        CalcResult result = new CalcResult();

        List<Long> dishIds = dto.getItems().stream().map(OrderSubmitDTO.Item::getDishId)
                .distinct().collect(Collectors.toList());
        List<Dish> dishes = userDishMapper.selectByIds(dishIds);
        Map<Long, Dish> dishMap = dishes.stream().collect(Collectors.toMap(Dish::getId, d -> d, (a, b) -> a));

        List<UserOrderItemVO> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalNum = 0;

        for (OrderSubmitDTO.Item reqItem : dto.getItems()) {
            Dish dish = dishMap.get(reqItem.getDishId());
            if (dish == null) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "菜品不存在或已删除");
            }
            if (dish.getShopId() == null || !dish.getShopId().equals(dto.getShopId())) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                        "菜品「" + dish.getDishName() + "」不属于该店铺");
            }
            if (checkStock) {
                if (dish.getIs_sale() == null || dish.getIs_sale() != 1) {
                    throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                            "「" + dish.getDishName() + "」已下架");
                }
                if (dish.getStock() == null || dish.getStock() < reqItem.getDishNum()) {
                    throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                            "「" + dish.getDishName() + "」库存不足");
                }
            }

            UserOrderItemVO item = new UserOrderItemVO();
            item.setDishId(dish.getId());
            item.setDishName(dish.getDishName());
            item.setDishImg(dish.getDishImg());
            item.setDishPrice(dish.getPrice());
            item.setDishNum(reqItem.getDishNum());
            item.setSubAmount(dish.getPrice().multiply(BigDecimal.valueOf(reqItem.getDishNum())));
            items.add(item);

            totalAmount = totalAmount.add(item.getSubAmount());
            totalNum += reqItem.getDishNum();
            result.dishNameMap.put(dish.getId(), dish.getDishName());
        }

        Shop shop = userShopMapper.selectById(dto.getShopId());
        if (shop == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "店铺不存在");
        }
        if (shop.getBusinessStatus() != null && shop.getBusinessStatus() == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "店铺休息中，暂不接单");
        }

        BigDecimal deliveryFee = shop.getDeliveryFee() == null ? BigDecimal.ZERO : shop.getDeliveryFee();
        BigDecimal startPrice = shop.getStartDeliveryPrice() == null ? BigDecimal.ZERO : shop.getStartDeliveryPrice();
        if (totalAmount.compareTo(startPrice) < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "菜品金额未达到起送价 ¥" + startPrice.toPlainString());
        }

        UserAddress address = userAddressMapper.selectById(dto.getAddressId());
        if (address != null && (address.getIsDeleted() == null || address.getIsDeleted() == 0)
                && !userId.equals(address.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权使用该收货地址");
        }
        if (address == null || (address.getIsDeleted() != null && address.getIsDeleted() == 1)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "收货地址不存在");
        }

        result.shop = shop;
        result.address = address;
        result.items = items;
        result.totalAmount = totalAmount;
        result.deliveryFee = deliveryFee;
        result.totalNum = totalNum;
        return result;
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 1:
                return "待商家接单";
            case 2:
                return "商家已接单";
            case 3:
                return "配送中";
            case 4:
                return "已完成";
            case 5:
                return "已取消";
            default:
                return "未知状态";
        }
    }

    private static class CalcResult {
        Shop shop;
        UserAddress address;
        List<UserOrderItemVO> items;
        BigDecimal totalAmount;
        BigDecimal deliveryFee;
        int totalNum;
        Map<Long, String> dishNameMap = new HashMap<>();
    }
}
