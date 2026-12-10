# Unit 06 RESTful API：測試流程說明

> 對應範例：[`examples/unit-06-restful-api`](README.md)　｜　對應講義：[講義](../../docs/unit-06-restful-api/README.md)

## 1. 這份測試在驗證什麼

驗證會員 CRUD、欄位驗證（400）、查無資料（404）與 JSP 列表頁。 共 **5 個測試**。

### 測試範圍圖

```mermaid
flowchart LR
    A["JUnit 測試"]:::tool
    B["MockMvc + JSON"]:::tool
    C["MemberController"]:::real
    D["MemberService"]:::real
    E["Repository（JPA）"]:::real
    F["H2 記憶體資料庫"]:::real
    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    classDef tool fill:#dbeafe,stroke:#2563eb,color:#111
    classDef real fill:#dcfce7,stroke:#16a34a,color:#111
    classDef fake fill:#fef9c3,stroke:#ca8a04,color:#111
```

圖例：🟦 測試工具　🟩 真的被執行的程式　🟨 被「假物件／模擬」取代的部分。

- REST 測試重點是「狀態碼」與「JSON 內容」：201／200／204／400／404 都有涵蓋。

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
cd examples/unit-06-restful-api
```

**步驟 2**　執行全部測試：

```bash
mvn test
```

**步驟 3**　確認結果。預期看到（數字以 **5** 個測試為準）：

```text
[INFO] Tests run: ..., Failures: 0, Errors: 0, Skipped: 0, Time elapsed: ... s -- in ...MemberApiTest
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

1. 開啟 `src/main/java/com/juitlearn/example/unit06/controller/MemberController.java`
2. 把 `@ResponseStatus(HttpStatus.CREATED)` 改成 `@ResponseStatus(HttpStatus.OK)`
3. 重新執行 `mvn test`
4. 預期看到 **紅燈**，失敗的測試包含：`MemberApiTest.createThenGet`、`MemberApiTest.deleteThenGetReturns404`、`MemberApiTest.updateChangesFields`
5. 把程式**還原**（`git checkout -- <檔案>` 或手動改回來），再跑一次，應該回到全部通過。

## 5. 測試案例清單

**`MemberApiTest`** — Member REST API 的整合測試：完整走過「新增 → 查詢 → 修改 → 刪除」，並驗證錯誤格式。

| 測試方法 | 驗證內容 |
|---|---|
| `createThenGet` | 新增成功回 201，且能用回傳的 id 查詢。 |
| `updateChangesFields` | 修改會員後，再查詢會看到新內容。 |
| `deleteThenGetReturns404` | 刪除回 204，之後再查同一個 id 回 404 並帶訊息。 |
| `invalidRequestReturns400WithFieldErrors` | 欄位驗證失敗（空白姓名、錯誤 Email）回 400，並指出是哪些欄位。 |
| `webListUsesMemberListView` | JSP 畫面：列表頁使用 memberList 這個 View。 |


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

- 完成第 6 週 `/api/members/search` 後，補測試：有結果、查無結果回空陣列（不是 404）、`keyword` 空字串回 400。
- 每寫一個新功能，先問自己：「正常情況」「錯誤輸入」「空值或邊界」各要不要一個測試？

## 相關文件

- [範例 README](README.md)
- [對應講義](../../docs/unit-06-restful-api/README.md)
- [所有範例的測試總覽](../README.md#所有範例的測試總覽)
