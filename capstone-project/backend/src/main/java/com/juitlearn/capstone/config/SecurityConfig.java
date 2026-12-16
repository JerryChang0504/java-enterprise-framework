package com.juitlearn.capstone.config;

import com.juitlearn.capstone.security.JwtAuthenticationFilter;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Spring Security 設定：無狀態（不用 Session）、JWT 驗證、路徑與角色授權、CORS。
 * 規則：公開（登入註冊、商品瀏覽）／已登入（訂單）／ADMIN（後台）。
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * 設定過濾鏈。
     *
     * <p>關閉 CSRF 的前提：本 API 不使用 Cookie 保存登入狀態，token 由前端自己放在 Header。</p>
     *
     * @param http Spring Security 設定物件
     * @param jwtFilter JWT 驗證 Filter
     * @return 過濾鏈
     * @throws Exception 設定失敗時
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                        "/h2-console/**", "/error").permitAll()
                // 公開：商品列表與詳情、分類清單（只有 GET）
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/*", "/api/categories", "/api/version").permitAll()
                // 後台：只有 ADMIN
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                // 沒登入（沒帶 token 或 token 無效）→ 401
                .authenticationEntryPoint((req, res, ex) -> writeJson(res, HttpStatus.UNAUTHORIZED,
                        "UNAUTHORIZED", "請先登入"))
                // 已登入但角色不夠 → 403
                .accessDeniedHandler((req, res, ex) -> writeJson(res, HttpStatus.FORBIDDEN,
                        "FORBIDDEN", "沒有權限執行這個操作")))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * 密碼雜湊器（BCrypt，每次雜湊含隨機 salt，要用 matches 比對）。
     *
     * @return BCrypt 雜湊器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * CORS：只允許設定檔列出的前端網址呼叫 API；網址可含萬用字元埠（例如 http://localhost:*），讓 Vite 自動換埠時不用改設定。
     *
     * @param allowedOrigins 以逗號分隔的允許來源
     * @return CORS 設定來源
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(Arrays.asList(allowedOrigins.split(",")));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * 寫出一致格式的 JSON 錯誤回應。
     *
     * @param res HTTP 回應
     * @param status 狀態碼
     * @param code 錯誤代碼
     * @param message 錯誤訊息
     * @throws java.io.IOException 寫出失敗時
     */
    private static void writeJson(jakarta.servlet.http.HttpServletResponse res, HttpStatus status,
                                  String code, String message) throws java.io.IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");
        res.getWriter().write("{\"code\":\"" + code + "\",\"message\":\"" + message + "\"}");
    }
}
