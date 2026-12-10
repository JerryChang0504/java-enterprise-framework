# Spring Batch 批次處理

> **課程安排**：Spring Batch 現為**補充教材**（不佔課堂時數），請自行閱讀並執行範例。

> 原始講義：https://hackmd.io/JFM5-WuZRj2FYWWPZ461uA

## 學習目標

- 理解 Spring Batch 的核心元件（Job／Step／Reader／Processor／Writer）
- 能實作檔案與資料庫互轉的批次流程，並排程定時執行

## 課堂重點

- Spring Batch 是 Spring Framework 底下用於大量資料處理與批次作業的模組
- 核心概念：
  - Job：代表一個完整批次流程的最上層單位，由一個或多個 Step 組成
  - Step：單一處理單位，可以是簡單任務（Tasklet）或讀取—處理—寫入的流程
  - ItemReader／ItemProcessor／ItemWriter：Chunk 型 Step 的三個組成，Processor 回傳 null 可跳過該筆資料
  - JobRepository：記錄執行歷史、狀態與統計資訊，會自動建立 `BATCH_*` 系列資料表
  - JobLauncher：啟動 Job，執行結果由 JobParameters 決定
- 依賴：加入 `spring-boot-starter-batch`
- 範例一：CSV 匯入資料庫
  - Reader：`FlatFileItemReader` 搭配 LineMapper（`DelimitedLineTokenizer` + `BeanWrapperFieldSetMapper`），記得跳過標題列並使用 UTF-8 避免中文亂碼
  - Processor：實作 `ItemProcessor` 過濾或轉換資料（例如只保留合法的性別欄位）
  - Writer：`RepositoryItemWriter` 呼叫 Repository 的 `save` 方法
  - Step：定義 Chunk 型步驟，設定 Chunk Size（例如 2）與交易管理器
  - Tasklet：單一動作的簡單步驟，例如清理作業
  - Job：用 `start()` 與 `next()` 串接多個 Step
  - 啟動：JobParameters 搭配時間戳記確保每次執行都是唯一的，否則 Batch 會視為已完成的工作而跳過
  - Schema：設定 `initialize-schema: ALWAYS` 讓 Batch 系列資料表自動建立
- 排程：用 `@EnableScheduling` 啟用排程，`@Scheduled` 搭配 `fixedRate`／`fixedDelay`／`cron`；Cron 格式為秒、分、時、日、月、星期（可選年），日與星期只能擇一指定，另一個需填 `?`；搭配 JobLauncher 與 `@Scheduled` 可定時執行批次工作
- 範例二：資料庫匯出 CSV
  - Reader：比較 `JpaCursorItemReader` 與 `JdbcCursorItemReader`（搭配 RowMapper）
  - Writer：`FlatFileItemWriter` 搭配 LineAggregator 與 FieldExtractor，是 Reader 端 LineMapper 的反向操作
  - 多個 Job／Step 時可用 `@Qualifier` 注入正確的 Bean
  - 啟動控制：`spring.batch.job.enabled=false` 可停止啟動時自動執行 Job；`spring.batch.job.name` 可指定要執行哪個 Job
  - 測試資料：在 MySQL 建立 `person` 資料表

## 常見問題

- 每次手動重跑同一個 Job 要記得帶不同的 JobParameters（如時間戳記），否則 Spring Batch 會認為該工作已完成而不會重新執行

`MemberRecord` 是純 POJO（不持久化），已改用 Lombok `@Data` 撰寫（手寫的 `toString()` 格式保留），詳見 `docs/unit-03b-lombok/README.md`。
