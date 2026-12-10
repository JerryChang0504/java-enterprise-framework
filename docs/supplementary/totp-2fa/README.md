# 補充講義：TOTP 雙因素認證（2FA）

> 對應範例：[`examples/supplementary-totp-2fa`](../../../examples/supplementary-totp-2fa)
> 本單元不計入 96 小時，是 Spring Security 的補充教材；上一篇是 [Google OAuth2 登入](../google-oauth2-login/README.md)。
> 想直接動手測試，看 [圖文測試步驟](testing-guide.md)。

## 目錄

1. 學習目標
2. 整體架構
3. 流程圖
4. 端點規格書
5. 資料庫規格書
6. TOTP 規格書
7. 核心概念
8. 延伸與下一步

## 1. 學習目標

- 理解「雙因素認證」：第一因素「你知道的」（密碼）＋第二因素「你擁有的」（手機上的 Authenticator）。
- 看懂 TOTP（RFC 6238）如何用「共享密鑰 + 目前時間」算出每 30 秒更換的 6 位數動態碼。
- 會用 Spring Security 實作「帳密通過後，還要再通過動態碼才算登入完成」。
- 會做綁定流程（產生密鑰與 QR Code、掃描、輸入動態碼確認），並做基本防護（錯誤次數上限、停用需再驗證）。

## 2. 整體架構

```mermaid
flowchart LR
    U[使用者] -->|1. 帳號密碼| SEC
    U -->|2. 6 位數動態碼| TC
    subgraph APP[Spring Boot 應用]
        SEC[Spring Security<br/>表單登入] --> SH[TotpAuthenticationSuccessHandler]
        SH --> F[TotpVerificationFilter<br/>未過第二步一律擋下]
        TC[TotpController] --> TS[TotpService<br/>密鑰、QR Code、驗證]
        SH --> US[UserService]
        TC --> US
        US --> DB[(MySQL<br/>app_user)]
    end
    AUTH[手機 Authenticator App] -. 掃描 QR Code 取得共享密鑰 .-> U
```

| 層 | 類別 | 職責 |
|---|---|---|
| 設定 | `SecurityConfig` | 路徑權限、表單登入、把攔截過濾器放進安全過濾鏈 |
| 設定 | `DataInitializer` | 啟動時建立 alice、bob（密碼用 BCrypt 雜湊） |
| 設定 | `DatabaseShutdownCleaner` | 應用關閉時執行 `drop.sql` 刪表 |
| 安全 | `DbUserDetailsService` | 從資料庫載入帳號與密碼雜湊（第一因素） |
| 安全 | `TotpAuthenticationSuccessHandler` | 帳密通過後判斷要不要走第二步，並在 Session 做標記 |
| 安全 | `TotpVerificationFilter` | 帳密已過但動態碼未過的請求，一律導向 `/totp/verify` |
| 業務 | `TotpService` | 產生密鑰、產生 QR Code、驗證動態碼（封裝 `dev.samstevens.totp`） |
| 業務 | `UserService` | 查詢使用者、啟用／停用 TOTP |
| 表現 | `PageController`／`TotpController` | 頁面與 TOTP 流程 |

## 3. 流程圖

### 3.1 登入（已啟用 TOTP）

```mermaid
sequenceDiagram
    actor U as 使用者
    participant B as 瀏覽器
    participant S as Spring Boot
    participant D as MySQL
    participant A as Authenticator App

    U->>B: 輸入帳號密碼
    B->>S: POST /login
    S->>D: 載入使用者，比對 BCrypt 雜湊
    S->>S: 帳密通過；使用者已啟用 TOTP → Session[TOTP_VERIFIED]=false
    S-->>B: 302 /totp/verify
    Note over S,B: 此時任何其他受保護路徑都會被 TotpVerificationFilter 導回 /totp/verify
    U->>A: 開啟 App，讀取目前 6 位數動態碼
    U->>B: 輸入動態碼
    B->>S: POST /totp/verify (code)
    S->>D: 讀取使用者的 totp_secret
    S->>S: 用「密鑰 + 目前時間」重算動態碼並比對（容許 ±1 個區間）
    alt 正確
        S->>S: Session[TOTP_VERIFIED]=true
        S-->>B: 302 /profile
    else 錯誤
        S-->>B: 302 /totp/verify?error（連續 5 次錯誤 → 使 Session 失效，回 /login?locked）
    end
```

### 3.2 綁定 TOTP（尚未啟用的使用者）

