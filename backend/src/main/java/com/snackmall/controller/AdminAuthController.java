package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.dto.LoginRequest;
import com.snackmall.entity.Role;
import com.snackmall.entity.User;
import com.snackmall.mapper.RoleMapper;
import com.snackmall.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final UserService userService;
    private final RoleMapper roleMapper;

    public AdminAuthController(UserService userService, RoleMapper roleMapper) {
        this.userService = userService;
        this.roleMapper = roleMapper;
    }

    @PostMapping("/login")
    public Result<User> login(@Valid @RequestBody LoginRequest req, HttpSession session) {
        User user = userService.login(req.getUsername(), req.getPassword());
        List<Role> roles = roleMapper.findByUserId(user.getId());
        boolean isAdmin = roles.stream().anyMatch(r -> "ROLE_ADMIN".equals(r.getName()))
                || roles.stream().anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getName()));
        if (!isAdmin) {
            throw new IllegalStateException("非管理员，无权登录后台");
        }
        session.setAttribute("userId", user.getId());
        session.setAttribute("isAdmin", true);
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.success(null);
    }
}
