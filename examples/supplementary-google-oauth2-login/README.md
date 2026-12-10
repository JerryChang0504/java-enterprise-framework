# 補充範例：Google OAuth2 登入（Spring Security + MySQL）

## 這個範例示範什麼

用 Google 帳號登入（OpenID Connect）一支 Spring Boot 應用：

- 點「使用 Google 登入」→ Google 授權 → 回到應用，建立 Session。
- 首次登入自動在 **MySQL** 建立使用者（`app_user`），每次登入都新增一筆登入紀錄（`login_log`）。
- 依 Email 白名單指派 `ADMIN`／`USER` 角色，示範頁面與 REST API 的授權（401／403）。
- **啟動時自動建表並載入初始測試資料，關閉時自動刪表**，可直接啟動測試，不用手動執行 SQL。

> 完整的規格書（流程圖、API 規格、資料庫規格、**Google OAuth 認證規格**）見
> [講義：Google OAuth2 登入](../../docs/supplementary/google-oauth2-login/README.md)。

## 整體架構

```mermaid
flowchart LR
    B[瀏覽器] --> SEC
    subgraph APP[Spring Boot]
        SEC[SecurityConfig<br/>oauth2Login] --> OIDC[GoogleOidcUserService] --> SVC[AppUserService] --> REPO[JPA Repository]
        CTRL[PageController / UserApiController] --> SVC
    end
    SEC <--> G[Google]
    REPO --> DB[(MySQL)]
```

## 專案結構

```
com.juitlearn.example.googlelogin
├── GoogleLoginApplication.java        應用程式進入點
├── config/
│   ├── SecurityConfig                 路徑權限、oauth2Login、登出
│   ├── DatabaseShutdownCleaner        關閉時執行 drop.sql 刪表
│   └── StartupLinkPrinter             啟動完成後印出入口與 Swagger 連結
├── entity/    AppUser、LoginLog       對應 app_user、login_log
├── repository/                        Spring Data JPA 介面
├── service/
│   ├── GoogleOidcUserService          登入後同步本地使用者、加上 ROLE_*
│   └── AppUserService                 upsert 使用者、寫登入紀錄、決定角色
├── controller/
│   ├── PageController                 / 、/profile 、/admin/users（Thymeleaf）
│   └── UserApiController              /api/me 、/api/users 、/api/users/{id}/login-logs
└── dto/       UserResponse、LoginLogResponse

src/main/resources
├── application.properties
├── sql/mysql/   schema.sql（DROP+CREATE）、data.sql（初始資料）、drop.sql（關閉時刪表）
├── templates/   index、profile、admin-users
└── static/css/style.css

config/                                   （專案根目錄，不在 src 內）
├── application.properties.example        本機金鑰設定範本（會 commit）
└── application.properties                你自己的金鑰（已被 .gitignore 忽略，不會 commit）
```

## 怎麼執行

### 1. 準備 MySQL（只需建庫，資料表由程式建立）

需要 MySQL 8（安裝見 [`docs/appendix/mysql-install`](../../docs/appendix/mysql-install/README.md)）：

```sql
CREATE DATABASE google_login_demo CHARACTER SET utf8mb4;
```

DB 帳密預設 `root`／`root`，可用環境變數 `DB_USERNAME`、`DB_PASSWORD` 覆寫。

### 2. 取得 Google 用戶端 ID／密鑰（要實際登入才需要）

