package com.snackmall.mapper;

import com.snackmall.entity.Role;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RoleMapper {

    List<Role> findByUserId(@Param("userId") Long userId);
}
