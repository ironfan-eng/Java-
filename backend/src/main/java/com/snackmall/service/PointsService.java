package com.snackmall.service;

import com.snackmall.entity.IntegralExchangeOrder;
import com.snackmall.entity.IntegralMallProduct;
import com.snackmall.entity.UserIntegralLog;

import java.util.List;
import java.util.Map;

public interface PointsService {

    List<IntegralMallProduct> listMallProducts();

    void exchangeProduct(Long userId, Long productId);

    List<Map<String, Object>> topIntegralUsers(int limit);

    List<UserIntegralLog> logsByUser(Long userId);
    
    List<IntegralExchangeOrder> getExchangeOrders(Long userId);
}
