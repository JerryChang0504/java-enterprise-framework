package com.juitlearn.example.unit17c.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 登入成功回應：token、有效秒數與會員資訊。 */
@Getter
@AllArgsConstructor
public class LoginResponse {

    /** JWT 字串，之後每個請求放在 Authorization: Bearer 標頭。 */
    private String token;

    /** token 有效秒數。 */
    private long expiresIn;

    /** 登入的會員。 */
    private UserResponse user;
}
