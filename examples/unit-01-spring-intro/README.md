# Unit 01 - Spring 框架介紹

## 這個範例示範什麼

Spring 核心的 IoC（控制反轉）與 DI（依賴注入）：`GreetingService` 並不會自己
`new GreetingFormatter()`，而是由 Spring 容器在啟動時建立好 `GreetingFormatter`
這個 Bean，再透過建構子「注入」給 `GreetingService`。啟動時會由一個
`CommandLineRunner` 呼叫 `GreetingService`，驗證整條注入鏈有正確運作。

## 專案結構

```
com.juitlearn.example.unit01
├── Unit01Application.java      應用程式進入點（@SpringBootApplication）
├── component/GreetingFormatter 被注入的底層元件（@Component）
├── service/GreetingService     業務邏輯，建構子注入 GreetingFormatter（@Service）
└── config/DemoConfig           註冊啟動後執行的 CommandLineRunner（@Configuration）
```

依賴方向：`config` → `service` → `component`，上層只依賴下層。

## 怎麼執行

1. 用 VS Code 開啟 `unit-01-spring-intro/` 這個資料夾（安裝好 Extension Pack for Java）
2. 打開 `Unit01Application.java`，點選類別上方出現的 `Run` 按鈕；或在終端機執行：
   ```bash
   mvn spring-boot:run
   ```
3. 看終端機輸出：會印出一行由 `GreetingService` 透過注入的 `GreetingFormatter`
   組出來的招呼訊息，程式印完就會正常結束（沒有開 HTTP port）

## 對應講義

[docs/unit-01-spring-intro/README.md](../../docs/unit-01-spring-intro/README.md)
