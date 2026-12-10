# Unit 08b Spring Security + JWT：測試流程說明

> 對應範例：[`examples/unit-08b-security-jwt`](README.md)　｜　對應講義：[講義](../../docs/unit-08b-security-jwt/README.md)

## 1. 這份測試在驗證什麼

驗證註冊登入、JWT 簽發與驗證（含過期、被竄改）、**401（未登入）與 403（權限不足）的差別**，以及只有 ADMIN 能新增與刪除會員。 共 **13 個測試**。

### 測試範圍圖

```mermaid
flowchart LR
    A["JUnit 測試"]:::tool
    B["MockMvc"]:::tool
    C["SecurityFilterChain（授權規則）"]:::real
    D["JwtAuthenticationFilter"]:::real
    E["JwtService"]:::real
    F["AuthService（BCrypt）"]:::real
    G["H2 記憶體資料庫"]:::real
    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    F --> G
    classDef tool fill:#dbeafe,stroke:#2563eb,color:#111
    classDef real fill:#dcfce7,stroke:#16a34a,color:#111
    classDef fake fill:#fef9c3,stroke:#ca8a04,color:#111
```

圖例：🟦 測試工具　🟩 真的被執行的程式　🟨 被「假物件／模擬」取代的部分。

- `JwtServiceTest` 是單元測試，不啟動 Spring，直接驗證 token 規則；`SecurityFlowTest` 啟動完整容器，從登入一路走到被拒絕。
- 啟動時 `DataInitializer` 會建立 `admin/admin123`（ADMIN）與 `user/user123`（USER），測試直接使用。

## 2. 測試流程

```mermaid
flowchart TD
    A["確認前置工具已安裝"] --> B["進入範例資料夾"]
    B --> C["執行 mvn test"]
    C --> D{"全部通過？"}
    D -- 是 --> E["看到成功訊息"]
    E --> F["選做：故意弄壞程式，確認測試會變紅"]
    D -- 否 --> G["讀失敗的測試名稱與訊息"]
    G --> H["對照第 6 節排查"]
    H --> I["只重跑失敗的測試"]
    I --> C
```

## 3. 逐步操作

### 前置條件

- JDK 17（`java -version` 確認）
- Maven 3.6.3 以上（`mvn -v` 確認）
- 第一次需要網路下載依賴（之後會用本機快取 `~/.m2`）
- **不需要**事先安裝資料庫、Docker 或瀏覽器（使用 H2 記憶體資料庫 / 假物件）

**步驟 1**　開啟終端機，進入範例資料夾：

```bash
cd examples/unit-08b-security-jwt
```

**步驟 2**　執行全部測試：

```bash
mvn test
```

**步驟 3**　確認結果。預期看到（數字以 **13** 個測試為準）：

