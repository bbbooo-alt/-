package com.ecommerce.vo;

import com.ecommerce.entity.ProductSku;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductSkuVO extends ProductSku {
    private String productName;
    private String mainImage;
}
