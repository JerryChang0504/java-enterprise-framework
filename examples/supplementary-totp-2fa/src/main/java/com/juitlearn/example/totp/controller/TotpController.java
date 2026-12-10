package com.juitlearn.example.totp.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.juitlearn.example.totp.entity.AppUser;
import com.juitlearn.example.totp.security.TotpVerificationFilter;
import com.juitlearn.example.totp.service.TotpService;
import com.juitlearn.example.totp.service.UserService;

import jakarta.servlet.http.HttpSession;

/**
 * TOTP 相關流程：登入第二步驗證、綁定（產生 QR Code 並確認）、停用。
 */
@Controller
@RequestMapping("/totp")
public class TotpController {

    /** Session 屬性：綁定流程中尚未確認的密鑰（確認動態碼正確後才寫入資料庫） */
    private static final String SESSION_PENDING_SECRET = "TOTP_PENDING_SECRET";

    /** Session 屬性：第二步驗證已連續失敗的次數 */
    private static final String SESSION_FAILURES = "TOTP_FAILURES";

    /** TOTP 服務 */
    private final TotpService totpService;

    /** 使用者業務邏輯 */
    private final UserService userService;

    /** 連續輸入錯誤幾次動態碼後強制登出 */
    private final int maxAttempts;

    /**
     * 建構子注入。
     *
     * @param totpService TOTP 服務
     * @param userService 使用者業務邏輯
     * @param maxAttempts 最大連續失敗次數（app.totp.max-attempts）
     */
    public TotpController(TotpService totpService, UserService userService,
                          @Value("${app.totp.max-attempts}") int maxAttempts) {
        this.totpService = totpService;
        this.userService = userService;
        this.maxAttempts = maxAttempts;
    }

    /**
     * 登入第二步：顯示輸入動態碼的頁面。已驗證過則直接回個人頁。
     *
     * @param session 目前 Session
     * @return 視圖名稱 totp-verify，或導向 /profile
     */
    @GetMapping("/verify")
    public String verifyPage(HttpSession session) {
        if (Boolean.TRUE.equals(session.getAttribute(TotpVerificationFilter.SESSION_VERIFIED))) {
            return "redirect:/profile";
        }
        return "totp-verify";
    }

    /**
     * 登入第二步：驗證動態碼。成功則標記 Session 已通過；連續失敗達上限則使 Session 失效並回登入頁。
     *
     * @param code      使用者輸入的 6 位數動態碼
     * @param principal 目前（帳密已通過的）登入者
     * @param session   目前 Session
     * @return 導向的路徑
     */
    @PostMapping("/verify")
    public String verify(@RequestParam String code, Principal principal, HttpSession session) {
        AppUser user = userService.getByUsername(principal.getName());
        if (totpService.verify(user.getTotpSecret(), code)) {
            session.setAttribute(TotpVerificationFilter.SESSION_VERIFIED, true);
            session.removeAttribute(SESSION_FAILURES);
            return "redirect:/profile";
        }
        Integer previous = (Integer) session.getAttribute(SESSION_FAILURES);
        int failures = (previous == null ? 0 : previous) + 1;
        session.setAttribute(SESSION_FAILURES, failures);
        if (failures >= maxAttempts) {
            session.invalidate();
            return "redirect:/login?locked";
        }
        return "redirect:/totp/verify?error";
    }

    /**
     * 綁定頁：尚未啟用時產生（或沿用 Session 內的）密鑰與 QR Code；已啟用則顯示狀態。
     *
     * @param principal 目前登入者
     * @param session   目前 Session
     * @param model     視圖模型
     * @return 視圖名稱 totp-setup
     */
    @GetMapping("/setup")
    public String setupPage(Principal principal, HttpSession session, Model model) {
        AppUser user = userService.getByUsername(principal.getName());
        model.addAttribute("user", user);
        if (!user.isTotpEnabled()) {
            String secret = (String) session.getAttribute(SESSION_PENDING_SECRET);
            if (secret == null) {
                secret = totpService.generateSecret();
                session.setAttribute(SESSION_PENDING_SECRET, secret);
            }
            model.addAttribute("secret", secret);
            model.addAttribute("qrDataUri", totpService.qrCodeDataUri(user.getUsername(), secret));
        }
        return "totp-setup";
    }

    /**
     * 確認綁定：使用者掃描 QR Code 後輸入 Authenticator 顯示的動態碼，正確才真正啟用。
     *
     * @param code      使用者輸入的 6 位數動態碼
     * @param principal 目前登入者
     * @param session   目前 Session
     * @return 導向的路徑
     */
    @PostMapping("/setup/confirm")
    public String confirm(@RequestParam String code, Principal principal, HttpSession session) {
        String secret = (String) session.getAttribute(SESSION_PENDING_SECRET);
        if (secret == null || !totpService.verify(secret, code)) {
            return "redirect:/totp/setup?error";
        }
        userService.enableTotp(principal.getName(), secret);
        session.removeAttribute(SESSION_PENDING_SECRET);
        session.setAttribute(TotpVerificationFilter.SESSION_VERIFIED, true);
        return "redirect:/profile?enabled";
    }

    /**
     * 停用 TOTP：必須再輸入一次目前有效的動態碼，避免他人趁使用者離開座位時關閉。
     *
     * @param code      使用者輸入的 6 位數動態碼
     * @param principal 目前登入者
     * @return 導向的路徑
     */
    @PostMapping("/disable")
    public String disable(@RequestParam String code, Principal principal) {
        AppUser user = userService.getByUsername(principal.getName());
        if (!totpService.verify(user.getTotpSecret(), code)) {
            return "redirect:/totp/setup?error";
        }
        userService.disableTotp(user.getUsername());
        return "redirect:/profile?disabled";
    }
}
