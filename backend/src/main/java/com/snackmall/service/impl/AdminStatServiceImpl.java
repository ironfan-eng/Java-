package com.snackmall.service.impl;

import com.snackmall.dto.DailySalesDTO;
import com.snackmall.dto.UserGrowthDTO;
import com.snackmall.entity.Product;
import com.snackmall.mapper.OrderMapper;
import com.snackmall.mapper.ProductMapper;
import com.snackmall.mapper.UserMapper;
import com.snackmall.service.AdminStatService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminStatServiceImpl implements AdminStatService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public AdminStatServiceImpl(OrderMapper orderMapper, ProductMapper productMapper, UserMapper userMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<DailySalesDTO> dailySales(int days) {
        return orderMapper.sumDailySales(days);
    }

    @Override
    public List<Product> hotProducts(int limit) {
        return productMapper.findHotProducts(limit);
    }

    @Override
    public List<UserGrowthDTO> userGrowth(int days) {
        return userMapper.sumUserGrowth(days);
    }
}
