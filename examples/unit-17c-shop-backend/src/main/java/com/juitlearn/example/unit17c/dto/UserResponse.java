package com.juitlearn.example.unit17c.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 回傳給前端的會員資訊（不含密碼）。 */
@Getter
@AllArgsConstructor
public class UserResponse {

    /** 會員 id。 */
    private Long id;

    /** 登入 Email。 */
    private String email;

    /** 顯示姓名。 */
    private String name;

    /** 角色名稱。 */
    private String role;
}
