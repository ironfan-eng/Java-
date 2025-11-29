package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.entity.IntegralExchangeOrder;
import com.snackmall.entity.IntegralMallProduct;
import com.snackmall.entity.UserIntegralLog;
import com.snackmall.service.PointsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
public class PointsController {

    private final PointsService pointsService;

    public PointsController(PointsService pointsService) {
        this.pointsService = pointsService;
    }

    @GetMapping("/mall")
    public Result<List<IntegralMallProduct>> mall() {
        return Result.success(pointsService.listMallProducts());
    }

    @PostMapping("/exchange")
    public Result<Void> exchange(@RequestParam Long productId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        pointsService.exchangeProduct(userId, productId);
        return Result.success(null);
    }

    @GetMapping("/rank/top10")
    public Result<List<Map<String, Object>>> top10() {
        return Result.success(pointsService.topIntegralUsers(10));
    }

    @GetMapping("/logs")
    public Result<List<UserIntegralLog>> logs(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return Result.success(pointsService.logsByUser(userId));
    }

    @GetMapping("/exchange-orders")
    public Result<List<IntegralExchangeOrder>> exchangeOrders(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return Result.success(pointsService.getExchangeOrders(userId));
    }
}
