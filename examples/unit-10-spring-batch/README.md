# Unit 10 - Spring Batch

> Spring Batch 現為補充教材（不佔課堂時數），可自行閱讀與執行。

## 這個範例示範什麼

一個最基本的 Spring Batch Job（`importMembersJob`），由一個 Step
（`importMembersStep`）組成，示範批次處理的標準三步驟：

- **Reader**：用 `FlatFileItemReader` 讀取 `members.csv`
- **Processor**：把姓名去除前後空白、email 轉小寫
- **Writer**：以每批 2 筆（chunk size = 2）為單位，印到 Console
  （實務上這裡通常會換成寫進資料庫的 `JdbcBatchItemWriter`）

因為 `spring.batch.job.enabled=true`，程式一啟動就會自動執行這個
Job，不需要額外呼叫任何 API。

## 專案結構

```
com.juitlearn.example.unit10
├── Unit10Application.java            應用程式進入點（@SpringBootApplication）
├── config/BatchConfig                定義 Job／Step／Reader／Processor／Writer
└── entity/MemberRecord               批次處理的資料模型

src/main/resources
├── application.properties            設定
└── members.csv                       批次讀取的來源檔
```

純 console 範例，沒有 Web 端點；執行結果看 terminal 輸出。

## 怎麼執行

1. 用 VS Code 開啟 `unit-10-spring-batch/`
2. 執行 `Unit10Application.java` 或 `mvn spring-boot:run`
3. 觀察 Console 輸出，應該會看到 `[Batch] 本批次寫入筆數：2` 與
   `[Batch] 本批次寫入筆數：1`（共 3 筆資料，chunk size 2，所以分兩批）
   以及每筆轉換後的 `MemberRecord` 內容

## 測試

```bash
mvn test
```

共 3 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-10-spring-batch/README.md](../../docs/unit-10-spring-batch/README.md)
