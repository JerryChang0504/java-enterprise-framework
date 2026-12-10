package com.juitlearn.example.unit08b.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 登入成功的回應：token 與基本使用者資訊。 */
@Getter
@AllArgsConstructor
public class LoginResponse {

    /** JWT 字串，之後每個請求放在 Authorization: Bearer 標頭。 */
    private String token;

    /** token 有效秒數。 */
    private long expiresIn;

    /** 登入帳號。 */
    private String username;

    /** 角色名稱。 */
    private String role;
}
