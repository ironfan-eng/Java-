package com.snackmall.service;

import com.snackmall.entity.Order;

import java.util.List;
import java.util.Map;

public interface AdminOrderService {

    List<Order> listAll(Integer status);

    Map<String, Object> detail(Long id);

    void ship(Long id);

    void approveRefund(Long id);

    void rejectRefund(Long id);
}
