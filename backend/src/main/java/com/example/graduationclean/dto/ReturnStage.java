package com.example.graduationclean.dto;

import com.example.graduationclean.entity.Attachment;
import com.example.graduationclean.entity.Stage;
import com.example.graduationclean.entity.Task;
import lombok.Data;
import java.util.List;

@Data
public class ReturnStage extends Stage {
    private List<Task> tasks;
    private List<Attachment> attachments;
    private Integer score;
    private String arrangeMessage;
}