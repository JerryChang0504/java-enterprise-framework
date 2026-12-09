# 補充講義：Google OAuth2 登入（OpenID Connect）

> 對應範例：[`examples/supplementary-google-oauth2-login`](../../../examples/supplementary-google-oauth2-login)
> 本單元不計入 96 小時，是 Spring Security 與「第三方登入」的補充教材。

## 目錄

1. 學習目標
2. 整體架構
3. 流程圖
4. API 規格書
5. 資料庫規格書
6. Google OAuth 認證規格書
7. 核心概念
8. 延伸與下一步

## 1. 學習目標

- 理解為什麼用「Google 登入」可以不用自己保存密碼。
- 看懂 OAuth2 Authorization Code Flow 與 OpenID Connect（OIDC）的 ID Token。
- 會在 Google Cloud Console 建立 OAuth Client，並用 Spring Security `oauth2Login` 完成登入。
- 會把第三方帳號對應到本地資料庫（首次登入自動建立使用者、記錄登入紀錄、指派角色）。

## 2. 整體架構

```mermaid
flowchart LR
    B[瀏覽器] -->|1. 點擊 Google 登入| APP
    subgraph APP[Spring Boot 應用]
        SEC[Spring Security<br/>oauth2Login] --> OIDC[GoogleOidcUserService]
        OIDC --> SVC[AppUserService]
        SVC --> REPO[Repository / JPA]
        PC[PageController / UserApiController] --> SVC
    end
    B <-->|2. 授權、同意| G[Google<br/>Authorization Server]
    SEC <-->|3. 以 code 換 token| G
    REPO --> DB[(MySQL<br/>app_user / login_log)]
```

| 層 | 類別 | 職責 |
|---|---|---|
| 設定 | `SecurityConfig` | 路徑權限、oauth2Login、登出 |
| 設定 | `DatabaseShutdownCleaner` | 應用關閉時執行 `drop.sql` 刪表 |
| 安全 | `GoogleOidcUserService` | 登入成功後同步本地使用者並加上 `ROLE_*` |
| 業務 | `AppUserService` | upsert 使用者、寫登入紀錄、決定角色 |
| 資料 | `AppUserRepository`／`LoginLogRepository` | Spring Data JPA |
| 表現 | `PageController`／`UserApiController` | Thymeleaf 頁面與 REST API |

## 3. 流程圖

### 3.1 Authorization Code Flow（登入）

```mermaid
sequenceDiagram
    actor U as 使用者
    participant B as 瀏覽器
    participant A as Spring Boot 應用 (Client)
    participant G as Google (Authorization Server)
    participant D as MySQL

    U->>B: 點「使用 Google 登入」
    B->>A: GET /oauth2/authorization/google
    A-->>B: 302 導向 Google 授權端點（帶 client_id、redirect_uri、scope、state、nonce）
    B->>G: 開啟 Google 登入／同意畫面
    U->>G: 輸入帳密並同意授權
    G-->>B: 302 導回 redirect_uri?code=...&state=...
    B->>A: GET /login/oauth2/code/google?code=...&state=...
    A->>A: 驗證 state（防 CSRF）
    A->>G: POST token 端點（code + client_id + client_secret）
    G-->>A: access_token + id_token
    A->>A: 驗證 ID Token（簽章、iss、aud、exp、nonce）
    A->>G: GET userinfo 端點（帶 access_token）
    G-->>A: sub、name、email、picture
    A->>D: GoogleOidcUserService：upsert app_user、新增 login_log
    A-->>B: 建立 Session，302 導向 /profile
```

### 3.2 登入成功後的本地處理

```mermaid
flowchart TD
    S([收到 OidcUser]) --> Q{app_user 有此 google_sub?}
    Q -- 否 --> C[新增 app_user<br/>created_at = 現在]
    Q -- 是 --> U[更新 email / name / picture]
    C --> R
    U --> R{email 在 app.admin-emails?}
    R -- 是 --> A[role = ADMIN]
    R -- 否 --> K[沿用既有 role，新使用者為 USER]
    A --> L
    K --> L[更新 last_login_at<br/>新增 login_log：時間、IP、User-Agent]
    L --> T[回傳帶 ROLE_xxx 權限的 OidcUser]
```

### 3.3 資料表生命週期

