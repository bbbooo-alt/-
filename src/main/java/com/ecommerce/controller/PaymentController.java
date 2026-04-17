package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.common.UserContext;
import com.ecommerce.entity.PaymentInfo;
import com.ecommerce.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create")
    public Result<PaymentInfo> createPayment(@RequestParam String orderNo) {
        return Result.success(paymentService.createPayment(UserContext.getUserId(), orderNo));
    }

    @PostMapping("/mockPay")
    public Result<PaymentInfo> mockPay(@RequestParam String orderNo) {
        return Result.success(paymentService.mockPay(UserContext.getUserId(), orderNo));
    }

    @GetMapping("/info")
    public Result<PaymentInfo> getPaymentInfo(@RequestParam String orderNo) {
        return Result.success(paymentService.getPaymentByOrderNo(orderNo));
    }
}
