package com.example.graduationclean.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Attachment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long stageId;
    private Long userId;
    private String fileName;
    private String fileUrl;
}