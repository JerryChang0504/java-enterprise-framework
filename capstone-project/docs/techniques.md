# 專題技巧補充：課程章節沒教、期末專題會用到

> 這份文件收集「期末專題參考實作」（[`../backend`](../backend)、[`../frontend`](../frontend)）用到、但各單元講義沒有展開的技巧。每一節標明對應的單元，學到該單元後再回來看；範例程式碼都在本資料夾的 `backend/`、`frontend/`，**課程章節本身不含專題程式碼**。

## 後端：Spring Boot 設定（對應 unit-02）

### 期末專題會用到的 Boot 設定技巧


- **用 profile 切換資料庫**：`application.properties` 放預設（MySQL），`application-h2.properties` 只覆蓋要改的幾個設定；啟動時 `-Dspring-boot.run.profiles=h2` 或測試類別加 `@ActiveProfiles("h2")` 就會疊上去。
- **帳密與 secret 一律走環境變數**：`spring.datasource.password=${DB_PASSWORD:root}`——冒號後面是「沒設環境變數時的預設值」，只給本機練習，正式環境一定要覆蓋，也不要把真實密碼 commit 進 repo。
- **啟動時自動執行 SQL**：`spring.sql.init.mode=always` 會在啟動時執行 `schema.sql`（建表）與 `data.sql`（種子資料）；搭配 `spring.jpa.hibernate.ddl-auto=validate` 讓 Hibernate 只「檢查 Entity 與資料表是否一致」，不自動建表，避免悄悄改到資料庫。`spring.sql.init.encoding=UTF-8` 可避免中文亂碼。
- **`CommandLineRunner`**：實作它的 Bean 會在應用啟動完成後執行一次，適合建立示範資料（例如需要 BCrypt 雜湊、無法寫死在 SQL 的帳號）。
- **Log 輸出到檔案與格式**：`logging.file.name=logs/app.log` 同時寫檔；`logging.pattern.level=%5p [%X{traceId:-}]` 讓每行帶「追蹤碼」。完整說明見 [unit-06 的錯誤處理與 log 補充](../../docs/unit-06-restful-api/README.md) 與 [Logger 補充講義](../../docs/supplementary/logger/README.md)。

## 後端：統一錯誤處理與 log（對應 unit-06）

### 統一錯誤處理、500 兜底與 log（可追查）


前端能顯示正確的錯誤畫面、維運能查到原因，靠的是後端「錯誤格式統一」＋「每個錯誤都留下紀錄」。

```mermaid
flowchart TD
    R["請求進來"] --> F["TraceLogFilter<br/>產生追蹤碼 traceId → MDC、回應標頭 X-Trace-Id"]
    F --> C["Controller / Service"]
    C -- 業務例外 --> H1["@ExceptionHandler<br/>404 / 409 / 403 / 400<br/>log.warn（一行）"]
    C -- 非預期例外 --> H2["@ExceptionHandler(Exception)<br/>500 + traceId<br/>log.error（完整堆疊）"]
    H1 --> J["回應 { code, message }"]
    H2 --> J
    J --> L["TraceLogFilter 記一行<br/>方法 路徑 狀態碼 耗時"]
```

三個重點：

1. **有預期的錯誤用自訂例外 + 對應狀態碼**：`NotFoundException`→404、`StockNotEnoughException`→409，訊息是給使用者看的。
2. **沒預期的錯誤要有「最後一道防線」**：`@ExceptionHandler(Exception.class)` 回 500，**訊息只寫「系統發生錯誤」與追蹤碼，絕不回傳例外訊息或堆疊**（會洩漏內部資訊）；完整堆疊寫進 log。注意不要吞掉安全例外（`AccessDeniedException` 要交還 Spring Security 回 403），也不要把 Spring 本來就有狀態碼的例外（404 找不到路徑）誤報成 500。
3. **追蹤碼（traceId）串起前後端**：使用者畫面看到「追蹤碼 a1b2c3d4」，維運人員在 `logs/app.log` 搜尋 `a1b2c3d4`，就能找到那一次請求的所有 log 與堆疊。實作用 SLF4J 的 **MDC**（每個執行緒一份的「log 附加欄位」），log 格式 `%X{traceId}` 取出。

**log 層級怎麼選**：`INFO` 正常流程（存取紀錄）、`WARN` 使用者造成或可預期的問題（4xx）、`ERROR` 系統問題（5xx，要有人處理）。**不要把密碼、token、完整請求內容寫進 log。**

查 log 的方式：

```bash
tail -f logs/app.log                 # 即時看
grep "a1b2c3d4" logs/app.log          # 用追蹤碼查一次請求
grep " ERROR " logs/app.log           # 只看錯誤
```

