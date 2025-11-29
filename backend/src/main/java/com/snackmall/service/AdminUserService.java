package com.snackmall.service;

import com.snackmall.entity.User;
import com.snackmall.entity.UserIntegralLog;

import java.math.BigDecimal;
import java.util.List;

public interface AdminUserService {

    List<User> listUsers();

    void disableUser(Long id);

    void enableUser(Long id);

    List<UserIntegralLog> integralLogs(Long userId);

    void rechargeBalance(Long id, BigDecimal amount);
}
