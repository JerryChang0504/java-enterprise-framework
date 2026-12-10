package com.juitlearn.example.unit18.config;

import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 啟動完成後在 terminal 印出可點擊的入口連結（API 與 Swagger UI）。
 */
@Component
public class StartupLinkPrinter implements ApplicationListener<WebServerInitializedEvent> {

    /**
     * 內嵌 Web 伺服器啟動完成時印出連結。
     *
     * @param event 伺服器啟動事件，可取得實際使用的連接埠
     */
    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        System.out.println();
        System.out.println("  Products API: http://localhost:" + port + "/api/products");
        System.out.println("  Swagger UI  : http://localhost:" + port + "/swagger-ui.html");
        System.out.println();
    }
}
