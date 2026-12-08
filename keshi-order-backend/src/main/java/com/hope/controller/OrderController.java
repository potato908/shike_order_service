package com.hope.controller;

import com.hope.common.result.Result;
import com.hope.common.util.SecurityUtil;
import com.hope.dto.OrderEvaluateDTO;
import com.hope.dto.OrderSubmitDTO;
import com.hope.service.UserOrderService;
import com.hope.vo.UserEvaluateVO;
import com.hope.vo.UserOrderVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端 - 我的订单
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Resource
    private UserOrderService userOrderService;

    /**
     * 订单预览：只算价，不扣库存、不生成订单
     */
    @PostMapping("/preview")
    public Result<UserOrderVO> preview(@RequestBody @Valid OrderSubmitDTO dto) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userOrderService.preview(userId, dto));
    }

    /**
     * 提交订单
     */
    @PostMapping("/submit")
    public Result<UserOrderVO> submit(@RequestBody @Valid OrderSubmitDTO dto) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userOrderService.submit(userId, dto));
    }

    /**
     * 支付订单
     */
    @PostMapping("/{id}/pay")
    public Result<UserOrderVO> pay(@PathVariable Long id) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userOrderService.pay(userId, id));
    }

    /**
     * 我的订单列表，status 可空（空=全部）
     */
    @GetMapping("/list")
    public Result<List<UserOrderVO>> list(@RequestParam(required = false) Integer status) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userOrderService.listMyOrders(userId, status));
    }

    /**
     * 订单详情
     */
    @GetMapping("/{id}")
    public Result<UserOrderVO> detail(@PathVariable Long id) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userOrderService.detail(userId, id));
    }

    /**
     * 取消订单（仅待商家接单可取消）
     */
    @PostMapping("/{id}/cancel")
    public Result<UserOrderVO> cancel(@PathVariable Long id) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userOrderService.cancel(userId, id));
    }

    /**
     * 评价订单（仅已完成、每单一次）
     */
    @PostMapping("/{id}/evaluate")
    public Result<UserEvaluateVO> evaluate(@PathVariable Long id,
                                           @RequestBody @Valid OrderEvaluateDTO dto) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userOrderService.evaluate(userId, id, dto));
    }

    /**
     * 查询该订单的评价
     */
    @GetMapping("/{id}/evaluate")
    public Result<UserEvaluateVO> getEvaluate(@PathVariable Long id) {
        Long userId = SecurityUtil.getUserId();
        return Result.success(userOrderService.getEvaluate(userId, id));
    }
}
