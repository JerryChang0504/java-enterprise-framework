package com.juitlearn.example.totp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

import com.juitlearn.example.totp.security.TotpAuthenticationSuccessHandler;
import com.juitlearn.example.totp.security.TotpVerificationFilter;

/**
 * Spring Security 設定：表單登入（第一因素：帳密）加上 TOTP 攔截過濾器（第二因素：動態碼）。
 */
@Configuration
public class SecurityConfig {

    /**
     * 定義安全過濾鏈。
     *
     * <ul>
     *   <li>公開：首頁、登入頁、靜態資源、錯誤頁；其餘都需登入</li>
     *   <li>表單登入成功後交給 {@link TotpAuthenticationSuccessHandler} 決定要不要走第二步</li>
     *   <li>{@link TotpVerificationFilter} 放在身分載入之後，擋下「帳密通過但 TOTP 未通過」的請求</li>
     * </ul>
     *
     * @param http           Spring Security 的 HttpSecurity 建構器
     * @param successHandler 帳密驗證成功處理器
     * @return 安全過濾鏈
     * @throws Exception 設定失敗時拋出
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, TotpAuthenticationSuccessHandler successHandler)
            throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/css/**", "/error").permitAll()
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(successHandler)
                .permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/"))
            .addFilterAfter(new TotpVerificationFilter(), AnonymousAuthenticationFilter.class);
        return http.build();
    }
}
