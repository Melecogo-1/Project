package com.example.graduationclean.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.graduationclean.dto.ReturnStage;
import com.example.graduationclean.entity.Stage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface StageMapper extends BaseMapper<Stage> {
    List<ReturnStage> selectStageAll(@Param("userId") Long userId);
}