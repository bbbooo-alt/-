package com.ecommerce.vo;

import com.ecommerce.entity.Cart;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class CartVO extends Cart {
    private String skuName;
    private String mainImage;
    private BigDecimal price;
    private BigDecimal totalPrice;
    private String productName;
}
