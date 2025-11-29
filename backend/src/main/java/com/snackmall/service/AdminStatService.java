package com.snackmall.service;

import com.snackmall.dto.DailySalesDTO;
import com.snackmall.entity.Product;
import com.snackmall.dto.UserGrowthDTO;

import java.util.List;

public interface AdminStatService {

    List<DailySalesDTO> dailySales(int days);

    List<Product> hotProducts(int limit);

    List<UserGrowthDTO> userGrowth(int days);
}
