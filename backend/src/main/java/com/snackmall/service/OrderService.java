package com.snackmall.service;

import com.snackmall.entity.Order;

import java.util.List;

public interface OrderService {

    Order createOrderFromCart(Long userId);

    void payOrder(Long userId, Long orderId, Integer payType);

    List<Order> listByUser(Long userId);

    Order getById(Long id);

     void requestRefund(Long userId, Long orderId);
}
