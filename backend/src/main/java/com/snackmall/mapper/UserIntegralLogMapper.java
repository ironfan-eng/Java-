package com.snackmall.mapper;

import com.snackmall.entity.UserIntegralLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserIntegralLogMapper {

    int insert(UserIntegralLog log);

    List<UserIntegralLog> findByUserId(@Param("userId") Long userId);
}
