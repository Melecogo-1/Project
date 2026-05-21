package com.example.graduationclean.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.graduationclean.entity.UserTask;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserTaskMapper extends BaseMapper<UserTask> {
}