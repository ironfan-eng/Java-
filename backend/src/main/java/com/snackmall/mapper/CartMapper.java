package com.snackmall.mapper;

import com.snackmall.entity.Cart;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CartMapper {

    List<Cart> findByUserId(@Param("userId") Long userId);

    Cart findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    int insert(Cart cart);

    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    int delete(@Param("id") Long id);

    int deleteByUserId(@Param("userId") Long userId);
}
