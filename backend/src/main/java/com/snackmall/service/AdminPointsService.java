package com.snackmall.service;

import com.snackmall.entity.IntegralMallProduct;

import java.util.List;

public interface AdminPointsService {
    
    /**
     * 获取所有积分商品
     */
    List<IntegralMallProduct> getAllProducts();
    
    /**
     * 创建积分商品
     */
    void createProduct(IntegralMallProduct product);
    
    /**
     * 更新积分商品
     */
    void updateProduct(IntegralMallProduct product);
    
    /**
     * 删除积分商品
     */
    void deleteProduct(Long id);
    
    /**
     * 根据ID获取积分商品
     */
    IntegralMallProduct getProductById(Long id);
}
