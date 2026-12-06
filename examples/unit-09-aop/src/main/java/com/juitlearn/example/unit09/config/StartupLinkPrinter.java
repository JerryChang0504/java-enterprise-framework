package com.juitlearn.example.unit09.config;

import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 啟動完成後在 terminal 印出入口頁面連結，讓學員不用自己拼網址，
 * 直接點擊（或複製）就能開啟範例的起始畫面。
 *
 * <p>監聽 {@link WebServerInitializedEvent}，因此會拿到內嵌 Tomcat 實際使用的連接埠，
 * 即使 {@code server.port} 被改掉或設為 0（隨機連接埠）也不會印錯。</p>
 */
@Component
public class StartupLinkPrinter implements ApplicationListener<WebServerInitializedEvent> {

    /**
     * 內嵌 Web 伺服器啟動完成時觸發，印出入口頁面連結。
     *
     * @param event Web 伺服器初始化完成事件，可取得實際監聽的連接埠
     */
    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        System.out.println();
        System.out.println("  >>> 啟動完成，入口頁面：");
        System.out.println("  入口頁面   : http://localhost:" + port + "/report?name=月報");
        System.out.println("  Swagger UI : http://localhost:" + port + "/swagger-ui.html");
        System.out.println();
    }
}