## 後端：測試錯誤處理與 log（對應 unit-06c）

### 測試「錯誤處理」與 log、用 H2 取代 MySQL


- **整合測試用 H2、正式用 MySQL**：測試類別加 `@ActiveProfiles("h2")`，不需要安裝資料庫就能跑完整的 `@SpringBootTest`。代價是 H2 與 MySQL 語法仍有細微差異，所以 CI 另外會用真的 MySQL 啟動一次。
- **測試專用的 Controller**：在 `src/test/java` 放一個只給測試用的 `@RestController`，故意丟出例外，驗證「非預期錯誤 → 500＋追蹤碼、且不洩漏內部訊息」。這種「故意製造失敗」的測試就是在驗證錯誤處理本身。
- **用 `OutputCaptureExtension` 驗證 log**：測試方法加上 `CapturedOutput output` 參數，就能斷言 log 裡有 `ERROR`、例外類別與追蹤碼：`assertThat(output.getAll()).contains("[" + traceId + "]")`。
- **測試彼此獨立**：整合測試共用同一個資料庫，要讓各測試使用不同的商品／Email，或在測試前重建資料，避免「單獨跑會過、全部一起跑會失敗」。

## 後端：JPA 關聯（對應 unit-07）

### JPA 關聯與 cascade（訂單與明細）


一張訂單有很多筆明細：「多」的那一邊（`OrderItem`）用 `@ManyToOne` 持有外鍵，「一」的那一邊（`ShopOrder`）用 `@OneToMany(mappedBy = "order")` 反向對應。

```java
@OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
private List<OrderItem> items = new ArrayList<>();
```

- **`mappedBy`**：表示外鍵欄位在對方（`OrderItem.order`）那邊，這一邊只是「反向導覽」，不會多一個欄位。
- **`cascade = ALL`**：對訂單做存檔／刪除，會連同明細一起處理。所以結帳只要 `orders.save(order)`，不用逐筆存明細。
- **關聯一定要「兩邊都設」**：把明細加進 `order.getItems()` 之前，要先 `item.setOrder(order)`，否則外鍵是 null。
- **`LAZY` 與 `EAGER`**：`LAZY` 用到才查（要在 Transaction 內，否則 LazyInitializationException）；`EAGER` 一次載入。範例的明細用 EAGER 是為了回傳訂單時不用再開 Transaction，資料量大時要改用 fetch join。
- **外鍵與刪表順序**：建表腳本要先建被參考的表，刪表則相反（先刪明細、再刪訂單）。

## 後端：安全細節（對應 unit-08b）

### 商店專題的兩個安全細節


- **登入者身分只信 token，不信前端傳來的資料**：JWT 的 subject 放會員 id；Controller 參數直接宣告 `Authentication auth`，用 `auth.getName()` 取得。結帳請求裡**不收 `userId` 欄位**——否則任何人都能幫別人下單。
- **「別人的資源」回 403、「不存在」回 404**：查訂單時先判斷訂單是否存在（404），再比對擁有者（403）。授權規則分兩層：`SecurityConfig` 管「哪些路徑要什麼角色」（`/api/admin/**` 只有 ADMIN），Service 管「這筆資料是不是你的」。

## 前端：userEvent 測試（對應 unit-13）

### 測試表單操作用 `userEvent`


前面的測試用 `fireEvent` 直接丟一個事件；`@testing-library/user-event` 會模擬「真人」的操作（逐字輸入、點擊前先聚焦），更接近實際行為。它的操作都是非同步的，要 `await`：

```jsx
const user = userEvent.setup();
await user.type(screen.getByLabelText('Email'), 'user@demo.com');
await user.click(screen.getByRole('button', { name: '登入' }));
expect(await screen.findByRole('alert')).toHaveTextContent('Email 或密碼錯誤');
```

畫面是**非同步更新**（等 API 回來）時，用 `await screen.findBy...`（會等到元素出現）；`getBy...` 是立刻找、找不到就失敗；`queryBy...` 找不到回傳 null，用來斷言「不存在」。

## 前端：useCallback / useReducer（對應 unit-14）

### `useCallback`／`useMemo` 與 `useReducer`


**問題**：自訂 Hook 如 `useAsync(fn)` 把 `fn` 放進 `useEffect` 的相依陣列。元件每次渲染都會產生「新的」函式物件，React 以為相依變了，又重新呼叫 API → 無限迴圈。

```jsx
// ❌ 每次渲染都是新函式 → useEffect 一直重跑
const { data } = useAsync(() => api.list({ keyword, page }));
// ✅ 只有 keyword 或 page 改變才產生新函式
const load = useCallback(() => api.list({ keyword, page }), [keyword, page]);
const { data } = useAsync(load);
```

