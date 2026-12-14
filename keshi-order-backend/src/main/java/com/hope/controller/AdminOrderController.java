package com.hope.controller;

import com.hope.common.result.PageResult;
import com.hope.common.result.Result;
import com.hope.service.AdminOrderService;
import com.hope.vo.OrderDetailVO;
import com.hope.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端订单接口：查看全平台所有订单
 * SecurityConfig已配置：/api/admin/** 需要角色ADMIN
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/order")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    /**
     * 管理员订单分页列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param orderStatus 订单状态 1待接单 2已接单 3配送中 4已完成 5已取消，可为null
     * @param orderNo 订单号模糊检索，可为null
     */
    @GetMapping("/list")
    public Result<PageResult<OrderListVO>> list(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(required = false) String orderNo
    ){
        return Result.success(adminOrderService.page(pageNum, pageSize, orderStatus, orderNo));
    }

    /**
     * 管理员查询订单详情
     * @param id 订单id
     */
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id){
        return Result.success(adminOrderService.detail(id));
    }
}
