# 課程練習總覽（一週一次，每次 6 小時）

本課程總時數為 **96 小時（32 堂，每堂 3 小時）**，一週上課一次、一次 6 小時（= 2 堂），正好排成 **16 週**。
下表依「講師上課的先後順序」列出每週的單元與當週的**實務練習**。練習都是延伸當週對應的 `examples/` 範例，
不是另外一套教材，上完課當週就能動手做。

> **給學員**：練習沒有附參考解答，請對照課堂範例與講義自己完成；每個練習做完，請用範例裡的 `TESTING.md` 教你的方式跑一次測試。
> **給講師／助教**：是否另外提供解答，可依班級進度自行決定。

## 這份課表和舊版有什麼不同？

為了在**不增加總時數**的前提下，把「自動化測試」與「Spring Security + JWT」兩個單元排進課程（期末專題要求登入與測試），課表做了下列調整：

| 調整 | 堂數 | 原因 |
|---|---|---|
| unit-00 環境與 Git：2 → 1 堂 | −1 | 學員已有 Java EE 基礎，安裝與 Git 改為課前自學＋課堂示範 |
| unit-03 SpringMVC＋JSP：2 → 1 堂 | −1 | JSP 學員已熟悉；`exp-login-lab` 改為課後練習 |
| unit-07 資料存取：2 → 1 堂 | −1 | 主講 Spring Data JPA，JdbcTemplate／MyBatis 看講義與概覽 |
| unit-10 Spring Batch 改為補充教材 | −1 | 與期末專題關聯最低，自學即可 |
| **新增** unit-06c 測試 | +2 | JUnit 5、Mockito、MockMvc、`@DataJpaTest` |
| **新增** unit-08b Spring Security + JWT | +2 | 期末專題的登入與角色授權 |
| unit-18 改為容器化（Docker／compose） | 0 | 期末專題以 `docker compose up` 驗收 |
| **合計** | **0（仍為 32 堂）** | |

## 總表

| 週次 | 對應堂次 | 本週課程內容 | 實務練習 |
|---|---|---|---|
| 第 1 週 | unit-00（1 堂）、unit-01 | 環境設定與 Git（課前自學＋示範）、Spring 框架介紹（IoC／DI） | 建立個人練習 repo：裝好環境、`clone` 本課程 repo、建分支、commit、push 到自己的 GitHub，確認能跑 `examples/unit-01-spring-intro`；再新增 `FarewellFormatter`，讓 `GreetingService` 同時注入兩個元件（規格見下方第 1 週） |
| 第 2 週 | unit-02、unit-03（1 堂） | Spring Boot 介紹、SpringMVC＋JSP | `unit-03-springmvc` 新增 `/greeting-form` 表單頁；課後做 `exp-login-lab`「登入失敗 3 次鎖定」（規格見第 2 週） |
| 第 3 週 | unit-03b、unit-04（上） | Lombok、分層架構與 JPA 連線（上） | 手刻一次沒有 Lombok 的 `Student` 再切回 Lombok 版；`unit-04` 的 `Product` 新增 `stock` 欄位（規格見第 3 週） |
| 第 4 週 | unit-04（下）、unit-05 | 分層架構與 JPA 連線（下）、Thymeleaf | 庫存不可為負數的驗證；用 Thymeleaf 做唯讀商品列表（規格見第 4 週） |
| 第 5 週 | unit-06 ×2 堂 | RESTful API 設計與實作 | `Member` 新增 `GET /api/members/search?keyword=`（規格見第 5 週） |
| 第 6 週 | unit-06b、**unit-06c（上）** | API 文件化（Swagger）、**自動化測試（上）：JUnit 5、Mockito** | 為 `/search` 補齊 Swagger 標註；為 `MemberService` 寫單元測試（規格見第 6 週） |
| 第 7 週 | **unit-06c（下）**、unit-07（1 堂） | **自動化測試（下）：MockMvc、`@DataJpaTest`**、資料庫操作（以 JPA 為主） | 為 `/search` 寫 MockMvc 測試；用 `JdbcTemplate` 與 `@Query` 各寫一次「電話後四碼查客戶」（規格見第 7 週） |
| 第 8 週 | unit-08、unit-09 | Transaction、AOP | 轉帳「扣款後、入帳前失敗」要整筆回滾；新增 `@Around` 計時切面（規格見第 8 週） |
| 第 9 週 | **unit-08b ×2 堂** | **Spring Security + JWT：登入、授權、與前端銜接** | 為 Member API 加上登入，`DELETE` 僅 ADMIN 可用，並用 MockMvc 測 401／403（規格見第 9 週） |
| 第 10 週 | unit-11、unit-12 | React 開發環境建置、JSX 與元件化思維 | 自己用 `npm create vite@latest` 建一個全新專案；把 `unit-12` 的一個元件拆成兩個子元件，練習 props 傳遞 |
| 第 11 週 | unit-13、unit-14 | State／事件處理與表單、Hooks 進階 | 在 `unit-13` 的表單加上即時驗證（例如 Email 格式錯誤顯示紅字，需先在表單新增 Email 欄位）；在 `unit-14` 寫一個自訂 Hook（例如 `useLocalStorage`） |
| 第 12 週 | unit-15、unit-16 | React Router（含 `RequireAuth`，銜接 JWT）、Context API | 在 `unit-15` 新增帶參數的動態路由 `/products/:id`；把 `unit-16` 裡用 props 一層層傳下去的狀態改用 Context 提供 |
| 第 13 週 | unit-17 ×2 堂 | 串接後端 RESTful API（含登入與 token、前端測試簡介） | 在 `unit-17` 加搜尋框呼叫 `/api/members/search`；登入後把 token 帶進 `Authorization` Header，收到 401 導回登入頁；為一個元件寫 Vitest 測試 |
| 第 14 週 | unit-18 容器化、capstone（第 1 堂） | Docker／docker compose、期末專題需求確認 | 依 `examples/unit-18-container-deploy` 的 README 在自己電腦執行 `docker compose up --build`，打開前端與 Swagger；為自己的專題寫出 ER 圖與 API 草稿（對照 `capstone-project/docs/spec.md`） |
| 第 15 週 | capstone（第 2、3 堂） | 資料庫、Auth（JWT）、商品／訂單／後台 API | 完成後端功能 F1～F3、F5～F7 與對應測試（里程碑，見 `capstone-project/docs/spec.md`） |
| 第 16 週 | capstone（第 4、5 堂） | 前端串接、前端測試、容器化與 Demo | 完成前端、`docker compose up` 一鍵啟動，並進行 10 分鐘 Demo |

