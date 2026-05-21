package com.example.graduationclean.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.graduationclean.entity.Task;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {
}