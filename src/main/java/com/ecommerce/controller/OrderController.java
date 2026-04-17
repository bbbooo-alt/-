package com.ecommerce.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.common.Result;
import com.ecommerce.common.UserContext;
import com.ecommerce.entity.OrderInfo;
import com.ecommerce.service.OrderService;
import com.ecommerce.vo.OrderConfirmVO;
import com.ecommerce.vo.OrderDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/confirm")
    public Result<OrderConfirmVO> confirmOrder() {
        return Result.success(orderService.confirmOrder(UserContext.getUserId()));
    }

    @PostMapping("/submit")
    public Result<OrderInfo> submitOrder() {
        return Result.success(orderService.submitOrder(UserContext.getUserId()));
    }

    @GetMapping("/list")
    public Result<IPage<OrderInfo>> getOrderList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(orderService.getOrderList(UserContext.getUserId(), pageNum, pageSize));
    }

    @GetMapping("/{orderNo}")
    public Result<OrderDetailVO> getOrderDetail(@PathVariable String orderNo) {
        return Result.success(orderService.getOrderDetail(UserContext.getUserId(), orderNo));
    }

    @PostMapping("/cancel")
    public Result<Void> cancelOrder(@RequestParam String orderNo) {
        orderService.cancelOrder(UserContext.getUserId(), orderNo);
        return Result.success();
    }
}
