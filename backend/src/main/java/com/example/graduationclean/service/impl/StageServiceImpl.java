package com.example.graduationclean.service.impl;

import com.example.graduationclean.dto.ReturnStage;
import com.example.graduationclean.mapper.StageMapper;
import com.example.graduationclean.service.StageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StageServiceImpl implements StageService {

    @Autowired
    private StageMapper stageMapper;

    @Override
    public List<ReturnStage> getStageAll(Long userId) {
        return stageMapper.selectStageAll(userId);
    }
}