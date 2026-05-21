package com.example.graduationclean.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class UserStage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long stageId;
    private Integer score;
    private String arrangeMessage;
}