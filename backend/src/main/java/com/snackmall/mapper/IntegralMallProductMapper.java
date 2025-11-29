package com.snackmall.mapper;

import com.snackmall.entity.IntegralMallProduct;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface IntegralMallProductMapper {

    List<IntegralMallProduct> findAll();

    IntegralMallProduct findById(@Param("id") Long id);

    int insert(IntegralMallProduct product);

    int update(IntegralMallProduct product);

    int delete(@Param("id") Long id);
    
    int deleteById(@Param("id") Long id);

    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
