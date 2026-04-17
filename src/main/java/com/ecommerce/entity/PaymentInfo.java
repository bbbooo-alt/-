package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_info")
public class PaymentInfo extends BaseEntity {
    private String orderNo;
    private String paymentNo;
    private String paymentType;
    private BigDecimal amount;
    private Integer payStatus;
    private LocalDateTime payTime;
}
