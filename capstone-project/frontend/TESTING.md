# 期末專題 迷你商店前端：測試流程說明

> 對應範例：[`capstone-project/frontend`](README.md)　｜　對應講義：[講義](../docs/frontend.md)

## 1. 這份測試在驗證什麼

驗證購物車邏輯、JWT 工具、登入與路由守衛、結帳流程（含庫存不足 409）、後台權限。共 **54 個測試**（4 個檔案）。

### 測試範圍圖

```mermaid
flowchart LR
    A["Vitest"]:::tool
    B["React Testing Library + user-event"]:::tool
    C["App / 11 個頁面 / Auth+Cart Context / axios 攔截器"]:::real
    D["mockAdapter（假後端，取代網路）"]:::fake
    A --> B --> C --> D
    classDef tool fill:#dbeafe,stroke:#2563eb,color:#111
    classDef real fill:#dcfce7,stroke:#16a34a,color:#111
    classDef fake fill:#fef9c3,stroke:#ca8a04,color:#111
```

圖例：🟦 測試工具　🟩 真的被執行的程式　🟨 被假物件取代的部分。

**不需要啟動後端、不需要瀏覽器。** 測試只換掉「網路那一層」（axios adapter），其餘（路由、Context、攔截器、頁面）都是真的在跑，所以接近端到端。

| 檔案 | 測試數 | 內容 |
|---|---|---|
| `src/cart.test.js` | 5 | 購物車 reducer：加入、重複加入不超庫存、數量邊界、移除/清空、總計 |
| `src/jwt.test.js` | 3 | JWT 解碼、過期判斷、亂字串不丟例外 |
| `src/errors.test.jsx` | 9 | 錯誤轉訊息（斷線/5xx 追蹤碼/4xx）、斷線與 500 的頁面提示、ErrorBoundary 備援畫面、頁尾版本資訊 |
| `src/shop.test.jsx` | 31 | 列表/搜尋/售完/404、登入驗證與失敗、導向、USER 403、ADMIN、結帳完整流程、庫存不足、後台下架、商品分類（首頁依分類篩選、一商品多標籤、後台複選與編輯標籤）、後台分類管理（新增、重名錯誤、改名、二次確認刪除）、忘記密碼（統一提示、重設流程、舊密碼失效、前端驗證、無效 token）|

## 2. 測試流程

```mermaid
flowchart TD
    A["確認 Node.js 20+"] --> B["進入範例資料夾"]
    B --> C["npm install（第一次）"]
    C --> D["npm test"]
    D --> E{"全部通過？"}
    E -- 是 --> F["看到 24 passed"]
    F --> G["選做：故意弄壞程式，確認測試變紅"]
    E -- 否 --> H["讀失敗的測試名稱與訊息"]
    H --> I["對照第 6 節排查"]
    I --> J["只重跑失敗的測試"]
    J --> D
```

## 3. 逐步操作

**步驟 1**　進入資料夾並安裝：

```bash
cd capstone-project/frontend
npm install
```

**步驟 2**　執行全部測試：

```bash
npm test
```

**步驟 3**　預期結果：

```text
 ✓ src/jwt.test.js (3 tests)
 ✓ src/cart.test.js (5 tests)
 ✓ src/errors.test.jsx (9 tests)
 ✓ src/shop.test.jsx (16 tests)
 Test Files  4 passed (4)
      Tests  33 passed (33)
```

只跑某一個檔案或某個測試：

```bash
npx vitest run src/cart.test.js
npx vitest run -t "庫存不足"
```

## 4. 「庫存不足」案例的時序（最值得看的一個）

