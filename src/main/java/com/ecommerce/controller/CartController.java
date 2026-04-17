package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.common.UserContext;
import com.ecommerce.dto.CartAddDTO;
import com.ecommerce.dto.CartUpdateDTO;
import com.ecommerce.service.CartService;
import com.ecommerce.vo.CartVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public Result<Void> addToCart(@Validated @RequestBody CartAddDTO dto) {
        cartService.addToCart(UserContext.getUserId(), dto);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateCart(@Validated @RequestBody CartUpdateDTO dto) {
        cartService.updateCart(UserContext.getUserId(), dto);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<Void> deleteCart(@RequestParam Long id) {
        cartService.deleteCart(UserContext.getUserId(), id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<CartVO>> getCartList() {
        return Result.success(cartService.getCartList(UserContext.getUserId()));
    }

    @PostMapping("/toggle")
    public Result<Void> toggleSelected(@RequestParam Long id) {
        cartService.toggleCartSelected(UserContext.getUserId(), id);
        return Result.success();
    }
}
