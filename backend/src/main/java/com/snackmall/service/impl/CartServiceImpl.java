package com.snackmall.service.impl;

import com.snackmall.dto.CartItemVO;
import com.snackmall.entity.Cart;
import com.snackmall.entity.Product;
import com.snackmall.mapper.CartMapper;
import com.snackmall.mapper.ProductMapper;
import com.snackmall.service.CartService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    public CartServiceImpl(CartMapper cartMapper, ProductMapper productMapper) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
    }

    @Override
    public List<CartItemVO> listByUser(Long userId) {
        List<Cart> carts = cartMapper.findByUserId(userId);
        List<CartItemVO> list = new ArrayList<>();
        for (Cart c : carts) {
            Product p = productMapper.findById(c.getProductId());
            if (p == null) {
                continue;
            }
            CartItemVO vo = new CartItemVO();
            vo.setId(c.getId());
            vo.setProductId(p.getId());
            vo.setProductName(p.getName());
            vo.setImageUrl(p.getImageUrl());
            vo.setPrice(p.getPrice());
            vo.setQuantity(c.getQuantity());
            vo.setStock(p.getStock());
            list.add(vo);
        }
        return list;
    }

    @Override
    public void add(Long userId, Long productId, Integer quantity) {
        Cart exist = cartMapper.findByUserIdAndProductId(userId, productId);
        if (exist != null) {
            int newQty = exist.getQuantity() + quantity;
            cartMapper.updateQuantity(exist.getId(), newQty);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cart.setAddTime(LocalDateTime.now());
            cartMapper.insert(cart);
        }
    }

    @Override
    public void updateQuantity(Long userId, Long cartId, Integer quantity) {
        List<Cart> carts = cartMapper.findByUserId(userId);
        boolean owned = false;
        for (Cart c : carts) {
            if (c.getId().equals(cartId)) {
                owned = true;
                break;
            }
        }
        if (!owned) {
            throw new IllegalArgumentException("无权修改该购物车项");
        }
        cartMapper.updateQuantity(cartId, quantity);
    }

    @Override
    public void delete(Long userId, Long cartId) {
        List<Cart> carts = cartMapper.findByUserId(userId);
        boolean owned = false;
        for (Cart c : carts) {
            if (c.getId().equals(cartId)) {
                owned = true;
                break;
            }
        }
        if (!owned) {
            throw new IllegalArgumentException("无权删除该购物车项");
        }
        cartMapper.delete(cartId);
    }
}
