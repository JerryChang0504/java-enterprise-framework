# 期末專題後端：迷你商店後端怎麼做

> 範例：[`capstone-project/backend`](../backend)　｜　測試：[TESTING.md](../backend/TESTING.md)　｜　前端：[frontend](frontend.md)

## 學習目標

1. 依規格 §4 的 API 表，拆出 Entity、Repository、Service、Controller 與 DTO。
2. 把 JWT 登入、角色授權、結帳 Transaction、統一錯誤格式組成一個完整後端。
3. 用 MySQL 當資料庫、用 H2 做測試，並用 profile 切換。

## 1. 從規格到程式

```mermaid
flowchart TD
    S["規格 §4 的 10 支 API（＋規格外加項）"] --> C["controller/：Auth、Product、Category、Order、AdminProduct、AdminCategory、AdminOrder、AdminLoginLog"]
    C --> V["service/：AuthService、PasswordResetService、ProductService、CategoryService、OrderService、LoginLogService"]
    V --> R["repository/：ShopUser、Product、Category、ShopOrder、LoginLog、PasswordResetToken"]
    R --> E["entity/：ShopUser、Product、Category、ShopOrder、OrderItem、LoginLog、PasswordResetToken"]
    SEC["security/：JwtService、JwtAuthenticationFilter + config/SecurityConfig"] --> C
    EX["exception/：GlobalExceptionHandler（{code,message}）"] --> C
```

## 2. 授權規則一覽

| 路徑 | 規則 | 沒達成時 |
|---|---|---|
| `/api/auth/**`、`GET /api/products/**`、`GET /api/categories` | 公開 | — |
| `/api/orders/**` | 已登入；會員 id 取自 JWT | 401 |
| 看別人的訂單 | 只能看自己的 | 403 |
| `/api/admin/**` | ADMIN | 401（沒登入）／403（不是 ADMIN） |
| 登入紀錄 | 每次 `POST /api/auth/login` 寫一筆 `login_log`（成功、`UNKNOWN_EMAIL`、`BAD_PASSWORD`、來源 IP）；查詢走 `GET /api/admin/login-logs` | 同 `/api/admin/**` |
| 商品分類 | 商品與分類是**多對多**（一個商品多個標籤）：`category` 表存名稱（不可重複），`product_category` 中間表只存兩邊的 id，所以分類改名會同步反映到所有商品；刪除分類會先刪中間表的對應列，商品不受影響。查詢 `GET /api/products?category=id`，管理走 `/api/admin/categories`（ADMIN） | 同 `/api/admin/**` |
| 忘記密碼（教學版） | `POST /api/auth/forgot-password` 不論 Email 有沒有註冊都回同一句話（不洩漏帳號是否存在）；有註冊時產生一次性 token（32 位元組隨機、**資料庫只存 SHA-256 雜湊**、15 分鐘有效、重新申請後舊連結失效），**重設連結印在後端 log 代替寄信**。`POST /api/auth/reset-password` 用 token 設新密碼，成功後 token 作廢（無效、用過、過期都回 400 `INVALID_RESET_TOKEN`）。正式系統要改成寄 Email，且連結不能出現在 log 或 API 回應 | 公開 |

### 密碼的保護：為什麼開發者工具的 Network 看得到明碼？

在瀏覽器開發者工具打開登入請求，會看到 payload 裡的密碼是明碼。**這是正常的**：瀏覽器必須把密碼送給伺服器，伺服器才有東西可以比對；你看到的是自己瀏覽器裡的資料，別人看不到。

