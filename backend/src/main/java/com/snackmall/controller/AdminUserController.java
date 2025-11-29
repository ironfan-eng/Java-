package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.entity.User;
import com.snackmall.entity.UserIntegralLog;
import com.snackmall.service.AdminUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public Result<List<User>> list() {
        return Result.success(adminUserService.listUsers());
    }

    @PostMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable Long id) {
        adminUserService.disableUser(id);
        return Result.success(null);
    }

    @PostMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable Long id) {
        adminUserService.enableUser(id);
        return Result.success(null);
    }

    @PostMapping("/{id}/recharge")
    public Result<Void> recharge(@PathVariable Long id, @RequestParam BigDecimal amount) {
        adminUserService.rechargeBalance(id, amount);
        return Result.success(null);
    }

    @GetMapping("/{id}/integral-logs")
    public Result<List<UserIntegralLog>> integralLogs(@PathVariable Long id) {
        return Result.success(adminUserService.integralLogs(id));
    }
}
