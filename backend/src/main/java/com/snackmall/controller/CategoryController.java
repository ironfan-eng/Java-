package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.dto.CategoryTreeNode;
import com.snackmall.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/tree")
    public Result<List<CategoryTreeNode>> tree() {
        return Result.success(categoryService.listTree());
    }
}
