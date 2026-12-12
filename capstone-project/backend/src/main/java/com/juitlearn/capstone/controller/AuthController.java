package com.juitlearn.capstone.controller;

import com.juitlearn.capstone.dto.LoginRequest;
import com.juitlearn.capstone.dto.LoginResponse;
import com.juitlearn.capstone.dto.RegisterRequest;
import com.juitlearn.capstone.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 註冊與登入 API（公開）。 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "註冊與登入")
public class AuthController {

    /** 註冊登入業務邏輯。 */
    private final AuthService authService;

    /**
     * 建立 Controller。
     *
     * @param authService 註冊登入服務
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 註冊。
     *
     * @param request 註冊資料
     * @return 201
     */
    @PostMapping("/register")
    @Operation(summary = "註冊新帳號（角色為 USER）")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * 登入。
     *
     * @param request Email 與密碼
     * @param http 原始請求（取得來源 IP 以寫入登入紀錄）
     * @return token 與會員資訊
     */
    @PostMapping("/login")
    @Operation(summary = "登入並取得 JWT")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        return authService.login(request, http.getRemoteAddr());
    }

    /**
     * 帳號或密碼錯誤時回 401。
     *
     * @param ex 驗證失敗例外
     * @return 401 與錯誤內容
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("code", "BAD_CREDENTIALS", "message", ex.getMessage()));
    }
}
