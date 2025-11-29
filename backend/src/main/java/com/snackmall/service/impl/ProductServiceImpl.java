package com.snackmall.service.impl;

import com.snackmall.entity.Product;
import com.snackmall.mapper.ProductMapper;
import com.snackmall.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @Override
    public List<Product> listForUser(Long categoryId, String keyword) {
        return productMapper.findByCondition(categoryId, keyword, 1);
    }

    @Override
    public Product getById(Long id) {
        return productMapper.findById(id);
    }

    @Override
    public List<Product> listAll() {
        return productMapper.findAll();
    }

    @Override
    public void create(Product product) {
        if (product.getIsOnSale() == null) {
            product.setIsOnSale(1);
        }
        if (product.getSales() == null) {
            product.setSales(0);
        }
        productMapper.insert(product);
    }

    @Override
    public void update(Product product) {
        productMapper.update(product);
    }

    @Override
    public void delete(Long id) {
        productMapper.delete(id);
    }

    @Override
    public void changeOnSale(Long id, boolean onSale) {
        productMapper.updateOnSale(id, onSale ? 1 : 0);
    }
}
