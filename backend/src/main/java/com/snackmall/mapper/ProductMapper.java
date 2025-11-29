package com.snackmall.mapper;

import com.snackmall.entity.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductMapper {

    Product findById(@Param("id") Long id);

    List<Product> findByCondition(@Param("categoryId") Long categoryId,
                                  @Param("keyword") String keyword,
                                  @Param("isOnSale") Integer isOnSale);

    List<Product> findAll();

    int insert(Product product);

    int update(Product product);

    int delete(@Param("id") Long id);

    int updateOnSale(@Param("id") Long id, @Param("isOnSale") Integer isOnSale);

    int decreaseStockAndIncreaseSales(@Param("id") Long id, @Param("quantity") Integer quantity);

    int increaseStockAndDecreaseSales(@Param("id") Long id, @Param("quantity") Integer quantity);

    java.util.List<Product> findHotProducts(@Param("limit") int limit);
}
