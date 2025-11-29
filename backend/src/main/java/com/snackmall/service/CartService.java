package com.snackmall.service;

import com.snackmall.dto.CartItemVO;

import java.util.List;

public interface CartService {

    List<CartItemVO> listByUser(Long userId);

    void add(Long userId, Long productId, Integer quantity);

    void updateQuantity(Long userId, Long cartId, Integer quantity);

    void delete(Long userId, Long cartId);
}
