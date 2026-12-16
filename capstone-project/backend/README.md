# 期末專題 迷你商店後端（Spring Boot + JWT + JPA + MySQL）

> 對應前端：[`capstone-project/frontend`](../frontend)　｜　期末規格：[spec.md](../docs/spec.md)　｜　測試流程：[TESTING.md](TESTING.md)

## 這個範例示範什麼

實作期末專題規格 §4 的 10 支 API（加上後台列表 `GET /api/admin/products`、後台全部訂單 `GET /api/admin/orders`、後台登入紀錄 `GET /api/admin/login-logs`、後台分類管理 `/api/admin/categories`），讓 前端可以切到真後端：

| Method | Path | 權限 |
|---|---|---|
| POST | `/api/auth/register`、`/api/auth/login` | 公開 |
| POST | `/api/auth/forgot-password`、`/api/auth/reset-password`（忘記密碼；教學版重設連結印在後端 log，不寄信） | 公開 |
| GET | `/api/products`（可加 `category=分類id` 篩選）、`/api/products/{id}`、`/api/categories`、`/api/version` | 公開 |
| POST/GET | `/api/orders`、`/api/orders/{id}` | 需登入（只能看自己的） |
| GET/POST/PUT/PATCH | `/api/admin/products…` | ADMIN |
| GET | `/api/admin/orders`（全部會員的訂單，含下單會員） | ADMIN |
| POST/PUT/DELETE | `/api/admin/categories…`（新增、改名、刪除分類；名稱重複回 409；刪除只是從商品上拿掉標籤，商品不受影響） | ADMIN |
| GET | `/api/admin/login-logs`（登入紀錄，成功與失敗都記；可用 `success`、`email`、`page`、`size` 篩選，新的在前） | ADMIN |

重點：統一錯誤處理（500 兜底＋追蹤碼）與 log 檔、BCrypt、JWT 無狀態驗證、401／403 區分、結帳單一 Transaction（庫存不足 409 並整筆回滾）、統一錯誤格式 `{code, message}`、Swagger。

```mermaid
flowchart LR
    F["前端<br/>:5173"] -- "/api（Vite proxy）" --> C["Controller"]
    subgraph Spring["Spring Boot :8080"]
        S["JwtAuthenticationFilter<br/>+ SecurityConfig"] --> C --> V["Service<br/>@Transactional"] --> R["Repository (JPA)"]
    end
    R --> D[("MySQL shop_demo")]
```

## 怎麼執行（預設 MySQL）

```bash
cd capstone-project/backend
docker compose up -d          # 只啟動 MySQL（建立資料庫 shop_demo，root/root）
mvn spring-boot:run           # http://localhost:8080/swagger-ui.html
```

已有自己的 MySQL：不必先建資料庫，啟動時 JDBC URL 的 `createDatabaseIfNotExist=true` 會自動建立 `shop_demo`（帳號需有 CREATE 權限），並用環境變數 `DB_USERNAME`、`DB_PASSWORD` 提供帳密。資料表由 Hibernate（`ddl-auto=update`）依 Entity 在啟動時建立或補欄位，重啟不會清掉資料；商品與示範帳號由 `DataInitializer` 在「尚無資料」時才寫入。**這是教學用的簡化：`update` 不會刪欄位也不會改型別，正式系統的結構變更應改用 Flyway 等遷移工具。** 對應的 MySQL DDL 仍保留在 `src/main/resources/sql/mysql/schema.sql`（資料表）與 `data.sql`（商品種子資料），**啟動時不會執行**，只供閱讀、手動建表或日後改用 Flyway 時參考。登入頁的「帶入示範帳號」按鈕與 `user@demo.com`、`admin@demo.com` 也只供教學，正式環境不可內建預設帳密。

不想裝 MySQL：`mvn spring-boot:run -Dspring-boot.run.profiles=h2`（資料只在記憶體）。

示範帳號（與前端 mock 一致）：`user@demo.com / user1234`、`admin@demo.com / admin1234`。

### 設定（環境變數）

| 變數 | 預設 | 說明 |
|---|---|---|
| `DB_USERNAME` / `DB_PASSWORD` | root / root | MySQL 帳密 |
| `JWT_SECRET` | 開發用字串 | 至少 32 字元；正式環境務必覆蓋 |
| `JWT_EXPIRATION_MINUTES` | 60 | token 有效分鐘 |
| `CORS_ALLOWED_ORIGINS` | http://localhost:*（任何 localhost 埠） | 允許的前端網址，可用 `*` 當埠的萬用字元；正式環境請改成實際網域 |
| `FRONTEND_URL` | http://localhost:5173 | 忘記密碼的重設連結裡的前端網址（Vite 換埠時改這裡，連結才會對） |
| `PASSWORD_RESET_EXPIRATION_MINUTES` | 15 | 重設連結有效分鐘數 |

## 版本資訊

`GET /api/version` 回傳 `{version, commit, branch, buildTime}`：版本號與建置時間來自 `spring-boot-maven-plugin` 的 `build-info`，git commit 與分支來自 `git-commit-id-maven-plugin`（沒有 `.git` 資料夾時不報錯，顯示 `unknown`）。啟動時 console 會印出版本與 commit，前端頁尾也會顯示。

## 錯誤處理與 log：出事時查得到

| 層級 | 做法 | 位置 |
|---|---|---|
| 預期的錯誤 | 自訂例外 → 404／409／403／400，回 `{code, message}`，記 `WARN` 一行 | `exception/GlobalExceptionHandler` |
| 非預期的錯誤 | 回 500 `{code: INTERNAL_ERROR, message, traceId}`，**訊息不含內部細節**；完整堆疊記 `ERROR` | 同上（`@ExceptionHandler(Exception.class)`） |
| 追蹤碼 | 每個請求一個 8 碼 traceId，放進 log 每一行與回應標頭 `X-Trace-Id` | `config/TraceLogFilter` |
| 存取紀錄 | `GET /api/orders -> 401 (3 ms)`，4xx 為 WARN、5xx 為 ERROR | `TraceLogFilter` |
| 輸出 | console 與 `logs/app.log`（5MB 輪替、保留 7 份，`logs/` 不進版控） | `application.properties` |

查 log：

```bash
grep "a1b2c3d4" logs/app.log     # 用前端畫面上的追蹤碼，找出那一次請求的所有紀錄
grep " ERROR " logs/app.log      # 只看錯誤
```

不會寫進 log 的東西：密碼、token、請求本文（只記方法與路徑）。

## 對應講義

[docs/backend.md](../docs/backend.md)