| 階段 | 怎麼保護 | 本專案 |
|---|---|---|
| 傳輸中（瀏覽器 → 伺服器） | **HTTPS**（加密連線） | 本機開發是 `http://localhost`，資料不會離開你的電腦；**正式上線一定要 HTTPS**（由 nginx 或雲端負載平衡器處理憑證），否則同一個 Wi-Fi 的人可以攔截登入請求 |
| 存放（資料庫） | 只存 **BCrypt 雜湊**，不存明碼 | `users.password_hash`；登入用 `PasswordEncoder.matches` 比對，回應不含雜湊 |
| 記錄（log） | 密碼不能進 log | 請求物件只有 `@Getter/@Setter`，沒有 `@Data`／`toString`，且程式沒有把密碼寫進 log |

**常見誤解：在前端先把密碼雜湊再送會更安全。** 不會：那個雜湊就變成「新的密碼」，攔截到的人照樣拿它登入，只是多此一舉。真正該做的是 HTTPS。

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

### 並行結帳：悲觀鎖防超賣

兩個人同時買最後 1 件時，如果各自先「讀庫存」再「寫回」，兩邊都會讀到 1 而都成功，造成超賣。做法是讀商品時加鎖（`SELECT ... FOR UPDATE`，JPA 的 `@Lock(PESSIMISTIC_WRITE)`），讓同一商品的結帳排隊；多個品項依商品 id 排序逐筆上鎖，避免互相等待（死結）。

```mermaid
sequenceDiagram
    participant A as 買家 A
    participant B as 買家 B
    participant DB as 資料庫
    A->>DB: 鎖定商品 X（庫存 1）
    B->>DB: 想鎖定商品 X → 等待
    A->>DB: 扣庫存成功、commit、放鎖
    DB-->>B: 取得鎖，讀到庫存 0
    B-->>B: 庫存不足 → 409
```

`OrderConcurrencyTest` 用 8 個執行緒搶最後 1 件，驗證只有 1 個成功；拿掉鎖測試就會變紅。

另外兩個設計重點：`order_item.unit_price` 記錄下單當下價格；會員 id 一律從 token 取，**不信任前端傳來的 userId**。

## 4. 資料庫：MySQL 為主、H2 輔助

| | MySQL（預設） | H2（`h2` profile／測試） |
|---|---|---|
| 啟動 | `docker compose up -d` 後 `mvn spring-boot:run` | `-Dspring-boot.run.profiles=h2` |
| 建表 | Hibernate `ddl-auto=update`（啟動時建立／補欄位，保留資料）；對應 DDL 在 `sql/mysql/schema.sql`（僅供參考，不會執行） | `sql/h2/schema.sql`（每次全新，啟動時執行） |
| 帳密 | 環境變數 `DB_USERNAME`／`DB_PASSWORD` | 不需要 |

資料表關係（商品與分類多對多，其餘表見 `schema.sql`）：

```mermaid
erDiagram
    users ||--o{ orders : 下單
    orders ||--|{ order_item : 包含
    product ||--o{ order_item : 被購買
    product }o--o{ category : product_category
    users ||--o{ password_reset_token : 忘記密碼
    users ||--o{ login_log : 登入紀錄
```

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

詳細概念見 [unit-06 的統一錯誤處理、500 兜底與 log](../../docs/unit-06-restful-api/README.md)。

## 補充內容在哪裡

這些技巧已寫進各單元講義（通用寫法），索引見 [專題用到的技巧](techniques.md)：

| 技巧 | 對應單元 |
|---|---|
| profile、環境變數、`spring.sql.init`、`CommandLineRunner`、log 設定 | unit-02 |
| 統一錯誤處理、500 兜底、追蹤碼、log 層級 | unit-06 |
| `@ActiveProfiles("h2")`、測試錯誤處理、驗證 log | unit-06c |
| JPA 關聯與 cascade | unit-07 |
| 登入者只信 token、403 與 404 的判斷 | unit-08b |

## 6. 自己動手

1. 新增 `GET /api/admin/orders`（ADMIN 看全部訂單）並補 MockMvc 測試。
2. 訂單加上狀態流程（CREATED → PAID → SHIPPED）。
3. 把 `frontend` 前端切到 `npm run dev:api`，走完註冊、登入、下單。
