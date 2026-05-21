package com.example.graduationclean.controller;

import com.example.graduationclean.common.Result;
import com.example.graduationclean.dto.ReturnStage;
import com.example.graduationclean.dto.UpdateTaskDTO;
import com.example.graduationclean.entity.Attachment;
import com.example.graduationclean.entity.UserStage;
import com.example.graduationclean.entity.UserTask;
import com.example.graduationclean.mapper.AttachmentMapper;
import com.example.graduationclean.mapper.UserStageMapper;
import com.example.graduationclean.mapper.UserTaskMapper;
import com.example.graduationclean.service.StageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.Random;

@RestController
@RequestMapping("/stage")

public class StageController {

    @Autowired
    private StageService stageService;
    @Autowired
    private AttachmentMapper attachmentMapper;
    @Autowired
    private UserStageMapper userStageMapper;
    @Autowired
    private UserTaskMapper userTaskMapper;

    @Value("${upload.filePath}")
    private String uploadPath;

    // 1. 获取用户所有阶段信息（核心接口）
    @GetMapping("/getStage")
    public Result<List<ReturnStage>> getStage(@RequestParam Long userId) {
        return Result.success(stageService.getStageAll(userId));
    }

    // 2. 文件上传 + AI批阅模拟
    @PostMapping("/upload")
    @Transactional
    public Result<String> upload(
            @RequestParam MultipartFile file,
            @RequestParam Long userId,
            @RequestParam Long stageId
    ) throws Exception {
        // 生成唯一文件名
        String suffix = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
        String fileName = UUID.randomUUID() + suffix;
        File dest = new File(uploadPath + fileName);
        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }
        file.transferTo(dest);

        String fileUrl = "/upload/" + fileName;

        // 保存附件记录
        Attachment attachment = new Attachment();
        attachment.setUserId(userId);
        attachment.setStageId(stageId);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileUrl(fileUrl);
        attachmentMapper.insert(attachment);

        // 模拟AI评分
        int score = new Random().nextInt(16) + 80;
        String comment = "格式规范，内容详实，符合毕设要求。";

        // 更新或插入用户阶段评分（修复：存在则更新，不存在则插入）
        UserStage existingUserStage = userStageMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserStage>()
                        .eq(UserStage::getUserId, userId)
                        .eq(UserStage::getStageId, stageId)
        );

        if (existingUserStage != null) {
            // 已存在，更新评分和评语
            existingUserStage.setScore(score);
            existingUserStage.setArrangeMessage(comment);
            userStageMapper.updateById(existingUserStage);
        } else {
            // 不存在，插入新记录
            UserStage userStage = new UserStage();
            userStage.setUserId(userId);
            userStage.setStageId(stageId);
            userStage.setScore(score);
            userStage.setArrangeMessage(comment);
            userStageMapper.insert(userStage);
        }

        return Result.success(fileUrl);
    }

// ... existing code ...


    // 3. 更新任务完成状态
    @PostMapping("/updateCompleted")
    @Transactional
    public Result<Void> updateCompleted(@RequestBody UpdateTaskDTO dto) {
        try {
            userTaskMapper.update(
                    null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<UserTask>()
                            .eq(UserTask::getUserId, dto.getUserId())
                            .eq(UserTask::getTaskId, dto.getTaskId())
                            .set(UserTask::getCompleted, dto.getCompleted())
            );
            return Result.success(null);
        } catch (Exception e) {
            throw new RuntimeException("更新任务状态失败：" + e.getMessage());
        }
    }
}
