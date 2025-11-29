package com.snackmall.mapper;

import com.snackmall.entity.IntegralExchangeOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IntegralExchangeOrderMapper {
    
    void insert(IntegralExchangeOrder order);
    
    List<IntegralExchangeOrder> findByUserId(Long userId);
    
    IntegralExchangeOrder findById(Long id);
    
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
