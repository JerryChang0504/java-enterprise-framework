# Unit 17c：迷你商店後端（期末專題後端怎麼做）

> 範例：[`examples/unit-17c-shop-backend`](../../examples/unit-17c-shop-backend)　｜　測試：[TESTING.md](../../examples/unit-17c-shop-backend/TESTING.md)　｜　前端：[unit-17b](../unit-17b-shop-frontend/README.md)

## 學習目標

1. 依規格 §4 的 API 表，拆出 Entity、Repository、Service、Controller 與 DTO。
2. 把 JWT 登入、角色授權、結帳 Transaction、統一錯誤格式組成一個完整後端。
3. 用 MySQL 當資料庫、用 H2 做測試，並用 profile 切換。

## 1. 從規格到程式

```mermaid
flowchart TD
    S["規格 §4 的 10 支 API"] --> C["controller/：Auth、Product、Order、AdminProduct"]
    C --> V["service/：AuthService、ProductService、OrderService"]
    V --> R["repository/：ShopUser、Product、ShopOrder"]
    R --> E["entity/：ShopUser、Product、ShopOrder、OrderItem"]
    SEC["security/：JwtService、JwtAuthenticationFilter + config/SecurityConfig"] --> C
    EX["exception/：GlobalExceptionHandler（{code,message}）"] --> C
```

## 2. 授權規則一覽

| 路徑 | 規則 | 沒達成時 |
|---|---|---|
| `/api/auth/**`、`GET /api/products/**` | 公開 | — |
| `/api/orders/**` | 已登入；會員 id 取自 JWT | 401 |
| 看別人的訂單 | 只能看自己的 | 403 |
| `/api/admin/**` | ADMIN | 401（沒登入）／403（不是 ADMIN） |

## 3. 結帳為什麼要 Transaction

```mermaid
sequenceDiagram
    participant FE as 前端
    participant OS as OrderService.checkout（@Transactional）
    participant DB as MySQL
    FE->>OS: POST /api/orders [A×1, B×99]
    OS->>DB: A 庫存 -1
    OS->>DB: 檢查 B 庫存：不足！
    OS-->>FE: 409 STOCK_NOT_ENOUGH
    OS->>DB: 整筆回滾（A 庫存回復）
```

另外兩個設計重點：`order_item.unit_price` 記錄下單當下價格；會員 id 一律從 token 取，**不信任前端傳來的 userId**。

## 4. 資料庫：MySQL 為主、H2 輔助

| | MySQL（預設） | H2（`h2` profile／測試） |
|---|---|---|
| 啟動 | `docker compose up -d` 後 `mvn spring-boot:run` | `-Dspring-boot.run.profiles=h2` |
| 建表 | `sql/mysql/schema.sql`（啟動時重建） | `sql/h2/schema.sql` |
| 帳密 | 環境變數 `DB_USERNAME`／`DB_PASSWORD` | 不需要 |

## 5. 錯誤處理與 log：出事時查得到

後端所有錯誤都回 `{code, message}`；非預期錯誤回 500 與**追蹤碼**，完整堆疊寫進 `logs/app.log`，使用者把追蹤碼給你就能查：

```mermaid
sequenceDiagram
    participant U as 使用者畫面
    participant BE as 後端
    participant LOG as logs/app.log
    U->>BE: 請求
    BE->>BE: TraceLogFilter 產生 traceId=a1b2c3d4
    BE->>BE: Service 丟出非預期例外
    BE->>LOG: ERROR [a1b2c3d4] 完整堆疊
    BE-->>U: 500 { code: INTERNAL_ERROR, traceId: a1b2c3d4 }
    U->>U: 顯示「系統發生錯誤（追蹤碼 a1b2c3d4）」
    Note over LOG: 維運：grep a1b2c3d4 logs/app.log
```

詳細概念見 [unit-06 補充：統一錯誤處理、500 兜底與 log](../unit-06-restful-api/README.md)。

## 補充內容在哪一章

| 技巧 | 章節 |
|---|---|
| profile、環境變數、`spring.sql.init`、`CommandLineRunner`、log 設定 | [unit-02](../unit-02-springboot-intro/README.md) |
| 統一錯誤處理、500 兜底、追蹤碼、log 層級 | [unit-06](../unit-06-restful-api/README.md) |
| `@ActiveProfiles("h2")`、測試錯誤處理、驗證 log | [unit-06c](../unit-06c-testing/README.md) |
| JPA 關聯與 cascade | [unit-07](../unit-07-db-access/README.md) |
| 登入者只信 token、403 與 404 的判斷 | [unit-08b](../unit-08b-security-jwt/README.md) |

## 6. 自己動手

1. 新增 `GET /api/admin/orders`（ADMIN 看全部訂單）並補 MockMvc 測試。
2. 訂單加上狀態流程（CREATED → PAID → SHIPPED）。
3. 把 `unit-17b` 前端切到 `npm run dev:api`，走完註冊、登入、下單。
