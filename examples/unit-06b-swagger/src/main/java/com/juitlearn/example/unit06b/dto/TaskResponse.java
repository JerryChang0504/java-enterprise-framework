package com.juitlearn.example.unit06b.dto;

import com.juitlearn.example.unit06b.entity.Task;
import io.swagger.v3.oas.annotations.media.Schema;

/** 回傳給前端的待辦事項 DTO，避免直接把 Entity 暴露出去。 */
@Schema(description = "回傳給前端的待辦事項內容")
public record TaskResponse(

        /** 待辦事項流水號，由伺服器產生。 */
        @Schema(description = "待辦事項流水號，由伺服器產生", example = "1")
        Long id,

        /** 待辦事項標題。 */
        @Schema(description = "待辦事項標題", example = "寫完 Swagger 單元的練習")
        String title,

        /** 是否已完成。 */
        @Schema(description = "是否已完成", example = "false")
        boolean done
) {
    /**
     * 將 {@link Task} Entity 轉換成回應用的 DTO。
     *
     * @param task 來源 Entity
     * @return 轉換後的 TaskResponse
     */
    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.isDone());
    }
}
