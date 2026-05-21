
package com.example.graduationclean.dto;

import lombok.Data;

@Data
public class UpdateTaskDTO {
    private Long taskId;
    private Long userId;
    private Boolean completed;
}
