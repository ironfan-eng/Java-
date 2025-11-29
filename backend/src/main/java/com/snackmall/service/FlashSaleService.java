package com.snackmall.service;

import com.snackmall.dto.FlashSaleProductVO;

import java.util.List;

public interface FlashSaleService {
    
    /**
     * 获取当前进行中的秒杀商品列表
     */
    List<FlashSaleProductVO> getActiveFlashSales();
    
    /**
     * 购买秒杀商品（生成待付款订单）
     * @return 订单ID
     */
    Long buyFlashSaleProduct(Long userId, Long flashSaleId, Integer quantity);
}
