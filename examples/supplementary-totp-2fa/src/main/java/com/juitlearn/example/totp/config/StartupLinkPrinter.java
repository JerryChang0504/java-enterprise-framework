package com.juitlearn.example.totp.config;

import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 啟動完成後在 terminal 印出入口頁面連結，讓學員直接點擊開啟。
 *
 * <p>監聽 {@link WebServerInitializedEvent}，因此會拿到內嵌 Tomcat 實際使用的連接埠。</p>
 */
@Component
public class StartupLinkPrinter implements ApplicationListener<WebServerInitializedEvent> {

    /**
     * 內嵌 Web 伺服器啟動完成時觸發，印出入口頁面連結與示範帳號。
     *
     * @param event Web 伺服器初始化完成事件，可取得實際監聽的連接埠
     */
    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        System.out.println();
        System.out.println("  >>> 啟動完成，入口頁面：");
        System.out.println("  入口頁面   : http://localhost:" + port + "/");
        System.out.println("  示範帳號   : alice / password123（尚未啟用 TOTP）、bob / password123（已啟用 TOTP，密鑰見 README）");
        System.out.println();
    }
}
