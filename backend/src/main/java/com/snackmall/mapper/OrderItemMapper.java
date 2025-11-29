package com.snackmall.mapper;

import com.snackmall.entity.OrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderItemMapper {

    int insert(OrderItem item);

    List<OrderItem> findByOrderId(@Param("orderId") Long orderId);
}
