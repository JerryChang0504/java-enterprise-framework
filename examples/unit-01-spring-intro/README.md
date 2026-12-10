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

- **什麼時候可以省略**：類別只有一個建構子，且這個建構子的參數都是要注入的依賴（就是本範例的狀況）。**依賴的「數量」不影響這條規則**——一個建構子裡同時注入兩、三個 Service 都還是「唯一一個建構子」，一樣可以省略：

  ```java
  @Service
  public class OrderService {

      private final ProductService productService;
      private final MemberService memberService;

      // 兩個依賴，但只有「一個」建構子 —— 一樣可以省略 @Autowired
      public OrderService(ProductService productService, MemberService memberService) {
          this.productService = productService;
          this.memberService = memberService;
      }
  }
  ```

- **什麼時候一定要寫**——以下三種情況都必須明確標註 `@Autowired`：

  1. **同一個類別裡有兩個以上建構子**，Spring 不知道該用哪一個做注入時，要在想要的那個建構子上明確加 `@Autowired`：

     ```java
     @Service
     public class OrderService {

         private final ProductService productService;
         private final MemberService memberService;

         @Autowired   // 有兩個建構子時，一定要標註想用哪一個
         public OrderService(ProductService productService, MemberService memberService) {
             this.productService = productService;
             this.memberService = memberService;
         }

         // 第二個建構子，例如給單元測試或特殊情境用
         public OrderService(ProductService productService) {
             this(productService, null);
         }
     }
     ```

  2. **欄位注入**（直接在欄位上標註，省略建構子）：

     ```java
     @Service
     public class OrderService {

         @Autowired   // 欄位注入沒有「唯一建構子」這種可省略的特例，一定要寫
         private ProductService productService;
     }
     ```

  3. **Setter 注入**（透過 setter 方法注入，常見於「可選依賴」）：

     ```java
     @Service
     public class OrderService {

         private ProductService productService;

         @Autowired   // Setter 注入也一定要寫，道理跟欄位注入一樣
         public void setProductService(ProductService productService) {
             this.productService = productService;
         }
     }
     ```

- 省略並不是圖方便，建構子注入＋`private final` 欄位是目前業界主流寫法：依賴在編譯期就強制要有，也比欄位注入更容易寫單元測試（可以直接 `new GreetingService(假物件)`）。對照組可以看 `examples/legacy-spring-mvc-crud`——那個範例刻意保留 `@Autowired` 明確標註的寫法，兩相對照更容易理解這個細節

## 怎麼執行

1. 用 VS Code 開啟 `unit-01-spring-intro/` 這個資料夾（安裝好 Extension Pack for Java）
2. 打開 `Unit01Application.java`，點選類別上方出現的 `Run` 按鈕；或在終端機執行：
   ```bash
   mvn spring-boot:run
   ```
3. 看終端機輸出：會印出一行由 `GreetingService` 透過注入的 `GreetingFormatter`
   組出來的招呼訊息，程式印完就會正常結束（沒有開 HTTP port）

## 測試

```bash
mvn test
```

共 3 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-01-spring-intro/README.md](../../docs/unit-01-spring-intro/README.md)
