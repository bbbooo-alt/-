package com.ecommerce.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class LoginVO {
    private Long userId;
    private String username;
    private String nickname;
    private String token;
    private BigDecimal total;
}
