package com.juitlearn.example.unit17c.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 登入請求。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /** 登入 Email。 */
    @NotBlank
    private String email;

    /** 明碼密碼。 */
    @NotBlank
    private String password;
}
