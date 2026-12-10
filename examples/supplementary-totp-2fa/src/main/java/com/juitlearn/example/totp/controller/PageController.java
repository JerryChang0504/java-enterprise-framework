package com.juitlearn.example.totp.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.juitlearn.example.totp.service.UserService;

/**
 * 一般頁面控制器：首頁、登入頁、個人頁。
 */
@Controller
public class PageController {

    /** 使用者業務邏輯 */
    private final UserService userService;

    /**
     * 建構子注入。
     *
     * @param userService 使用者業務邏輯
     */
    public PageController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 公開首頁。
     *
     * @return 視圖名稱 index
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * 登入頁（帳號密碼表單，由 Spring Security 處理 POST /login）。
     *
     * @return 視圖名稱 login
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * 個人頁（需登入且已通過 TOTP）：顯示是否已啟用雙因素認證。
     *
     * @param principal 目前登入者
     * @param model     視圖模型
     * @return 視圖名稱 profile
     */
    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        model.addAttribute("user", userService.getByUsername(principal.getName()));
        return "profile";
    }
}
