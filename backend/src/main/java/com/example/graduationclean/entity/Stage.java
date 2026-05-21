package com.example.graduationclean.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Stage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
}