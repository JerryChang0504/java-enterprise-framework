package com.juitlearn.example.unit08b.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 註冊與登入共用的請求內容。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    /** 登入帳號。 */
    @NotBlank
    @Size(max = 50)
    private String username;

    /** 明碼密碼（只在請求中出現，伺服器只存雜湊）。 */
    @NotBlank
    @Size(min = 6, max = 100)
    private String password;
}
