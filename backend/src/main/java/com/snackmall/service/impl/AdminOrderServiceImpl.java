package com.snackmall.service.impl;

import com.snackmall.entity.Order;
import com.snackmall.entity.OrderItem;
import com.snackmall.entity.Product;
import com.snackmall.entity.User;
import com.snackmall.entity.UserIntegralLog;
import com.snackmall.mapper.OrderItemMapper;
import com.snackmall.mapper.OrderMapper;
import com.snackmall.mapper.ProductMapper;
import com.snackmall.mapper.UserIntegralLogMapper;
import com.snackmall.mapper.UserMapper;
import com.snackmall.service.AdminOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminOrderServiceImpl implements AdminOrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final UserIntegralLogMapper userIntegralLogMapper;

    public AdminOrderServiceImpl(OrderMapper orderMapper,
                                 OrderItemMapper orderItemMapper,
                                 ProductMapper productMapper,
                                 UserMapper userMapper,
                                 UserIntegralLogMapper userIntegralLogMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.userIntegralLogMapper = userIntegralLogMapper;
    }

    @Override
    public List<Order> listAll(Integer status) {
        return orderMapper.findAll(status);
    }

    @Override
    public Map<String, Object> detail(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        User user = userMapper.findById(order.getUserId());
        if (user != null) {
            user.setPassword(null);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("order", order);
        map.put("items", items);
        map.put("user", user);
        return map;
    }

    @Override
    @Transactional
    public void ship(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 1) {
            throw new IllegalStateException("只有已付款订单才能发货");
        }
        orderMapper.updateStatus(id, 2); // 2 已发货
    }

    @Override
    @Transactional
    public void approveRefund(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 4) {
            throw new IllegalStateException("只有退款中的订单才能审核通过");
        }
        User user = userMapper.findById(order.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        BigDecimal refundAmount = order.getTotalPrice();
        BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        BigDecimal newBalance = balance.add(refundAmount);

        BigDecimal totalConsumption = user.getTotalConsumption() == null
                ? BigDecimal.ZERO
                : user.getTotalConsumption();
        BigDecimal newTotalConsumption = totalConsumption.subtract(refundAmount);
        if (newTotalConsumption.compareTo(BigDecimal.ZERO) < 0) {
            newTotalConsumption = BigDecimal.ZERO;
        }

        int earnIntegral = refundAmount.intValue();
        int oldIntegral = user.getIntegral() == null ? 0 : user.getIntegral();
        int newIntegral = oldIntegral - earnIntegral;
        if (newIntegral < 0) {
            newIntegral = 0;
        }

        int newLevel = calcLevel(newTotalConsumption);

        user.setBalance(newBalance);
        user.setTotalConsumption(newTotalConsumption);
        user.setIntegral(newIntegral);
        user.setLevel(newLevel);
        userMapper.updateAccount(user);

        UserIntegralLog log = new UserIntegralLog();
        log.setUserId(user.getId());
        log.setChangeAmount(-earnIntegral);
        log.setReason("订单退款扣减积分");
        log.setCurrentTotal(newIntegral);
        log.setCreateTime(LocalDateTime.now());
        userIntegralLogMapper.insert(log);

        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        for (OrderItem item : items) {
            productMapper.increaseStockAndDecreaseSales(item.getProductId(), item.getQuantity());
        }

        orderMapper.updateStatus(id, 5); // 5 已退款
    }

    @Override
    @Transactional
    public void rejectRefund(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 4) {
            throw new IllegalStateException("只有退款中的订单才能驳回");
        }
        // 简化处理：驳回后恢复为已付款状态
        orderMapper.updateStatus(id, 1);
    }

    private int calcLevel(BigDecimal totalConsumption) {
        if (totalConsumption == null) {
            return 0;
        }
        int cmp500 = totalConsumption.compareTo(new BigDecimal("500"));
        int cmp1000 = totalConsumption.compareTo(new BigDecimal("1000"));
        if (cmp500 < 0) {
            return 0;
        }
        if (cmp500 >= 0 && cmp1000 <= 0) {
            return 1;
        }
        return 2;
    }
}
