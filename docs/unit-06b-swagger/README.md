# 06b. API 文件化：Swagger / OpenAPI

## 學習目標

- 理解為什麼團隊開發需要「活的」API 文件，而不是另外手寫、容易過時的說明檔
- 分清楚 OpenAPI（規範）跟 Swagger UI／Swagger Editor（工具）的關係
- 能在 Spring Boot 3 專案導入 `springdoc-openapi`，並用常用註解補齊文件內容
- 能用 Swagger UI 直接測試既有的 REST API

## 課堂重點

- **為什麼需要 API 文件**：前後端分離之後，後端是前端唯一能依賴的契約。用
  Word／Confluence 手寫文件很快就會跟程式碼脫節（改了程式忘記改文件），理想
  做法是讓文件「從程式碼長出來」——加了新端點、改了欄位，文件自動跟著更新，
  這就是 API-first／文件即程式碼的概念。
- **OpenAPI 與 Swagger 的關係**：OpenAPI Specification（OAS）是一份描述
  REST API 的標準格式（JSON／YAML），定義了有哪些端點、參數、回應格式；
  Swagger 原本是 OpenAPI 的前身，現在泛指圍繞這份規範的工具生態系，最常見
  的就是 **Swagger UI**（把 OpenAPI 文件渲染成可互動的網頁，能直接在瀏覽器
  「Try it out」送請求）。
- **在 Spring Boot 3 導入**：Spring Boot 3.x 用 Jakarta 命名空間，對應要用
  `springdoc-openapi` 的 2.x 版本（1.x 是給 Spring Boot 2／`javax.*` 用的）。
  只要加入 `springdoc-openapi-starter-webmvc-ui` 這個 Maven 依賴，啟動後
  不用寫任何設定就會自動產生：
  - `/v3/api-docs`：原始 OpenAPI 規格（JSON）
  - `/swagger-ui.html`：把上面那份規格渲染出來的互動網頁
  springdoc 會掃描專案裡所有 `@RestController`，依 Controller／方法／DTO
  自動產生對應的文件內容；加註解只是讓內容更完整、更好讀，不加也能動。
- **常用註解**（都來自 `io.swagger.v3.oas.annotations` 這個套件）：
  - `@Tag(name, description)`：放在 Controller 類別上，幫這組 API 分類、
    在 Swagger UI 上形成一個可收合的區塊
  - `@Operation(summary, description)`：放在個別端點方法上，說明這支 API
    在做什麼
  - `@Parameter(description, example)`：說明單一參數（路徑參數、查詢參數）
  - `@Schema(description, example)`：放在 DTO 欄位上，說明這個欄位代表
    什麼、給一個範例值；Java `record` 的每個component 都可以直接加
  - `@ApiResponse(responseCode, description)` / `@ApiResponses({...})`：
    列出這支 API 可能回傳的狀態碼跟各自代表的意思（200 成功、404 找不到、
    400 驗證失敗等）
- **怎麼測試**：打開 Swagger UI，展開任一端點，點 "Try it out"，填入參數
  或 Request Body 後送出，畫面上會直接顯示實際的 HTTP 狀態碼跟回應內容，
  等於內建了一個不用另外裝 Postman 的測試工具（但正式開發中 Postman 跟
  Swagger UI 通常是互補使用，Postman 適合存成一整組測試案例）。

## 常見問題

- 啟動後找不到 `/swagger-ui.html`：先確認依賴版本對不對（Spring Boot 3
  要用 springdoc 2.x），再確認專案裡確實有 `@RestController`（純
  `@Controller` 回傳 HTML 畫面的端點不會出現在這裡）
- 看到的欄位說明是英文預設值、不是自己寫的中文：通常是忘記在對應的
  DTO 欄位或方法上加 `@Schema`／`@Operation`，加了之後畫面才會更新

## 練習案例

1. 先跑 `examples/unit-06b-swagger`，對照 `TaskController`、
   `TaskRequest`、`TaskResponse` 裡的每一個 Swagger 註解，搞清楚每個
   註解分別會反映在 Swagger UI 的哪個地方。
2. 回頭看 `examples/unit-06-restful-api` 的 `MemberController`——它的
   Member API 已經補上了同一套完整註解（`@Tag`／`@Operation`／
   `@ApiResponse`／DTO 上的 `@Schema`），可以直接開 Swagger UI 對照兩邊
   畫面，或是自己先刪掉註解、憑記憶重新補一次再對答案。

## 範例對應

`examples/unit-06b-swagger` 是本單元自己的教學範例（記憶體版 Task
API）；`examples/unit-06-restful-api` 的 Member API 則是把同一套註解
實際套用在「有資料庫、有驗證、前面單元已經建好」的真實案例上。從
本單元開始，後續所有有對外 REST API 的範例（unit-07、unit-08、unit-09，
以及未來的 `capstone-backend`）都會統一加上 `springdoc-openapi` 依賴，
讓每個範例都能直接打開 Swagger UI。

`Task` 是純 POJO（非 JPA Entity），已改用 Lombok `@Data` 撰寫，詳見 `docs/unit-03b-lombok/README.md`。
