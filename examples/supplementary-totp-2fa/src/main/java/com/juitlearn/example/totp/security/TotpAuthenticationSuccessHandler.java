package com.juitlearn.example.totp.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.juitlearn.example.totp.entity.AppUser;
import com.juitlearn.example.totp.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 帳號密碼驗證成功後的處理：依使用者是否啟用 TOTP 決定下一步。
 *
 * <ul>
 *   <li>已啟用：Session 標記「TOTP 尚未驗證」，導向 /totp/verify 輸入動態碼</li>
 *   <li>未啟用：直接視為完成，導向 /profile</li>
 * </ul>
 */
@Component
public class TotpAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    /** 使用者業務邏輯 */
    private final UserService userService;

    /**
     * 建構子注入。
     *
     * @param userService 使用者業務邏輯
     */
    public TotpAuthenticationSuccessHandler(UserService userService) {
        this.userService = userService;
    }

    /**
     * 帳密驗證成功時被 Spring Security 呼叫。
     *
     * @param request        HTTP 請求
     * @param response       HTTP 回應
     * @param authentication 已通過帳密驗證的身分
     * @throws IOException 導向失敗時拋出
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        AppUser user = userService.getByUsername(authentication.getName());
        boolean needSecondFactor = user.isTotpEnabled();
        request.getSession().setAttribute(TotpVerificationFilter.SESSION_VERIFIED, !needSecondFactor);
        String target = needSecondFactor ? TotpVerificationFilter.VERIFY_PATH : "/profile";
        response.sendRedirect(request.getContextPath() + target);
    }
}
