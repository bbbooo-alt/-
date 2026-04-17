package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.BusinessException;
import com.ecommerce.common.Constants;
import com.ecommerce.entity.*;
import com.ecommerce.mapper.*;
import com.ecommerce.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private OrderLogMapper orderLogMapper;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductSkuMapper productSkuMapper;

    public OrderConfirmVO confirmOrder(Long userId) {
        List<CartVO> selectedItems = cartService.getSelectedCartItems(userId);
        if (selectedItems == null || selectedItems.isEmpty()) {
            throw new BusinessException("No items selected in cart");
        }
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItemVO> items = new ArrayList<>();
        for (CartVO cartVO : selectedItems) {
            ProductSku sku = productService.getSkuById(cartVO.getSkuId());
            if (sku.getStock() < cartVO.getQuantity()) {
                throw new BusinessException("SKU " + sku.getSkuName() + " insufficient stock");
            }
            OrderItemVO item = new OrderItemVO();
            item.setSkuId(sku.getId());
            item.setSkuName(sku.getSkuName());
            item.setSkuPrice(sku.getPrice());
            item.setQuantity(cartVO.getQuantity());
            item.setTotalAmount(sku.getPrice().multiply(new BigDecimal(cartVO.getQuantity())));
            Product product = productService.getProductById(sku.getProductId());
            item.setMainImage(product.getMainImage());
            items.add(item);
            totalAmount = totalAmount.add(item.getTotalAmount());
        }
        OrderConfirmVO vo = new OrderConfirmVO();
        vo.setItems(items);
        vo.setTotalAmount(totalAmount);
        vo.setFreightAmount(BigDecimal.ZERO);
        vo.setPayAmount(totalAmount);
        return vo;
    }

    @Transactional
    public OrderInfo submitOrder(Long userId) {
        List<CartVO> selectedItems = cartService.getSelectedCartItems(userId);
        if (selectedItems == null || selectedItems.isEmpty()) {
            throw new BusinessException("No items selected in cart");
        }
        for (CartVO cartVO : selectedItems) {
            ProductSku sku = productService.getSkuById(cartVO.getSkuId());
            if (sku.getStock() < cartVO.getQuantity()) {
                throw new BusinessException("SKU " + sku.getSkuName() + " insufficient stock");
            }
            int updated = productService.deductStock(cartVO.getSkuId(), cartVO.getQuantity());
            if (updated == 0) {
                throw new BusinessException("SKU " + sku.getSkuName() + " stock deduction failed");
            }
        }
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartVO cartVO : selectedItems) {
            ProductSku sku = productService.getSkuById(cartVO.getSkuId());
            totalAmount = totalAmount.add(sku.getPrice().multiply(new BigDecimal(cartVO.getQuantity())));
        }
        String orderNo = generateOrderNo();
        OrderInfo order = new OrderInfo();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setStatus(Constants.ORDER_STATUS_PENDING);
        orderInfoMapper.insert(order);
        for (CartVO cartVO : selectedItems) {
            ProductSku sku = productService.getSkuById(cartVO.getSkuId());
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setSkuId(sku.getId());
            item.setSkuName(sku.getSkuName());
            item.setSkuPrice(sku.getPrice());
            item.setQuantity(cartVO.getQuantity());
            item.setTotalAmount(sku.getPrice().multiply(new BigDecimal(cartVO.getQuantity())));
            orderItemMapper.insert(item);
        }
        cartService.deleteSelectedCartItems(userId);
        saveOrderLog(order.getId(), order.getOrderNo(), "CREATE", null, Constants.ORDER_STATUS_PENDING, "Order created");
        return order;
    }

    public IPage<OrderInfo> getOrderList(Long userId, Integer pageNum, Integer pageSize) {
        Page<OrderInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getUserId, userId);
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        return orderInfoMapper.selectPage(page, wrapper);
    }

    public OrderDetailVO getOrderDetail(Long userId, String orderNo) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getOrderNo, orderNo).eq(OrderInfo::getUserId, userId);
        OrderInfo order = orderInfoMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException("Order not found");
        }
        OrderDetailVO detailVO = new OrderDetailVO();
        detailVO.setId(order.getId());
        detailVO.setOrderNo(order.getOrderNo());
        detailVO.setUserId(order.getUserId());
        detailVO.setTotalAmount(order.getTotalAmount());
        detailVO.setPayAmount(order.getPayAmount());
        detailVO.setFreightAmount(order.getFreightAmount());
        detailVO.setStatus(order.getStatus());
        detailVO.setPayTime(order.getPayTime());
        detailVO.setCreateTime(order.getCreateTime());
        detailVO.setUpdateTime(order.getUpdateTime());
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        List<OrderItemVO> itemVOs = new ArrayList<>();
        for (OrderItem item : items) {
            OrderItemVO itemVO = new OrderItemVO();
            itemVO.setId(item.getId());
            itemVO.setOrderId(item.getOrderId());
            itemVO.setSkuId(item.getSkuId());
            itemVO.setSkuName(item.getSkuName());
            itemVO.setSkuPrice(item.getSkuPrice());
            itemVO.setQuantity(item.getQuantity());
            itemVO.setTotalAmount(item.getTotalAmount());
            ProductSku sku = productSkuMapper.selectById(item.getSkuId());
            if (sku != null) {
                Product product = productService.getProductById(sku.getProductId());
                if (product != null) {
                    itemVO.setMainImage(product.getMainImage());
                }
            }
            itemVOs.add(itemVO);
        }
        detailVO.setItems(itemVOs);
        return detailVO;
    }

    @Transactional
    public void cancelOrder(Long userId, String orderNo) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getOrderNo, orderNo).eq(OrderInfo::getUserId, userId);
        OrderInfo order = orderInfoMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException("Order not found");
        }
        if (order.getStatus() != Constants.ORDER_STATUS_PENDING) {
            throw new BusinessException("Only pending orders can be cancelled");
        }
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        for (OrderItem item : items) {
            productService.restoreStock(item.getSkuId(), item.getQuantity());
        }
        LambdaUpdateWrapper<OrderInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OrderInfo::getId, order.getId())
                .set(OrderInfo::getStatus, Constants.ORDER_STATUS_CANCELLED);
        orderInfoMapper.update(null, updateWrapper);
        saveOrderLog(order.getId(), order.getOrderNo(), "CANCEL",
                Constants.ORDER_STATUS_PENDING, Constants.ORDER_STATUS_CANCELLED, "Order cancelled by user");
    }

    @Transactional
    public void autoCancelExpiredOrders() {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getStatus, Constants.ORDER_STATUS_PENDING)
                .le(OrderInfo::getCreateTime, LocalDateTime.now().minusMinutes(30));
        List<OrderInfo> orders = orderInfoMapper.selectList(wrapper);
        for (OrderInfo order : orders) {
            try {
                LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
                itemWrapper.eq(OrderItem::getOrderId, order.getId());
                List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
                for (OrderItem item : items) {
                    productService.restoreStock(item.getSkuId(), item.getQuantity());
                }
                LambdaUpdateWrapper<OrderInfo> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(OrderInfo::getId, order.getId())
                        .set(OrderInfo::getStatus, Constants.ORDER_STATUS_CANCELLED);
                orderInfoMapper.update(null, updateWrapper);
                saveOrderLog(order.getId(), order.getOrderNo(), "AUTO_CANCEL",
                        Constants.ORDER_STATUS_PENDING, Constants.ORDER_STATUS_CANCELLED, "Order cancelled due to timeout");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Transactional
    public void updateOrderStatus(String orderNo, Integer status) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getOrderNo, orderNo);
        OrderInfo order = orderInfoMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException("Order not found");
        }
        Integer oldStatus = order.getStatus();
        LambdaUpdateWrapper<OrderInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OrderInfo::getId, order.getId())
                .set(OrderInfo::getStatus, status);
        if (status == Constants.ORDER_STATUS_PAID) {
            updateWrapper.set(OrderInfo::getPayTime, LocalDateTime.now());
        }
        orderInfoMapper.update(null, updateWrapper);
        saveOrderLog(order.getId(), order.getOrderNo(), "UPDATE_STATUS", oldStatus, status, "Status updated");
    }

    private void saveOrderLog(Long orderId, String orderNo, String operateType,
                               Integer fromStatus, Integer toStatus, String remark) {
        OrderLog log = new OrderLog();
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setOperateType(operateType);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperateRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        orderLogMapper.insert(log);
    }

    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
