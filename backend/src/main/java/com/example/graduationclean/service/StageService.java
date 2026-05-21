package com.example.graduationclean.service;

import com.example.graduationclean.dto.ReturnStage;
import java.util.List;

public interface StageService {
    List<ReturnStage> getStageAll(Long userId);
}