- `useCallback(fn, deps)`：快取「函式」；`useMemo(() => 值, deps)`：快取「計算結果」。常見用途是 Context 的 `value`：用 `useMemo` 包起來，避免每次渲染都換新物件、讓所有使用 Context 的元件跟著重繪。
- **別濫用**：沒有效能或無限迴圈問題時不需要，過度使用只會讓程式更難讀。
- **`useReducer`**：狀態有多種「動作」且彼此相關（購物車的加入／改數量／移除／清空）時，用 `(舊狀態, 動作) => 新狀態` 的**純函式** reducer 集中邏輯；因為不依賴 React，測試不用渲染畫面：`expect(cartReducer([], { type: 'add', product })).toHaveLength(1)`。

## 前端：NavLink 與導向 state（對應 unit-15）

### `NavLink`、導向時夾帶 `state`、登入後回原頁面


- **`NavLink`**：跟 `Link` 一樣，但「目前所在頁面」會自動加上 `active` class，用來做導覽列選取樣式。
- **導向時夾帶資料**：`<Navigate to="/login" replace state={{ from: location.pathname }} />`；登入頁用 `useLocation().state?.from` 讀出，登入成功後 `navigate(from || '/', { replace: true })`，使用者就會**回到原本要去的頁面**（例如從購物車按「登入後結帳」，登入完回購物車）。
- **路由守衛不是安全機制**：`RequireAuth` 只改善使用者體驗，任何人都能改前端程式碼，授權一定要由後端驗證。
- **角色權限頁**：守衛可再加一個 `admin` 屬性，非管理員顯示「403 沒有權限」而不是導去登入。

```mermaid
sequenceDiagram
    participant U as 使用者
    participant G as RequireAuth
    participant L as LoginPage
    U->>G: 開 /orders（未登入）
    G->>L: Navigate /login，state.from = "/orders"
    U->>L: 登入成功
    L->>U: navigate(state.from) → 回到 /orders
```

## 前端：攔截器、假後端、代理與錯誤畫面（對應 unit-17）

### 攔截器、假後端、代理與錯誤畫面


#### 1. axios 攔截器（interceptor）

每次請求／回應都先經過它，共通邏輯只寫一次：請求攔截器自動加 `Authorization: Bearer token`；回應攔截器遇到 401（token 過期）就清掉 token 並通知登出。登入失敗本身也是 401，要排除，否則會誤觸登出。

```js
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('shop.token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
```

#### 2. 錯誤畫面：使用者看到什麼

| 狀況 | 使用者看到 | 怎麼做到 |
|---|---|---|
| 後端沒開／網路斷 | 「無法連線到伺服器…」 | axios 沒有 `response` → `errorMessage()` 判斷 |
| 4xx（密碼錯、庫存不足、404） | 後端的 `message`，顯示在該頁的紅色提示 | 讀 `{ code, message }` |
| 5xx（後端非預期錯誤） | 「系統發生錯誤，請稍後再試（追蹤碼 xxxx）」 | 後端回傳 `traceId`，不洩漏內部細節 |
| 401（token 過期） | 自動登出並導向登入頁 | 回應攔截器 |
| 渲染時丟例外（程式 bug） | 整頁備援畫面與「重新整理」 | `ErrorBoundary`（只能用 class 元件寫） |

重點：**API 失敗**用 `try/catch`（或 `useAsync` 的 `error`）顯示在頁面上；**渲染錯誤**才由 `ErrorBoundary` 接。兩者互補，缺一不可。使用者把追蹤碼回報給你，你就能到後端 log 查（見 [unit-06 的補充](../../docs/unit-06-restful-api/README.md)）。

#### 3. 假後端與一鍵切換

把 axios 真正送出請求的那一層（adapter）換成自己寫的函式，前端就能在不連網路時拿到符合規格的回應（含 401/403/404/409/500）。用 Vite 的 `--mode` 載入不同 `.env` 檔：`npm run dev`（`.env.mock`，`VITE_USE_MOCK=true`）用假後端；`npm run dev:api`（`.env.api`，`VITE_USE_MOCK=false`）連真後端。假後端能用 `localStorage.setItem('mock.fail', '500')` 模擬故障，練習錯誤畫面。

#### 4. Vite 開發代理（CORS 的另一種解法）

```js
// vite.config.js
server: { proxy: { '/api': 'http://localhost:8080' } }
```

瀏覽器只跟 Vite 說話，由 Vite 把 `/api` 轉給後端，看起來同一個來源，就沒有 CORS 問題；正式部署時由 Nginx 做同樣的事（見 unit-18）。

