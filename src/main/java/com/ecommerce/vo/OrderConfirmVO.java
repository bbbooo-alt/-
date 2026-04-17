package com.ecommerce.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderConfirmVO {
    private List<OrderItemVO> items;
    private BigDecimal totalAmount;
    private BigDecimal freightAmount;
    private BigDecimal payAmount;
}
