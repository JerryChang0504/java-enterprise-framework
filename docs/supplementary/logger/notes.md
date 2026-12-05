# Logger 日誌

> 原始講義：https://hackmd.io/GUGwLw2OSLSCsJ0EtW9ggA

## 學習目標

- 理解 SLF4J／Logback 的日誌層級與設定方式
- 能撰寫 `logback.xml` 並視需求替換成其他日誌框架

## 課堂重點

- Spring Boot 預設已包含 SLF4J 與 Logback；可直接在 `application.properties` 設定日誌層級，不需另外寫設定檔
- SLF4J 是抽象層，應用程式程式碼不受底層實際使用哪個日誌函式庫影響；Logger 通常宣告為類別層級欄位供全類別共用
- 層級由嚴重到輕微依序為 error、warn、info、debug、trace；設定某個層級時，該層級與更嚴重的層級都會顯示；Spring Boot 預設層級是 info
- 日誌設定涵蓋每個 package 的層級、輸出檔名與輸出目錄
- 層級使用建議：ERROR／WARN 用於正式環境（系統錯誤與潛在風險）；INFO 同樣適合正式環境（記錄運作與流程）；DEBUG／TRACE 只建議在開發環境使用（參數、邏輯除錯、SQL、詳細流程）
- 自訂 `logback.xml` 放在 `src/main/resources`，Spring Boot 會自動套用；重要元素包含 appender（輸出位置）、encoder（輸出格式）、logger（各 package 層級）、root（預設 logger）；`additivity="false"` 可讓某 logger 不再把訊息往上傳給 root logger
- 基本 Pattern 常見占位符涵蓋時間戳記、執行緒名稱、層級、Logger 名稱（可限制長度）、訊息與換行；格式修飾符（如 `-5`）可控制對齊與最小寬度
- 若想改用 Log4j 或 Log4j2 取代預設 Logback，需在 `pom.xml` 把 `spring-boot-starter-logging` 從啟動器依賴中排除，避免衝突，再加入替代的日誌依賴

## 常見問題

- 切換日誌框架時忘記排除 `spring-boot-starter-logging`，容易造成多套日誌框架衝突
