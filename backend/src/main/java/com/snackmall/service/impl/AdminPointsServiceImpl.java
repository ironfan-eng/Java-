package com.snackmall.service.impl;

import com.snackmall.entity.IntegralMallProduct;
import com.snackmall.mapper.IntegralMallProductMapper;
import com.snackmall.service.AdminPointsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminPointsServiceImpl implements AdminPointsService {

    private final IntegralMallProductMapper integralMallProductMapper;

    public AdminPointsServiceImpl(IntegralMallProductMapper integralMallProductMapper) {
        this.integralMallProductMapper = integralMallProductMapper;
    }

    @Override
    public List<IntegralMallProduct> getAllProducts() {
        return integralMallProductMapper.findAll();
    }

    @Override
    public void createProduct(IntegralMallProduct product) {
        integralMallProductMapper.insert(product);
    }

    @Override
    public void updateProduct(IntegralMallProduct product) {
        integralMallProductMapper.update(product);
    }

    @Override
    public void deleteProduct(Long id) {
        integralMallProductMapper.deleteById(id);
    }

    @Override
    public IntegralMallProduct getProductById(Long id) {
        return integralMallProductMapper.findById(id);
    }
}
