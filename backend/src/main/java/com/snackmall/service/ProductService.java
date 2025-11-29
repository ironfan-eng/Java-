package com.snackmall.service;

import com.snackmall.entity.Product;

import java.util.List;

public interface ProductService {

    List<Product> listForUser(Long categoryId, String keyword);

    Product getById(Long id);

    List<Product> listAll();

    void create(Product product);

    void update(Product product);

    void delete(Long id);

    void changeOnSale(Long id, boolean onSale);
}