> 第 2～9 週的 Java 練習，下面「Java 部分練習規格」把文字敘述補成明確的 API／DB Schema／方法簽章，
> 驗收時直接對照規格勾選，不用猜「做到什麼程度才算對」。

## Java 部分練習規格（第 1～9 週）

### 第 1 週（unit-00、unit-01）—— 新增 `FarewellFormatter`

這一週沒有 API／DB，練習的是「規格先行」：先把下面的方法簽章與回傳格式寫下來，再動手實作。

| 項目 | 內容 |
|---|---|
| 新元件 | `FarewellFormatter`（`@Component`） |
| 方法簽章 | `String format(String name)` |
| 回傳格式 | `"再見，" + name + "！感謝使用 Spring。"` |
| `GreetingService` 建構子 | `public GreetingService(GreetingFormatter greetingFormatter, FarewellFormatter farewellFormatter)`（兩個依賴、仍然只有一個建構子，驗證可以省略 `@Autowired`） |
| 新增方法 | `String greetAndFarewell(String name)`，回傳 `greetingFormatter.format(name)` 與 `farewellFormatter.format(name)` 兩行組合的字串 |

### 第 2 週（unit-02、unit-03）—— 表單頁與登入鎖定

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

### 第 3 週（unit-03b、unit-04 上）—— `product` 新增 `stock` 欄位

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

### 第 4 週（unit-04 下、unit-05）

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

### 第 5 週（unit-06）—— 會員模糊查詢 API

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

### 第 6 週（unit-06b、unit-06c 上）

**`unit-06b` 補 Swagger 文件**：幫第 5 週的 `GET /api/members/search` 補上 `@Operation(summary = "依關鍵字模糊搜尋會員")` 與 `@Parameter(description = "搜尋關鍵字，比對姓名或 Email", required = true)`，在 `/swagger-ui.html` 上確認「Try it out」能正常呼叫到。

**`unit-06c` 單元測試（JUnit 5 + Mockito）**

| 項目 | 內容 |
|---|---|
| 測試對象 | `unit-06-restful-api` 的 `MemberService`（用 `@Mock` 取代 Repository，不連資料庫） |
| 至少 3 個測試 | ① 搜尋有結果 ② 搜尋無結果回傳空清單 ③ `keyword` 為空字串時拋出 `IllegalArgumentException` |
| 驗收 | `mvn test` 全部通過；再故意改壞 Service 一行，確認至少一個測試變紅（做法參考任一範例的 `TESTING.md` 第 4 節） |

### 第 7 週（unit-06c 下、unit-07 第 1 堂）

**`unit-06c` MockMvc 測試**

| 項目 | 內容 |
|---|---|
| 測試對象 | `GET /api/members/search` |
| 至少 3 個測試 | ① 有結果回 200 與 JSON 陣列 ② 查無資料回 200 與 `[]`（不是 404） ③ 缺少 `keyword` 回 400 |
| 工具 | `@WebMvcTest` + `MockMvc`（可參考 `examples/unit-06-restful-api` 的 `MemberApiTest`） |