```mermaid
flowchart LR
    S1([啟動]) --> S2[schema.sql<br/>DROP + CREATE 兩張表]
    S2 --> S3[data.sql<br/>載入初始測試資料]
    S3 --> S4[Hibernate validate<br/>檢查 Entity 與表一致]
    S4 --> S5([應用運行])
    S5 --> S6([關閉])
    S6 --> S7[DatabaseShutdownCleaner<br/>執行 drop.sql 刪表]
```

## 4. API 規格書

基底網址：`http://localhost:8080`。認證方式為 Google 登入後的 Session Cookie（`JSESSIONID`）。
`/api/**` 未登入回 **401**（不導向 Google）；頁面路徑未登入則 302 導向 Google 登入。

| Method | Path | 權限 | 說明 | 成功回應 |
|---|---|---|---|---|
| GET | `/` | 公開 | 首頁與登入按鈕 | 200 HTML |
| GET | `/oauth2/authorization/google` | 公開 | 啟動 Google 授權（Spring Security 提供） | 302 → Google |
| GET | `/login/oauth2/code/google` | 公開 | Google 回呼（redirect URI，Spring Security 提供） | 302 → `/profile` |
| GET | `/profile` | 登入 | 個人資料與 ID Token claims | 200 HTML |
| GET | `/admin/users` | ADMIN | 使用者與最近 20 筆登入紀錄 | 200 HTML |
| GET | `/api/me` | 登入 | 目前登入者 | 200 JSON／404 |
| GET | `/api/users` | ADMIN | 所有使用者 | 200 JSON |
| GET | `/api/users/{id}/login-logs` | ADMIN | 某使用者登入紀錄（新到舊） | 200 JSON |
| POST | `/logout` | 登入 | 登出（需 CSRF token，頁面表單已自動帶入） | 302 → `/` |
| GET | `/swagger-ui.html`、`/v3/api-docs` | 公開 | Swagger UI 與 OpenAPI 文件 | 200 |

**GET /api/me** 回應範例：

```json
{
  "id": 4,
  "email": "someone@gmail.com",
  "name": "某某",
  "pictureUrl": "https://lh3.googleusercontent.com/...",
  "role": "USER",
  "createdAt": "2026-12-09T10:20:30",
  "lastLoginAt": "2026-12-09T10:20:30"
}
```

**GET /api/users/1/login-logs** 回應範例：

```json
[
  { "id": 2, "loginAt": "2026-03-01T10:30:00", "ipAddress": "127.0.0.1", "userAgent": "Mozilla/5.0 (seed)" },
  { "id": 1, "loginAt": "2026-01-05T09:00:00", "ipAddress": "127.0.0.1", "userAgent": "Mozilla/5.0 (seed)" }
]
```

| 狀態碼 | 情境 |
|---|---|
| 401 | `/api/**` 未登入 |
| 403 | 已登入但非 ADMIN 存取 `/admin/**`、`/api/users/**` |
| 404 | `/api/me` 在資料庫查無此使用者 |

## 5. 資料庫規格書

資料庫：MySQL 8，名稱 `google_login_demo`，字元集 `utf8mb4`。腳本位置：`src/main/resources/sql/mysql/`。

### 5.1 ER 圖

```mermaid
erDiagram
    app_user ||--o{ login_log : "一位使用者有多筆登入紀錄"
    app_user {
        BIGINT id PK
        VARCHAR google_sub UK
        VARCHAR email
        VARCHAR name
        VARCHAR picture_url
        VARCHAR role
        DATETIME created_at
        DATETIME last_login_at
    }
    login_log {
        BIGINT id PK
        BIGINT user_id FK
        DATETIME login_at
        VARCHAR ip_address
        VARCHAR user_agent
    }
```

### 5.2 app_user（使用者）

| 欄位 | 型別 | 鍵 | NULL | 說明 |
|---|---|---|---|---|
| id | BIGINT AUTO_INCREMENT | PK | 否 | 主鍵 |
| google_sub | VARCHAR(64) | UK | 否 | Google 帳號唯一識別碼（ID Token `sub`） |
| email | VARCHAR(255) | | 否 | Google Email |
| name | VARCHAR(255) | | 是 | 顯示名稱 |
| picture_url | VARCHAR(512) | | 是 | 大頭貼網址 |
| role | VARCHAR(20) | | 否 | `ADMIN`／`USER` |
| created_at | DATETIME | | 否 | 首次登入時間 |
| last_login_at | DATETIME | | 否 | 最近登入時間 |

### 5.3 login_log（登入紀錄）

