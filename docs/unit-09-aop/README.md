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
- `@RestControllerAdvice`：為 Controller 提供全域例外處理（寫法見 [unit-06](../unit-06-restful-api/README.md)，這裡把它當成「AOP 應用在所有 Controller 上」來理解）；`@ExceptionHandler` 把特定例外類型對應到處理方法，統一格式化錯誤回應
- 自訂例外：例如 `ActionException` 繼承 `Exception`，額外加上錯誤代碼欄位

## 最小範例：用 `@Around` 計算方法耗時

```java
@Aspect
@Component
public class TimingAspect {

    @Around("execution(* com.example.service..*(..))")       // Pointcut：service 套件下所有方法
    public Object time(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();                             // 執行原本的方法；必須回傳它的結果
        } finally {
            long ms = System.currentTimeMillis() - start;
            System.out.println(pjp.getSignature().getName() + " 耗時 " + ms + " ms");
        }
    }
}
```

```mermaid
sequenceDiagram
    participant C as 呼叫者（Controller）
    participant P as Spring 代理（Proxy）
    participant A as TimingAspect
    participant T as 目標方法（Service）
    C->>P: service.find()
    P->>A: 進入 @Around
    A->>T: pjp.proceed()
    T-->>A: 結果
    A-->>P: 記錄耗時後回傳
    P-->>C: 結果
```

重點：呼叫者拿到的其實是「代理物件」，所以**同一類別內部互相呼叫不會經過代理、切面不生效**（見常見問題）。

## 常見問題

- 同一類別內部方法互相呼叫時，AOP 不會生效，這是 Proxy 機制的限制，設計時要特別留意

## 範例對應

- 範例：`examples/unit-09-aop`（`ReportController`），執行方式與測試見該資料夾的 `README.md`、`TESTING.md`
- 練習：[`exercises/README.md`](../../exercises/README.md) 第 8 週
