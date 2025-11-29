package com.snackmall.service;

import com.snackmall.dto.FlashSaleProductVO;
import com.snackmall.entity.FlashSaleProduct;

import java.util.List;

public interface AdminFlashSaleService {
    
    /**
     * 获取所有秒杀商品（包括未开始、进行中、已结束）
     */
    List<FlashSaleProductVO> getAllFlashSales();
    
    /**
     * 创建秒杀商品
     */
    void createFlashSale(FlashSaleProduct flashSaleProduct);
    
    /**
     * 上架秒杀商品
     */
    void enableFlashSale(Long id);
    
    /**
     * 下架秒杀商品
     */
    void disableFlashSale(Long id);
    
    /**
     * 删除秒杀商品
     */
    void deleteFlashSale(Long id);
}
