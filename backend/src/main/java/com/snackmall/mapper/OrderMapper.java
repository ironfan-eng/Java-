package com.snackmall.mapper;

import com.snackmall.entity.Order;
import com.snackmall.dto.DailySalesDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper {

    int insert(Order order);

    Order findById(@Param("id") Long id);

    List<Order> findByUserId(@Param("userId") Long userId);

    List<Order> findAll(@Param("status") Integer status);

    int updateStatusAndPayType(@Param("id") Long id,
                               @Param("status") Integer status,
                               @Param("payType") Integer payType);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    java.util.List<DailySalesDTO> sumDailySales(@Param("days") int days);
}