**`unit-07` JdbcTemplate 查詢**

| 項目 | 內容 |
|---|---|
| 方法簽章 | `List<Customer> findByPhoneSuffix(String last4)` |
| SQL | `SELECT * FROM customer WHERE phone LIKE CONCAT('%', ?)`，用 `JdbcTemplate` + `RowMapper<Customer>` |
| 輸入驗證 | `last4` 長度必須剛好 4 碼，否則拋 `IllegalArgumentException("必須輸入電話後四碼")` |

**`unit-07` 改用 Spring Data JPA `@Query`**（跟上面同一個查詢需求，比較兩種寫法）：

```java
@Query("SELECT c FROM Customer c WHERE c.phone LIKE CONCAT('%', :last4)")
List<Customer> findByPhoneSuffix(@Param("last4") String last4);
```

### 第 8 週（unit-08、unit-09）

**`unit-08` 轉帳失敗注入點**

| 項目 | 內容 |
|---|---|
| 修改位置 | `TransferService.transfer(...)` |
| 注入規則 | 扣款（`from.balance -= amount`）**之後**、入帳（`to.balance += amount`）**之前**，若 `simulateFailure == true`，拋出 `RuntimeException("模擬轉帳中途失敗")` |
| 驗收標準 | 兩個帳戶的 `balance` 都要跟轉帳前一致（代表整筆回滾），畫面顯示「轉帳失敗，已回滾」而不是只顯示例外堆疊 |

**`unit-09` AOP 切面**

| 項目 | 內容 |
|---|---|
| Pointcut | `execution(* com.juitlearn.example.unit09.service..*(..))` |
| Advice 類型 | `@Around` |
| Log 格式 | `"[AOP] {方法名稱} 執行耗時 {毫秒} ms"` |

> 原本第 9 週的 `unit-10` Spring Batch `ItemProcessor` 練習，隨 Spring Batch 改為補充教材，列為**選做**：
>
> **`unit-10` Batch `ItemProcessor`**
> 
> | 項目 | 內容 |
> |---|---|
> | 介面 | `ItemProcessor<MemberRecord, MemberRecord>` |
> | 轉換規則 | 輸入的 `name` 欄位轉為大寫，其餘欄位原樣輸出 |
> | 串接位置 | 既有 Step 設定裡的 `.processor(...)` |

### 第 9 週（unit-08b ×2 堂）—— 登入與角色授權

| 項目 | 內容 |
|---|---|
| 註冊／登入 | `POST /api/auth/register`、`POST /api/auth/login`；密碼用 BCrypt 儲存；登入成功回傳 JWT |
| 受保護 API | 沒帶 token 呼叫 `/api/members/**` 回 **401** |
| 角色授權 | `DELETE /api/members/{id}` 只有 `ADMIN` 可用；`USER` 呼叫回 **403** |
| 機密管理 | JWT secret 放環境變數，不寫死在程式碼 |
| 測試 | 用 MockMvc 驗證：登入成功、密碼錯誤 401、無 token 401、USER 刪除 403、ADMIN 刪除成功 |
| Swagger | 在 `/swagger-ui.html` 能帶入 Bearer token 後 Try it out |

> 本單元的範例程式（`examples/unit-06c-testing`、`examples/unit-08b-security-jwt`）尚在製作中；在範例完成前，請以講義 `docs/unit-06c-testing`、`docs/unit-08b-security-jwt` 的步驟，在 `unit-06-restful-api` 上自行延伸。

## 設計原則

- **每一週的練習都是「延伸」，不是「重做」**：盡量延續上一個練習留下的程式碼／資料結構往下加功能，讓學員體會真實專案「逐步長出來」的感覺，而不是每週都從零開始的獨立小作業。
- **練習範圍控制在 6 小時的課堂之外、不超過 2～3 小時**：假設學員下課後還要花一些時間自己動手做，練習刻意設計成「改一兩個檔案、加一兩支方法／端點」的規模，不是另一個完整專案。
- **對齊 `examples/README.md` 的規範**：練習如果涉及新增 Entity／DTO／Service／Controller，一樣要遵守既有的 Javadoc／JSDoc 註解規則、Lombok（`unit-03b` 之後）、Swagger（`unit-06b` 之後）等規則，當作在正式專案裡養成習慣。
- **第 14～16 週對應期末專題**：這三週的「實務練習」就是期末專題本身的里程碑（個人完成，規格見 `capstone-project/docs/spec.md`），不是另外的小練習——練習與專題進度合一，避免學員分心做兩套不相關的東西。
- **每個練習都要有測試**：從第 6 週起，練習做完要能用 `mvn test`／`npm test` 驗證；測試怎麼跑、怎麼確認測試有效，請看各範例的 `TESTING.md`。
