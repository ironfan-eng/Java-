package com.snackmall.service.impl;

import com.snackmall.dto.CategoryTreeNode;
import com.snackmall.entity.Category;
import com.snackmall.mapper.CategoryMapper;
import com.snackmall.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryTreeNode> listTree() {
        List<Category> categories = categoryMapper.findAll();
        Map<Long, CategoryTreeNode> map = new HashMap<>();
        List<CategoryTreeNode> roots = new ArrayList<>();
        for (Category c : categories) {
            CategoryTreeNode node = new CategoryTreeNode();
            node.setId(c.getId());
            node.setName(c.getName());
            node.setParentId(c.getParentId());
            node.setSortOrder(c.getSortOrder());
            map.put(c.getId(), node);
        }
        for (Category c : categories) {
            CategoryTreeNode node = map.get(c.getId());
            Long parentId = c.getParentId();
            if (parentId == null || parentId == 0) {
                roots.add(node);
            } else {
                CategoryTreeNode parent = map.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }
        return roots;
    }

    @Override
    public List<Category> listAll() {
        return categoryMapper.findAll();
    }

    @Override
    public void create(Category category) {
        categoryMapper.insert(category);
    }

    @Override
    public void update(Category category) {
        categoryMapper.update(category);
    }

    @Override
    public void delete(Long id) {
        categoryMapper.delete(id);
    }
}
