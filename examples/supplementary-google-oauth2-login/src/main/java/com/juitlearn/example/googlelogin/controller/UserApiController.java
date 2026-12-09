package com.juitlearn.example.googlelogin.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.juitlearn.example.googlelogin.dto.LoginLogResponse;
import com.juitlearn.example.googlelogin.dto.UserResponse;
import com.juitlearn.example.googlelogin.service.AppUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 使用者 REST API：目前登入者資料（/api/me）與管理員查詢（/api/users/**）。
 * 未登入回 401、非 ADMIN 存取 /api/users/** 回 403。
 */
@RestController
@RequestMapping("/api")
@Tag(name = "使用者 API", description = "需先以 Google 登入（Session Cookie）；/api/users/** 需 ADMIN")
public class UserApiController {

    /** 使用者業務邏輯 */
    private final AppUserService appUserService;

    /**
     * 建構子注入。
     *
     * @param appUserService 使用者業務邏輯
     */
    public UserApiController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    /**
     * 取得目前登入者在本地資料庫中的資料。
     *
     * @param principal 目前登入的 Google 使用者
     * @return 200 與使用者資料；資料庫查無此人時 404
     */
    @GetMapping("/me")
    @Operation(summary = "目前登入使用者", description = "依 ID Token 的 sub 查詢本地 app_user")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal OidcUser principal) {
        return appUserService.findByGoogleSub(principal.getSubject())
                .map(u -> ResponseEntity.ok(UserResponse.from(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 列出所有使用者（ADMIN）。
     *
     * @return 使用者清單
     */
    @GetMapping("/users")
    @Operation(summary = "使用者清單（ADMIN）")
    public List<UserResponse> users() {
        return appUserService.findAll().stream().map(UserResponse::from).toList();
    }

    /**
     * 列出某位使用者的登入紀錄（ADMIN）。
     *
     * @param id 使用者主鍵
     * @return 登入紀錄清單（新到舊）
     */
    @GetMapping("/users/{id}/login-logs")
    @Operation(summary = "使用者登入紀錄（ADMIN）")
    public List<LoginLogResponse> loginLogs(@PathVariable Long id) {
        return appUserService.findLogsByUserId(id).stream().map(LoginLogResponse::from).toList();
    }
}