```mermaid
sequenceDiagram
    actor U as 使用者
    participant B as 瀏覽器
    participant S as Spring Boot
    participant A as Authenticator App
    participant D as MySQL

    U->>B: 點「設定雙因素認證」
    B->>S: GET /totp/setup
    S->>S: 產生隨機密鑰（32 字元 Base32），暫存在 Session（還不寫資料庫）
    S-->>B: 顯示 QR Code（內容為 otpauth:// URI）與文字密鑰
    U->>A: 掃描 QR Code，App 儲存密鑰並開始產生動態碼
    U->>B: 輸入 App 上的動態碼
    B->>S: POST /totp/setup/confirm (code)
    S->>S: 用 Session 內的暫存密鑰驗證
    alt 正確
        S->>D: 寫入 totp_secret，totp_enabled = 1
        S-->>B: 302 /profile?enabled
    else 錯誤
        S-->>B: 302 /totp/setup?error（密鑰未寫入）
    end
```

重點：**輸入正確動態碼之後才寫入資料庫**，確保使用者真的把密鑰存進了 App，否則一啟用就把自己鎖在門外。

### 3.3 資料表生命週期

```mermaid
flowchart LR
    S1([啟動]) --> S2[schema.sql<br/>DROP + CREATE] --> S3[Hibernate validate] --> S4[DataInitializer<br/>建立 alice、bob] --> S5([運行]) --> S6([關閉]) --> S7[DatabaseShutdownCleaner<br/>執行 drop.sql]
```

## 4. 端點規格書

基底網址 `http://localhost:8080`。「需 TOTP」指：若該使用者已啟用 TOTP，必須先通過第二步才能存取。

| Method | Path | 權限 | 說明 | 成功回應 |
|---|---|---|---|---|
| GET | `/` | 公開 | 首頁、示範帳號說明 | 200 HTML |
| GET | `/login` | 公開 | 帳號密碼登入頁 | 200 HTML |
| POST | `/login` | 公開 | 第一步：驗證帳密（Spring Security 處理，需 CSRF token） | 302 → `/totp/verify` 或 `/profile` |
| GET | `/totp/verify` | 已登入（可未過第二步） | 第二步：輸入動態碼頁 | 200 HTML；已驗證則 302 → `/profile` |
| POST | `/totp/verify` | 已登入（可未過第二步） | 驗證動態碼，參數 `code`（6 位數） | 302 → `/profile`；錯誤 302 → `/totp/verify?error`；連續錯誤達上限 302 → `/login?locked` |
| GET | `/profile` | 已登入，需 TOTP | 個人頁與 TOTP 狀態 | 200 HTML |
| GET | `/totp/setup` | 已登入，需 TOTP | 未啟用：QR Code 與密鑰；已啟用：停用表單 | 200 HTML |
| POST | `/totp/setup/confirm` | 已登入，需 TOTP | 確認綁定，參數 `code` | 302 → `/profile?enabled`；錯誤 302 → `/totp/setup?error` |
| POST | `/totp/disable` | 已登入，需 TOTP | 停用 TOTP，參數 `code`（須為目前有效動態碼） | 302 → `/profile?disabled`；錯誤 302 → `/totp/setup?error` |
| POST | `/logout` | 已登入 | 登出 | 302 → `/` |

所有 POST 都需要 CSRF token（Thymeleaf 的 `th:action` 會自動帶入）。未登入存取受保護路徑一律 302 → `/login`。

## 5. 資料庫規格書

MySQL 8（本機 5.7 亦可），資料庫 `totp_demo`，字元集 `utf8mb4`。腳本：`src/main/resources/sql/mysql/`。

### 5.1 ER 圖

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

### 5.2 app_user（使用者）

| 欄位 | 型別 | 鍵 | NULL | 說明 |
|---|---|---|---|---|
| id | BIGINT AUTO_INCREMENT | PK | 否 | 主鍵 |
| username | VARCHAR(50) | UK | 否 | 登入帳號 |
| password_hash | VARCHAR(100) | | 否 | 密碼的 BCrypt 雜湊（約 60 字元），不存明碼 |
| totp_secret | VARCHAR(64) | | 是 | TOTP 共享密鑰（Base32）；未綁定為 NULL |
| totp_enabled | TINYINT(1) | | 否 | 0 未啟用、1 已啟用，預設 0 |
| created_at | DATETIME | | 否 | 建立時間 |

> **示範簡化**：`totp_secret` 以明碼存放，方便教學。正式環境應以金鑰管理服務（KMS）或應用層加密保護，因為它外洩等於第二因素失效。

### 5.3 初始測試資料（`DataInitializer`）

| username | 密碼 | totp_enabled | totp_secret | 用途 |
|---|---|---|---|---|
| alice | `password123` | 0 | NULL | 示範「綁定」流程 |
| bob | `password123` | 1 | `JBSWY3DPEHPK3PXP` | 示範「登入第二步」，在 Authenticator 手動輸入此密鑰即可產生動態碼 |

密碼為何不寫在 `data.sql`：BCrypt 雜湊每次加鹽結果都不同，由程式在啟動時用 `PasswordEncoder` 產生較合理。

