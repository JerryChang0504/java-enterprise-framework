package com.juitlearn.example.unit06.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** 接收請求用的 DTO，跟 Entity 分開，避免直接暴露資料庫結構。 */
public record MemberRequest(
        @NotBlank(message = "name 不可為空") String name,
        @Email(message = "email 格式不正確") @NotBlank(message = "email 不可為空") String email
) {
}
