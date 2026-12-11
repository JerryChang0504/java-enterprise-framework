package com.juitlearn.example.unit17c.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.info.GitProperties;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/** 啟動完成後在 terminal 印出入口連結與示範帳號，學員可直接點擊或複製。 */
@Component
public class StartupLinkPrinter implements ApplicationListener<WebServerInitializedEvent> {

    /** 建置資訊（可能不存在）。 */
    private final ObjectProvider<BuildProperties> build;

    /** git 資訊（可能不存在）。 */
    private final ObjectProvider<GitProperties> git;

    /**
     * 建立監聽器。
     *
     * @param build 建置資訊提供者
     * @param git git 資訊提供者
     */
    public StartupLinkPrinter(ObjectProvider<BuildProperties> build, ObjectProvider<GitProperties> git) {
        this.build = build;
        this.git = git;
    }

    /**
     * Web 伺服器啟動完成時觸發。
     *
     * @param event 啟動完成事件，可取得實際連接埠
     */
    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        System.out.println();
        BuildProperties b = build.getIfAvailable();
        GitProperties g = git.getIfAvailable();
        System.out.println("  >>> Startup complete  version " + (b == null ? "unknown" : b.getVersion())
                + "  commit " + (g == null ? "unknown" : g.getShortCommitId()));
        System.out.println("  Swagger UI : http://localhost:" + port + "/swagger-ui.html");
        System.out.println("  Demo users : admin@demo.com/admin1234 (ADMIN), user@demo.com/user1234 (USER)");
        System.out.println();
    }
}
