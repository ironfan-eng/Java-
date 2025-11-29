package com.snackmall.mapper;

import com.snackmall.entity.Category;

import java.util.List;

public interface CategoryMapper {

    List<Category> findAll();

    List<Category> findByParentId(Long parentId);

    int insert(Category category);

    int update(Category category);

    int delete(Long id);
}