## 6. TOTP 規格書

### 6.1 標準與參數

TOTP 定義於 [RFC 6238](https://datatracker.ietf.org/doc/html/rfc6238)，是 HOTP（[RFC 4226](https://datatracker.ietf.org/doc/html/rfc4226)）把「計數器」換成「時間區間」的版本。

| 參數 | 本範例值 | 說明 |
|---|---|---|
| 雜湊演算法 | HMAC-SHA1 | Google Authenticator 預設，相容性最好 |
| 位數 | 6 | 動態碼長度 |
| 週期（period／X） | 30 秒 | 每 30 秒換一組 |
| 起算時間（T0） | 1970-01-01 00:00:00 UTC | Unix epoch |
| 密鑰編碼 | Base32 | 32 字元 = 160 位元，由安全亂數產生 |
| 容許誤差 | ±1 個區間（`app.totp.allowed-discrepancy`） | 吸收手機與伺服器的時鐘差，也容許輸入當下剛好換碼 |

### 6.2 演算法

```
T       = floor( 現在的 Unix 時間（秒） / 30 )            // 時間區間編號，當作計數器
HS      = HMAC-SHA1( 密鑰, T 以 8 位元組大端序表示 )         // 20 位元組
offset  = HS 的最後一個位元組的低 4 位元                    // 0 ~ 15（動態截斷）
P       = HS[offset .. offset+3] 組成的 32 位元整數，最高位清 0
動態碼  = P mod 10^6，不足 6 位前面補 0
```

雙方（伺服器與手機）持有相同密鑰、看同一個時間，所以不需要通訊就算出同一組碼。
單元測試 `TotpServiceTest` 以時間區間定義驗證；也可用 RFC 6238 附錄的向量檢查實作（密鑰 ASCII `12345678901234567890`，t = 59 秒 → 8 位數 `94287082`，取後 6 位為 `287082`）。

### 6.3 綁定用的 otpauth URI（QR Code 內容）

```
otpauth://totp/TOTP%20Demo:alice?secret=JBSWY3DPEHPK3PXP&issuer=TOTP%20Demo&algorithm=SHA1&digits=6&period=30
```

| 部分 | 說明 |
|---|---|
| `totp` | 類型（另有 `hotp`） |
| `TOTP%20Demo:alice` | 標籤＝發行者:帳號，顯示在 App 清單裡 |
| `secret` | Base32 共享密鑰 |
| `issuer` | 發行者（`app.totp.issuer`） |
| `algorithm`／`digits`／`period` | 與伺服器一致的參數 |

### 6.4 安全注意事項

- **密鑰只在綁定當下顯示一次**，且先暫存 Session、確認成功才寫入資料庫。
- **限制錯誤次數**：6 位數只有 100 萬種，沒有限制就能暴力猜。本範例連續錯誤 5 次（`app.totp.max-attempts`）強制登出；正式環境還需要針對帳號／IP 的限流與鎖定。
- **防重放**：同一組碼在有效區間內可重複使用。正式環境應記錄「該使用者最後一次成功的時間區間」，拒絕 ≤ 該區間的碼；本範例為簡化未實作。
- **停用也要動態碼**：避免他人趁你離開座位關掉 2FA。
- **備援碼（recovery codes）**：手機遺失就無法登入，正式環境要在啟用時發放一次性備援碼；本範例未實作。
- **時鐘同步**：伺服器要用 NTP；手機時間錯誤是最常見的「碼明明對卻失敗」原因。
- 保護密鑰：資料庫加密、最小權限存取，備份也要加密。

## 7. 核心概念

- **為什麼是「第二因素」**：密碼外洩後，沒有手機上的密鑰就算不出動態碼，單一因素外洩不再等於帳號被盜。
- **為什麼不用通訊**：共享密鑰 + 時間，離線就能算，所以 App 不需要網路。
- **Spring Security 如何串起兩步**：`AuthenticationSuccessHandler` 在帳密通過後決定下一步；自訂 `Filter` 放在安全過濾鏈裡，把「半登入」狀態的請求擋住。Session 屬性 `TOTP_VERIFIED` 是兩者之間的狀態。
- **為何過濾器不是 `@Component`**：Spring Boot 會把 `Filter` Bean 自動註冊成一般 Servlet Filter，導致一次請求執行兩遍；所以由 `SecurityConfig` 直接 `new` 並只加進安全過濾鏈。

## 8. 延伸與下一步

- 加入備援碼、防重放、針對帳號／IP 的限流。
- 與 [Google OAuth2 登入](../google-oauth2-login/README.md)結合：第三方登入成功後，再要求本地 TOTP。
- 改用 WebAuthn／Passkey（更抗釣魚，不需輸入動態碼）。
- 補 Spring Security 的整合測試（`@WithMockUser` 搭配 Session 屬性）。
