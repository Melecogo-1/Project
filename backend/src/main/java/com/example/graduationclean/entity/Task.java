package com.example.graduationclean.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Task {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long stageId;
    private String name;
    private Boolean completed;
}