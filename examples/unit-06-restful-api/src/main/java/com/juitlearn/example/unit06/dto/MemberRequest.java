package com.juitlearn.example.unit06.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** 接收請求用的 DTO，跟 Entity 分開，避免直接暴露資料庫結構。 */
@Schema(description = "新增或更新會員時，前端送來的請求內容")
public record MemberRequest(

        @Schema(description = "會員姓名", example = "王小明")
        @NotBlank(message = "name 不可為空") String name,

        @Schema(description = "會員 Email，需符合 Email 格式", example = "wang@example.com")
        @Email(message = "email 格式不正確") @NotBlank(message = "email 不可為空") String email
) {
}