| 欄位 | 型別 | 鍵 | NULL | 說明 |
|---|---|---|---|---|
| id | BIGINT AUTO_INCREMENT | PK | 否 | 主鍵 |
| user_id | BIGINT | FK→app_user.id（索引 idx_login_log_user_id） | 否 | 登入者 |
| login_at | DATETIME | | 否 | 登入時間 |
| ip_address | VARCHAR(64) | | 是 | 來源 IP |
| user_agent | VARCHAR(255) | | 是 | 瀏覽器 User-Agent |

### 5.4 初始測試資料（`data.sql`）

| id | google_sub | email | name | role | login_log 筆數 |
|---|---|---|---|---|---|
| 1 | seed-sub-0001 | admin@example.com | 示範管理員 | ADMIN | 2 |
| 2 | seed-sub-0002 | alice@example.com | 王小美 | USER | 2 |
| 3 | seed-sub-0003 | bob@example.com | 陳大明 | USER | 2 |

這些是假帳號（沒有真實 Google 對應），用來在啟動後立刻看到 `/admin/users` 與 `/api/users` 的內容；
真實登入者會從 id = 4 起新增。

### 5.5 生命週期

啟動時 `schema.sql` 先 `DROP TABLE IF EXISTS` 再 `CREATE`，接著 `data.sql` 載入初始資料；
關閉時 `DatabaseShutdownCleaner` 執行 `drop.sql` 刪除兩張表。因此每次啟動都是乾淨狀態。
（若程序被強制終止、`@PreDestroy` 沒機會執行，資料表會殘留，下次啟動的 `DROP IF EXISTS` 會自動清掉。）

## 6. Google OAuth 認證規格書

### 6.1 OAuth2 與 OpenID Connect

| 項目 | OAuth2 | OpenID Connect（OIDC） |
|---|---|---|
| 目的 | **授權**：讓應用代表使用者存取資源 | **認證**：確認「使用者是誰」 |
| 產物 | Access Token | Access Token + **ID Token**（JWT） |
| 本範例 | 底層流程 | scope 含 `openid`，因此是 OIDC 登入 |

### 6.2 角色

| OAuth2 角色 | 本範例對應 |
|---|---|
| Resource Owner（資源擁有者） | 使用者 |
| Client（用戶端） | 本 Spring Boot 應用 |
| Authorization Server | Google 帳號系統 |
| Resource Server | Google UserInfo API |

### 6.3 使用的流程與端點

流程：**Authorization Code Flow**（Client 為有 secret 的後端應用，最安全的標準流程）。

| 用途 | 端點（Spring Security 已內建 Google 預設值，不用手寫） |
|---|---|
| Discovery | `https://accounts.google.com/.well-known/openid-configuration` |
| Authorization | `https://accounts.google.com/o/oauth2/v2/auth` |
| Token | `https://oauth2.googleapis.com/token` |
| UserInfo | `https://openidconnect.googleapis.com/v1/userinfo` |
| JWKS（驗證 ID Token 簽章公鑰） | `https://www.googleapis.com/oauth2/v3/certs` |
| Issuer（`iss`） | `https://accounts.google.com` |

### 6.4 Scope

| scope | 取得內容 |
|---|---|
| `openid` | 啟用 OIDC，回傳 ID Token（`sub`） |
| `profile` | `name`、`picture`、`given_name`、`family_name` |
| `email` | `email`、`email_verified` |

### 6.5 ID Token claims 與資料庫欄位對應

| claim | 說明 | 寫入欄位 |
|---|---|---|
| `iss` | 簽發者，須為 `https://accounts.google.com` | （驗證用） |
| `aud` | 受眾，須等於本應用的 Client ID | （驗證用） |
| `exp`／`iat` | 到期／簽發時間 | （驗證用） |
| `nonce` | 防重放攻擊，Spring Security 自動產生與比對 | （驗證用） |
| `sub` | 使用者在 Google 的**永久唯一識別碼** | `app_user.google_sub` |
| `email` | Email（可能改變，不可當唯一鍵） | `app_user.email` |
| `name` | 全名 | `app_user.name` |
| `picture` | 大頭貼網址 | `app_user.picture_url` |

> 以 `sub` 而不是 `email` 識別使用者：Email 可能被更換或重新分配，`sub` 不會變。

### 6.6 redirect URI 規則

