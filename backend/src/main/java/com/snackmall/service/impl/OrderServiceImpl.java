package com.snackmall.service.impl;

import com.snackmall.entity.Cart;
import com.snackmall.entity.Order;
import com.snackmall.entity.OrderItem;
import com.snackmall.entity.Product;
import com.snackmall.entity.User;
import com.snackmall.entity.UserIntegralLog;
import com.snackmall.mapper.CartMapper;
import com.snackmall.mapper.OrderItemMapper;
import com.snackmall.mapper.OrderMapper;
import com.snackmall.mapper.ProductMapper;
import com.snackmall.mapper.UserMapper;
import com.snackmall.mapper.UserIntegralLogMapper;
import com.snackmall.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final UserIntegralLogMapper userIntegralLogMapper;

    public OrderServiceImpl(CartMapper cartMapper,
                            ProductMapper productMapper,
                            OrderMapper orderMapper,
                            OrderItemMapper orderItemMapper,
                            UserMapper userMapper,
                            UserIntegralLogMapper userIntegralLogMapper) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.userMapper = userMapper;
        this.userIntegralLogMapper = userIntegralLogMapper;
    }

    @Override
    @Transactional
    public Order createOrderFromCart(Long userId) {
        List<Cart> carts = cartMapper.findByUserId(userId);
        if (carts == null || carts.isEmpty()) {
            throw new IllegalArgumentException("购物车为空");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        BigDecimal originPrice = BigDecimal.ZERO;
        for (Cart c : carts) {
            Product p = productMapper.findById(c.getProductId());
            if (p == null || p.getIsOnSale() == null || p.getIsOnSale() == 0) {
                throw new IllegalStateException("商品已下架");
            }
            BigDecimal sub = p.getPrice().multiply(BigDecimal.valueOf(c.getQuantity()));
            originPrice = originPrice.add(sub);
        }

        BigDecimal discountRate = getDiscountRate(user.getLevel(), user.getTotalConsumption());
        BigDecimal totalPrice = originPrice.multiply(discountRate).setScale(2, BigDecimal.ROUND_HALF_UP);

        LocalDateTime now = LocalDateTime.now();
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(generateOrderNo());
        order.setOriginPrice(originPrice);
        order.setTotalPrice(totalPrice);
        order.setStatus(0); // 待付款
        order.setPayType(null);
        order.setCreateTime(now);
        order.setUpdateTime(now);
        orderMapper.insert(order);

        for (Cart c : carts) {
            Product p = productMapper.findById(c.getProductId());
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(p.getId());
            item.setProductName(p.getName());
            item.setImageUrl(p.getImageUrl());
            item.setQuantity(c.getQuantity());
            item.setPriceAtTime(p.getPrice());
            orderItemMapper.insert(item);
        }

        return order;
    }

    @Override
    @Transactional
    public void payOrder(Long userId, Long orderId, Integer payType) {
        Order order = orderMapper.findById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new IllegalStateException("订单状态不允许支付");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        if (balance.compareTo(order.getTotalPrice()) < 0) {
            throw new IllegalStateException("余额不足");
        }

        // 扣减商品库存并增加销量
        List<OrderItem> items = orderItemMapper.findByOrderId(orderId);
        for (OrderItem item : items) {
            int rows = productMapper.decreaseStockAndIncreaseSales(item.getProductId(), item.getQuantity());
            if (rows == 0) {
                throw new IllegalStateException("商品库存不足");
            }
        }

        // 扣余额、累计消费和积分
        BigDecimal newBalance = balance.subtract(order.getTotalPrice());
        BigDecimal totalConsumption = user.getTotalConsumption() == null
                ? BigDecimal.ZERO
                : user.getTotalConsumption();
        BigDecimal newTotalConsumption = totalConsumption.add(order.getTotalPrice());
        int earnIntegral = order.getTotalPrice().intValue();
        int oldIntegral = user.getIntegral() == null ? 0 : user.getIntegral();
        int newIntegral = oldIntegral + earnIntegral;
        int newLevel = calcLevel(newTotalConsumption);

        user.setBalance(newBalance);
        user.setTotalConsumption(newTotalConsumption);
        user.setIntegral(newIntegral);
        user.setLevel(newLevel);
        userMapper.updateAccount(user);

        UserIntegralLog log = new UserIntegralLog();
        log.setUserId(userId);
        log.setChangeAmount(earnIntegral);
        log.setReason("消费获得积分");
        log.setCurrentTotal(newIntegral);
        log.setCreateTime(LocalDateTime.now());
        userIntegralLogMapper.insert(log);

        // 清空购物车
        cartMapper.deleteByUserId(userId);

        // 更新订单状态
        orderMapper.updateStatusAndPayType(orderId, 1, payType); // 1 已付款
    }

    @Override
    public List<Order> listByUser(Long userId) {
        return orderMapper.findByUserId(userId);
    }

    @Override
    public Order getById(Long id) {
        return orderMapper.findById(id);
    }

    @Override
    @Transactional
    public void requestRefund(Long userId, Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == null || (order.getStatus() != 1 && order.getStatus() != 2)) {
            throw new IllegalStateException("该订单当前状态不允许申请退款");
        }
        orderMapper.updateStatus(orderId, 4); // 4 退款中
    }

    private String generateOrderNo() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 获取会员折扣率（含会员日折上折）
     * 普通会员(0): 无折扣
     * 银卡会员(1): 95折
     * 金卡会员(2): 92折
     * 钻石会员(3): 88折
     * 会员日(每月8日)：在会员折扣基础上再打88折
     */
    private BigDecimal getDiscountRate(Integer level, BigDecimal totalConsumption) {
        if (level == null) {
            level = 0;
        }
        
        BigDecimal baseDiscount = BigDecimal.ONE;
        
        // 根据会员等级确定基础折扣
        switch (level) {
            case 1: // 银卡会员
                baseDiscount = new BigDecimal("0.95");
                break;
            case 2: // 金卡会员
                baseDiscount = new BigDecimal("0.92");
                break;
            case 3: // 钻石会员
                baseDiscount = new BigDecimal("0.88");
                break;
            default: // 普通会员
                baseDiscount = BigDecimal.ONE;
                break;
        }
        
        // 判断是否是会员日（每月8日）
        LocalDateTime now = LocalDateTime.now();
        boolean isMemberDay = (now.getDayOfMonth() == 8);
        
        // 会员日且有会员折扣的情况下，再打88折
        if (isMemberDay && level > 0) {
            baseDiscount = baseDiscount.multiply(new BigDecimal("0.88"));
        }
        
        return baseDiscount;
    }

    /**
     * 根据累计消费金额计算会员等级
     * 0-499: 普通会员(0)
     * 500-999: 银卡会员(1)
     * 1000-2999: 金卡会员(2)
     * 3000+: 钻石会员(3)
     */
    private int calcLevel(BigDecimal totalConsumption) {
        if (totalConsumption == null) {
            return 0;
        }
        
        int cmp500 = totalConsumption.compareTo(new BigDecimal("500"));
        int cmp1000 = totalConsumption.compareTo(new BigDecimal("1000"));
        int cmp3000 = totalConsumption.compareTo(new BigDecimal("3000"));
        
        if (cmp500 < 0) {
            return 0; // 普通会员
        } else if (cmp1000 < 0) {
            return 1; // 银卡会员
        } else if (cmp3000 < 0) {
            return 2; // 金卡会员
        } else {
            return 3; // 钻石会员
        }
    }
}
