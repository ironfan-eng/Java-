package com.snackmall.service;

import com.snackmall.dto.CategoryTreeNode;
import com.snackmall.entity.Category;

import java.util.List;

public interface CategoryService {

    List<CategoryTreeNode> listTree();

    List<Category> listAll();

    void create(Category category);

    void update(Category category);

    void delete(Long id);
}
