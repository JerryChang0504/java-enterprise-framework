package com.juitlearn.example.unit17c.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 註冊請求。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    /** 顯示姓名。 */
    @NotBlank
    @Size(max = 50)
    private String name;

    /** 登入 Email。 */
    @NotBlank
    @Email
    private String email;

    /** 明碼密碼（只在請求中出現，伺服器只存雜湊）。 */
    @NotBlank
    @Size(min = 6, max = 100)
    private String password;
}
