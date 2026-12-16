# 期末專題 迷你商店後端：測試流程說明

> 對應範例：[`capstone-project/backend`](README.md)

## 1. 這份測試在驗證什麼

共 **40 個測試**：`JwtServiceTest`（4，token 簽發/過期）、`ErrorHandlingTest`（4，500 兜底、追蹤碼、log、400/404）、`OrderServiceTest`（4，Mockito，結帳規則）、`AuthServiceTest`（1，Mockito，帳號不存在也做 BCrypt 比對）、`PasswordResetServiceTest`（1，Mockito，過期 token 被拒且不動密碼）、`OrderConcurrencyTest`（1，8 人同時搶最後 1 件，驗證悲觀鎖不超賣；拿掉鎖會變紅）、`ShopApiTest`（25，MockMvc 整合：登入、401/403/409、結帳與回滾、他人訂單、後台全部訂單（ADMIN 才可看）、Email 不分大小寫、小寫 bearer、登入紀錄（成功/失敗都記，只有 ADMIN 能查）、CORS 允許任何 localhost 埠、商品分類：多重標籤、依分類篩選、分類管理僅 ADMIN、名稱不可重複、改名同步反映到商品、刪除分類不刪商品、忘記密碼：Email 有無註冊回應一致、完整重設流程、token 只能用一次、重新申請後舊連結失效、無效 token 與太短密碼被拒）。

```mermaid
flowchart LR
    A["JUnit 5 + MockMvc"]:::tool --> B["Controller / Security / Service / Repository（真的執行）"]:::real --> C["H2 記憶體資料庫（取代 MySQL）"]:::fake
    classDef tool fill:#dbeafe,stroke:#2563eb,color:#111
    classDef real fill:#dcfce7,stroke:#16a34a,color:#111
    classDef fake fill:#fef9c3,stroke:#ca8a04,color:#111
```

🟦 測試工具　🟩 真的執行　🟨 被取代（測試用 `@ActiveProfiles("h2")`，不需要 MySQL）。

## 2. 逐步操作

```bash
cd capstone-project/backend
mvn test
```

預期：`Tests run: 40, Failures: 0, Errors: 0` 與 `BUILD SUCCESS`。只跑一個：`mvn test -Dtest=ShopApiTest#insufficientStockReturns409AndRollsBackEverything`。

## 3. 重點案例：庫存不足整筆回滾

```mermaid
sequenceDiagram
    participant T as 測試
    participant O as OrderService（@Transactional）
    participant DB as H2
    T->>O: 結帳 [商品1 ×1, 商品3 ×99]
    O->>DB: 商品1 扣 1（尚未提交）
    O-->>T: 商品3 庫存不足 → 丟出 StockNotEnoughException
    O->>DB: 整個 Transaction 回滾
    T->>DB: 查商品1 庫存 = 原本的值
```

### 錯誤處理與 log 的案例

`ErrorHandlingTest` 用測試專用的 `BoomController` 故意丟出 `IllegalStateException("secret-internal-detail")`，驗證：回 500 與 `traceId`；回應內容**不含** `secret-internal-detail`；`X-Trace-Id` 標頭與回應中的追蹤碼相同；log（用 `OutputCaptureExtension` 擷取）有 `ERROR`、堆疊與同一個 `[traceId]`。

## 4. 選做：故意弄壞一行

| 弄壞什麼 | 預期失敗 |
|---|---|
| 把 `OrderService.checkout` 上的 `@Transactional` 拿掉 | 「庫存不足…整筆回滾」 |
| `SecurityConfig` 把 `.hasRole("ADMIN")` 拿掉 | 「一般會員打後台 API 回 403」 |
| `OrderService.getMine` 的 owner 檢查拿掉 | 「不能查看別人的訂單」 |
| 把 `GlobalExceptionHandler.handleUnexpected` 裡的 `log.error(...)` 拿掉 | 「非預期錯誤…且被記錄」 |

## 5. 手動驗證 MySQL

`docker compose up -d` → `mvn spring-boot:run` → 開 http://localhost:8080/swagger-ui.html ，用 `/api/auth/login` 取得 token，按右上角 Authorize 貼上後呼叫 `/api/orders`。

## 6. 手動驗證 log

`mvn spring-boot:run` 後呼叫幾個 API，開 `logs/app.log`：每行有 `[追蹤碼]`；故意用錯誤密碼登入，會看到 `WARN ... POST /api/auth/login -> 401`。

## 7. 常見問題

| 現象 | 處理 |
|---|---|
| `Communications link failure` | MySQL 沒啟動：`docker compose up -d` 並等健康檢查通過 |
| `Access denied for user` | 檢查 `DB_USERNAME`/`DB_PASSWORD` |
| 中文變亂碼 | 確認 `spring.sql.init.encoding=UTF-8` 與連線字串 `characterEncoding=UTF-8` |
