package com.snackmall.service.impl;

import com.snackmall.entity.User;
import com.snackmall.entity.UserIntegralLog;
import com.snackmall.mapper.UserIntegralLogMapper;
import com.snackmall.mapper.UserMapper;
import com.snackmall.service.AdminUserService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    private final UserMapper userMapper;
    private final UserIntegralLogMapper userIntegralLogMapper;

    public AdminUserServiceImpl(UserMapper userMapper, UserIntegralLogMapper userIntegralLogMapper) {
        this.userMapper = userMapper;
        this.userIntegralLogMapper = userIntegralLogMapper;
    }

    @Override
    public List<User> listUsers() {
        return userMapper.findAll();
    }

    @Override
    public void disableUser(Long id) {
        userMapper.updateStatus(id, 0);
    }

    @Override
    public void enableUser(Long id) {
        userMapper.updateStatus(id, 1);
    }

    @Override
    public List<UserIntegralLog> integralLogs(Long userId) {
        return userIntegralLogMapper.findByUserId(userId);
    }

    @Override
    public void rechargeBalance(Long id, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("充值金额必须大于0");
        }
        User user = userMapper.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        user.setBalance(balance.add(amount));
        userMapper.updateAccount(user);
    }
}
