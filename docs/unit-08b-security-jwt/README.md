# 08b. Spring Security + JWT：登入與角色授權

> 本單元共 2 堂（6 小時），放在 unit-08 之後、React 串接 API 之前。範例：[`examples/unit-08b-security-jwt`](../../examples/unit-08b-security-jwt/README.md)（測試 13 個，含 `TESTING.md`）。

## 學習目標

- 分清楚「認證」與「授權」、Session 與 Token 的差別
- 會設定 Spring Security 6 的 `SecurityFilterChain`
- 會用 BCrypt 儲存密碼，用 JWT 做無狀態登入
- 會用角色控制 API 權限，並分得出 401 與 403
- 知道前端怎麼保存與送出 token，以及有哪些取捨

## 先備知識

- 已完成 unit-06（REST API）、unit-08（Transaction）
- 你已經學過 Java EE 的 Session／Filter，這個單元會一直拿它來對照

## 整體流程

```mermaid
sequenceDiagram
    participant B as 瀏覽器（React）
    participant F as JwtAuthenticationFilter
    participant C as Controller
    B->>C: POST /api/auth/login（帳號、密碼）
    C-->>B: 200 與 JWT
    Note over B: 把 token 存起來
    B->>F: GET /api/orders（Header: Authorization: Bearer token）
    F->>F: 驗證簽章與有效期
    alt token 有效
        F->>C: 設定 SecurityContext 後放行
        C-->>B: 200 資料
    else 沒帶或無效
        F-->>B: 401 Unauthorized
    end
    B->>F: DELETE /api/members/1（USER 的 token）
    F->>C: 放行到授權檢查
    C-->>B: 403 Forbidden（登入了但權限不足）
```

## 第 1 堂：認證

### 1. 認證 vs 授權；Session vs Token（約 30 分鐘）

| 名詞 | 意思 | 例子 |
|---|---|---|
| 認證（Authentication） | 你是誰 | 帳號密碼登入 |
| 授權（Authorization） | 你能做什麼 | 只有 ADMIN 能刪除 |

| 比較 | Session（Java EE 熟悉的） | JWT Token |
|---|---|---|
| 狀態存放 | 伺服器記憶體 | 在 token 本身，伺服器不用記 |
| 多台伺服器 | 要共用 Session | 不用，每台都能驗證 |
| 前後端分離／手機 App | 要處理 Cookie 與 CORS | 放在 Header 即可 |

### 2. 過濾鏈與 `SecurityFilterChain`（約 40 分鐘）

Spring Security 是一串 Filter，每個請求都要先通過。你用 `SecurityFilterChain` Bean 決定哪些路徑公開、哪些要登入、哪些要特定角色。

**為什麼可以關閉 CSRF？** CSRF 攻擊靠的是瀏覽器自動帶 Cookie。我們的 API 不用 Cookie，而是自己在 Header 放 token，所以可以關閉。**前提是 token 不能放在 Cookie 裡**。

### 3. 密碼儲存：BCrypt（約 20 分鐘）

**密碼絕對不能明碼存進資料庫**。BCrypt 每次產生的雜湊值都不同（內含隨機 salt），所以不能用 SQL 直接比對，要用 `PasswordEncoder.matches(明碼, 雜湊)`。範例請看 `supplementary-totp-2fa` 的 `DataInitializer`：BCrypt 雜湊無法寫死在 SQL 腳本，所以由程式在啟動時建立。

> 補充教材 `docs/supplementary/ec` 的 schema 範例把密碼欄位當作明碼示範，那只是教學簡化，實際專案不可以這樣做。

### 4. 實作註冊與登入 API（約 40 分鐘）

| API | 說明 | 狀態碼 |
|---|---|---|
| `POST /api/auth/register` | 註冊，密碼存 BCrypt | 201；Email 重複 409 |
| `POST /api/auth/login` | 驗證後回傳 `{token, expiresIn, user}` | 200；失敗 401 |

### 5. JWT 結構與簽發（約 30 分鐘）

JWT 由三段用 `.` 連起來：**Header.Payload.Signature**。

```mermaid
flowchart LR
    H["Header<br/>演算法"] --- P["Payload<br/>使用者 id、角色、過期時間"] --- S["Signature<br/>用 secret 簽的簽章"]
```

