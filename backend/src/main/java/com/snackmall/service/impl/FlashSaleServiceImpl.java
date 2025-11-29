package com.snackmall.service.impl;

import com.snackmall.dto.FlashSaleProductVO;
import com.snackmall.entity.*;
import com.snackmall.mapper.*;
import com.snackmall.service.FlashSaleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FlashSaleServiceImpl implements FlashSaleService {

    private final FlashSaleProductMapper flashSaleProductMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserIntegralLogMapper userIntegralLogMapper;

    public FlashSaleServiceImpl(FlashSaleProductMapper flashSaleProductMapper,
                                ProductMapper productMapper,
                                UserMapper userMapper,
                                OrderMapper orderMapper,
                                OrderItemMapper orderItemMapper,
                                UserIntegralLogMapper userIntegralLogMapper) {
        this.flashSaleProductMapper = flashSaleProductMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.userIntegralLogMapper = userIntegralLogMapper;
    }

    @Override
    public List<FlashSaleProductVO> getActiveFlashSales() {
        List<FlashSaleProduct> flashSales = flashSaleProductMapper.findActiveFlashSales();
        List<FlashSaleProductVO> result = new ArrayList<>();
        
        for (FlashSaleProduct fs : flashSales) {
            Product product = productMapper.findById(fs.getProductId());
            if (product != null) {
                FlashSaleProductVO vo = new FlashSaleProductVO();
                vo.setFlashSaleId(fs.getId());
                vo.setProductId(product.getId());
                vo.setProductName(product.getName());
                vo.setOriginalPrice(product.getPrice());
                vo.setSalePrice(fs.getSalePrice());
                vo.setImageUrl(product.getImageUrl());
                vo.setDescription(product.getDescription());
                vo.setStock(fs.getStock());
                vo.setStartTime(fs.getStartTime());
                vo.setEndTime(fs.getEndTime());
                vo.setStatus(fs.getStatus());
                result.add(vo);
            }
        }
        
        return result;
    }

    @Override
    @Transactional
    public Long buyFlashSaleProduct(Long userId, Long flashSaleId, Integer quantity) {
        // 验证用户
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 验证秒杀商品
        FlashSaleProduct flashSale = flashSaleProductMapper.findById(flashSaleId);
        if (flashSale == null) {
            throw new IllegalArgumentException("秒杀商品不存在");
        }

        // 检查秒杀状态和时间
        LocalDateTime now = LocalDateTime.now();
        if (flashSale.getStatus() != 1 || now.isBefore(flashSale.getStartTime()) || now.isAfter(flashSale.getEndTime())) {
            throw new IllegalStateException("秒杀活动未开始或已结束");
        }

        // 获取商品信息
        Product product = productMapper.findById(flashSale.getProductId());
        if (product == null || product.getIsOnSale() == 0) {
            throw new IllegalStateException("商品已下架");
        }

        // 计算总价
        BigDecimal totalPrice = flashSale.getSalePrice().multiply(BigDecimal.valueOf(quantity));

        // 扣减秒杀库存（预扣，支付时再扣商品库存）
        int rows = flashSaleProductMapper.decreaseStock(flashSaleId, quantity);
        if (rows == 0) {
            throw new IllegalStateException("秒杀商品库存不足");
        }

        // 创建待付款订单
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(generateOrderNo());
        order.setOriginPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setTotalPrice(totalPrice);
        order.setStatus(0); // 待付款
        order.setPayType(null);
        order.setCreateTime(now);
        order.setUpdateTime(now);
        orderMapper.insert(order);

        // 创建订单明细
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setProductName(product.getName() + " [秒杀]");
        item.setImageUrl(product.getImageUrl());
        item.setQuantity(quantity);
        item.setPriceAtTime(flashSale.getSalePrice());
        orderItemMapper.insert(item);

        // 返回订单ID，让用户去支付
        return order.getId();
    }

    private String generateOrderNo() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private int calcLevel(BigDecimal totalConsumption) {
        if (totalConsumption == null) {
            return 0;
        }
        
        int cmp500 = totalConsumption.compareTo(new BigDecimal("500"));
        int cmp1000 = totalConsumption.compareTo(new BigDecimal("1000"));
        int cmp3000 = totalConsumption.compareTo(new BigDecimal("3000"));
        
        if (cmp500 < 0) {
            return 0;
        } else if (cmp1000 < 0) {
            return 1;
        } else if (cmp3000 < 0) {
            return 2;
        } else {
            return 3;
        }
    }
}
