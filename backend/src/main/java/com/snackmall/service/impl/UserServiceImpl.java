package com.snackmall.service.impl;

import com.snackmall.common.PasswordUtil;
import com.snackmall.dto.MemberLevelInfo;
import com.snackmall.entity.User;
import com.snackmall.mapper.UserMapper;
import com.snackmall.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User register(String username, String rawPassword, String phone, String nickname) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(rawPassword)) {
            throw new IllegalArgumentException("用户名或密码不能为空");
        }
        User exists = userMapper.findByUsername(username);
        if (exists != null) {
            throw new IllegalStateException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.hash(rawPassword));
        user.setPhone(phone);
        user.setNickname(nickname);
        user.setAvatar(null);
        user.setBalance(BigDecimal.ZERO);
        user.setTotalConsumption(BigDecimal.ZERO);
        user.setLevel(0);
        user.setStatus(1);
        user.setIntegral(100);
        userMapper.insert(user);
        return user;
    }

    @Override
    public User login(String username, String rawPassword) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new IllegalStateException("用户已被禁用");
        }
        if (!PasswordUtil.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("密码错误");
        }
        return user;
    }

    @Override
    public User getById(Long id) {
        return userMapper.findById(id);
    }

    @Override
    public void updateProfile(User user) {
        userMapper.updateProfile(user);
    }

    @Override
    public MemberLevelInfo getMemberLevelInfo(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        MemberLevelInfo info = new MemberLevelInfo();
        BigDecimal consumption = user.getTotalConsumption() != null ? user.getTotalConsumption() : BigDecimal.ZERO;
        Integer level = user.getLevel() != null ? user.getLevel() : 0;

        info.setCurrentLevel(level);
        info.setCurrentConsumption(consumption);
        info.setCurrentLevelName(getLevelName(level));
        info.setCurrentDiscount(getDiscountDescription(level));

        // 判断是否是会员日
        LocalDateTime now = LocalDateTime.now();
        info.setIsMemberDay(now.getDayOfMonth() == 8);

        // 计算升级进度
        BigDecimal[] levelThresholds = {
            new BigDecimal("500"),   // 升级到银卡
            new BigDecimal("1000"),  // 升级到金卡
            new BigDecimal("3000")   // 升级到钻石
        };

        if (level < 3) {
            BigDecimal nextThreshold = levelThresholds[level];
            info.setNextLevelAmount(nextThreshold);
            info.setNextLevelName(getLevelName(level + 1));

            // 计算进度百分比
            BigDecimal prevThreshold = level == 0 ? BigDecimal.ZERO : levelThresholds[level - 1];
            BigDecimal range = nextThreshold.subtract(prevThreshold);
            BigDecimal progress = consumption.subtract(prevThreshold);
            
            if (range.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal percentage = progress.divide(range, 4, RoundingMode.HALF_UP)
                                                .multiply(new BigDecimal("100"))
                                                .setScale(2, RoundingMode.HALF_UP);
                info.setNextLevelProgress(percentage.max(BigDecimal.ZERO).min(new BigDecimal("100")));
            } else {
                info.setNextLevelProgress(BigDecimal.ZERO);
            }
        } else {
            // 已经是最高等级
            info.setNextLevelAmount(null);
            info.setNextLevelName(null);
            info.setNextLevelProgress(new BigDecimal("100"));
        }

        return info;
    }

    private String getLevelName(Integer level) {
        switch (level) {
            case 0: return "普通会员";
            case 1: return "银卡会员";
            case 2: return "金卡会员";
            case 3: return "钻石会员";
            default: return "未知";
        }
    }

    private String getDiscountDescription(Integer level) {
        switch (level) {
            case 0: return "无折扣";
            case 1: return "95折优惠";
            case 2: return "92折优惠";
            case 3: return "88折优惠";
            default: return "无折扣";
        }
    }
}
