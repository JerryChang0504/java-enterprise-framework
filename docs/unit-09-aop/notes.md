# AOP 切面導向程式設計

> 原始講義：https://hackmd.io/b8cUg3loQWi9eC-Sf_QLMg

## 學習目標

- 理解 AOP 的核心概念（Join-point、Advice、Pointcut 等）
- 能撰寫各種類型的 Advice，並實作全域例外處理

## 課堂重點

- AOP 讓你在不修改原始程式碼的前提下加入橫切邏輯，共用邏輯不必在每個類別重複撰寫；Spring AOP 透過 Proxy 模式包裝目標方法
- 依賴：加入 `spring-boot-starter-aop`
- 核心概念：
  - Join-point：AOP 可以插入邏輯的時機點，例如方法呼叫、方法完成或丟出例外
  - Advice：在 Join-point 要執行的額外程式碼
  - Pointcut：選擇要攔截哪些方法，本身不執行程式碼
  - Target：被包裝的原始商業物件
  - Weaving：Spring 在啟動時自動把切面套用到目標物件上
- 切面類別需加上 `@Component` + `@Aspect`；`@Pointcut` 定義比對規則（常用 `execution(...)`），方法本身留空
- Advice 類型：
  - `@Before`：方法執行前
  - `@After`：方法執行後（不論成功或丟例外都會執行）
  - `@AfterReturning`：只在正常回傳時執行，可取得回傳值
  - `@AfterThrowing`：丟出例外時執行，可取得例外物件
  - `@Around`：包住整個方法，透過 `proceed()` 控制執行並必須回傳結果
  - `JoinPoint` 可取得方法名稱、參數、目標物件等資訊
- 運算式：`execution` 依範圍、回傳型別、類別名、方法名、參數比對方法；`within` 依 package 或類別比對（含介面實作類別）
- `@RestControllerAdvice`：為 Controller 提供全域例外處理；`@ExceptionHandler` 把特定例外類型對應到處理方法，統一格式化錯誤回應
- 自訂例外：例如 `ActionException` 繼承 `Exception`，額外加上錯誤代碼欄位

## 常見問題

- 同一類別內部方法互相呼叫時，AOP 不會生效，這是 Proxy 機制的限制，設計時要特別留意

## 範例對應

`examples/unit-09-aop` 的 `ReportController` 依 unit-06b 的規則加上了
`springdoc-openapi`，可開 `/swagger-ui.html` 查看 `Report` 這組 API 的
文件並測試。
