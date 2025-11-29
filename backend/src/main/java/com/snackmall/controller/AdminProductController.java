package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.entity.Product;
import com.snackmall.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Result<List<Product>> list() {
        return Result.success(productService.listAll());
    }

    @PostMapping
    public Result<Void> create(@RequestBody Product product) {
        productService.create(product);
        return Result.success(null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productService.update(product);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success(null);
    }

    @PutMapping("/{id}/on-sale")
    public Result<Void> onSale(@PathVariable Long id) {
        productService.changeOnSale(id, true);
        return Result.success(null);
    }

    @PutMapping("/{id}/off-sale")
    public Result<Void> offSale(@PathVariable Long id) {
        productService.changeOnSale(id, false);
        return Result.success(null);
    }
}
