package com.juitlearn.example.googlelogin.dto;

import java.time.LocalDateTime;

import com.juitlearn.example.googlelogin.entity.AppUser;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 使用者回應資料（不暴露 google_sub 等內部識別）。
 */
@Getter
@AllArgsConstructor
@Schema(description = "使用者資料")
public class UserResponse {

    /** 使用者主鍵 */
    @Schema(description = "使用者主鍵", example = "1")
    private Long id;

    /** Email */
    @Schema(description = "Google 帳號 Email", example = "alice@example.com")
    private String email;

    /** 顯示名稱 */
    @Schema(description = "顯示名稱", example = "王小美")
    private String name;

    /** 大頭貼網址 */
    @Schema(description = "大頭貼網址")
    private String pictureUrl;

    /** 本地角色 */
    @Schema(description = "本地角色", example = "USER")
    private String role;

    /** 首次登入時間 */
    @Schema(description = "首次登入時間")
    private LocalDateTime createdAt;

    /** 最近登入時間 */
    @Schema(description = "最近登入時間")
    private LocalDateTime lastLoginAt;

    /**
     * 由 Entity 轉成回應物件。
     *
     * @param user 使用者 Entity
     * @return 回應物件
     */
    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getPictureUrl(),
                user.getRole(), user.getCreatedAt(), user.getLastLoginAt());
    }
}
