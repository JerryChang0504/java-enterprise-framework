package com.juitlearn.example.totp.security;

import java.io.IOException;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 第二步驗證攔截器：帳密已通過、但 TOTP 尚未驗證的使用者，除了驗證頁與登出等少數路徑，
 * 其餘一律導向 {@code /totp/verify}。
 *
 * <p>判斷依據是 Session 屬性 {@link #SESSION_VERIFIED}：登入成功處理器在「使用者已啟用 TOTP」時
 * 把它設為 {@code false}，TOTP 驗證通過後改為 {@code true}。這個過濾器不是 Spring Bean，
 * 只由 {@code SecurityConfig} 加到安全過濾鏈裡（避免被 Spring Boot 另外註冊成一般 Servlet Filter 而執行兩次）。</p>
 */
public class TotpVerificationFilter extends OncePerRequestFilter {

    /** Session 屬性名稱：TOTP 是否已驗證（Boolean；false 表示帳密已過但 TOTP 尚未通過） */
    public static final String SESSION_VERIFIED = "TOTP_VERIFIED";

    /** TOTP 驗證頁路徑 */
    public static final String VERIFY_PATH = "/totp/verify";

    /**
     * 判斷這次請求是否需要被攔截並導向 TOTP 驗證頁。
     *
     * @param request  HTTP 請求
     * @param response HTTP 回應
     * @param chain    過濾鏈
     * @throws ServletException Servlet 處理失敗時拋出
     * @throws IOException      I/O 失敗時拋出
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean loggedIn = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
        HttpSession session = request.getSession(false);
        if (loggedIn && session != null && Boolean.FALSE.equals(session.getAttribute(SESSION_VERIFIED))
                && !isExempt(request.getServletPath())) {
            response.sendRedirect(request.getContextPath() + VERIFY_PATH);
            return;
        }
        chain.doFilter(request, response);
    }

    /**
     * 不需要先通過 TOTP 就能存取的路徑：驗證頁本身、登出、靜態資源、錯誤頁。
     *
     * @param path 請求的 Servlet 路徑
     * @return 屬於豁免路徑則為 true
     */
    private boolean isExempt(String path) {
        return path.equals(VERIFY_PATH) || path.equals("/logout") || path.equals("/error")
                || path.startsWith("/css/");
    }
}
