# Unit 17c - 迷你商店後端（Spring Boot + JWT + JPA + MySQL）

> 對應前端：[`unit-17b-shop-frontend`](../unit-17b-shop-frontend)　｜　期末規格：[spec.md](../../capstone-project/docs/spec.md)　｜　測試流程：[TESTING.md](TESTING.md)

## 這個範例示範什麼

實作期末專題規格 §4 的 10 支 API（加上後台列表 `GET /api/admin/products`），讓 unit-17b 前端可以切到真後端：

| Method | Path | 權限 |
|---|---|---|
| POST | `/api/auth/register`、`/api/auth/login` | 公開 |
| GET | `/api/products`、`/api/products/{id}` | 公開 |
| POST/GET | `/api/orders`、`/api/orders/{id}` | 需登入（只能看自己的） |
| GET/POST/PUT/PATCH | `/api/admin/products…` | ADMIN |

重點：BCrypt、JWT 無狀態驗證、401／403 區分、結帳單一 Transaction（庫存不足 409 並整筆回滾）、統一錯誤格式 `{code, message}`、Swagger。

```mermaid
flowchart LR
    F["unit-17b 前端<br/>:5173"] -- "/api（Vite proxy）" --> C["Controller"]
    subgraph Spring["Spring Boot :8080"]
        S["JwtAuthenticationFilter<br/>+ SecurityConfig"] --> C --> V["Service<br/>@Transactional"] --> R["Repository (JPA)"]
    end
    R --> D[("MySQL shop_demo")]
```

## 怎麼執行（預設 MySQL）

```bash
cd examples/unit-17c-shop-backend
docker compose up -d          # 只啟動 MySQL（建立資料庫 shop_demo，root/root）
mvn spring-boot:run           # http://localhost:8080/swagger-ui.html
```

已有自己的 MySQL：建立空資料庫 `shop_demo`，並用環境變數 `DB_USERNAME`、`DB_PASSWORD` 提供帳密。資料表由 `sql/mysql/schema.sql` 在啟動時重建（每次啟動都會重置資料）。

不想裝 MySQL：`mvn spring-boot:run -Dspring-boot.run.profiles=h2`（資料只在記憶體）。

示範帳號（與前端 mock 一致）：`user@demo.com / user1234`、`admin@demo.com / admin1234`。

### 設定（環境變數）

| 變數 | 預設 | 說明 |
|---|---|---|
| `DB_USERNAME` / `DB_PASSWORD` | root / root | MySQL 帳密 |
| `JWT_SECRET` | 開發用字串 | 至少 32 字元；正式環境務必覆蓋 |
| `JWT_EXPIRATION_MINUTES` | 60 | token 有效分鐘 |
| `CORS_ALLOWED_ORIGINS` | http://localhost:5173 | 允許的前端網址 |

## 對應講義

[docs/unit-17c-shop-backend/README.md](../../docs/unit-17c-shop-backend/README.md)
