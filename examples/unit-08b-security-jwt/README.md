# Unit 08b - Spring Security + JWT

## 這個範例示範什麼

一個**無狀態**的登入與授權範例：用 Spring Security 6 + JWT 保護 Member API。

- 註冊、登入，密碼用 **BCrypt** 雜湊儲存（不存明碼）
- 登入成功簽發 **JWT**（內含帳號、角色、到期時間）
- `JwtAuthenticationFilter` 驗證每個請求的 `Authorization: Bearer <token>`
- 角色授權：登入即可查詢；**新增、刪除會員只有 ADMIN** 可以
- 分清楚 **401（還沒登入）** 與 **403（登入了但權限不足）**
- CORS 只允許設定的前端網址；JWT secret 從環境變數讀取
- Swagger UI 右上角 **Authorize** 可以貼上 token 直接測試

## 先決條件（clone 之後要做什麼）

只需要 JDK 17 與 Maven，**不需要安裝資料庫**（H2 記憶體資料庫，啟動時自動建表）、也**不需要設定任何環境變數**（有只給本機練習用的預設值）。

## 專案結構

```text
com.juitlearn.example.unit08b
├── Unit08bApplication
├── config/
│   ├── SecurityConfig        過濾鏈：無狀態、路徑與角色規則、401／403 的 JSON 回應、CORS、BCrypt
│   ├── OpenApiConfig         Swagger 的 Bearer token 設定
│   ├── DataInitializer       啟動時建立示範帳號與會員（BCrypt 雜湊無法寫死在 SQL）
│   └── StartupLinkPrinter    啟動後印出 Swagger 連結與示範帳號
├── security/
│   ├── JwtService            簽發與驗證 token
│   └── JwtAuthenticationFilter  讀取 Bearer token，建立登入狀態
├── controller/               AuthController（公開）、MemberController（受保護）
├── service/                  AuthService、MemberService
├── repository/               AppUserRepository、MemberRepository
├── entity/                   AppUser、Role、Member
├── dto/                      RegisterRequest、LoginResponse、MemberRequest
└── exception/                統一錯誤格式 {"code","message"}
```

## 整體流程

```mermaid
sequenceDiagram
    participant C as 用戶端
    participant F as JwtAuthenticationFilter
    participant S as SecurityFilterChain 授權規則
    participant A as Controller
    C->>A: POST /api/auth/login（帳號、密碼）
    A-->>C: 200 {token, expiresIn, username, role}
    C->>F: GET /api/members + Authorization: Bearer token
    F->>F: 驗簽章與期限，建立登入狀態
    F->>S: 繼續
    S->>A: 已登入且角色符合 → 放行
    A-->>C: 200
    C->>F: DELETE /api/members/1（USER 的 token）
    F->>S: 繼續
    S-->>C: 403 FORBIDDEN（已登入但不是 ADMIN）
    C->>F: GET /api/members（沒帶 token）
    S-->>C: 401 UNAUTHORIZED
```

## 怎麼執行

```bash
cd examples/unit-08b-security-jwt
mvn spring-boot:run
```

啟動後 terminal 會印出 Swagger 連結與示範帳號：`admin/admin123`（ADMIN）、`user/user123`（USER）。

用 curl 走一遍：

```bash
# 1. 登入，取得 token
curl -s -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}'

# 2. 沒帶 token → 401
curl -i http://localhost:8080/api/members

# 3. 帶 token 查詢 → 200（把 <token> 換成上一步的 token）
curl -i http://localhost:8080/api/members -H "Authorization: Bearer <token>"

# 4. USER 刪除 → 403；改用 admin 的 token 才會是 204
curl -i -X DELETE http://localhost:8080/api/members/1 -H "Authorization: Bearer <token>"
```

或開 <http://localhost:8080/swagger-ui.html>，先呼叫 `/api/auth/login`，複製 `token`，按右上角 **Authorize** 貼上，再測其他 API。

## 設定

| 設定 | 環境變數 | 預設值 | 說明 |
|---|---|---|---|
| `app.jwt.secret` | `JWT_SECRET` | 開發用字串 | 簽章金鑰，至少 32 字元。**正式環境一定要用環境變數覆蓋，不可寫進版本庫** |
| `app.jwt.expiration-minutes` | `JWT_EXPIRATION_MINUTES` | 60 | token 有效分鐘數 |
| `app.cors.allowed-origins` | `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | 允許的前端網址，多個用逗號分隔 |

## 核心概念

| 概念 | 在哪裡看 |
|---|---|
| 無狀態：不用 Session，每個請求靠 token | `SecurityConfig` 的 `SessionCreationPolicy.STATELESS` |
| 為何可以關閉 CSRF | 不用 Cookie 保存登入狀態（`SecurityConfig` 的註解） |
| 密碼只存 BCrypt，用 `matches` 比對 | `AuthService.login` |
| 帳號不存在與密碼錯誤用同一個訊息 | `AuthService.login`（不洩漏帳號是否存在） |
| 註冊的角色固定是 USER | `AuthService.register`（避免自己註冊成 ADMIN） |
| 401 vs 403 | `SecurityConfig` 的 `authenticationEntryPoint` 與 `accessDeniedHandler` |

## 注意

- 這是教學範例：token 沒有做「登出即失效」（需要黑名單，屬進階主題）。
- 前端怎麼保存 token、遇到 401 怎麼處理，請看講義的前端銜接段落。

## 測試

```bash
mvn test
```

共 13 個自動化測試（JWT 規則 4 個、登入與授權流程 9 個）。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-08b-security-jwt/README.md](../../docs/unit-08b-security-jwt/README.md)
