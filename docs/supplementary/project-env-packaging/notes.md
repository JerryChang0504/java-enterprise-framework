# 專案環境分工與打包

> 原始講義：https://hackmd.io/KuM1K0uTQyO0gDumE4YBFQ

## 學習目標

- 理解不同環境（DEV／SIT／UAT／PROD 等）的分工與目的
- 能用 Spring Profiles 切換環境設定，並用 Maven 打包部署

## 課堂重點

- 程式碼在上線前會經過多個階段，越早抓到問題成本越低
- 環境階段：
  - DEV（開發）：開發者撰寫、實驗、除錯，資料不需要是真實資料
  - SIT（系統整合測試）：驗證系統、API、資料庫、排程器之間的整合，常搭配真實或模擬的外部系統，後端／前端／QA／整合團隊會使用
  - UAT（使用者驗收測試）：由業務單位、PM、客戶確認軟體是否符合需求，環境設定與資料盡量貼近正式環境，須完整且穩定
  - STAGE／PRE-PROD：幾乎與正式環境一致的最終檢查環境，通常只在金融、電信等大型專案才會設置
  - PROD（正式環境）：真實資料的上線環境，要求高穩定性、安全性與效能，不可隨意變更或停機
- 不同環境會用不同資料庫、API 網域與日誌層級，Spring Boot Profiles 可處理這件事：`application.properties` 設定啟用的 Profile（`spring.profiles.active`），再搭配 `application-dev.properties`、`application-uat.properties` 等各環境專屬設定檔
- `@Profile` 可控制某個 Bean 只在特定 Profile 下載入，例如開發環境用記錄型通知服務、正式環境換成簡訊服務
- 切換設定：IDE 執行設定中加入 VM 參數 `-Dspring.profiles.active={profile}`；命令列執行 JAR 時可加 `--spring.profiles.active=dev`
- 打包：本機開發直接用 IDE 執行即可，但部署到伺服器、Docker、UAT 或 PROD 需要打包成獨立可執行檔；Maven 執行 `clean package` 會在 `target/` 產生 JAR 或 WAR，再用 `java -jar` 執行
- Maven 常用目標：`clean`（清除舊建置產物）、`compile`（編譯主程式碼檢查錯誤）、`package`（編譯＋測試＋打包）、`install`（安裝到本機 Maven Repository 供其他模組使用）、`deploy`（上傳到遠端 Repository 供 CI/CD 使用）
- 停止伺服器：在終端機按 Ctrl+C（或 Control+C）

## 常見問題

- 忘記切換 Profile 導致測試環境誤連到正式資料庫，是常見的事故來源，上線前務必再三確認啟用的 Profile
