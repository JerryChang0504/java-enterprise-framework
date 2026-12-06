# 05. Thymeleaf 模板引擎

> 原始講義：https://hackmd.io/Mo8ce7nyRwqLC8NjztrAkw

## 學習目標

- 能用 Thymeleaf 取代 JSP 顯示動態網頁
- 熟悉常用 `th:*` 屬性與表單綁定、資料驗證寫法

## 課堂重點

- Thymeleaf 是支援 XML／HTML／JS／CSS 的模板引擎，Spring Web 專案中常用來取代 JSP；加入 `spring-boot-starter-thymeleaf` 依賴即可使用
- `static/`（CSS／JS／圖片，可直接用網址存取）與 `templates/`（Thymeleaf HTML 模板，只能透過 Controller 回傳，直接用網址存取會 404）分工明確；Spring Boot 預設把 `/` 對應到 `templates/index.html`；Controller 回傳模板名稱時不用加 `.html`
- 需在 `<html>` 標籤宣告 `xmlns:th="http://www.thymeleaf.org"` 才能使用 `th:*` 屬性
- 常用運算式：`${...}` 變數、`@{...}` 網址、`~{...}` 片段、`*{...}` 選取物件、`#{...}` 國際化訊息
- 常用屬性：`th:text`（會跳脫 HTML）／`th:utext`（輸出原始 HTML，需留意 XSS 風險）、`th:each`（迴圈）、`th:if`／`th:unless`／`th:switch`（條件判斷）、`th:href`／`th:src`（連結與圖片，可帶查詢參數與路徑變數）
- 片段重用：`th:fragment` 定義可重用片段，`th:replace` 整段替換宿主標籤，`th:include` 只插入內容
- 表單綁定：`th:action`、`th:object`、`th:field` 把欄位對應到 Model 物件
- 資料驗證：加入 `spring-boot-starter-validation`，在欄位加上 `@NotBlank`、`@Size`、`@Email` 等註解；Controller 搭配 `@Valid` + `BindingResult` 手動處理錯誤（不會自動丟出 `MethodArgumentNotValidException`）；畫面可用 `#fields.hasErrors()` 與 `th:errors` 顯示錯誤訊息；前端驗證只是減輕伺服器負擔，後端驗證仍是必要的
- 編碼設定：記得在設定檔指定 UTF-8，避免中文亂碼
- `@{}` 會自動帶上 context path，一般 `href` 不會，部署在子路徑時要特別注意

## 常見問題

- 子主題「範例：exp-book-lab」請見 `examples/unit-05-thymeleaf/exp-book-lab/README.md`

子主題「範例：exp-book-lab」的 `Book` Entity 已改用 Lombok（`@Getter`/`@Setter` + `@NoArgsConstructor`）撰寫，詳見 `docs/unit-03b-lombok/README.md`。
