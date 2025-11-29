package com.snackmall.service;

import com.snackmall.dto.MemberLevelInfo;
import com.snackmall.entity.User;

public interface UserService {

    User register(String username, String rawPassword, String phone, String nickname);

    User login(String username, String rawPassword);

    User getById(Long id);

    void updateProfile(User user);
    
    MemberLevelInfo getMemberLevelInfo(Long userId);
}
