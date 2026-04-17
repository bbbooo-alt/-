package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.common.BusinessException;
import com.ecommerce.common.Constants;
import com.ecommerce.entity.OrderInfo;
import com.ecommerce.entity.PaymentInfo;
import com.ecommerce.mapper.OrderInfoMapper;
import com.ecommerce.mapper.PaymentInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentInfoMapper paymentInfoMapper;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private OrderService orderService;

    @Transactional
    public PaymentInfo createPayment(Long userId, String orderNo) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getUserId, userId)
                .eq(OrderInfo::getStatus, Constants.ORDER_STATUS_PENDING);
        OrderInfo order = orderInfoMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException("Order not found or not in pending status");
        }
        LambdaQueryWrapper<PaymentInfo> paymentWrapper = new LambdaQueryWrapper<>();
        paymentWrapper.eq(PaymentInfo::getOrderNo, orderNo);
        PaymentInfo existingPayment = paymentInfoMapper.selectOne(paymentWrapper);
        if (existingPayment != null && existingPayment.getPayStatus() == Constants.PAYMENT_STATUS_PAID) {
            throw new BusinessException("Order already paid");
        }
        if (existingPayment != null) {
            return existingPayment;
        }
        PaymentInfo payment = new PaymentInfo();
        payment.setOrderNo(orderNo);
        payment.setPaymentNo(generatePaymentNo());
        payment.setPaymentType("MOCK");
        payment.setAmount(order.getPayAmount());
        payment.setPayStatus(Constants.PAYMENT_STATUS_UNPAID);
        paymentInfoMapper.insert(payment);
        return payment;
    }

    @Transactional
    public PaymentInfo mockPay(Long userId, String orderNo) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getUserId, userId)
                .eq(OrderInfo::getStatus, Constants.ORDER_STATUS_PENDING);
        OrderInfo order = orderInfoMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException("Order not found or not in pending status");
        }
        LambdaQueryWrapper<PaymentInfo> paymentWrapper = new LambdaQueryWrapper<>();
        paymentWrapper.eq(PaymentInfo::getOrderNo, orderNo);
        PaymentInfo payment = paymentInfoMapper.selectOne(paymentWrapper);
        if (payment == null) {
            throw new BusinessException("Payment record not found");
        }
        if (payment.getPayStatus() == Constants.PAYMENT_STATUS_PAID) {
            throw new BusinessException("Order already paid");
        }
        payment.setPayStatus(Constants.PAYMENT_STATUS_PAID);
        payment.setPayTime(LocalDateTime.now());
        paymentInfoMapper.updateById(payment);
        orderService.updateOrderStatus(orderNo, Constants.ORDER_STATUS_PAID);
        return payment;
    }

    public PaymentInfo getPaymentByOrderNo(String orderNo) {
        LambdaQueryWrapper<PaymentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentInfo::getOrderNo, orderNo);
        return paymentInfoMapper.selectOne(wrapper);
    }

    private String generatePaymentNo() {
        return "PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
