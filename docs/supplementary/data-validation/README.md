# 資料驗證

> 原始講義：https://hackmd.io/@Guybrush/S197S2UCyl

## 學習目標

- 能用 Bean Validation 為請求資料加上驗證規則
- 熟悉全域例外處理與統一回應格式的搭配方式

## 課堂重點

- 請求資料在進入商業邏輯前必須先驗證，驗證失敗就應中止處理，並把錯誤訊息回傳給前端讓使用者修正
- 依賴：加入 `spring-boot-starter-validation`，整合 Jakarta Bean Validation（JSR-380），預設實作為 Hibernate Validator
- 在要驗證的類別（如 `User`）欄位上加上限制註解，範例涵蓋帳號長度、密碼格式、最小年齡、Email 格式
- 常用註解：`@NotNull`（禁止 null）、`@NotBlank`（禁止 null 與空白字串）、`@NotEmpty`（禁止 null 與空字串）、`@Size`、`@Pattern`、`@Min`、`@Max`、`@Email`（`@Min`／`@Max` 僅適用 int／long 欄位）
- Controller 端在參數加上 `@Valid` 即可觸發驗證；驗證失敗會丟出 `MethodArgumentNotValidException`
- 全域例外處理：`@RestControllerAdvice` 搭配 `@ExceptionHandler` 統一攔截驗證例外，把每個欄位的錯誤訊息整理後回傳；範例中錯誤代碼設為 4001，但 HTTP 狀態仍回 200，由回應內容本身標示錯誤
- 統一回應格式：`ApiResponse<T>` 標準化回應結構（代碼、訊息、資料），並提供 `success`／`error` 靜態工廠方法維持格式一致

## 常見問題

- 前端驗證可以減輕伺服器負擔，但後端驗證永遠是必要的，不能只靠前端把關
