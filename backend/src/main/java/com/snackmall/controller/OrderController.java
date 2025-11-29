package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.entity.Order;
import com.snackmall.entity.OrderItem;
import com.snackmall.service.OrderService;
import com.snackmall.mapper.OrderItemMapper;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderItemMapper orderItemMapper;

    public OrderController(OrderService orderService, OrderItemMapper orderItemMapper) {
        this.orderService = orderService;
        this.orderItemMapper = orderItemMapper;
    }

    @PostMapping("/checkout")
    public Result<Order> checkout(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Order order = orderService.createOrderFromCart(userId);
        return Result.success(order);
    }

    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id,
                            @RequestParam @NotNull Integer payType,
                            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        orderService.payOrder(userId, id, payType);
        return Result.success(null);
    }

    @GetMapping
    public Result<List<Order>> list(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return Result.success(orderService.listByUser(userId));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return Result.error("订单不存在");
        }
        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        Map<String, Object> resp = new HashMap<>();
        resp.put("order", order);
        resp.put("items", items);
        return Result.success(resp);
    }

    @PostMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        orderService.requestRefund(userId, id);
        return Result.success(null);
    }
}