- Payload 只是 Base64 編碼，**任何人都能解開來看**，所以不要放密碼或敏感資料。
- Signature 讓伺服器能確認內容沒被改過。
- 一定要設定**有效期限**。

## 第 2 堂：授權與前後端銜接

### 1. `JwtAuthenticationFilter`（約 50 分鐘）

每個請求進來：讀 `Authorization: Bearer ...` → 驗證簽章與期限 → 把使用者與角色放進 `SecurityContext` → 放行。

### 2. 角色授權與 401／403（約 30 分鐘）

| 狀態碼 | 意思 | 情境 |
|---|---|---|
| 401 Unauthorized | 你還沒登入（或 token 無效） | 沒帶 token |
| 403 Forbidden | 登入了，但沒有權限 | USER 呼叫 ADMIN 的 API |

用 `hasRole("ADMIN")` 設定路徑權限，或在方法上加 `@PreAuthorize("hasRole('ADMIN')")`。

### 3. CORS（約 30 分鐘）

前端（例如 5173 埠）呼叫後端（8080 埠）屬於跨來源，後端要明確允許前端的來源。**來源不要寫死**，用環境變數設定（容器化時會用到）。

### 4. 前端怎麼銜接（約 40 分鐘）

| token 存放位置 | 優點 | 風險 |
|---|---|---|
| `localStorage` | 實作簡單、重新整理不會消失 | 網頁被注入惡意 JS（XSS）時會被偷走 |
| 記憶體（變數／Context） | XSS 較難直接取得 | 重新整理就消失，要重新登入 |
| HttpOnly Cookie | JS 讀不到 | 要處理 CSRF 與 CORS 設定 |

本課程的期末專題請任選一種，並**在 README 說明你的取捨**。前端還要做兩件事：

1. 用攔截器（axios interceptor 或包裝 `fetch`）自動把 token 加到每個請求的 Header。
2. 收到 401 時清掉 token 並導回登入頁（對照 unit-15 的 `RequireAuth`、unit-17 的串接）。

### 5. 安全檢查清單（約 20 分鐘）

- [ ] JWT secret 用環境變數，不寫進程式碼或版本庫
- [ ] 設定 token 有效期限
- [ ] payload 不放密碼或敏感資料
- [ ] 密碼用 BCrypt
- [ ] 401 與 403 回應正確
- [ ] CORS 只允許需要的來源

## 測試怎麼寫

用 MockMvc 測五種情況：登入成功、密碼錯誤回 401、沒帶 token 回 401、USER 打 ADMIN API 回 403、ADMIN 成功。測試寫法見 [unit-06c](../unit-06c-testing/README.md)。

## 補充：商店專題的兩個安全細節

> 對應範例：[`unit-17c-shop-backend`](../../examples/unit-17c-shop-backend)

- **登入者身分只信 token，不信前端傳來的資料**：JWT 的 subject 放會員 id；Controller 參數直接宣告 `Authentication auth`，用 `auth.getName()` 取得。結帳請求裡**不收 `userId` 欄位**——否則任何人都能幫別人下單。
- **「別人的資源」回 403、「不存在」回 404**：查訂單時先判斷訂單是否存在（404），再比對擁有者（403）。授權規則分兩層：`SecurityConfig` 管「哪些路徑要什麼角色」（`/api/admin/**` 只有 ADMIN），Service 管「這筆資料是不是你的」。

## 常見問題

| 問題 | 回答 |
|---|---|
| 登出怎麼做？ | JWT 沒有伺服器狀態，前端刪掉 token 就等於登出；要立刻讓 token 失效需要黑名單，那是進階主題。 |
| 為什麼 token 要有期限？ | token 被偷時，期限越短損害越小。 |
| 前端能放 secret 嗎？ | 絕對不行。secret 只在後端。 |

## 延伸練習與銜接

- 練習：`exercises/README.md` 第 9 週
- 延伸閱讀：[Google OAuth2 登入](../supplementary/google-oauth2-login/README.md)、[TOTP 雙因素認證](../supplementary/totp-2fa/README.md)
- 前端銜接：[unit-15 React Router](../unit-15-react-router/README.md)、[unit-17 串接 API](../unit-17-react-api-integration/README.md)
