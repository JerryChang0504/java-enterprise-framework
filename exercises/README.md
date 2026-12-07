# 課程練習總覽（一週一次，每次 6 小時）

本課程總時數為 **96 小時（32 堂，每堂 3 小時）**。如果一週上課一次、一次 6 小時（= 2 堂），
整個課程正好可以切成 **16 週**，不需要湊時數。下表把 `README.md` 課程單元表裡的每個階段，
拆到實際「堂次」的精細度，兩兩配對成週，並且幫每一週設計一個**實務練習**——都是在該週
對應的 `examples/` 範例基礎上延伸，不是另外設計一套教材，學員上完課當週可以直接動手做。

> 練習沒有附教師參考解答，刻意讓學員自己對照課堂範例與講義完成；助教／講師可依班級進度
> 自行決定是否額外提供解答。

## 總表

| 週次 | 對應堂次 | 本週課程內容 | 實務練習 |
|---|---|---|---|
| 第 1 週 | unit-00 ×2 堂 | 環境設定（JDK／Maven／Node／VS Code）、Git 基礎 | **建立個人練習 repo**：依照 `docs/unit-00-env-setup/README.md` 把開發環境裝好，開一個新的 Git repo，練習 `clone` 本課程 repo、建立分支、commit、push 到自己的 GitHub 帳號下的 fork，確認環境真的能跑 `examples/unit-01-spring-intro`。 |
| 第 2 週 | unit-01、unit-02 | Spring 框架介紹（IoC／DI）、Spring Boot 介紹 | 以 `examples/unit-01-spring-intro` 為基礎：新增第二個 `@Component`（例如 `FarewellFormatter`），讓 `GreetingService` 同時注入兩個元件並組合輸出；練習寫一個「多依賴但仍只有一個建構子」的服務類別，驗證不用寫 `@Autowired`。 |
| 第 3 週 | unit-03 ×2 堂 | SpringMVC＋JSP（含 `exp-login-lab`） | 以 `examples/unit-03-springmvc` 為基礎：新增一個 `/greeting-form` 頁面，讓使用者用表單輸入姓名後導向 `/greeting`；`exp-login-lab` 則練習加上「登入失敗 3 次鎖定帳號」的邏輯。 |
| 第 4 週 | unit-03b、unit-04（第 1 堂） | Lombok 安裝與實務應用、分層架構與 JPA 連線（上） | 把 `examples/unit-03b-lombok` 的 `Student` 範例自己手刻一次「沒有 Lombok 版」再切回 Lombok 版，體會差異；接著在 `examples/unit-04-layering-jpa` 幫 `Product` 新增一個 `stock`（庫存）欄位，從 Entity、Repository 到 DDL／DML 全部串起來。 |
| 第 5 週 | unit-04（第 2 堂）、unit-05 | 分層架構與 JPA 連線（下）、Thymeleaf | 延續上週的 `stock` 欄位，在 `unit-04` 的 JSP 畫面加上「庫存不足不能新增」的驗證；再到 `examples/unit-05-thymeleaf` 練習用 Thymeleaf 重做同一個商品列表畫面，對照 JSP 與 Thymeleaf 兩種模板引擎寫法的差異。 |
| 第 6 週 | unit-06 ×2 堂 | RESTful API 設計與實作 | 以 `examples/unit-06-restful-api` 為基礎：幫 `Member` 新增一支 `GET /api/members/search?keyword=` 模糊查詢端點，並補上對應的 Service／Repository 方法與 Javadoc。 |
| 第 7 週 | unit-06b、unit-07（第 1 堂） | API 文件化（Swagger／OpenAPI）、資料庫操作技術（上） | 把上週新增的 `/api/members/search` 端點補上完整 `@Operation`／`@Parameter`／`@ApiResponse` 標註，在 `/swagger-ui.html` 上確認文件正確；接著在 `examples/unit-07-db-access` 用 `JdbcTemplate` 手寫一支「依電話後四碼查客戶」的 SQL 查詢方法。 |
| 第 8 週 | unit-07（第 2 堂）、unit-08 | 資料庫操作技術（下）、Transaction | 延續 `unit-07`，把同一支查詢改用 Spring Data JPA 的 `@Query` 寫一次，比較兩種寫法；在 `examples/unit-08-transaction` 練習修改轉帳表單，讓「模擬失敗」改成在扣款後、入帳前拋出例外，驗證 `@Transactional` 是否正確整筆回滾。 |
| 第 9 週 | unit-09、unit-10 | AOP、Spring Batch（精簡版） | 在 AOP 範例裡新增一個 `@Around` 切面，統計每支 Service 方法的執行時間並印出 log；在 `examples/unit-10-spring-batch` 練習新增一個 `ItemProcessor`，把讀進來的資料做一個簡單轉換（例如姓名轉大寫）後再寫出。 |
| 第 10 週 | unit-11、unit-12 | React 開發環境建置、JSX 與元件化思維 | 依照 `examples/unit-11-react-env-setup` 自己建立一個全新 Vite + React 專案（不要複製貼上，練習從 `npm create vite@latest` 開始）；在 `examples/unit-12-react-basics` 基礎上，把其中一個元件拆成兩個更小的子元件，練習 props 傳遞。 |
| 第 11 週 | unit-13、unit-14 | State／事件處理與表單、Hooks 進階 | 在 `examples/unit-13-react-state-events` 的表單基礎上，新增一個「即時驗證」功能（例如 Email 格式錯誤即時顯示紅字）；在 `examples/unit-14-react-hooks` 練習寫一個自訂 Hook（例如 `useLocalStorage`）並在元件中使用。 |
| 第 12 週 | unit-15、unit-16 | React Router 路由管理、Context API | 在 `examples/unit-15-react-router` 新增一個帶參數的動態路由頁面（例如 `/products/:id`）；在 `examples/unit-16-react-context` 練習把目前用 props 一層層往下傳的某個狀態，改成用 Context 直接提供給子孫元件。 |
| 第 13 週 | unit-17 ×2 堂 | 串接後端 RESTful API | 以 `examples/unit-17-react-api-integration` 為基礎（串接 `unit-06-restful-api` 的 Member API）：比照第 6 週新增的 `/api/members/search` 端點，在前端加上一個搜尋框，呼叫該端點並即時顯示結果列表。 |
| 第 14 週 | unit-18、capstone（需求確認） | 專案架構與部署基礎、期末專題需求確認 | 把 `examples/unit-18-react-build-deploy` 執行一次 `npm run build`，實際檢視 `dist/` 產物並用任一靜態伺服器（例如 `npx serve dist`）跑起來驗證；同一週課堂上完成期末專題的需求訪談與範圍確認（對照 `capstone-project/docs/` 的規格文件範本）。 |
| 第 15 週 | capstone（API 規格設計、前後端串接開發 1） | 期末專題 API 規格設計、前後端串接開發（上） | 比照 `capstone-project/docs/` 既有範本，完成自己這組專題的 API 規格文件（路由、Request／Response 格式、錯誤碼），並在 `capstone-backend` 完成第一批 CRUD 端點。 |
| 第 16 週 | capstone（前後端串接開發 2、部署與 Demo） | 期末專題前後端串接開發（下）、部署與 Demo | 在 `capstone-frontend` 完成串接，並選一個簡單方式部署前後端（例如後端用雲端主機／容器，前端用靜態空間），在課堂上做最終 Demo。 |

