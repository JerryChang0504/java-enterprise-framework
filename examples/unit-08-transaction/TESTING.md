# Unit 08 Transaction：測試流程說明

> 對應範例：[`examples/unit-08-transaction`](README.md)　｜　對應講義：[講義](../../docs/unit-08-transaction/README.md)

## 1. 這份測試在驗證什麼

驗證轉帳成功、**中途失敗時整筆回滾**、餘額不足與查無帳戶。 共 **5 個測試**。

### 測試範圍圖

```mermaid
flowchart LR
    A["JUnit 測試"]:::tool
    B["MockMvc"]:::tool
    C["TransferService（@Transactional）"]:::real
    D["AccountRepository（JPA）"]:::real
    E["H2 記憶體資料庫"]:::real
    A --> B
    B --> C
    C --> D
    D --> E
    classDef tool fill:#dbeafe,stroke:#2563eb,color:#111
    classDef real fill:#dcfce7,stroke:#16a34a,color:#111
    classDef fake fill:#fef9c3,stroke:#ca8a04,color:#111
```

圖例：🟦 測試工具　🟩 真的被執行的程式　🟨 被「假物件／模擬」取代的部分。

- 每個測試前會把 alice 重設為 1000、bob 重設為 500，避免測試互相影響。
- 最重要的是 `simulatedFailureRollsBackEverything`：它證明 `@Transactional` 真的有回滾。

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
cd examples/unit-08-transaction
```

**步驟 2**　執行全部測試：

```bash
mvn test
```

**步驟 3**　確認結果。預期看到（數字以 **5** 個測試為準）：

```text
[INFO] Tests run: ..., Failures: 0, Errors: 0, Skipped: 0, Time elapsed: ... s -- in ...TransferServiceTest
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

1. 開啟 `src/main/java/com/juitlearn/example/unit08/service/TransferService.java`
2. 把 `TransferService` 類別上的 `@Transactional` 那一行整行刪除（暫時註解掉）
3. 重新執行 `mvn test`
4. 預期看到 **紅燈**，失敗的測試包含：`TransferServiceTest.simulatedFailureRollsBackEverything`、`TransferServiceTest.webShowsRollbackMessage`
5. 把程式**還原**（`git checkout -- <檔案>` 或手動改回來），再跑一次，應該回到全部通過。

## 5. 測試案例清單

**`TransferServiceTest`** — 交易（@Transactional）整合測試：重點是「中途失敗時整筆回滾」。

| 測試方法 | 驗證內容 |
|---|---|
| `transferMovesMoney` | 正常轉帳：alice 扣款、bob 入帳，總額不變。 |
| `simulatedFailureRollsBackEverything` | 扣款後模擬失敗：交易回滾，兩個帳戶的餘額都和轉帳前一樣。 |
| `insufficientBalanceIsRejected` | 餘額不足時拋出例外，且不更動任何餘額。 |
| `unknownAccountIsRejected` | 轉給不存在的帳戶要拋例外。 |
| `webShowsRollbackMessage` | JSP 畫面：失敗時頁面顯示「交易已回滾」的錯誤訊息。 |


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

- 完成第 8 週「扣款後、入帳前拋例外」後，確認這個回滾測試仍然通過。
- 每寫一個新功能，先問自己：「正常情況」「錯誤輸入」「空值或邊界」各要不要一個測試？

## 相關文件

- [範例 README](README.md)
- [對應講義](../../docs/unit-08-transaction/README.md)
- [所有範例的測試總覽](../README.md#所有範例的測試總覽)
