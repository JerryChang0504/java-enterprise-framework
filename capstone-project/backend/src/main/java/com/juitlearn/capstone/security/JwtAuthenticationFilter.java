package com.juitlearn.capstone.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 每個請求先經過這個 Filter：讀 {@code Authorization: Bearer xxx}，驗證 token，
 * 有效就把「使用者與角色」放進 SecurityContext；沒帶或無效就什麼都不放，
 * 後面的授權規則會因為「未登入」回 401。
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** token 前綴。 */
    private static final String BEARER = "Bearer ";

    /** JWT 簽發與驗證服務。 */
    private final JwtService jwtService;

    /**
     * 建立 Filter。
     *
     * @param jwtService JWT 服務
     */
    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * 解析 token 並建立登入狀態。
     *
     * @param request HTTP 請求
     * @param response HTTP 回應
     * @param chain 後續過濾鏈
     * @throws ServletException Servlet 錯誤
     * @throws IOException IO 錯誤
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.regionMatches(true, 0, BEARER, 0, BEARER.length())) {   // 認證方案名稱不分大小寫（RFC 7235）
            try {
                Claims claims = jwtService.parse(header.substring(BEARER.length()));
                String role = claims.get("role", String.class);
                var auth = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
