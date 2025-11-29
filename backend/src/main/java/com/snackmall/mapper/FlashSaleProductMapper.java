package com.snackmall.mapper;

import com.snackmall.entity.FlashSaleProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FlashSaleProductMapper {
    
    List<FlashSaleProduct> findActiveFlashSales();
    
    List<FlashSaleProduct> findAll();
    
    FlashSaleProduct findById(Long id);
    
    FlashSaleProduct findByProductId(Long productId);
    
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    void insert(FlashSaleProduct flashSaleProduct);
    
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    void deleteById(Long id);
}
