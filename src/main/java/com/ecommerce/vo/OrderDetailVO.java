package com.ecommerce.vo;

import com.ecommerce.entity.OrderInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrderDetailVO extends OrderInfo {
    private List<OrderItemVO> items;
}
