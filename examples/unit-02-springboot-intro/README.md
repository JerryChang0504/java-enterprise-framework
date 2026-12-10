# Unit 02 - SpringBoot 介紹

## 這個範例示範什麼

第一個 Spring Boot Web 專案：不用另外安裝 Tomcat，`spring-boot-starter-web`
會內嵌一個 Web 伺服器，啟動後就能直接用瀏覽器打一支 REST API。

## 專案結構

```
com.juitlearn.example.unit02
├── Unit02Application.java        應用程式進入點（@SpringBootApplication）
├── controller/HelloController    REST 端點 GET /hello（@RestController）
└── config/StartupLinkPrinter     啟動完成後在 terminal 印出入口頁面連結
```

只有「進入點 + 一個 Controller」，是最小的 Spring Boot Web 專案；設定在 `src/main/resources/application.properties`。

## 怎麼執行

1. 用 VS Code 開啟 `unit-02-springboot-intro/`
2. 執行 `Unit02Application.java`（Run 按鈕）或在終端機跑：
   ```bash
   mvn spring-boot:run
   ```
3. 瀏覽器打開 <http://localhost:8080/hello>，應該會看到招呼文字；
   也可以帶參數試試 <http://localhost:8080/hello?name=Jerry>

## 測試

```bash
mvn test
```

共 2 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-02-springboot-intro/README.md](../../docs/unit-02-springboot-intro/README.md)
