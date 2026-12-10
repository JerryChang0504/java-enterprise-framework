# 補充範例：TOTP 雙因素認證（Spring Security + MySQL）

## 這個範例示範什麼

帳號密碼登入之後，再用手機 Authenticator App 的 **6 位數動態碼**（TOTP，RFC 6238）做第二道驗證：

- 第 1 步：帳號密碼（BCrypt 雜湊，資料存在 MySQL）。
- 第 2 步：已啟用 TOTP 的使用者必須輸入動態碼，通過前所有受保護頁面都會被導回驗證頁。
- 綁定流程：產生密鑰與 QR Code → 用 App 掃描 → 輸入動態碼確認後才啟用。
- 防護：連續輸入錯誤 5 次強制登出；停用 TOTP 也要再輸入動態碼。
- **啟動時自動建表並建立示範使用者，關閉時自動刪表**，可直接啟動測試。

> 完整規格書（流程圖、端點規格、資料庫規格、TOTP 規格）見
> [講義：TOTP 雙因素認證](../../docs/supplementary/totp-2fa/README.md)。

## 整體架構

```mermaid
flowchart LR
    U[使用者] -->|1. 帳號密碼| SEC
    U -->|2. 動態碼| TC
    subgraph APP[Spring Boot]
        SEC[SecurityConfig<br/>表單登入] --> SH[TotpAuthenticationSuccessHandler] --> F[TotpVerificationFilter]
        TC[TotpController] --> TS[TotpService]
        TC --> US[UserService] --> DB[(MySQL)]
        SH --> US
    end
```

## 專案結構

```
com.juitlearn.example.totp
├── TotpApplication.java                應用程式進入點
├── config/
│   ├── SecurityConfig                  表單登入 + 把 TotpVerificationFilter 加進安全過濾鏈
│   ├── TotpConfig                      PasswordEncoder（BCrypt）
│   ├── DataInitializer                 啟動時建立 alice、bob
│   ├── DatabaseShutdownCleaner         關閉時執行 drop.sql 刪表
│   └── StartupLinkPrinter              啟動完成後印出入口連結
├── security/
│   ├── DbUserDetailsService            從資料庫載入使用者（第一因素）
│   ├── TotpAuthenticationSuccessHandler 帳密通過後決定要不要走第二步
│   └── TotpVerificationFilter          擋下「帳密已過、動態碼未過」的請求
├── entity/AppUser                      對應 app_user
├── repository/AppUserRepository
├── service/
│   ├── TotpService                     產生密鑰／QR Code、驗證動態碼
│   └── UserService                     查詢、啟用、停用 TOTP
└── controller/
    ├── PageController                  / 、/login 、/profile
    └── TotpController                  /totp/verify 、/totp/setup 、/totp/setup/confirm 、/totp/disable

src/main/resources
├── application.properties
├── sql/mysql/   schema.sql（DROP+CREATE）、drop.sql（關閉時刪表）
├── templates/   index、login、totp-verify、profile、totp-setup
└── static/css/style.css

config/                                  （專案根目錄，不在 src 內）
├── application.properties.example       本機資料庫密碼設定範本（會 commit）
└── application.properties               你自己的資料庫密碼（已被 .gitignore 忽略）
```

## 怎麼執行

### 1. 準備 MySQL（只需建庫，資料表由程式建立）

需要 MySQL 5.7 以上（安裝見 [`docs/appendix/mysql-install`](../../docs/appendix/mysql-install/README.md)）：

```sql
CREATE DATABASE totp_demo CHARACTER SET utf8mb4;
```

### 2. 提供資料庫密碼

擇一（同時存在時環境變數優先）：

| 方式 | 做法 |
|---|---|
| 本機設定檔 | 複製 [`config/application.properties.example`](config/application.properties.example) 成 `config/application.properties` 並填入密碼；該檔已被 `.gitignore` 忽略，Spring Boot 會自動讀取（需在本範例資料夾下執行） |
| 環境變數 | `DB_USERNAME`、`DB_PASSWORD`（預設 `root`／`root`） |

### 3. 準備 Authenticator App

手機安裝 Google Authenticator、Microsoft Authenticator 等任一 TOTP App。

### 4. 啟動

```bash
mvn spring-boot:run
```

啟動後 terminal 會印出入口連結：<http://localhost:8080/>。

### 5. 直接測試

> 第一次測試請看 **[圖文測試步驟](../../docs/supplementary/totp-2fa/testing-guide.md)**（流程圖 + 每一步的畫面截圖 + 手機 App 操作 + 常見問題）。以下是摘要。

示範帳號密碼皆為 `password123`：

| 帳號 | TOTP | 測試方式 |
|---|---|---|
| `bob` | 已啟用 | Authenticator 選「輸入設定金鑰」，帳號填 bob、金鑰填 `JBSWY3DPEHPK3PXP`（時間型）；登入 bob 後輸入 App 顯示的 6 位數 |
| `alice` | 未啟用 | 登入後點「設定雙因素認證」，掃描 QR Code，輸入 App 動態碼確認；登出再登入就會要求動態碼 |

