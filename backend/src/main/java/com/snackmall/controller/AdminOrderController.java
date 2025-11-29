package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.entity.Order;
import com.snackmall.service.AdminOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    public AdminOrderController(AdminOrderService adminOrderService) {
        this.adminOrderService = adminOrderService;
    }

    @GetMapping
    public Result<List<Order>> list(@RequestParam(required = false) Integer status) {
        return Result.success(adminOrderService.listAll(status));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(adminOrderService.detail(id));
    }

    @PostMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id) {
        adminOrderService.ship(id);
        return Result.success(null);
    }

    @PostMapping("/{id}/refund/approve")
    public Result<Void> approveRefund(@PathVariable Long id) {
        adminOrderService.approveRefund(id);
        return Result.success(null);
    }

    @PostMapping("/{id}/refund/reject")
    public Result<Void> rejectRefund(@PathVariable Long id) {
        adminOrderService.rejectRefund(id);
        return Result.success(null);
    }
}
