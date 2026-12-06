package com.juitlearn.example.unit06b.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** 接收請求用的 DTO，跟 Entity 分開，避免直接暴露內部結構。 */
@Schema(description = "新增或更新待辦事項時，前端送來的請求內容")
public record TaskRequest(

        /** 待辦事項標題，不可為空白。 */
        @Schema(description = "待辦事項標題", example = "寫完 Swagger 單元的練習")
        @NotBlank(message = "title 不可為空")
        String title,

        /** 是否已完成，新增時通常填 false。 */
        @Schema(description = "是否已完成，新增時通常是 false", example = "false", defaultValue = "false")
        boolean done
) {
}
