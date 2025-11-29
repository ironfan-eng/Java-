package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.dto.LoginRequest;
import com.snackmall.dto.RegisterRequest;
import com.snackmall.entity.User;
import com.snackmall.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest req, HttpSession session) {
        User user = userService.register(req.getUsername(), req.getPassword(), req.getPhone(), req.getNickname());
        session.setAttribute("userId", user.getId());
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping("/login")
    public Result<User> login(@Valid @RequestBody LoginRequest req, HttpSession session) {
        User user = userService.login(req.getUsername(), req.getPassword());
        session.setAttribute("userId", user.getId());
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.success(null);
    }
}
