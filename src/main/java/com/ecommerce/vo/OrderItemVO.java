package com.ecommerce.vo;

import com.ecommerce.entity.OrderItem;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrderItemVO extends OrderItem {
    private String mainImage;
}
