package com.example.graduationclean.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.graduationclean.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}