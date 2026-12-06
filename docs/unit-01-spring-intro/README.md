# 01. Spring 框架介紹

> 原始講義：https://hackmd.io/Q0JZHRakTaSIOxRXm5O79w

## 學習目標

- 理解 Spring 框架出現的背景與核心精神
- 掌握 IoC／DI 的概念，以及三種常見的 Bean 設定方式
- 能依場景選擇合適的依賴注入方式與 Bean Scope

## 課堂重點

- Java EE／EJB 的痛點：規格笨重、啟動緩慢、架構龐大、XML 設定繁瑣難維護
- Spring 是輕量級框架，核心是 IoC（控制反轉）與 DI（依賴注入），物件（Bean）的建立與管理交給容器負責
- 模組化設計：依需求載入 AOP、資料存取、交易、Web MVC 等模組
- 設定方式三選一：XML、Java Config（`@Configuration` + `@Bean`）、註解（`@Component` 系列）
- 註解 `@Controller`、`@Service`、`@Repository` 是 `@Component` 的特化版本，用來標示元件角色
- 依賴注入三種方式：建構子注入（必要依賴首選）、Setter 注入（可選依賴）、欄位注入（最簡潔但不利單元測試）
- **`@Autowired` 什麼時候可以省略、什麼時候一定要寫**：
  - 可以省略：類別「只有唯一一個建構子」時，Spring 4.3 起會自動把這個建構子當成注入點，不需要額外標註 `@Autowired`（這是 Spring Framework 本身的行為，跟是不是 Spring Boot 專案無關）。本課程從 `unit-01-spring-intro` 開始，所有服務類別都只寫一個建構子，所以都沒有 `@Autowired`——**這條規則看的是「建構子的數量」，不是「依賴的數量」**：一個建構子裡同時注入兩、三個 Service，只要還是唯一一個建構子，一樣可以省略
  - 一定要寫：
    1. 類別裡寫了「兩個以上建構子」，Spring 不知道該用哪一個做注入時，必須在想要注入的那個建構子上加 `@Autowired` 明確指定
    2. 用「欄位注入」（直接在欄位上標註）或「Setter 注入」時，一定要加 `@Autowired`——這兩種注入方式沒有「唯一建構子自動偵測」這種特例可以省略
  - 這三種「一定要寫」的情境各自的程式碼範例，見 [`examples/unit-01-spring-intro/README.md`](../../examples/unit-01-spring-intro/README.md)「為什麼 `GreetingService` 的建構子上沒有 `@Autowired`」一節
  - 省略不等於「比較隨便」：建構子注入＋`private final` 欄位是目前業界主流寫法，比欄位注入更利於寫單元測試（可以直接 `new` 物件塞假物件進去），也能在編譯期就強制依賴一定要被設定，不必等執行期才發現漏注入
  - 傳統／較舊的 Spring 專案風格裡，即使只有一個建構子，有些團隊仍習慣明確寫上 `@Autowired`（純粹風格選擇，不是語法要求）；本課程 `legacy-spring-mvc-crud` 範例刻意保留這個寫法，對照 Spring Boot 範例的省略寫法
- 多個候選 Bean 時可用 `@Primary` 指定預設、`@Qualifier` 依名稱選擇、`@Resource` 依名稱注入
- Bean Scope：Singleton（預設，單一實例）、Prototype（每次取用都是新實例）、以及 Request／Session／Application 等 Web 專屬範圍；避免把 Prototype 注入進 Singleton
- `@Lazy` 可延遲 Bean 建立時機，適合昂貴資源；預設是啟動時就建立好所有 Bean
- 生命週期回呼：`@PostConstruct`（初始化後執行）、`@PreDestroy`（容器關閉前執行，釋放資源）
- Spring 6 需要 Java 17+、改用 Jakarta EE 命名空間、搭配 Spring Boot 3.x 與 Tomcat 10+

## 常見問題

- 不確定要注入哪個 Bean 時，先想清楚是「依型別」還是「依名稱」決定，再選 `@Primary`／`@Qualifier`／`@Resource`
- 「範例的 Service／Controller 建構子上沒有 `@Autowired`，是不是漏寫了？」——不是，只要類別只有一個建構子，Spring 4.3 起會自動偵測、自動注入，寫不寫 `@Autowired` 結果一樣；詳見上面「課堂重點」那一條
