# Unit 06b - API 文件化：Swagger / OpenAPI

## 這個範例示範什麼

一支獨立的 Task（待辦事項）REST API，資料存在記憶體（重啟就會重置），
刻意不碰資料庫，把焦點放在 Swagger／OpenAPI 文件化本身：`TaskController`
示範了 `@Tag`、`@Operation`、`@Parameter`、`@ApiResponse(s)`，兩個 DTO
（`TaskRequest`／`TaskResponse`）則示範了 `@Schema` 怎麼幫每個欄位加上
說明與範例值。

## 專案結構

```
com.juitlearn.example.unit06b
├── Unit06bApplication.java           應用程式進入點（@SpringBootApplication）
├── controller/TaskController         REST API：/api/tasks，帶 @Tag／@Operation
├── service/TaskService               業務邏輯（@Service）
├── store/TaskStore                   記憶體內的資料儲存（不連資料庫）
├── entity/Task                       任務資料模型
├── dto/                              TaskRequest（請求）、TaskResponse（回應）
├── exception/                        TaskNotFoundException、GlobalExceptionHandler
└── config/StartupLinkPrinter         啟動完成後在 terminal 印出入口頁面連結
```

## 怎麼執行

1. 用 VS Code 開啟 `unit-06b-swagger/`
2. 執行 `Unit06bApplication.java`（Run 按鈕）或在終端機跑：
   ```bash
   mvn spring-boot:run
   ```
3. 瀏覽器打開 <http://localhost:8080/swagger-ui.html>，可以看到：
   - `Task` 這個分類標籤（來自 `@Tag`）
   - 每支 API 的摘要、說明、可能的回應碼（來自 `@Operation`／`@ApiResponse`）
   - 展開任一端點後，直接在網頁上「Try it out」送出請求測試
4. 原始的 OpenAPI 規格（JSON）在 <http://localhost:8080/v3/api-docs>

## 練習重點

對照本專案的 `TaskController`／`TaskRequest`／`TaskResponse`，回頭幫
`examples/unit-06-restful-api` 的 `MemberController` 跟
`MemberRequest`／`MemberResponse` 補上同一套註解——這件事已經先做好了，
可以直接對照兩邊的 Swagger UI 畫面，練習時可以先把 unit-06 的註解刪掉，
自己重新補一次再對答案。

## 測試

```bash
mvn test
```

共 4 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-06b-swagger/README.md](../../docs/unit-06b-swagger/README.md)
