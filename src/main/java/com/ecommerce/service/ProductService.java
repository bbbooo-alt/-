package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.BusinessException;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.mapper.ProductSkuMapper;
import com.ecommerce.vo.ProductSkuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductSkuMapper productSkuMapper;

    public IPage<Product> getProductList(Integer pageNum, Integer pageSize, Long categoryId) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Product::getId);
        return productMapper.selectPage(page, wrapper);
    }

    public Product getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("Product not found or unavailable");
        }
        return product;
    }

    public List<ProductSkuVO> getSkuListByProductId(Long productId) {
        Product product = getProductById(productId);
        LambdaQueryWrapper<ProductSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductSku::getProductId, productId);
        wrapper.eq(ProductSku::getStatus, 1);
        List<ProductSku> skus = productSkuMapper.selectList(wrapper);
        List<ProductSkuVO> vos = new java.util.ArrayList<>();
        for (ProductSku sku : skus) {
            ProductSkuVO vo = new ProductSkuVO();
            vo.setId(sku.getId());
            vo.setProductId(sku.getProductId());
            vo.setSkuCode(sku.getSkuCode());
            vo.setSkuName(sku.getSkuName());
            vo.setPrice(sku.getPrice());
            vo.setStock(sku.getStock());
            vo.setStatus(sku.getStatus());
            vo.setProductName(product.getName());
            vo.setMainImage(product.getMainImage());
            vos.add(vo);
        }
        return vos;
    }

    public ProductSku getSkuById(Long skuId) {
        ProductSku sku = productSkuMapper.selectById(skuId);
        if (sku == null || sku.getStatus() != 1) {
            throw new BusinessException("SKU not found or unavailable");
        }
        return sku;
    }

    public boolean checkStock(Long skuId, Integer quantity) {
        ProductSku sku = getSkuById(skuId);
        return sku.getStock() >= quantity;
    }

    public int deductStock(Long skuId, Integer quantity) {
        LambdaUpdateWrapper<ProductSku> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ProductSku::getId, skuId)
                .ge(ProductSku::getStock, quantity)
                .setSql("stock = stock - " + quantity);
        return productSkuMapper.update(null, wrapper);
    }

    public void restoreStock(Long skuId, Integer quantity) {
        LambdaUpdateWrapper<ProductSku> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ProductSku::getId, skuId)
                .setSql("stock = stock + " + quantity);
        productSkuMapper.update(null, wrapper);
    }
}
