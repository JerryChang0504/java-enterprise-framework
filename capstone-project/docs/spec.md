# 期末實作專案規格:迷你電商系統(個人專題)

> 已依講師決定修訂:**個人完成、JWT 登入、Docker 容器化部署(雲端為選配加分)、測試必做**。
> 技術棧:Spring Boot 3.5 + Spring Security + JPA + Swagger;React 18 + Vite + Router + Context。時數 15 小時(5 堂)。

## 1. 目標
每位學員獨立完成一個前後端分離的迷你電商,並串起課程所有技能:分層、JPA、REST、Transaction、例外處理、Spring Security + JWT、自動化測試、React 路由與狀態、串 API、Docker 容器化。

## 2. 功能需求
| 編號 | 功能 | 必做 | 說明 |
|---|---|---|---|
| F1 | 註冊/登入(JWT) | ✔ | 密碼用 BCrypt;登入回傳 JWT;API 無狀態驗證 |
| F2 | 商品列表與搜尋 | ✔ | 僅顯示上架商品,關鍵字搜尋+分頁 |
| F3 | 商品詳情 | ✔ | 名稱、價格、庫存 |
| F4 | 購物車 | ✔ | 前端 Context 管理 |
| F5 | 結帳建立訂單 | ✔ | 單一 Transaction:建單、明細、扣庫存;庫存不足整筆回滾 |
| F6 | 我的訂單 | ✔ | 只能看自己的訂單 |
| F7 | 後台商品管理 | ✔ | ADMIN 才能新增/修改/上下架 |
| F8 | 訂單狀態流程、圖片上傳、Google 登入、雲端部署 | 加分 | 擇一或多項(雲端部署加 5 分) |

## 3. 資料庫(ER)
沿用 `docs/supplementary/ec`,並修正:加外鍵、價格 `decimal(10,2)`、密碼存雜湊、`order_item.unit_price` 記下單當下價格、表名 `users`。

```mermaid
erDiagram
    USERS ||--o{ ORDERS : places
    ORDERS ||--|{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : "sold as"
    USERS { bigint id PK
            varchar email UK
            varchar password_hash
            varchar name
            varchar role }
    PRODUCT { bigint id PK
              varchar name
              decimal price
              int quantity
              boolean online }
    ORDERS { bigint id PK
             bigint user_id FK
             decimal total_amount
             varchar status
             datetime created_at }
    ORDER_ITEM { bigint id PK
                 bigint order_id FK
                 bigint product_id FK
                 int quantity
                 decimal unit_price }
```

## 4. API 規格
前綴 `/api`;錯誤格式 `{ "code": "STOCK_NOT_ENOUGH", "message": "..." }`;受保護 API 需 Header `Authorization: Bearer <JWT>`。

| Method | Path | 權限 | 說明 | 成功 | 錯誤 |
|---|---|---|---|---|---|
| POST | /api/auth/register | 公開 | 註冊 | 201 | 400、409 Email 重複 |
| POST | /api/auth/login | 公開 | 回傳 `{token, expiresIn, user}` | 200 | 401 |
| GET | /api/products?keyword=&page=&size= | 公開 | 上架商品分頁搜尋 | 200 | — |
| GET | /api/products/{id} | 公開 | 商品詳情 | 200 | 404 |
| POST | /api/orders | USER | 結帳 `{items:[{productId,quantity}]}` | 201 | 400、401、409 庫存不足 |
| GET | /api/orders | USER | 我的訂單 | 200 | 401 |
| GET | /api/orders/{id} | USER | 訂單明細(僅本人) | 200 | 401、403、404 |
| POST | /api/admin/products | ADMIN | 新增商品 | 201 | 400、401、403 |
| PUT | /api/admin/products/{id} | ADMIN | 修改商品 | 200 | 403、404 |
| PATCH | /api/admin/products/{id}/online | ADMIN | 上/下架 | 200 | 403、404 |

## 5. 前端頁面
`/` 列表、`/products/:id`、`/cart`、`/login`、`/register`、`/orders`、`/admin/products`。受保護頁面用 `RequireAuth`;token 存放位置與過期(401)處理需在 README 說明取捨。

## 6. 測試要求(必做,最低門檻)
- **後端**:Service 單元測試(JUnit 5 + Mockito)至少 5 個,須含「庫存不足回滾」;Controller 測試(MockMvc)至少涵蓋登入成功/失敗、未帶 token 回 401、USER 打 admin API 回 403;Repository 測試(`@DataJpaTest`)至少 1 個。
- **前端**:至少 3 個元件/Hook 測試(Vitest + React Testing Library),例如購物車數量計算、登入表單驗證。
- `mvn test`、`npm test` 皆須通過,並在 README 附執行方式。

## 7. 容器化部署要求(主要驗收方式)
- 後端(多階段建置)、前端各提供 `Dockerfile`;提供 `docker-compose.yml` 啟動前端+後端+資料庫(MySQL)。
- **驗收標準:在乾淨環境執行 `docker compose up`,即可從瀏覽器完成註冊、登入、下單**;不需手動建表(初始化 SQL 隨 compose 載入)。
- 機密(JWT secret、DB 密碼)用 `.env` 與環境變數,`.env` 不進版控,提供 `.env.example`;不得寫進映像檔。
- 後端 CORS 與前端 API 網址可由環境變數設定;提供 Swagger 網址。
- README 需含:啟動/停止指令、埠號、常見問題、重置資料庫方式。
- **選配加分(雲端)**:把容器部署到雲端平台並提供公開網址(平台與費用見 `（雲端平台與費用評估由講師另行提供）`),加 5 分。

## 8. 時程(5 堂,個人進行)
| 堂次 | 內容 | 產出 |
|---|---|---|
| 1 | 需求確認、技術骨架 | 專案初始化、ER 與 API 草稿 |
| 2 | 資料庫、Auth(JWT)、商品 API | F1、F2、F3 + 測試 |
| 3 | 訂單與後台 API | F5、F6、F7 + 測試 |
| 4 | 前端串接、前端測試 | F4 與全部頁面 |
| 5 | 容器化與 Demo | docker compose 一鍵啟動、10 分鐘簡報(選配:雲端網址) |

## 9. 評分(100 分)
| 項目 | 配分 | 重點 |
|---|---|---|
| 功能完整度 | 25 | F1~F7 皆可實際操作 |
| 後端品質 | 15 | 分層、DTO、例外處理、Transaction |
| 安全性 | 10 | BCrypt、JWT 驗證、角色授權、無機密外洩 |
| 自動化測試 | 15 | 達 §6 門檻、測試有意義(含失敗情境) |
| 前端品質 | 10 | 元件拆分、路由、Context、載入/錯誤狀態 |
| 容器化部署 | 10 | Dockerfile/compose 一鍵啟動、環境變數管理、README 可重現 |
| API 文件與 README | 10 | Swagger 與實作一致、步驟可重現 |
| 程式規範與 Git | 5 | Javadoc/JSDoc、commit 紀錄 |

## 10. 講師尚待確認（學員可略過）
1. 選配雲端平台是否由講師指定(見 `（雲端平台與費用評估由講師另行提供）`)。
2. 加分項目的加分比例。
3. 選配雲端若用 PostgreSQL,需補 postgres profile(目前為 h2/mysql/oracle)。
