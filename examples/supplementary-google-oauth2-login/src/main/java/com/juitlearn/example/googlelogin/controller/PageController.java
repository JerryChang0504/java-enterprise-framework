package com.juitlearn.example.googlelogin.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.juitlearn.example.googlelogin.service.AppUserService;

/**
 * 頁面控制器（Thymeleaf）：首頁、個人資料、管理員使用者清單。
 */
@Controller
public class PageController {

    /** 使用者業務邏輯 */
    private final AppUserService appUserService;

    /**
     * 建構子注入。
     *
     * @param appUserService 使用者業務邏輯
     */
    public PageController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    /**
     * 公開首頁：顯示「使用 Google 登入」按鈕（已登入則顯示前往個人資料）。
     *
     * @return 視圖名稱 index
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * 個人資料頁（需登入）：同時顯示 Google 回傳的 ID Token claims 與本地資料庫中的使用者資料。
     *
     * @param principal 目前登入的 Google 使用者
     * @param model     視圖模型
     * @return 視圖名稱 profile
     */
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal OidcUser principal, Model model) {
        model.addAttribute("claims", principal.getClaims());
        model.addAttribute("appUser", appUserService.findByGoogleSub(principal.getSubject()).orElse(null));
        return "profile";
    }

    /**
     * 管理員頁（需 ADMIN）：所有使用者與最近 20 筆登入紀錄。
     *
     * @param model 視圖模型
     * @return 視圖名稱 admin-users
     */
    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        model.addAttribute("users", appUserService.findAll());
        model.addAttribute("logs", appUserService.findRecentLogs());
        return "admin-users";
    }
}
