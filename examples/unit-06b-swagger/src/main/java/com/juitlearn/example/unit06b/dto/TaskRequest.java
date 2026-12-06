package com.juitlearn.example.unit06b.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "新增或更新待辦事項時，前端送來的請求內容")
public record TaskRequest(

        @Schema(description = "待辦事項標題", example = "寫完 Swagger 單元的練習")
        @NotBlank(message = "title 不可為空")
        String title,

        @Schema(description = "是否已完成，新增時通常是 false", example = "false", defaultValue = "false")
        boolean done
) {
}
