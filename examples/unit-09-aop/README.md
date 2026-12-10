# Unit 09 - Spring AOP

## 這個範例示範什麼

`LoggingAspect` 用 `@Around` 攔截 `service` 套件下所有方法的執行，
在呼叫前後印出日誌並計算花費時間，而 `ReportService` 本身完全不需要
寫任何跟「記錄日誌」有關的程式碼——這就是 AOP（切面導向程式設計）
「把橫切關注點（logging、計時、權限檢查等）抽出來」的核心概念。

## 專案結構

```
com.juitlearn.example.unit09
├── Unit09Application.java            應用程式進入點（@SpringBootApplication）
├── controller/ReportController      GET /report（@RestController）
├── service/ReportService            被 AOP 攔截的業務邏輯（@Service）
├── aspect/LoggingAspect             切面：在 Service 方法前後記錄日誌（@Aspect）
└── config/StartupLinkPrinter        啟動完成後在 terminal 印出入口頁面連結
```

`LoggingAspect` 不被任何類別呼叫，由 Spring AOP 在執行期間自動織入 `service` 的方法。

## 怎麼執行

1. 用 VS Code 開啟 `unit-09-aop/`
2. 執行 `Unit09Application.java` 或 `mvn spring-boot:run`
3. 呼叫 `curl "http://localhost:8080/report?name=月報"`
4. 觀察 Console 輸出，應該會看到 `[AOP] 呼叫前...` 跟
   `[AOP] 呼叫後...花費 3xxms` 兩行，印證 Aspect 確實包住了
   `ReportService.generate()` 的執行

## API 文件（Swagger）

打開 <http://localhost:8080/swagger-ui.html> 可以看到 `Report` 這組
API 的說明並直接測試（對照 `docs/unit-06b-swagger/README.md`）。

## 測試

```bash
mvn test
```

共 3 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-09-aop/README.md](../../docs/unit-09-aop/README.md)
