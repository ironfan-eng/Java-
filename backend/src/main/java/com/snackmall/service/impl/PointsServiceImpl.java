package com.snackmall.service.impl;

import com.snackmall.entity.*;
import com.snackmall.mapper.*;
import com.snackmall.service.PointsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PointsServiceImpl implements PointsService {

    private final IntegralMallProductMapper integralMallProductMapper;
    private final UserMapper userMapper;
    private final UserIntegralLogMapper userIntegralLogMapper;
    private final IntegralExchangeOrderMapper integralExchangeOrderMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    public PointsServiceImpl(IntegralMallProductMapper integralMallProductMapper,
                             UserMapper userMapper,
                             UserIntegralLogMapper userIntegralLogMapper,
                             IntegralExchangeOrderMapper integralExchangeOrderMapper,
                             OrderMapper orderMapper,
                             OrderItemMapper orderItemMapper) {
        this.integralMallProductMapper = integralMallProductMapper;
        this.userMapper = userMapper;
        this.userIntegralLogMapper = userIntegralLogMapper;
        this.integralExchangeOrderMapper = integralExchangeOrderMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
    }

    @Override
    public List<IntegralMallProduct> listMallProducts() {
        return integralMallProductMapper.findAll();
    }

    @Override
    @Transactional
    public void exchangeProduct(Long userId, Long productId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        IntegralMallProduct p = integralMallProductMapper.findById(productId);
        if (p == null) {
            throw new IllegalArgumentException("积分商品不存在");
        }
        int currentIntegral = user.getIntegral() == null ? 0 : user.getIntegral();
        if (currentIntegral < p.getRequiredIntegral()) {
            throw new IllegalStateException("积分不足");
        }
        int rows = integralMallProductMapper.decreaseStock(productId, 1);
        if (rows == 0) {
            throw new IllegalStateException("积分商品库存不足");
        }
        int newIntegral = currentIntegral - p.getRequiredIntegral();
        user.setIntegral(newIntegral);
        userMapper.updateAccount(user);

        LocalDateTime now = LocalDateTime.now();
        String orderNo = generateOrderNo();

        // 创建普通订单记录（让它出现在"我的订单"）
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(orderNo);
        order.setOriginPrice(BigDecimal.ZERO); // 积分兑换，价格为0
        order.setTotalPrice(BigDecimal.ZERO);
        order.setStatus(1); // 已付款（用积分付款）
        order.setPayType(3); // 3表示积分支付
        order.setCreateTime(now);
        order.setUpdateTime(now);
        orderMapper.insert(order);

        // 创建订单明细
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(productId);
        item.setProductName(p.getName() + " [积分兑换]");
        item.setImageUrl(p.getImageUrl());
        item.setQuantity(1);
        item.setPriceAtTime(BigDecimal.ZERO); // 价格为0，因为是积分兑换
        orderItemMapper.insert(item);

        // 创建兑换订单记录（作为兑换凭证）
        IntegralExchangeOrder exchangeOrder = new IntegralExchangeOrder();
        exchangeOrder.setUserId(userId);
        exchangeOrder.setOrderNo(orderNo);
        exchangeOrder.setProductId(productId);
        exchangeOrder.setProductName(p.getName());
        exchangeOrder.setImageUrl(p.getImageUrl());
        exchangeOrder.setIntegralCost(p.getRequiredIntegral());
        exchangeOrder.setQuantity(1);
        exchangeOrder.setStatus(0); // 待发货
        integralExchangeOrderMapper.insert(exchangeOrder);

        // 记录积分变动日志
        UserIntegralLog log = new UserIntegralLog();
        log.setUserId(userId);
        log.setChangeAmount(-p.getRequiredIntegral());
        log.setReason("兑换积分商品：" + p.getName());
        log.setCurrentTotal(newIntegral);
        log.setCreateTime(now);
        userIntegralLogMapper.insert(log);
    }

    @Override
    public List<Map<String, Object>> topIntegralUsers(int limit) {
        List<User> users = userMapper.findTopByIntegral(limit);
        return users.stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("nickname", u.getNickname());
            m.put("username", u.getUsername());
            m.put("integral", u.getIntegral());
            return m;
        }).toList();
    }

    @Override
    public List<UserIntegralLog> logsByUser(Long userId) {
        return userIntegralLogMapper.findByUserId(userId);
    }

    @Override
    public List<IntegralExchangeOrder> getExchangeOrders(Long userId) {
        return integralExchangeOrderMapper.findByUserId(userId);
    }

    private String generateOrderNo() {
        return "EX" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}
