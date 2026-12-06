# Unit 09 - Spring AOP

## 這個範例示範什麼

`LoggingAspect` 用 `@Around` 攔截 `service` 套件下所有方法的執行，
在呼叫前後印出日誌並計算花費時間，而 `ReportService` 本身完全不需要
寫任何跟「記錄日誌」有關的程式碼——這就是 AOP（切面導向程式設計）
「把橫切關注點（logging、計時、權限檢查等）抽出來」的核心概念。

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

## 對應講義

[docs/unit-09-aop/README.md](../../docs/unit-09-aop/README.md)