- Spring Security 預設的回呼路徑為 `/login/oauth2/code/{registrationId}`，本範例 registrationId 為 `google`。
- 本機測試：`http://localhost:8080/login/oauth2/code/google`。
- 必須與 Google Cloud Console 填的「已授權的重新導向 URI」**逐字完全一致**（含協定、主機、連接埠、路徑），否則 Google 回 `redirect_uri_mismatch`。
- 部署到正式網域時要另外加入 `https://你的網域/login/oauth2/code/google`。

### 6.7 在 Google Cloud Console 建立 OAuth Client

1. 開啟 <https://console.cloud.google.com/>，建立（或選擇）一個專案。
2. 左側選單 **API 和服務 → OAuth 同意畫面**（新版介面為 **Google Auth Platform**）：
   使用者類型選「外部」，填應用程式名稱、支援 Email；scope 使用預設 `openid`、`profile`、`email` 即可。
3. 發布狀態為「測試中」時，在 **測試使用者** 加入會用來登入的 Gmail，否則會被擋（`access_denied`）。
4. **憑證 → 建立憑證 → OAuth 用戶端 ID**：應用程式類型選「網頁應用程式」。
5. 在「已授權的重新導向 URI」加入 `http://localhost:8080/login/oauth2/code/google`，建立。
6. 複製 **用戶端 ID** 與 **用戶端密鑰**，用環境變數提供給應用（見 6.8）。

### 6.8 Spring 設定項對照

| 設定（application.properties） | 值 | 說明 |
|---|---|---|
| `spring.security.oauth2.client.registration.google.client-id` | `${GOOGLE_CLIENT_ID}` | Google 用戶端 ID |
| `spring.security.oauth2.client.registration.google.client-secret` | `${GOOGLE_CLIENT_SECRET}` | Google 用戶端密鑰 |
| `spring.security.oauth2.client.registration.google.scope` | `openid,profile,email` | 申請的 scope |
| `app.admin-emails` | `${ADMIN_EMAILS:admin@example.com}` | 這些 Email 登入後為 ADMIN |

這些值的提供順序（高→低）：**環境變數 > 專案資料夾下的 `config/application.properties`（已被 `.gitignore` 忽略，範本為 `config/application.properties.example`）> `application.properties` 內的 placeholder**。Spring Boot 會自動讀取工作目錄下的 `./config/`，因此要在範例資料夾下執行 `mvn spring-boot:run`。

因為 registrationId 是 `google`（Spring Security 的內建 CommonOAuth2Provider），
`authorization-uri`、`token-uri`、`jwk-set-uri` 等不需要自己設定。

### 6.9 安全注意事項

- **Client Secret 不可寫進程式碼或提交到 Git**，一律用環境變數（本範例的做法）。外洩時到 Console 重設密鑰。
- `state` 參數防 CSRF 登入攻擊、`nonce` 防 ID Token 重放，Spring Security 自動處理；不要自己關掉。
- 正式環境一定要用 **HTTPS**。
- 只信任伺服器端驗證過的 ID Token，不要信任前端傳來的 email／name。
- 角色由**本地資料庫**決定（`app.admin-emails` 或資料表），不要直接用 Google 回傳的資料決定權限。

## 7. 核心概念

- **為何不自己存密碼**：驗證交給 Google，應用只拿到「這個人是誰（sub）」，沒有密碼外洩風險。
- **認證 vs 授權**：Google 負責「他是誰」（認證）；`ROLE_ADMIN`／`ROLE_USER` 是本應用自己的「他能做什麼」（授權）。
- **帳號綁定（upsert）**：第三方帳號第一次出現時，在本地建立對應使用者；之後每次登入只更新資料並寫紀錄。
- **`oidcUserService` 擴充點**：想把登入者與本地資料關聯，就是繼承 `OidcUserService` 在 `loadUser` 後加工。
- **Session 登入**：登入成功後 Spring Security 建立 Session，後續請求靠 `JSESSIONID`，與 unit-03 `exp-login-lab` 的 HttpSession 概念相同，只是驗證來源換成 Google。

## 8. 延伸與下一步

- 加入 GitHub／Facebook 等其他登入提供者（`spring.security.oauth2.client.registration.<id>`）。
- 前後端分離：改用 JWT（見 [unit-17 講義](../../unit-17-react-api-integration/README.md)）搭配 React 呼叫受保護 API。
- 把 `ROLE` 拆成獨立資料表、做更細的權限管理（`@PreAuthorize`）。
- 補上 Spring Security 的測試（`spring-security-test`、`oidcLogin()`）。
