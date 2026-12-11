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

## 2. 路由與權限（三種身分的差異見範例 README「登入與權限」）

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

## 6. 前面單元沒教到、這個專案會用到的技巧（已補進各章）

這些內容已直接寫進對應章節，上課照章節順序讀即可：

| 技巧 | 補在哪一章 | 本專案檔案 |
|---|---|---|
| `useCallback`／`useMemo`、`useReducer` 純函式 | [unit-14](../unit-14-react-hooks/README.md) | `ProductListPage.jsx`、`CartContext.jsx` |
| `NavLink`、導向夾帶 `state`、登入後回原頁 | [unit-15](../unit-15-react-router/README.md) | `RequireAuth.jsx`、`LoginPage.jsx` |
| axios 攔截器、錯誤畫面、假後端切換、Vite 代理 | [unit-17](../unit-17-react-api-integration/README.md) | `api/http.js`、`ErrorBoundary.jsx` |
| `userEvent`、`findBy` | [unit-13](../unit-13-react-state-events/README.md) | `*.test.jsx` |
| CSS 變數與 Grid（課程無 CSS 章節） | 見下 | `index.css` |

### Bootstrap 5 與主題覆寫

範例用 Bootstrap 的元件與格線，不自己從零寫版面：

```jsx
import 'bootstrap/dist/css/bootstrap.min.css';   // main.jsx，先於 index.css 引入
<div className="row row-cols-2 row-cols-md-4 g-3">   {/* 響應式格線：手機 2 欄、桌機 4 欄 */}
  <div className="col"><article className="card h-100">…</article></div>
</div>
```

```css
:root { --bs-primary: #1f3d2f; --bs-body-bg: #f2f4ef; }  /* index.css 覆寫 Bootstrap 變數，改主題只改這裡 */
```

導覽列與商品卡片已改用 **React-Bootstrap**（`<Navbar collapseOnSelect>`、`<Card>`、`<Button>`、`<Badge>`），手機收合選單由元件處理。各 UI 套件（React-Bootstrap、MUI、Ant Design、shadcn/ui、Chakra）的比較、官方連結與寫法對照見 [附錄：React UI 套件](../appendix/react-ui-libraries/README.md)。

## 7. 錯誤處理：使用者看到什麼

見 [unit-17 補充的對照表](../unit-17-react-api-integration/README.md)；範例 README 的「錯誤處理」一節有逐項操作方式。
