# 02. SpringBoot 介紹

> 原始講義：https://hackmd.io/TkKZDzNJQrWLW11X0LSzvA

## 學習目標

- 了解 Spring Boot 相較傳統 Spring 簡化了哪些設定
- 熟悉 Spring Boot 專案結構與啟動流程
- 能調整 properties/yml 設定與日誌輸出層級

## 課堂重點

- Spring Boot 的核心理念是「約定優於配置」＋「可執行應用」：自動配置、內建嵌入式伺服器（Tomcat/Jetty），可直接包成可執行 JAR
- 建立專案可用 Spring Initializr 選擇依賴後匯出，IDE（STS、IntelliJ）多半內建此功能
- 專案結構：`src/main/java` 放 Controller／Service／Repository／設定類別與啟動類別；`src/main/resources` 放設定檔、靜態資源、模板、SQL 等非 Java 資源
- `@SpringBootApplication` 是 `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan` 的組合註解；`SpringApplication.run()` 啟動並建立 IoC 容器
- `@ComponentScan` 預設掃描啟動類別所在 package 及其子 package
- `spring-boot-starter-parent` 統一管理依賴版本，宣告依賴通常不需手動指定版本號
- 設定檔可用 `application.properties`（鍵值對）或 `application.yml`（縮排，需用空格不可用 Tab），常見設定包含埠號、資料庫、日誌層級
- 日誌預設已包含 SLF4J + Logback，不需額外加套件；層級由高到低為 ERROR、WARN、INFO、DEBUG、TRACE，預設 INFO
- 可用 `logging.level.[package]` 調整層級、`logging.file.name`／`logging.file.path` 設定輸出位置
- DEBUG／TRACE 建議只在開發環境開啟，正式環境通常維持 INFO 以上；輸出參數建議用 `{}` 佔位符而非字串相加，例外物件放最後一個參數

## 補充：期末專題會用到的 Boot 設定技巧

> 對應範例：[`unit-17c-shop-backend`](../../examples/unit-17c-shop-backend)

- **用 profile 切換資料庫**：`application.properties` 放預設（MySQL），`application-h2.properties` 只覆蓋要改的幾個設定；啟動時 `-Dspring-boot.run.profiles=h2` 或測試類別加 `@ActiveProfiles("h2")` 就會疊上去。
- **帳密與 secret 一律走環境變數**：`spring.datasource.password=${DB_PASSWORD:root}`——冒號後面是「沒設環境變數時的預設值」，只給本機練習，正式環境一定要覆蓋，也不要把真實密碼 commit 進 repo。
- **啟動時自動執行 SQL**：`spring.sql.init.mode=always` 會在啟動時執行 `schema.sql`（建表）與 `data.sql`（種子資料）；搭配 `spring.jpa.hibernate.ddl-auto=validate` 讓 Hibernate 只「檢查 Entity 與資料表是否一致」，不自動建表，避免悄悄改到資料庫。`spring.sql.init.encoding=UTF-8` 可避免中文亂碼。
- **`CommandLineRunner`**：實作它的 Bean 會在應用啟動完成後執行一次，適合建立示範資料（例如需要 BCrypt 雜湊、無法寫死在 SQL 的帳號）。
- **Log 輸出到檔案與格式**：`logging.file.name=logs/app.log` 同時寫檔；`logging.pattern.level=%5p [%X{traceId:-}]` 讓每行帶「追蹤碼」。完整說明見 [unit-06 的錯誤處理與 log 補充](../unit-06-restful-api/README.md) 與 [Logger 補充講義](../supplementary/logger/README.md)。

## 常見問題

- YAML 縮排務必使用空格，混用 Tab 容易造成解析錯誤
