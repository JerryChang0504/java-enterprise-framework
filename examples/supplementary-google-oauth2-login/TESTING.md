# 補充範例：Google OAuth2 登入：測試流程說明

> 對應範例：[`examples/supplementary-google-oauth2-login`](README.md)　｜　對應講義：[講義](../../docs/supplementary/google-oauth2-login/README.md)

## 1. 這份測試在驗證什麼

驗證登入後「建立／更新使用者、判斷角色、寫登入紀錄」的商業邏輯。 共 **5 個測試**。

### 測試範圍圖

```mermaid
flowchart LR
    A["JUnit 測試"]:::tool
    B["AppUserService"]:::real
    C["假的 AppUserRepository（Mockito）"]:::fake
    D["假的 LoginLogRepository（Mockito）"]:::fake
    A --> B
    B --> C
    C --> D
    classDef tool fill:#dbeafe,stroke:#2563eb,color:#111
    classDef real fill:#dcfce7,stroke:#16a34a,color:#111
    classDef fake fill:#fef9c3,stroke:#ca8a04,color:#111
```

圖例：🟦 測試工具　🟩 真的被執行的程式　🟨 被「假物件／模擬」取代的部分。

- 單元測試**不需要 Google 帳號、不需要 MySQL、不需要網路登入**（Repository 用 Mockito 取代）。
- 真正的「Google 登入流程」無法自動化測試，需依 README 用瀏覽器手動驗證（需要自己的 Google OAuth 用戶端金鑰）。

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
- **不需要** MySQL、Google 帳號或手機（單元測試不連外部服務）

**步驟 1**　開啟終端機，進入範例資料夾：

```bash
cd examples/supplementary-google-oauth2-login
```

**步驟 2**　執行全部測試：

```bash
mvn test
```

**步驟 3**　確認結果。預期看到（數字以 **5** 個測試為準）：

```text
[INFO] Tests run: ..., Failures: 0, Errors: 0, Skipped: 0, Time elapsed: ... s -- in ...AppUserServiceTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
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

1. 開啟 `src/main/java/com/juitlearn/example/googlelogin/service/AppUserService.java`
2. 把 `adminEmails.contains(email.toLowerCase())` 改成 `adminEmails.contains(email)`
3. 重新執行 `mvn test`
4. 預期看到 **紅燈**，失敗的測試包含：`AppUserServiceTest.adminEmailGetsAdminRole`
5. 把程式**還原**（`git checkout -- <檔案>` 或手動改回來），再跑一次，應該回到全部通過。

## 5. 測試案例清單

**`AppUserServiceTest`** — AppUserService 單元測試：用 Mockito 取代 Repository，不需要 MySQL、也不需要 Google 帳號。

| 測試方法 | 驗證內容 |
|---|---|
| `firstLoginCreatesUserWithUserRole` | 第一次登入：建立新使用者，角色是 USER，並寫入一筆登入紀錄。 |
| `adminEmailGetsAdminRole` | Email 在管理員名單內（不分大小寫、忽略前後空白）時，角色是 ADMIN。 |
| `secondLoginUpdatesExistingUser` | 再次登入：更新既有使用者的資料與最後登入時間，不會建立第二個使用者。 |
| `existingRoleIsKeptWhenEmailNotInAdminList` | 已經是 ADMIN 的使用者，之後用非管理員名單的 Email 登入，角色維持原值（不會被降級）。 |
| `loginLogReferencesUser` | 登入紀錄會關聯到該使用者。 |


## 6. 失敗時怎麼排查

| 看到的現象 | 可能原因 | 處理方式 |
|---|---|---|
| `mvn: command not found` | 沒安裝 Maven，或沒加入 PATH | 安裝 Maven 3.6.3+，`mvn -v` 確認 |
| `invalid target release: 17` / `release version 17 not supported` | JDK 版本低於 17 | 安裝 JDK 17，並確認 `JAVA_HOME` 指向它 |
| 依賴下載失敗（`Could not transfer artifact`） | 網路、代理或鏡像問題 | 確認能連 Maven Central；公司網路請設定 `~/.m2/settings.xml` 的 proxy |
| 中文測試名稱或斷言亂碼／失敗 | 檔案編碼不是 UTF-8 | 確認原始碼以 UTF-8 儲存 |
| `Tests run: N, Failures: 1` | 有測試斷言失敗 | 看 `[ERROR]` 那一行的「類別.方法」與 `expected / but was`，用 `-Dtest=類別#方法` 單獨重跑 |
| `Errors: 1`（不是 Failures） | 程式拋出未預期的例外 | 看堆疊追蹤最前面的 `Caused by` |

## 7. 想多練習？

- 新增「Email 為 null 時不會成為管理員」的測試。
- 每寫一個新功能，先問自己：「正常情況」「錯誤輸入」「空值或邊界」各要不要一個測試？

## 相關文件

- [範例 README](README.md)
- [對應講義](../../docs/supplementary/google-oauth2-login/README.md)
- [所有範例的測試總覽](../README.md#所有範例的測試總覽)