```mermaid
sequenceDiagram
    participant T as 測試
    participant UI as 購物車頁
    participant M as mockAdapter
    T->>UI: 登入並把「保溫杯」(庫存 3) 加入購物車
    T->>M: 另一位買家先下單買走 3 個（庫存變 0）
    T->>UI: 按「結帳」
    UI->>M: POST /api/orders
    M-->>UI: 409 STOCK_NOT_ENOUGH
    UI-->>T: 顯示「庫存不足」，購物車徽章仍為 1
    T->>M: GET /api/orders
    M-->>T: 只有「別人」那一筆（我們的訂單沒有被建立）
```

## 5. 選做：故意弄壞一行（突變驗證）

| 弄壞什麼 | 檔案 | 預期失敗的測試 |
|---|---|---|
| 把 `Math.min(i.quantity + 1, i.stock)` 的 `Math.min` 拿掉 | `src/context/CartContext.jsx` | 「重複加入同商品…不超過庫存」 |
| 把 `if (!user) return <Navigate …/>` 整行註解掉 | `src/components/RequireAuth.jsx` | 「未登入進 /orders 會被導向登入頁」 |
| 把 `errorMessage` 裡 `if (!res) return …` 那行拿掉 | `src/api/http.js` | 「連不到伺服器」相關測試 |
| 把請求攔截器的 `config.headers.Authorization = …` 註解掉 | `src/api/http.js` | 結帳、訂單、後台相關測試（401） |

改完執行 `npm test` 應該變紅；還原後再跑一次應回到綠色。

## 6. 常見問題排查

| 現象 | 可能原因 | 處理 |
|---|---|---|
| `Cannot find module` | 沒執行 `npm install` | 先安裝 |
| 測試逾時（Unable to find element） | 機器很慢，假後端有 120ms 延遲 | 重跑；或調大 `findBy*` 的 `timeout` |
| 出現 React Router Future Flag Warning | React Router v6 對 v7 的提示 | 只是警告，不影響結果 |
| 測試互相影響 | 沒重設假資料庫 | 確認 `beforeEach(resetMockDb)` 與 `setupTests.js` 的清理 |

## 7. 手動驗證（瀏覽器）

1. `npm run dev`，開 http://localhost:5173 。
2. 未登入把商品加入購物車 → 按「登入後結帳」→ 用 `user@demo.com / user1234` 登入 → 會回到購物車 → 結帳 → 看到「下單成功」。
3. 把「不鏽鋼保溫杯」（庫存 3）數量設 3 結帳成功後，再試一次同商品 → 看到「庫存不足」。
4. 登出後以 `admin@demo.com / admin1234` 登入 → 導覽列出現「後台」→ 下架一項商品 → 回首頁確認該商品消失。
5. 用 `user@demo.com` 登入後直接在網址列輸入 `/admin/products` → 看到 403。

### 錯誤畫面的手動驗證

在 `npm run dev`（假後端）開啟頁面，於瀏覽器 Console 執行 `localStorage.setItem('mock.fail','500')` 後重新整理：商品列表應顯示「系統發生錯誤，請稍後再試（追蹤碼 a1b2c3d4）」；改成 `'network'` 應顯示「無法連線到伺服器…」；`localStorage.removeItem('mock.fail')` 恢復。

## 8. 手動驗證：連真後端（選做）

1. 終端機 A：`cd capstone-project/backend && docker compose up -d && mvn spring-boot:run`（沒有 Docker 可改用 `-Dspring-boot.run.profiles=h2`）。
2. 終端機 B：`cd capstone-project/frontend && npm run dev:api`。
3. 重複第 7 節的步驟；差別：資料存在 MySQL，重新整理前端不會重置，重啟後端才會重置。
4. 讓後端出錯：停掉後端後重新整理頁面，應看到「無法連線到伺服器」；後端 500 時畫面的追蹤碼，可到 `capstone-backend/logs/app.log` 搜尋。
5. 在瀏覽器開發者工具 Network 看 `/api/auth/login` 的回應，確認有 `token`；之後的請求標頭都有 `Authorization: Bearer …`。

自動化測試（`npm test`）一律使用假後端，不受這個切換影響。
