package com.juitlearn.example.unit06b.dto;

import com.juitlearn.example.unit06b.entity.Task;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "回傳給前端的待辦事項內容")
public record TaskResponse(

        @Schema(description = "待辦事項流水號，由伺服器產生", example = "1")
        Long id,

        @Schema(description = "待辦事項標題", example = "寫完 Swagger 單元的練習")
        String title,

        @Schema(description = "是否已完成", example = "false")
        boolean done
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.isDone());
    }
}
