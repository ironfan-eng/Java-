package com.snackmall.mapper;

import com.snackmall.entity.User;
import com.snackmall.dto.UserGrowthDTO;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {

    User findByUsername(@Param("username") String username);

    int insert(User user);

    User findById(@Param("id") Long id);

    int updateProfile(User user);

    int updateAccount(User user);

    java.util.List<User> findTopByIntegral(@Param("limit") int limit);

    java.util.List<User> findAll();

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    java.util.List<UserGrowthDTO> sumUserGrowth(@Param("days") int days);
}
