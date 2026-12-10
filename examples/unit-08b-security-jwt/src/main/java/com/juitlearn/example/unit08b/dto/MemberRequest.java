package com.juitlearn.example.unit08b.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 新增會員的請求內容。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberRequest {

    /** 會員姓名。 */
    @NotBlank
    private String name;

    /** 會員 Email。 */
    @NotBlank
    @Email
    private String email;
}
