# Unit 06c 自動化測試：測試流程說明

> 對應範例：[`examples/unit-06c-testing`](README.md)　｜　對應講義：[講義](../../docs/unit-06c-testing/README.md)

## 1. 這份測試在驗證什麼

用同一個小型會員 API，示範**四種層級的測試**：Service 單元測試（Mockito）、Controller 切片測試（MockMvc）、Repository 切片測試（`@DataJpaTest`）、完整整合測試（`@SpringBootTest`）。 共 **20 個測試方法**；其中 1 個是參數化測試（跑 4 次），所以 Maven 顯示 **23** 個測試。

### 測試範圍圖

```mermaid
flowchart LR
    A["JUnit 測試"]:::tool
    B["Mockito / MockMvc"]:::tool
    C["Controller"]:::real
    D["MemberService"]:::real
    E["MemberRepository（JPA）"]:::real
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

- **四種測試各自啟動的範圍不同**：`MemberServiceTest` 不啟動 Spring（最快）；`MemberControllerTest` 只啟動 Web 層，Service 是假的；`MemberRepositoryTest` 只啟動 JPA + H2；`MemberIntegrationTest` 啟動全部（最慢）。
- `searchRejectsBlankKeyword` 是參數化測試：同一個方法用 null、空字串、空白等 4 組資料各跑一次，所以 Maven 顯示的 `Tests run` 會比方法數多。
- 做「故意弄壞」實驗時，不同層級的測試會**同時**變紅，可以觀察「單元測試先抓到、整合測試也抓到」的差別。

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
cd examples/unit-06c-testing
```

**步驟 2**　執行全部測試：

```bash
mvn test
```

**步驟 3**　確認結果。預期看到（Maven 顯示的數字以 **23** 為準）：

```text
[INFO] Tests run: ..., Failures: 0, Errors: 0, Skipped: 0, Time elapsed: ... s -- in ...MemberServiceTest
[INFO] Tests run: 23, Failures: 0, Errors: 0, Skipped: 0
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

1. 開啟 `src/main/java/com/juitlearn/example/unit06c/service/MemberService.java`
2. 把 `if (repository.existsByEmail(request.getEmail())) {` 改成 `if (false && repository.existsByEmail(request.getEmail())) {`
3. 重新執行 `mvn test`
4. 預期看到 **紅燈**，失敗的測試包含：`MemberServiceTest.createRejectsDuplicateEmail`、`MemberServiceTest.createSavesRequestedData`、`MemberIntegrationTest.duplicateEmailReturns409`
5. 把程式**還原**（`git checkout -- <檔案>` 或手動改回來），再跑一次，應該回到全部通過。

## 5. 測試案例清單

**`MemberControllerTest`** — MemberController 的切片測試：只啟動 Web 層，Service 用假的，驗證狀態碼與 JSON 格式。

| 測試方法 | 驗證內容 |
|---|---|
| `searchReturnsJsonArray` | GET /search：有結果回 200 與 JSON 陣列 |
| `searchReturnsEmptyArray` | GET /search：查無資料回 200 與空陣列，不是 404 |
| `searchWithoutKeywordReturns400` | GET /search：缺少 keyword 回 400 |
| `getMissingReturns404` | GET /{id}：查無會員回 404 與統一錯誤格式 |
| `createReturns201` | POST：新增成功回 201 |
| `createWithInvalidEmailReturns400` | POST：Email 格式錯誤回 400 |
| `createDuplicateReturns409` | POST：Email 重複回 409 |

**`MemberIntegrationTest`** — 整合測試：啟動完整 Spring 容器（真的 Controller、Service、Repository、H2），驗證各層串起來。最慢，所以只留少數情境。

| 測試方法 | 驗證內容 |
|---|---|
| `createSearchDeleteFlow` | 新增 → 搜尋 → 刪除 → 再查得到 404：完整流程 |
| `duplicateEmailReturns409` | 重複 Email 回 409（真實 Service + 資料庫） |

**`MemberRepositoryTest`** — MemberRepository 的切片測試：只啟動 JPA 與 H2，驗證自訂查詢與資料庫限制。每個測試結束會自動回滾。

| 測試方法 | 驗證內容 |
|---|---|
| `searchByNameIgnoresCase` | 搜尋姓名：不分大小寫 |
| `searchByEmail` | 搜尋：Email 包含關鍵字也算符合 |
| `searchNoMatchReturnsEmptyList` | 搜尋：查無資料回傳空清單 |
| `duplicateEmailViolatesUniqueConstraint` | Email 唯一限制：重複儲存會失敗 |

**`MemberServiceTest`** — MemberService 的單元測試：Repository 用 Mockito 假造，不啟動 Spring、不連資料庫，速度最快。

| 測試方法 | 驗證內容 |
|---|---|
| `getByIdReturnsMember` | 依 id 查詢：找得到就回傳會員 |
| `getByIdThrowsWhenMissing` | 依 id 查詢：查無資料拋出 MemberNotFoundException |
| `searchTrimsKeyword` | 搜尋：關鍵字去除前後空白後才查詢 |
| `searchRejectsBlankKeyword`（參數化，跑 4 次） | 搜尋：關鍵字為 null／空字串／空白時拋出 IllegalArgumentException |
| `createSavesRequestedData` | 新增：用 ArgumentCaptor 檢查存進去的內容 |
| `createRejectsDuplicateEmail` | 新增：Email 重複拋出 DuplicateEmailException，且不儲存 |
| `deleteThrowsWhenMissing` | 刪除：查無會員拋出例外，且不執行刪除 |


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

- 新增 `PUT /api/members/{id}`：先寫 Service 單元測試（查無會員、Email 與別人重複），再實作。
- 讓 `MemberControllerTest` 多測一個情境：`DELETE` 不存在的 id 回 404。
- 把 `MemberIntegrationTest` 的兩個情境改成只用 `MemberControllerTest` + `MemberServiceTest` 能不能涵蓋？比較兩者的執行時間。
- 每寫一個新功能，先問自己：「正常情況」「錯誤輸入」「空值或邊界」各要不要一個測試？

## 相關文件

- [範例 README](README.md)
- [對應講義](../../docs/unit-06c-testing/README.md)
- [所有範例的測試總覽](../README.md#所有範例的測試總覽)