建議逐項試：
1. 以 bob 登入，在第二步**故意輸入錯誤動態碼**，看到錯誤提示；連續錯 5 次會被強制登出並回到登入頁。
2. 第二步未通過時，直接在網址列輸入 `/profile`，仍會被導回 `/totp/verify`。
3. 輸入正確動態碼 → 進入個人頁。
4. 在 MySQL 執行 `SELECT username, totp_secret, totp_enabled FROM app_user;` 觀察綁定前後的變化。
5. 停止應用（Ctrl+C）→ 資料表被刪除（terminal 會印出「已刪除資料表」）。

> 動態碼一直錯：先檢查手機與電腦的時間是否同步（誤差超過約 30 秒就會失敗）。

## 流程圖

登入（已啟用 TOTP）：

```mermaid
sequenceDiagram
    actor U as 使用者
    participant B as 瀏覽器
    participant S as Spring Boot
    participant A as Authenticator App
    U->>B: 輸入帳號密碼
    B->>S: POST /login
    S->>S: 帳密通過；已啟用 TOTP → Session[TOTP_VERIFIED]=false
    S-->>B: 302 /totp/verify
    U->>A: 讀取 6 位數動態碼
    U->>B: 輸入動態碼
    B->>S: POST /totp/verify
    S->>S: 用「密鑰 + 目前時間」重算並比對
    S-->>B: 正確 302 /profile；錯誤回驗證頁（連續 5 次 → 強制登出）
```

綁定、資料表生命週期的流程圖見[講義第 3 節](../../docs/supplementary/totp-2fa/README.md#3-流程圖)。

## 端點規格

| Method | Path | 權限 | 說明 |
|---|---|---|---|
| GET | `/` | 公開 | 首頁、示範帳號說明 |
| GET／POST | `/login` | 公開 | 第一步：帳號密碼（POST 由 Spring Security 處理） |
| GET／POST | `/totp/verify` | 已登入（可未過第二步） | 第二步：輸入／驗證動態碼 |
| GET | `/profile` | 已登入，需 TOTP | 個人頁與 TOTP 狀態 |
| GET | `/totp/setup` | 已登入，需 TOTP | 綁定頁（QR Code）或停用表單 |
| POST | `/totp/setup/confirm` | 已登入，需 TOTP | 輸入動態碼確認綁定 |
| POST | `/totp/disable` | 已登入，需 TOTP | 輸入動態碼停用 |
| POST | `/logout` | 已登入 | 登出 |

「需 TOTP」：已啟用 TOTP 的使用者必須先通過第二步。所有 POST 需要 CSRF token。
參數、重新導向與狀態碼見[講義第 4 節](../../docs/supplementary/totp-2fa/README.md#4-端點規格書)。

## 資料庫規格

MySQL，資料庫 `totp_demo`，utf8mb4，一張表：

```mermaid
erDiagram
    app_user {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR totp_secret
        TINYINT totp_enabled
        DATETIME created_at
    }
```

| 欄位 | 說明 |
|---|---|
| `username` | 登入帳號（唯一） |
| `password_hash` | BCrypt 雜湊，不存明碼 |
| `totp_secret` | TOTP 共享密鑰（Base32），未綁定為 NULL；示範用明碼存放，正式環境應加密 |
| `totp_enabled` | 是否已啟用 TOTP |

欄位型別、鍵與初始資料清單見[講義第 5 節](../../docs/supplementary/totp-2fa/README.md#5-資料庫規格書)。

## TOTP 規格

| 項目 | 值 |
|---|---|
| 標準 | RFC 6238（TOTP）／RFC 4226（HOTP） |
| 演算法 | HMAC-SHA1 |
| 位數／週期 | 6 位數／30 秒 |
| 密鑰 | 32 字元 Base32（160 位元，安全亂數） |
| 容許誤差 | ±1 個區間（`app.totp.allowed-discrepancy`） |
| 錯誤上限 | 連續 5 次（`app.totp.max-attempts`） |
| 函式庫 | `dev.samstevens.totp:totp` 1.7.1 |

演算法公式、otpauth URI 格式與安全注意事項（防重放、備援碼、限流）見
[講義第 6 節：TOTP 規格書](../../docs/supplementary/totp-2fa/README.md#6-totp-規格書)。

## 單元測試

`TotpServiceTest`（不啟動 Spring、不連資料庫）驗證：目前區間的碼通過、前一區間在容許誤差內通過、
太舊的碼被拒絕、格式錯誤被拒絕、密鑰與 QR Code 可正確產生。

```bash
mvn test
```

> 測試流程圖文說明另見 [TESTING.md](TESTING.md)。

## 對應講義

[`docs/supplementary/totp-2fa/README.md`](../../docs/supplementary/totp-2fa/README.md)
