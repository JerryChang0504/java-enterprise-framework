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
- 多個候選 Bean 時可用 `@Primary` 指定預設、`@Qualifier` 依名稱選擇、`@Resource` 依名稱注入
- Bean Scope：Singleton（預設，單一實例）、Prototype（每次取用都是新實例）、以及 Request／Session／Application 等 Web 專屬範圍；避免把 Prototype 注入進 Singleton
- `@Lazy` 可延遲 Bean 建立時機，適合昂貴資源；預設是啟動時就建立好所有 Bean
- 生命週期回呼：`@PostConstruct`（初始化後執行）、`@PreDestroy`（容器關閉前執行，釋放資源）
- Spring 6 需要 Java 17+、改用 Jakarta EE 命名空間、搭配 Spring Boot 3.x 與 Tomcat 10+

## 常見問題

- 不確定要注入哪個 Bean 時，先想清楚是「依型別」還是「依名稱」決定，再選 `@Primary`／`@Qualifier`／`@Resource`
