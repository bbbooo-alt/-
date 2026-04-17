package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ecommerce.common.BusinessException;
import com.ecommerce.common.Constants;
import com.ecommerce.dto.CartAddDTO;
import com.ecommerce.dto.CartUpdateDTO;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import com.ecommerce.mapper.CartMapper;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.mapper.ProductSkuMapper;
import com.ecommerce.vo.CartVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductSkuMapper productSkuMapper;

    @Autowired
    private ProductMapper productMapper;

    @Transactional
    public void addToCart(Long userId, CartAddDTO dto) {
        ProductSku sku = productSkuMapper.selectById(dto.getSkuId());
        if (sku == null || sku.getStatus() != Constants.SKU_STATUS_ON) {
            throw new BusinessException("SKU not available");
        }
        if (sku.getStock() < dto.getQuantity()) {
            throw new BusinessException("Insufficient stock");
        }
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getSkuId, dto.getSkuId());
        Cart existingCart = cartMapper.selectOne(wrapper);
        if (existingCart != null) {
            existingCart.setQuantity(existingCart.getQuantity() + dto.getQuantity());
            cartMapper.updateById(existingCart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setSkuId(dto.getSkuId());
            cart.setQuantity(dto.getQuantity());
            cart.setSelected(Constants.CART_SELECTED);
            cartMapper.insert(cart);
        }
    }

    @Transactional
    public void updateCart(Long userId, CartUpdateDTO dto) {
        Cart cart = cartMapper.selectById(dto.getId());
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("Cart item not found");
        }
        cart.setQuantity(dto.getQuantity());
        cartMapper.updateById(cart);
    }

    @Transactional
    public void deleteCart(Long userId, Long cartId) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("Cart item not found");
        }
        cartMapper.deleteById(cartId);
    }

    public List<CartVO> getCartList(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        List<Cart> carts = cartMapper.selectList(wrapper);
        List<CartVO> cartVOs = new ArrayList<>();
        for (Cart cart : carts) {
            cartVOs.add(buildCartVO(cart));
        }
        return cartVOs;
    }

    public List<CartVO> getSelectedCartItems(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getSelected, Constants.CART_SELECTED);
        List<Cart> carts = cartMapper.selectList(wrapper);
        List<CartVO> cartVOs = new ArrayList<>();
        for (Cart cart : carts) {
            cartVOs.add(buildCartVO(cart));
        }
        return cartVOs;
    }

    @Transactional
    public void deleteSelectedCartItems(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getSelected, Constants.CART_SELECTED);
        cartMapper.delete(wrapper);
    }

    @Transactional
    public void toggleCartSelected(Long userId, Long cartId) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("Cart item not found");
        }
        cart.setSelected(cart.getSelected() == Constants.CART_SELECTED ?
                Constants.CART_UNSELECTED : Constants.CART_SELECTED);
        cartMapper.updateById(cart);
    }

    private CartVO buildCartVO(Cart cart) {
        CartVO vo = new CartVO();
        vo.setId(cart.getId());
        vo.setUserId(cart.getUserId());
        vo.setSkuId(cart.getSkuId());
        vo.setQuantity(cart.getQuantity());
        vo.setSelected(cart.getSelected());
        ProductSku sku = productSkuMapper.selectById(cart.getSkuId());
        if (sku != null) {
            vo.setSkuName(sku.getSkuName());
            vo.setPrice(sku.getPrice());
            vo.setTotalPrice(sku.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            Product product = productMapper.selectById(sku.getProductId());
            if (product != null) {
                vo.setMainImage(product.getMainImage());
                vo.setProductName(product.getName());
            }
        }
        return vo;
    }
}
