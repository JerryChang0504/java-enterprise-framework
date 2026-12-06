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

## 為什麼 `GreetingService` 的建構子上沒有 `@Autowired`

`GreetingService` 只寫了一個建構子：

```java
public GreetingService(GreetingFormatter formatter) {
    this.formatter = formatter;
}
```

從 Spring Framework 4.3 開始，**只要一個類別只有唯一一個建構子，Spring 容器就會自動把它當成注入點**，不需要再額外標註 `@Autowired`——這是 Spring 本身的行為，跟是不是 Spring Boot 專案無關。本課程從這個範例開始，所有 Service／Controller 都只寫一個建構子，所以全部都省略了 `@Autowired`；之後看到的範例如果沒寫 `@Autowired`，原因都一樣。

- **什麼時候一定要寫**：
  1. 類別裡寫了兩個以上建構子，Spring 不知道該用哪一個做注入時，要在想要的那個建構子上明確加 `@Autowired`
  2. 改用「欄位注入」（直接在欄位上標註）或「Setter 注入」時，一定要加 `@Autowired`——這兩種注入方式沒有「唯一建構子自動偵測」這種特例可以省略
- **什麼時候可以省略**：類別只有一個建構子，且這個建構子的參數都是要注入的依賴（就是本範例的狀況）
- 省略並不是圖方便，建構子注入＋`private final` 欄位是目前業界主流寫法：依賴在編譯期就強制要有，也比欄位注入更容易寫單元測試（可以直接 `new GreetingService(假物件)`）。對照組可以看 `examples/legacy-spring-mvc-crud`——那個範例刻意保留 `@Autowired` 明確標註的寫法，兩相對照更容易理解這個細節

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
