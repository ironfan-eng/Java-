package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.dto.MemberLevelInfo;
import com.snackmall.dto.UpdateProfileRequest;
import com.snackmall.entity.User;
import com.snackmall.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public Result<User> profile(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        User user = userService.getById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        User user = new User();
        user.setId(userId);
        user.setPhone(req.getPhone());
        user.setNickname(req.getNickname());
        user.setAvatar(req.getAvatar());
        userService.updateProfile(user);
        return Result.success(null);
    }

    @GetMapping("/member-level")
    public Result<MemberLevelInfo> getMemberLevel(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        MemberLevelInfo levelInfo = userService.getMemberLevelInfo(userId);
        return Result.success(levelInfo);
    }
}