> Java 部分（第 2～9 週）的練習，下面「Java 部分練習規格」把總表裡的文字敘述，
> 補成更明確的 API／DB Schema／方法簽章規格，驗收時直接對照規格勾選即可，
> 不用自己猜測「做到什麼程度才算對」。

## Java 部分練習規格（第 2～9 週）

### 第 2 週（unit-01、unit-02）—— 新增 `FarewellFormatter`

這一週沒有 API／DB，練習的是「規格先行」：先把下面的方法簽章與回傳格式寫下來，再動手實作。

| 項目 | 內容 |
|---|---|
| 新元件 | `FarewellFormatter`（`@Component`） |
| 方法簽章 | `String format(String name)` |
| 回傳格式 | `"再見，" + name + "！感謝使用 Spring。"` |
| `GreetingService` 建構子 | `public GreetingService(GreetingFormatter greetingFormatter, FarewellFormatter farewellFormatter)`（兩個依賴、仍然只有一個建構子，驗證可以省略 `@Autowired`） |
| 新增方法 | `String greetAndFarewell(String name)`，回傳 `greetingFormatter.format(name)` 與 `farewellFormatter.format(name)` 兩行組合的字串 |

### 第 3 週（unit-03、exp-login-lab）

**`unit-03-springmvc` 新頁面**

