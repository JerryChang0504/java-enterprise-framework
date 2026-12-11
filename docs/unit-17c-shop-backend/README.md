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

## 5. 補充：課程可能沒教到的技巧

- **JPA 關聯**：`@ManyToOne`／`@OneToMany(mappedBy, cascade)`；`ShopOrder` 存檔時 `cascade = ALL` 會連同明細一起寫入。
- **`spring.sql.init`**：啟動時自動執行 `schema.sql`／`data.sql`；搭配 `ddl-auto=validate` 讓 Hibernate 只檢查、不建表。
- **`CommandLineRunner`**：啟動後建立示範帳號（BCrypt 雜湊每次不同，不能寫死在 SQL）。
- **從 `Authentication` 取登入者**：Controller 參數直接宣告 `Authentication auth`，`auth.getName()` 就是 JWT 的 subject（會員 id）。
- **`@ActiveProfiles("h2")`**：測試不需要 MySQL。

## 6. 自己動手

1. 新增 `GET /api/admin/orders`（ADMIN 看全部訂單）並補 MockMvc 測試。
2. 訂單加上狀態流程（CREATED → PAID → SHIPPED）。
3. 把 `unit-17b` 前端切到 `npm run dev:api`，走完註冊、登入、下單。
