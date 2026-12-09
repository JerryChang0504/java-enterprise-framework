package com.juitlearn.example.googlelogin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import com.juitlearn.example.googlelogin.service.GoogleOidcUserService;

/**
 * Spring Security 設定：哪些路徑公開、哪些需登入／ADMIN，以及 Google 登入（oauth2Login）的行為。
 */
@Configuration
public class SecurityConfig {

    /**
     * 定義安全過濾鏈。
     *
     * <ul>
     *   <li>公開：首頁、靜態資源、錯誤頁、Swagger UI 與 OpenAPI 文件</li>
     *   <li>ADMIN：/admin/**、/api/users/**</li>
     *   <li>其餘需登入；/api/** 未登入時回 401（而非導向 Google 登入頁）</li>
     * </ul>
     *
     * @param http                  Spring Security 的 HttpSecurity 建構器
     * @param googleOidcUserService 登入後把使用者寫入資料庫並指派本地角色的服務
     * @return 安全過濾鏈
     * @throws Exception 設定失敗時拋出
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, GoogleOidcUserService googleOidcUserService)
            throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/css/**", "/error",
                        "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/admin/**", "/api/users/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        request -> request.getRequestURI().startsWith("/api/"))
                // 其餘（頁面）未登入時導向 Google 授權；必須排在 /api/** 之後，否則第一個註冊的會成為預設
                .defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/oauth2/authorization/google"),
                        request -> true))
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(info -> info.oidcUserService(googleOidcUserService))
                .defaultSuccessUrl("/profile", true))
            .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }
}