| 項目 | 內容 |
|---|---|
| 路由 | `GET /greeting-form` |
| 回應內容 | 一個 HTML 表單，欄位 `name`（text, required） |
| 表單送出 | `method="get"`、`action="/greeting"`，沿用既有 `/greeting?name=` 邏輯，**不需要改 `greeting.jsp`** |

**`exp-login-lab` 鎖定邏輯**

| 項目 | 內容 |
|---|---|
| Session 屬性 | `loginFailCount`（Integer，初始值 0） |
| 鎖定規則 | 密碼錯誤一次 `loginFailCount++`；`loginFailCount >= 3` 時，**即使密碼正確也要回傳「帳號已鎖定」**，不給登入 |
| 鎖定狀態 | 另外存一個 Session 屬性 `locked`（Boolean），鎖定後顯示的錯誤訊息要跟一般密碼錯誤的訊息不同，方便測試時分辨 |

### 第 4 週（unit-03b、unit-04 第 1 堂）—— `product` 新增 `stock` 欄位

**DB Schema（三個資料庫都要改）**

| 資料庫 | DDL |
|---|---|
| H2／MySQL | `stock INT NOT NULL DEFAULT 0` |
| Oracle | `stock NUMBER(10) DEFAULT 0 NOT NULL` |

`data.sql` 既有的 `INSERT INTO product` 要補上 `stock` 的值（例如都給 `100`）。

**Entity／畫面**

| 項目 | 內容 |
|---|---|
| `Product` Entity | 新增 `private int stock;`（既有的 `@Getter @Setter` 會自動產生對應方法，不用手寫） |
| `productForm.jsp` | 新增欄位 `<input type="number" name="stock" min="0">` |
| `productList.jsp` | 新增一欄顯示 `stock` |

### 第 5 週（unit-04 第 2 堂、unit-05）

**`unit-04` 庫存驗證**

| 項目 | 內容 |
|---|---|
| 驗證位置 | `ProductService` 新增／修改商品的方法 |
| 規則 | `stock < 0` 時拋出 `IllegalArgumentException("庫存不可為負數")` |
| 畫面行為 | Controller 接住例外，訊息顯示在 `productForm.jsp` 表單上方的錯誤區塊，**不是讓例外直接炸到 500 頁面** |

**`unit-05-thymeleaf` 唯讀列表**

| 項目 | 內容 |
|---|---|
| 路由 | `GET /thymeleaf/products` |
| 回應 | Thymeleaf 模板渲染的商品列表，顯示 `id`、`name`、`price`、`stock` 四個欄位 |
| 範圍 | 唯讀列表即可，不用做新增／刪除（對照 JSP／Thymeleaf 兩種模板引擎寫法即可） |

### 第 6 週（unit-06）—— 會員模糊查詢 API

| 項目 | 內容 |
|---|---|
| Method / Path | `GET /api/members/search` |
| Query 參數 | `keyword`（String，必填） |
| 搜尋邏輯 | `name` 或 `email` 任一欄位包含 `keyword`（不分大小寫，SQL 用 `LIKE %keyword%`） |
| 200 回應 | `MemberResponse` 陣列（`id`、`name`、`email`，跟既有 `GET /api/members` 同一個 DTO）；查無資料回傳空陣列 `[]`，**不是 404** |
| 400 回應 | `keyword` 是 `null` 或空字串時 |

