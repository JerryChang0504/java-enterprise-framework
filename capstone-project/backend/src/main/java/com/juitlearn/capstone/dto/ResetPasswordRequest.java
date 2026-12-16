package com.juitlearn.capstone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 用重設連結裡的 token 設定新密碼的請求。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    /** 重設連結裡的 token 原文。 */
    @NotBlank
    private String token;

    /** 新密碼（規則與註冊相同：6~100 字）。 */
    @NotBlank
    @Size(min = 6, max = 100)
    private String password;
}
