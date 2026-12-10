package com.juitlearn.example.unit08b.config;

import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/** 啟動完成後在 terminal 印出入口連結與示範帳號，學員可直接點擊或複製。 */
@Component
public class StartupLinkPrinter implements ApplicationListener<WebServerInitializedEvent> {

    /**
     * Web 伺服器啟動完成時觸發。
     *
     * @param event 啟動完成事件，可取得實際連接埠
     */
    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        System.out.println();
        System.out.println("  >>> Startup complete");
        System.out.println("  Swagger UI : http://localhost:" + port + "/swagger-ui.html");
        System.out.println("  Demo users : admin/admin123 (ADMIN), user/user123 (USER)");
        System.out.println();
    }
}
