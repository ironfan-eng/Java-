package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.dto.CartAddRequest;
import com.snackmall.dto.CartItemVO;
import com.snackmall.dto.CartUpdateRequest;
import com.snackmall.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public Result<List<CartItemVO>> list(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return Result.success(cartService.listByUser(userId));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody CartAddRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        cartService.add(userId, req.getProductId(), req.getQuantity());
        return Result.success(null);
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody CartUpdateRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        cartService.updateQuantity(userId, req.getId(), req.getQuantity());
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        cartService.delete(userId, id);
        return Result.success(null);
    }
}