範例：

```
GET /api/members/search?keyword=wang

200 OK
[
  { "id": 1, "name": "王小明", "email": "wang@example.com" }
]
```

### 第 7 週（unit-06b、unit-07 第 1 堂）

**`unit-06b` 補 Swagger 文件**：幫第 6 週的 `GET /api/members/search` 補上 `@Operation(summary = "依關鍵字模糊搜尋會員")` 與 `@Parameter(description = "搜尋關鍵字，比對姓名或 Email", required = true)`，在 `/swagger-ui.html` 上確認「Try it out」能正常呼叫到。

**`unit-07` JdbcTemplate 查詢**

| 項目 | 內容 |
|---|---|
| 方法簽章 | `List<Customer> findByPhoneSuffix(String last4)` |
| SQL | `SELECT * FROM customer WHERE phone LIKE CONCAT('%', ?)`，用 `JdbcTemplate` + `RowMapper<Customer>` |
| 輸入驗證 | `last4` 長度必須剛好 4 碼，否則拋 `IllegalArgumentException("必須輸入電話後四碼")` |

### 第 8 週（unit-07 第 2 堂、unit-08）

**`unit-07` 改用 Spring Data JPA `@Query`**（跟上週同一個查詢需求，比較兩種寫法）：

```java
@Query("SELECT c FROM Customer c WHERE c.phone LIKE CONCAT('%', :last4)")
List<Customer> findByPhoneSuffix(@Param("last4") String last4);
```

**`unit-08` 轉帳失敗注入點**

| 項目 | 內容 |
|---|---|
| 修改位置 | `TransferService.transfer(...)` |
| 注入規則 | 扣款（`from.balance -= amount`）**之後**、入帳（`to.balance += amount`）**之前**，若 `simulateFailure == true`，拋出 `RuntimeException("模擬轉帳中途失敗")` |
| 驗收標準 | 兩個帳戶的 `balance` 都要跟轉帳前一致（代表整筆回滾），畫面顯示「轉帳失敗，已回滾」而不是只顯示例外堆疊 |

### 第 9 週（unit-09、unit-10）

**`unit-09` AOP 切面**

| 項目 | 內容 |
|---|---|
| Pointcut | `execution(* com.juitlearn.example.unit09.service..*(..))` |
| Advice 類型 | `@Around` |
| Log 格式 | `"[AOP] {方法名稱} 執行耗時 {毫秒} ms"` |

**`unit-10` Batch `ItemProcessor`**

| 項目 | 內容 |
|---|---|
| 介面 | `ItemProcessor<MemberRecord, MemberRecord>` |
| 轉換規則 | 輸入的 `name` 欄位轉為大寫，其餘欄位原樣輸出 |
| 串接位置 | 既有 Step 設定裡的 `.processor(...)` |

## 設計原則

- **每一週的練習都是「延伸」，不是「重做」**：盡量延續上一個練習留下的程式碼／資料結構往下加功能，讓學員體會真實專案「逐步長出來」的感覱，而不是每週都從零開始的獨立小作業。
- **練習範圍控制在 6 小時的課堂之外、不超過 2～3 小時**：假設學員下課後還要花一些時間自己動手做，練習刻意設計成「改一兩個檔案、加一兩支方法／端點」的規模，不是另一個完整專案。
- **對齊 `examples/README.md` 的規範**：練習如果涉及新增 Entity／DTO／Service／Controller，一樣要遵守既有的 Javadoc／JSDoc 註解規則、Lombok（`unit-03b` 之後）、Swagger（`unit-06b` 之後）等規則，當作在正式專案裡養成習慣。
- **第 14～16 週對應期末專題**：這三週的「實務練習」就是期末專題本身的里程碑，不是另外的小練習——練習與專題進度合一，避免學員分心做兩套不相關的東西。