```text
[INFO] Tests run: ..., Failures: 0, Errors: 0, Skipped: 0, Time elapsed: ... s -- in ...SecurityFlowTest
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**步驟 4**　想只重跑某一部分時：

```bash
mvn test -Dtest=類別名稱                # 只跑某個測試類別
mvn test -Dtest=類別名稱#方法名稱        # 只跑某一個測試方法
```

**步驟 5**　（選做）看詳細報告：測試報告在 `target/surefire-reports/`，每個測試類別一份 `.txt`。

## 4. 驗證「測試真的有用」：故意弄壞一行程式

測試全綠不代表測試有效。做一個小實驗：**暫時**改壞程式，測試應該要變紅，確認後再還原。

1. 開啟 `src/main/java/com/juitlearn/example/unit08b/config/SecurityConfig.java`
2. 把 `.requestMatchers(HttpMethod.DELETE, "/api/members/**").hasRole("ADMIN")` 改成 `.requestMatchers(HttpMethod.DELETE, "/api/members/**").authenticated()`
3. 重新執行 `mvn test`
4. 預期看到 **紅燈**，失敗的測試包含：`SecurityFlowTest.userCannotDeleteMemberReturns403`
5. 把程式**還原**（`git checkout -- <檔案>` 或手動改回來），再跑一次，應該回到全部通過。

## 5. 測試案例清單

**`JwtServiceTest`** — JwtService 的單元測試：不啟動 Spring，只驗證 token 的簽發與驗證規則。

| 測試方法 | 驗證內容 |
|---|---|
| `tokenRoundTripKeepsUsernameAndRole` | 簽發後再解析，帳號與角色要原樣取回。 |
| `expiredTokenIsRejected` | 已過期的 token 驗證時要丟出例外。 |
| `tamperedTokenIsRejected` | 被改過內容的 token（簽章對不上）要被拒絕。 |
| `tokenSignedWithAnotherSecretIsRejected` | 用另一把 secret 簽的 token 不能被接受。 |

**`SecurityFlowTest`** — 登入與授權的整合測試：完整走過「登入 → 帶 token 呼叫 → 401／403」。

| 測試方法 | 驗證內容 |
|---|---|
| `loginSucceedsAndReturnsToken` | 登入成功要回傳 token 與角色。 |
| `wrongPasswordReturns401` | 密碼錯誤回 401。 |
| `noTokenReturns401` | 沒帶 token 呼叫受保護 API 回 401。 |
| `invalidTokenReturns401` | 亂寫的 token 也是 401。 |
| `userCanListMembers` | 一般使用者登入後可以查詢。 |
| `userCannotDeleteMemberReturns403` | USER 刪除會員要回 403（已登入但權限不足），跟 401 不同。 |
| `adminCanCreateAndDeleteMember` | ADMIN 可以新增再刪除會員。 |
| `registerThenLoginAndDuplicateReturns409` | 註冊後可以用新帳號登入，角色是 USER；重複註冊回 409。 |
| `searchReturnsMatchesOrEmptyList` | 搜尋端點：有結果回陣列，沒結果回空陣列。 |


## 6. 失敗時怎麼排查

| 看到的現象 | 可能原因 | 處理方式 |
|---|---|---|
| `mvn: command not found` | 沒安裝 Maven，或沒加入 PATH | 安裝 Maven 3.6.3+，`mvn -v` 確認 |
| `invalid target release: 17` / `release version 17 not supported` | JDK 版本低於 17 | 安裝 JDK 17，並確認 `JAVA_HOME` 指向它 |
| 依賴下載失敗（`Could not transfer artifact`） | 網路、代理或鏡像問題 | 確認能連 Maven Central；公司網路請設定 `~/.m2/settings.xml` 的 proxy |
| 中文測試名稱或斷言亂碼／失敗 | 檔案編碼不是 UTF-8 | 確認原始碼以 UTF-8 儲存 |
| `Tests run: N, Failures: 1` | 有測試斷言失敗 | 看 `[ERROR]` 那一行的「類別.方法」與 `expected / but was`，用 `-Dtest=類別#方法` 單獨重跑 |
| `Errors: 1`（不是 Failures） | 程式拋出未預期的例外 | 看堆疊追蹤最前面的 `Caused by` |
| `Failed to load ApplicationContext` | Spring 容器啟動失敗（設定、Bean、SQL 錯誤） | 往上找第一個 `Caused by:`，通常會指出缺少的 Bean 或錯誤的 SQL |

## 7. 想多練習？

- 新增一個測試：token 的 role 被改成 ADMIN 但簽章沒變，要回 401。
- 新增 `PUT /api/members/{id}` 並限定只有 ADMIN 可用，先寫 403 的測試再實作。
- 每寫一個新功能，先問自己：「正常情況」「錯誤輸入」「空值或邊界」各要不要一個測試？

## 相關文件

- [範例 README](README.md)
- [對應講義](../../docs/unit-08b-security-jwt/README.md)
- [所有範例的測試總覽](../README.md#所有範例的測試總覽)