依講義 [6.7](../../docs/supplementary/google-oauth2-login/README.md#67-在-google-cloud-console-建立-oauth-client) 建立 OAuth Client，
**已授權的重新導向 URI** 填 `http://localhost:8080/login/oauth2/code/google`，
並把自己的 Gmail 加入「測試使用者」。

### 3. 提供金鑰並啟動

金鑰與資料庫密碼**不要寫進 `application.properties`**，有兩種提供方式，擇一即可（同時存在時環境變數優先）：

| 方式 | 做法 | 適合 |
|---|---|---|
| 本機設定檔 | 複製 [`config/application.properties.example`](config/application.properties.example) 成 `config/application.properties` 並填入自己的值；該檔已被 `.gitignore` 忽略，Spring Boot 會自動讀取（需在本範例資料夾下執行） | 日常開發，不用每次設定 |
| 環境變數 | `DB_USERNAME`、`DB_PASSWORD`、`GOOGLE_CLIENT_ID`、`GOOGLE_CLIENT_SECRET`、`ADMIN_EMAILS` | CI、正式環境、臨時測試 |

優先順序：環境變數 > `config/application.properties` > `application.properties` 內的 placeholder。

環境變數的設定方式——PowerShell：

```powershell
$env:GOOGLE_CLIENT_ID = "你的用戶端ID"
$env:GOOGLE_CLIENT_SECRET = "你的用戶端密鑰"
$env:ADMIN_EMAILS = "你的gmail@gmail.com"     # 選填：這個 Email 登入後成為 ADMIN
mvn spring-boot:run
```

bash：

```bash
export GOOGLE_CLIENT_ID=你的用戶端ID GOOGLE_CLIENT_SECRET=你的用戶端密鑰 ADMIN_EMAILS=你的gmail@gmail.com
mvn spring-boot:run
```

> 金鑰只放環境變數，**不要寫進程式碼或提交到 Git**。沒設定時應用仍可啟動，可先瀏覽首頁與 Swagger UI；只有按「使用 Google 登入」時 Google 才會拒絕。

啟動後 terminal 會印出入口連結：

- 首頁：<http://localhost:8080/>
- Swagger UI：<http://localhost:8080/swagger-ui.html>

### 4. 直接測試

1. 啟動完成後，MySQL 已有 `app_user`（3 筆）與 `login_log`（6 筆）初始資料。
2. 開首頁 → 使用 Google 登入 → 導向 `/profile`，顯示 Google 資料與本地角色。
3. 登入者的 Email 在 `ADMIN_EMAILS` 內 → 可進入 `/admin/users`、呼叫 `/api/users`；否則回 403。
4. 未登入呼叫 `http://localhost:8080/api/me` → 401。
5. 在 MySQL 執行 `SELECT * FROM app_user; SELECT * FROM login_log;` 可看到新增的使用者與登入紀錄。
6. 停止應用（Ctrl+C）→ 兩張表被刪除（terminal 會印出「已刪除資料表」）。

## 流程圖

Google 登入（Authorization Code Flow）：

```mermaid
sequenceDiagram
    actor U as 使用者
    participant B as 瀏覽器
    participant A as Spring Boot 應用
    participant G as Google
    participant D as MySQL
    U->>B: 點「使用 Google 登入」
    B->>A: GET /oauth2/authorization/google
    A-->>B: 302 導向 Google（client_id、redirect_uri、scope、state、nonce）
    B->>G: 登入並同意授權
    G-->>B: 302 /login/oauth2/code/google?code=...&state=...
    B->>A: 帶 code 回到應用
    A->>G: 以 code + client_secret 換 access_token + id_token
    A->>G: 取得 userinfo
    A->>D: upsert app_user、新增 login_log
    A-->>B: 建立 Session，導向 /profile
```

啟動建表／關閉刪表：

```mermaid
flowchart LR
    S1([啟動]) --> S2[schema.sql DROP+CREATE] --> S3[data.sql 初始資料] --> S4[Hibernate validate] --> S5([運行]) --> S6([關閉]) --> S7[drop.sql 刪表]
```

更多流程（登入後本地處理、角色判斷）見[講義第 3 節](../../docs/supplementary/google-oauth2-login/README.md#3-流程圖)。

## API 規格

認證為 Google 登入後的 Session Cookie；`/api/**` 未登入回 401，非 ADMIN 存取 ADMIN 路徑回 403。

| Method | Path | 權限 | 說明 |
|---|---|---|---|
| GET | `/` | 公開 | 首頁與登入按鈕 |
| GET | `/oauth2/authorization/google` | 公開 | 啟動 Google 授權（Spring Security 提供） |
| GET | `/login/oauth2/code/google` | 公開 | Google 回呼 redirect URI（Spring Security 提供） |
| GET | `/profile` | 登入 | 個人資料與 ID Token claims |
| GET | `/admin/users` | ADMIN | 使用者與最近 20 筆登入紀錄 |
| GET | `/api/me` | 登入 | 目前登入者（JSON） |
| GET | `/api/users` | ADMIN | 所有使用者（JSON） |
| GET | `/api/users/{id}/login-logs` | ADMIN | 某使用者的登入紀錄（JSON） |
| POST | `/logout` | 登入 | 登出（需 CSRF token） |

JSON 範例與狀態碼說明見[講義第 4 節](../../docs/supplementary/google-oauth2-login/README.md#4-api-規格書)。

## 資料庫規格

MySQL 8，資料庫 `google_login_demo`，utf8mb4。

```mermaid
erDiagram
    app_user ||--o{ login_log : "1 對多"
    app_user { BIGINT id PK
        VARCHAR google_sub UK
        VARCHAR email
        VARCHAR name
        VARCHAR picture_url
        VARCHAR role
        DATETIME created_at
        DATETIME last_login_at }
    login_log { BIGINT id PK
        BIGINT user_id FK
        DATETIME login_at
        VARCHAR ip_address
        VARCHAR user_agent }
```

| 資料表 | 說明 | 重點 |
|---|---|---|
| `app_user` | 本地使用者 | `google_sub` 唯一（Google 的 `sub`）；`role` 為 ADMIN／USER |
| `login_log` | 登入紀錄 | `user_id` 外鍵 → `app_user.id`；記錄時間、IP、User-Agent |

欄位型別、鍵與初始資料清單見[講義第 5 節](../../docs/supplementary/google-oauth2-login/README.md#5-資料庫規格書)。

## Google OAuth 認證規格

完整規格（OAuth2 vs OIDC、端點、scope、ID Token claims 對應、redirect URI 規則、Console 建立步驟、Spring 設定對照、安全注意事項）見
[講義第 6 節：Google OAuth 認證規格書](../../docs/supplementary/google-oauth2-login/README.md#6-google-oauth-認證規格書)。

重點摘要：

| 項目 | 值 |
|---|---|
| 流程 | Authorization Code Flow（OIDC） |
| scope | `openid profile email` |
| redirect URI | `http://localhost:8080/login/oauth2/code/google`（須與 Console 逐字一致） |
| 使用者識別 | ID Token 的 `sub`（不用 email） |
| 金鑰來源 | 環境變數 `GOOGLE_CLIENT_ID`／`GOOGLE_CLIENT_SECRET` |

## 測試

```bash
mvn test
```

共 5 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[`docs/supplementary/google-oauth2-login/README.md`](../../docs/supplementary/google-oauth2-login/README.md)
