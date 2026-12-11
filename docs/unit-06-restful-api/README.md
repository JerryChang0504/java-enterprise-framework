# 06. RESTful API

> 原始講義：https://hackmd.io/FpBqe-uXRsyGdB_AQdGy7w

## 學習目標

- 理解前後端分離與 RESTful 設計原則
- 熟悉常用回應格式、狀態碼與 CORS 設定

## 課堂重點

- 前後端分離：前後端各自獨立開發、測試、部署，各自選擇技術棧（如前端 React／Vue／Angular，後端 Spring Boot／Django）
- JSON 是前後端交換資料的主流格式：字串與屬性名稱都需用雙引號，最外層須是單一物件或單一陣列
- RESTful 設計：每個資源有唯一 URI，資源命名用名詞而非動詞；用標準 HTTP 方法表達操作（GET／POST／PUT／PATCH／DELETE）；REST 是無狀態的，每次請求需攜帶完整所需資訊
- 常見 HTTP 狀態碼：200（成功）、201（已建立）、400（請求錯誤）、401（未驗證）、403（禁止存取）、404（找不到）、405（方法不允許）、500（伺服器錯誤）；實務上團隊常有自己的慣例，優先依團隊規範
- `@ResponseBody` 把方法回傳值轉成 JSON 等格式；`@RestController` 是 `@Controller` + `@ResponseBody` 的組合
- 測試工具：Postman、Swagger UI；可用 SpringDoc OpenAPI 整合 Swagger UI（依 Spring Boot 版本選對應套件版本），`@Operation` 可設定 API 的摘要、說明與分類標籤
- REST 常用註解：`@GetMapping`／`@PostMapping`／`@PutMapping`／`@DeleteMapping`／`@PatchMapping`；參數註解：`@PathVariable`、`@RequestParam`、`@RequestBody`；`ResponseEntity` 可完整控制回應內容、狀態碼與標頭
- 統一回應格式：有些團隊固定回傳 HTTP 200，實際結果放在 body 裡，讓前端統一在成功分支處理；常見做法是設計通用的 `ApiResponse<T>` 包裝，搭配 success／error 靜態工廠方法
- CORS：瀏覽器同源政策預設擋掉跨來源請求，需由伺服器端開放；出現「缺少 `Access-Control-Allow-Origin`」錯誤即是此問題；解法包含 `@CrossOrigin`、全域 `CorsRegistry` 設定、或 `CorsFilter`；若使用 Session Cookie，後端要開 `allowCredentials`、前端要設 `withCredentials`

## 最小範例：一支 REST API

```java
@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService service;                 // 建構子注入（unit-01）
    public MemberController(MemberService service) { this.service = service; }

    @GetMapping("/{id}")                                 // GET /api/members/1
    public MemberResponse get(@PathVariable Long id) {
        return service.findById(id);                     // 回傳物件 → 自動轉成 JSON
    }

    @PostMapping                                         // POST /api/members
    @ResponseStatus(HttpStatus.CREATED)                  // 成功回 201 而不是 200
    public MemberResponse create(@Valid @RequestBody MemberRequest req) {   // @RequestBody：JSON → 物件
        return service.create(req);
    }
}
```

請求與回應長這樣：

```mermaid
sequenceDiagram
    participant F as 前端 / Postman
    participant C as MemberController
    participant S as MemberService
    F->>C: POST /api/members  { "name": "王小明", "email": "wang@example.com" }
    C->>S: create(req)
    S-->>C: MemberResponse
    C-->>F: 201 Created  { "id": 1, "name": "王小明", "email": "wang@example.com" }
```

## 全域例外處理：`@RestControllerAdvice`

Service 找不到資料時會丟例外。如果每個 Controller 方法都自己 `try/catch`，程式會又長又重複。Spring 的做法是：**在一個類別集中處理，所有 Controller 共用**。

```java
@RestControllerAdvice                                    // 對所有 Controller 生效
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)           // 遇到這種例外就走這裡
    @ResponseStatus(HttpStatus.NOT_FOUND)                // 回 404
    public Map<String, String> notFound(NotFoundException e) {
        return Map.of("code", "NOT_FOUND", "message", e.getMessage());
    }
}
```

```mermaid
flowchart LR
    C["Controller 丟出 NotFoundException"] --> H["@ExceptionHandler 接住"] --> R["回 404 與 { code, message }"]
```

前端只要統一讀 `{ code, message }` 就能顯示錯誤。unit-09 會再說明它為什麼能「攔截」所有 Controller（底層就是 AOP）。

## 補充（進階）：500 兜底、追蹤碼與 log（可追查）

> 第一次學可以先跳過這一節；做期末專題的錯誤處理與查 log 時再回來讀。

前端能顯示正確的錯誤畫面、維運能查到原因，靠的是後端「錯誤格式統一」＋「每個錯誤都留下紀錄」。

```mermaid
flowchart TD
    R["請求進來"] --> F["TraceLogFilter<br/>產生追蹤碼 traceId → MDC、回應標頭 X-Trace-Id"]
    F --> C["Controller / Service"]
    C -- 業務例外 --> H1["@ExceptionHandler<br/>404 / 409 / 403 / 400<br/>log.warn（一行）"]
    C -- 非預期例外 --> H2["@ExceptionHandler(Exception)<br/>500 + traceId<br/>log.error（完整堆疊）"]
    H1 --> J["回應 { code, message }"]
    H2 --> J
    J --> L["TraceLogFilter 記一行<br/>方法 路徑 狀態碼 耗時"]
```

三個重點：

1. **有預期的錯誤用自訂例外 + 對應狀態碼**：`NotFoundException`→404、`ConflictException`（例如重複資料）→409，訊息是給使用者看的。
2. **沒預期的錯誤要有「最後一道防線」**：`@ExceptionHandler(Exception.class)` 回 500，**訊息只寫「系統發生錯誤」與追蹤碼，絕不回傳例外訊息或堆疊**（會洩漏內部資訊）；完整堆疊寫進 log。注意不要吞掉安全例外（`AccessDeniedException` 要交還 Spring Security 回 403），也不要把 Spring 本來就有狀態碼的例外（404 找不到路徑）誤報成 500。
3. **追蹤碼（traceId）串起前後端**：使用者畫面看到「追蹤碼 a1b2c3d4」，維運人員在 `logs/app.log` 搜尋 `a1b2c3d4`，就能找到那一次請求的所有 log 與堆疊。實作用 SLF4J 的 **MDC**（每個執行緒一份的「log 附加欄位」），log 格式 `%X{traceId}` 取出。

**log 層級怎麼選**：`INFO` 正常流程（存取紀錄）、`WARN` 使用者造成或可預期的問題（4xx）、`ERROR` 系統問題（5xx，要有人處理）。**不要把密碼、token、完整請求內容寫進 log。**

查 log 的方式：

```bash
tail -f logs/app.log                 # 即時看
grep "a1b2c3d4" logs/app.log          # 用追蹤碼查一次請求
grep " ERROR " logs/app.log           # 只看錯誤
```

## 常見問題

- 前端回報「CORS 錯誤」時，先確認後端是否正確設定允許的來源與是否需要攜帶憑證

## 範例對應

- 範例：`examples/unit-06-restful-api`（`/api/members`；同時是 unit-17 React 範例串接的對象），執行方式與測試見該資料夾的 `README.md`、`TESTING.md`
- 練習：[`exercises/README.md`](../../exercises/README.md) 第 5 週
