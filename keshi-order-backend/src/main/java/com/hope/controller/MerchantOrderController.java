package com.hope.controller;

import com.hope.common.result.PageResult;
import com.hope.common.result.Result;
import com.hope.dto.RefuseDTO;
import com.hope.service.MerchantOrderService;
import com.hope.vo.OrderDetailVO;
import com.hope.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant/order")
public class MerchantOrderController {

    private final MerchantOrderService orderService;

    @GetMapping("/list")
    public Result<PageResult<OrderListVO>> list(@RequestParam(required = false) Integer pageNum,
                                                @RequestParam(required = false) Integer pageSize,
                                                @RequestParam(required = false) Integer orderStatus,
                                                @RequestParam(required = false) String orderNo) {
        return Result.success(orderService.page(pageNum, pageSize, orderStatus, orderNo));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @PutMapping("/{id}/accept")
    public Result<?> accept(@PathVariable Long id) {
        orderService.accept(id);
        return Result.success("已接单");
    }

    @PutMapping("/{id}/reject")
    public Result<?> refuse(@PathVariable Long id, @Validated @RequestBody RefuseDTO dto) {
        orderService.refuse(id, dto.getRefuseReason());
        return Result.success("已拒单");
    }

    @PutMapping("/{id}/deliver")
    public Result<?> deliver(@PathVariable Long id) {
        orderService.deliver(id);
        return Result.success("已开始配送");
    }

    @PutMapping("/{id}/finish")
    public Result<?> finish(@PathVariable Long id) {
        orderService.finish(id);
        return Result.success("订单已完成");
    }
}