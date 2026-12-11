# Unit 17b：迷你商店前端（期末專題前端怎麼做）

> 範例：[`examples/unit-17b-shop-frontend`](../../examples/unit-17b-shop-frontend)　｜　測試：[TESTING.md](../../examples/unit-17b-shop-frontend/TESTING.md)　｜　規格：[期末專題規格](../../capstone-project/docs/spec.md)

## 學習目標

1. 把規格的頁面清單與 API 清單，拆成「路由 → 頁面 → 元件／Context → API 層」。
2. 在前端正確處理 JWT：登入存 token、請求自動帶 token、401 自動登出、路由守衛。
3. 用 Context + `useReducer` 管理購物車，並把「邏輯」放進可單元測試的純函式。
4. 用「假後端（axios adapter）」讓前端能獨立開發與測試。

## 0. 先看成品：主畫面

![主畫面標註](../../examples/unit-17b-shop-frontend/docs/images/00-home-annotated.png)

編號對應的區塊、功能與程式位置，見[範例 README 的「主畫面說明」](../../examples/unit-17b-shop-frontend/README.md#主畫面說明商品列表-)。其他頁面截圖也在該 README 的「畫面一覽」。

## 1. 從規格到畫面

```mermaid
flowchart TD
    S["規格 §5 頁面清單"] --> R["路由表 App.jsx"]
    R --> P["pages/：一頁一個元件"]
    P --> C["components/：重複使用的小元件"]
    P --> X["context/：跨頁共用狀態（登入、購物車）"]
    P --> A["api/shopApi.js：對應規格 §4 的 10 支 API"]
```

## 2. 路由與權限

```mermaid
flowchart LR
    V["訪客"] --> Pub["/ 、/products/:id 、/cart 、/login 、/register"]
    U["USER"] --> Pub
    U --> O["/orders"]
    AD["ADMIN"] --> Pub
    AD --> O
    AD --> Adm["/admin/products"]
```

`RequireAuth` 只負責「導向登入」與「顯示 403」，**不是安全機制**：任何人都能改前端程式碼，所以後端一定要再驗證一次。

## 3. 三個重點觀念

- **axios 攔截器**：請求攔截器統一加 `Authorization`；回應攔截器統一處理 401。頁面程式碼不再重複寫。
- **Context 分工**：`AuthContext` 管「我是誰」；`CartContext` 管「我要買什麼」。購物車 reducer 是純函式，所以不用渲染畫面就能測。
- **載入/錯誤狀態**：`useAsync` 一次處理 `loading / error / data`，每一頁都顯示一致的載入與錯誤提示。

## 4. 結帳與庫存不足

結帳是一次 `POST /api/orders`，後端用單一 Transaction 完成建單與扣庫存。前端只要做到：

1. 失敗（409）時顯示後端的 `message`，**不要清空購物車**。
2. 成功才清空購物車並導向訂單頁。

## 5. 自己動手

見範例 README 的「練習（延伸）」；完成後執行 `npm test`，並為你新增的功能補測試（期末專題要求至少 3 個前端測試）。

## 6. 補充：前面單元沒教、但這個專案會用到的技巧

下面每一項都先講「為什麼需要」、再給最小範例、最後指出在本專案的哪個檔案。建議先讀完再開範例程式碼。

### 6.1 `useCallback`：讓函式在重新渲染時保持同一個參考（unit-14 延伸）

**問題**：`useAsync(fn)` 的 `useEffect` 把 `fn` 放在相依陣列。元件每次渲染都會產生「新的」函式物件，React 就以為 `fn` 變了，又重新呼叫 API，形成**無限迴圈**。

```jsx
// ❌ 每次渲染都是新函式 → useEffect 一直重跑
const { data } = useAsync(() => shopApi.listProducts({ keyword, page }));

// ✅ 只有 keyword 或 page 改變才產生新函式
const load = useCallback(() => shopApi.listProducts({ keyword, page }), [keyword, page]);
const { data } = useAsync(load);
```

`useMemo` 是同一個概念，只是它快取的是「計算結果」而不是函式。本專案 `AuthContext`、`CartContext` 用 `useMemo` 包住 Provider 的 `value`，避免每次渲染都換新物件、讓所有使用 Context 的元件跟著重繪（呼應 unit-16 常見問題）。

位置：`pages/ProductListPage.jsx`、`context/AuthContext.jsx`。

### 6.2 `useReducer` 寫成「純函式」才好測（unit-16 延伸）

reducer 是 `(舊狀態, 動作) => 新狀態` 的純函式，不依賴 React，所以測試不需要渲染畫面：

```js
expect(cartReducer([], { type: 'add', product })).toHaveLength(1);
```

位置：`context/CartContext.jsx`、`cart.test.js`。

### 6.3 `NavLink`、`Navigate` 與 `location.state`（unit-15 延伸）

- `NavLink`：跟 `Link` 一樣，但「目前所在頁面」會自動加上 `active` class，用來做導覽列的選取樣式。
- `<Navigate to="/login" state={{ from: '/cart' }} />`：導向時可以夾帶一包資料。登入頁用 `useLocation().state.from` 讀出來，登入成功後 `navigate(from)` 就能**回到使用者原本要去的頁面**。

```mermaid
sequenceDiagram
    participant U as 使用者
    participant G as RequireAuth
    participant L as LoginPage
    U->>G: 開 /orders（未登入）
    G->>L: Navigate to /login，state.from = "/orders"
    U->>L: 登入成功
    L->>U: navigate(state.from) → 回到 /orders
```

位置：`components/RequireAuth.jsx`、`pages/LoginPage.jsx`、`components/Navbar.jsx`。

### 6.4 axios 攔截器（unit-17 延伸）

unit-17 教的是「用一個 apiClient 統一 Base URL」。攔截器（interceptor）再往前一步：**每一次請求/回應都會先經過它**，所以共通邏輯只寫一次。

```mermaid
flowchart LR
    C["頁面呼叫 shopApi.xxx()"] --> RI["請求攔截器<br/>加上 Authorization: Bearer token"]
    RI --> S["後端"]
    S --> RS["回應攔截器<br/>401 → 清 token 並通知登出"]
    RS --> C
```

```js
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('shop.token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
http.interceptors.response.use(
  (res) => res,
  (error) => { if (error.response?.status === 401) { /* 清 token、登出 */ } return Promise.reject(error); }
);
```

注意兩個細節：登入失敗本身也是 401，不能觸發「登出」流程；攔截器只負責「附上與清掉 token」，**是否有權限仍由後端決定**。位置：`api/http.js`。

### 6.5 假後端：自訂 axios adapter（前端獨立開發與測試）

axios 真正送出請求的那一層叫 **adapter**。把它換成自己寫的函式，就能在「完全不連網路」的情況下，讓前端拿到符合規格的回應（包含 401/403/404/409）。

| | 真後端 | 本專案的假後端 |
|---|---|---|
| 切換方式 | `.env` 設 `VITE_USE_MOCK=false` | 預設（`VITE_USE_MOCK=true`） |
| 資料存哪 | MySQL | 瀏覽器記憶體（重新整理就重置） |
| 用途 | 期末專題實際運作 | 教學、前端獨立開發、自動化測試 |

好處：後端還沒做完，前端也能先做；測試穩定又快。注意假後端只模擬「規格」，不能取代真後端的整合測試。位置：`api/mockAdapter.js`。

### 6.6 Vite 開發代理 `server.proxy`（unit-17 CORS 的另一種解法）

unit-17 的解法是「後端開放 CORS」。另一種常見作法是讓**瀏覽器只跟 Vite 說話**，由 Vite 把 `/api` 轉給後端；瀏覽器看到的是同一個來源，就不會有 CORS 問題：

```js
// vite.config.js
server: { proxy: { '/api': 'http://localhost:8080' } }
```

正式部署時由 Nginx 做同樣的事（見 unit-18 容器化）。位置：`vite.config.js`。

### 6.7 `userEvent` 與 `fireEvent`（測試）

| | `fireEvent` | `userEvent`（本專案使用） |
|---|---|---|
| 做法 | 直接丟一個事件 | 模擬真人：逐字輸入、點擊前先 hover/focus |
| 適合 | 簡單事件 | 表單輸入、完整操作流程 |

`userEvent` 的操作都是非同步的，要 `await`：

```jsx
const user = userEvent.setup();
await user.type(screen.getByLabelText('Email'), 'user@demo.com');
await user.click(screen.getByRole('button', { name: '登入' }));
```

另外，畫面是非同步更新時，用 `await screen.findBy...`（會等到出現為止），不要用 `getBy...`。

### 6.8 CSS 變數與 Grid（版面）

課程沒有獨立的 CSS 章節，這裡只用到兩個最實用的技巧：

```css
:root { --accent: #f4511e; --radius: 16px; }       /* 顏色、圓角集中定義，改主題只改這裡 */
.btn  { background: var(--accent); border-radius: var(--radius); }

/* 商品格線：每欄至少 240px，放不下就自動換行，不需要媒體查詢 */
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 1.25rem; }
```

位置：`src/index.css`。

### 本章對照表

| 技巧 | 補強的單元 | 檔案 |
|---|---|---|
| `useCallback` / `useMemo` | unit-14 | `ProductListPage.jsx`、`AuthContext.jsx` |
| reducer 純函式測試 | unit-16 | `CartContext.jsx`、`cart.test.js` |
| `NavLink` / `Navigate` / `location.state` | unit-15 | `RequireAuth.jsx`、`LoginPage.jsx` |
| axios 攔截器 | unit-17 | `api/http.js` |
| 自訂 adapter 假後端 | unit-17 | `api/mockAdapter.js` |
| Vite proxy | unit-17 | `vite.config.js` |
| `userEvent`、`findBy` | unit-12~16 測試 | `shop.test.jsx` |
| CSS 變數、Grid | （無） | `index.css` |
