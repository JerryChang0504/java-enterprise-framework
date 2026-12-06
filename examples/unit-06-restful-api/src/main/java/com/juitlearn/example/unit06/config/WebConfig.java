package com.juitlearn.example.unit06.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 開放 CORS 給本機的 React 開發伺服器（Vite 預設 http://localhost:5173），
 * 讓 unit-17-react-api-integration 範例可以直接從瀏覽器呼叫這個後端的 /api/members。
 *
 * 僅供課程範例使用；正式環境請改用環境變數設定允許的來源，而非寫死在程式碼中。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
