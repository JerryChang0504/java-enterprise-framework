# 期末專題 迷你商店前端（串接 JWT 後端）

> 對應講義：[docs/frontend.md](../docs/frontend.md)　｜　測試流程：[TESTING.md](TESTING.md)

## 這個範例示範什麼

把 unit-17（串接 API）升級成**期末專題「迷你電商」前端的完整參考實作**，涵蓋 [期末規格](../docs/spec.md) §5 的 7 個頁面與 §4 的 10 支 API：

| 路由 | 頁面 | 規格 | 權限 |
|---|---|---|---|
| `/` | 商品列表（搜尋＋分頁） | F2 | 公開 |
| `/products/:id` | 商品詳情 | F3 | 公開 |
| `/cart` | 購物車＋結帳 | F4、F5 | 結帳需登入 |
| `/login`、`/register` | 登入、註冊 | F1 | 公開 |
| `/forgot-password`、`/reset-password?token=…` | 忘記密碼（申請重設連結、用連結設定新密碼） | 規格外加項 | 公開 |
| `/orders` | 我的訂單 | F6 | USER |
| `/admin/products` | 後台商品管理 | F7 | ADMIN |
| `/admin/orders` | 後台全部訂單（訂單數、累計金額、下單會員） | 規格外加項 | ADMIN |
| `/admin/categories` | 後台分類管理（新增、改名、刪除；商品可複選多個分類） | 規格外加項 | ADMIN |

重點技術：React Router（`RequireAuth` 路由守衛）、`AuthContext`（JWT 登入狀態）、`CartContext`（`useReducer` 購物車）、axios 攔截器（自動帶 `Authorization: Bearer`、401 自動登出）、載入／錯誤狀態統一處理（`useAsync`）。

### 畫面一覽

| 商品列表 | 登入 |
|---|---|
| ![商品列表](docs/images/01-products.png) | ![登入](docs/images/02-login.png) |
| **購物車** | **我的訂單（結帳成功）** |
| ![購物車](docs/images/03-cart.png) | ![訂單](docs/images/04-orders.png) |

後台商品管理（ADMIN）：

![後台](docs/images/05-admin.png)

分類篩選、編輯視窗（前置視窗，商品可複選分類）、分類管理，以及忘記密碼流程：

| 分類篩選 | 編輯商品（Modal） |
|---|---|
| ![分類篩選](docs/images/10-category-filter.png) | ![編輯視窗](docs/images/06-admin-edit-modal.png) |
| **分類管理** | **忘記密碼** |
| ![分類管理](docs/images/07-admin-categories.png) | ![忘記密碼](docs/images/08-forgot-password.png) |
| **重設密碼（用連結）** | |
| ![重設密碼](docs/images/09-reset-password.png) | |

## 主畫面說明（商品列表 `/`）

下圖是登入前的首頁，紅色編號對應下表。表中的「程式位置」可以直接打開對照。

![主畫面標註](docs/images/00-home-annotated.png)

| 編號 | 區塊 | 做什麼 | 程式位置 |
|---|---|---|---|
| 1 | 商標 | 點擊回首頁 | `components/Navbar.jsx` |
| 2 | 導覽連結 | 「商品」；登入後多出「我的訂單」，管理員再多出「後台」「分類」「全部訂單」；目前頁面有黃色底線 | `Navbar.jsx`（`NavLink`） |
| 3 | 購物車 | 右上角黃色徽章顯示總件數，點擊進入 `/cart` | `Navbar.jsx`、`context/CartContext.jsx` |
| 4 | 登入按鈕 | 未登入顯示「登入」；登入後換成姓名、角色標籤（會員／管理員）與「登出」 | `Navbar.jsx`、`context/AuthContext.jsx` |
| 5 | 首頁橫幅 | 標語與吊牌風格的商品圖 | `pages/ProductListPage.jsx` |
| 6 | 搜尋列 | 輸入關鍵字按「搜尋」，呼叫 `GET /api/products?keyword=` 並回到第 1 頁 | `ProductListPage.jsx` |
| 7 | 購物保障 | 免運、鑑賞期、即時庫存（靜態說明） | `ProductListPage.jsx` |
| 8 | 分類快選 | 分類來自後端 `GET /api/categories`，點選後以 `?category=` 篩選（再點一次取消）；目前選中的是深綠色 | `ProductListPage.jsx` |
| 9 | 商品卡 | 示意圖＋名稱＋分類標籤＋價格＋按鈕，點圖或名稱進 `/products/:id`；庫存 ≤ 5 顯示紅字「僅剩 N 件」，為 0 蓋上「已售完」印章 | `components/ProductCard.jsx`、`utils/productVisual.js` |
| 10 | 價格 | 以 `NT$ 1,234` 格式顯示 | `utils/jwt.js`（`formatPrice`） |
| 11 | 加入購物車 | 加入後徽章 +1；庫存為 0 時變灰「缺貨」且不可按 | `ProductCard.jsx` |
| 12 | 分頁 | 上一頁／下一頁，到頭或到尾時按鈕停用 | `ProductListPage.jsx` |
| 13 | 版本資訊 | 前端版本與 git commit、後端版本（呼叫 `GET /api/version`） | `components/VersionInfo.jsx` |

> 想自己重新產生這張標註圖：在 `npm run build && npm run preview` 後，用 Playwright 對每個元素畫框即可（圖片只是文件用，不影響程式與測試）。

### 全部畫面一覽

18 個畫面（含錯誤狀態與手機版）縮圖如下：

![全部畫面](docs/images/ui-overview.png)

樣式採用 **Bootstrap 5**；導覽列與商品卡片改用 **React-Bootstrap** 元件示範（`<Navbar>`、`<Card>`、`<Button>`、`<Badge>`，只換寫法、版面不變），其餘頁面仍用 Bootstrap class，兩種寫法可並存。其他套件（MUI、Ant Design、shadcn/ui、Chakra）的比較與官方連結見 [React UI 套件附錄](../../docs/appendix/react-ui-libraries/README.md)。Bootstrap 部分（`npm install bootstrap react-bootstrap`，在 `src/main.jsx` 引入 `bootstrap/dist/css/bootstrap.min.css`）：版面用 `navbar`、`row`/`col`、`card`、`list-group`、`input-group`、`badge`、`alert` 等元件與格線 class。品牌色（鼠尾草灰綠底、深墨綠字、奶泡黃強調色）集中在 `src/index.css`，以覆寫 Bootstrap 的 CSS 變數（`--bs-primary` 等）與少量自訂 class（`.btn-accent`、`.stamp`、`.thumb`）完成；改主題只要改這一處。手機版導覽列用 Bootstrap 的收合選單。

## 這個範例有後端嗎？

這個資料夾只有前端；**後端是另一個專案 [`capstone-project/backend`](../backend)**（Spring Boot + JWT + JPA + MySQL）。前端用一個指令決定要連誰：

| 指令 | 後端 | 資料 | 適合 |
|---|---|---|---|
| `npm run dev`（同 `npm run dev:mock`） | 內建假後端（`src/api/mockAdapter.js`） | 記憶體，重新整理即重置 | 只想看前端、後端還沒好 |
| `npm run dev:api` | 真後端 `http://localhost:8080` | MySQL | 前後端整合 |

```mermaid
flowchart LR
    M["npm run dev<br/>(--mode mock → .env.mock<br/>VITE_USE_MOCK=true)"] --> H["api/http.js"] --> MA["mockAdapter<br/>瀏覽器內假後端"]
    A["npm run dev:api<br/>(--mode api → .env.api<br/>VITE_USE_MOCK=false)"] --> H2["api/http.js"] --> P["Vite 代理 /api"] --> BE["backend 後端 :8080"] --> DB[("MySQL")]
```

### 切換 mock／真後端

```bash
# 模式 A：假後端（預設）
npm run dev

# 模式 B：真後端（另開終端機先啟動後端）
cd ../backend && docker compose up -d && mvn spring-boot:run
cd ../frontend && npm run dev:api
```

切換靠的是環境變數 `VITE_USE_MOCK`，由 Vite 的 `--mode` 決定載入哪個檔案：`.env.mock`（`true`）或 `.env.api`（`false`，另有 `VITE_API_TARGET` 指定後端網址）。後端不在本機 8080 時，建立不進版控的 `.env.api.local` 覆蓋 `VITE_API_TARGET`。`npm run build:api` 則是以真後端模式建置。

## 整體架構

```mermaid
flowchart LR
    subgraph Browser["瀏覽器（React）"]
        P["pages/*<br/>11 個頁面"] --> C["Auth / Cart Context"]
        P --> A["api/shopApi.js<br/>10 支 API"]
        A --> H["api/http.js<br/>axios + 攔截器"]
    end
    H -- "VITE_USE_MOCK=true（預設）" --> M["api/mockAdapter.js<br/>內建假後端"]
    H -- "VITE_USE_MOCK=false" --> B["真後端 /api<br/>（capstone-backend）"]
```

```
src/
├── main.jsx / App.jsx          進入點、路由表
├── index.css                   設計系統（CSS 變數）
├── utils/productVisual.js      商品示意圖（圖示＋漸層）
├── api/
│   ├── http.js                 axios 實例＋請求/回應攔截器（JWT、401）
│   ├── shopApi.js              規格 §4 的 10 支 API
│   └── mockAdapter.js          假後端（含 401/403/404/409、庫存扣減）
├── context/AuthContext.jsx     登入狀態、token 存取、過期處理
├── context/CartContext.jsx     購物車 reducer
├── components/                 Navbar、RequireAuth、ProductCard、ErrorBoundary、VersionInfo、useAsync
├── pages/                      十一個頁面（規格七頁＋後台全部訂單、後台分類、忘記密碼、重設密碼）
└── utils/jwt.js                JWT 解碼（僅供 UI）與金額格式化
```

## 怎麼執行

```bash
cd capstone-project/frontend
npm install
npm run dev          # 假後端（mock），http://localhost:5173
npm run dev:api      # 連真後端（需先啟動 backend，步驟見上方「切換 mock／真後端」）
```

**`npm run dev` 使用內建假後端，不需啟動任何後端**，直接就能操作全部頁面；要連真後端請改用 `npm run dev:api`。示範帳號(mock 與 backend 後端相同)：

| 角色 | Email | 密碼 |
|---|---|---|
| 一般會員 | `user@demo.com` | `user1234` |
| 管理員 | `admin@demo.com` | `admin1234` |

> ⚠️ 規格外的 API：`GET /api/admin/products`（後台看「已下架」商品）、`GET /api/admin/orders`（所有會員訂單）、`/api/categories` 與 `/api/admin/categories`（分類）、`POST /api/auth/forgot-password`、`/reset-password`（忘記密碼，教學版連結印在後端 log）（backend 都已實作）。自己做期末專題後端時請一併補上。

## 登入與權限：三種身分看到什麼

| 項目 | 訪客（未登入） | 會員（USER） | 管理員（ADMIN） |
|---|---|---|---|
| 瀏覽、搜尋、商品詳情 | ✔ | ✔ | ✔ |
| 加入購物車 | ✔ | ✔ | 無（管理員不購物，沒有購物車圖示與按鈕，進 `/cart` 會導回首頁） |
| 結帳 | 按下去導向登入，登入後回購物車 | ✔ | 無 |
| 導覽列 | 商品、登入 | 加「我的訂單」，顯示姓名與「會員」標籤 | 沒有「我的訂單」（管理員不購物），改為「後台」「全部訂單」，標籤變深綠色「管理員」 |
| 我的訂單 `/orders` | 導向登入 | ✔（只看得到自己的） | 導覽列不顯示入口 |
| 後台 `/admin/products` | 導向登入 | 顯示「403：你沒有管理員權限」 | ✔ 新增商品、編輯名稱/價格/庫存/說明（前置視窗 Modal）、上下架 |
| 對應的後端回應 | 受保護 API 回 401 | 打後台 API 回 403 | 全部允許 |

```mermaid
flowchart TD
    V["要進入受保護頁面"] --> L{"已登入？"}
    L -- 否 --> G["導向 /login（記住原本要去的頁面）→ 登入後回來"]
    L -- 是 --> A{"頁面需要管理員？"}
    A -- 否 --> OK["顯示頁面"]
    A -- 是 --> R{"角色是 ADMIN？"}
    R -- 是 --> OK
    R -- 否 --> F["403 畫面：沒有管理員權限"]
```

> 前端的導覽與 `RequireAuth` 只是讓畫面合理，**真正的權限由後端驗證 JWT 與角色**；就算有人手動改前端程式或直接呼叫 API，後端仍會回 401／403。

## 錯誤處理：發生錯誤時使用者看到什麼

```mermaid
flowchart TD
    E["發生錯誤"] --> Q{"哪一種？"}
    Q -- "API 失敗" --> A["頁面上的紅色提示 (role=alert)<br/>errorMessage() 轉成人話"]
    Q -- "401 token 過期" --> B["回應攔截器：清 token → 自動登出 → 導向登入"]
    Q -- "渲染時丟例外" --> C["ErrorBoundary：備援畫面 + 重新整理"]
    A --> A1["連不到：無法連線到伺服器<br/>4xx：後端 message<br/>5xx：系統發生錯誤（追蹤碼 xxxx）"]
```

| 狀況 | 使用者看到 | 程式位置 |
|---|---|---|
| 後端沒開／斷線 | 「無法連線到伺服器…」 | `api/http.js` 的 `errorMessage` |
| 密碼錯、庫存不足、找不到商品（4xx） | 後端回的訊息 | 各頁面的 `alert` |
| 後端 500 | 「系統發生錯誤，請稍後再試（追蹤碼 xxxx）」，追蹤碼可到後端 `logs/app.log` 查 | `errorMessage`、`backend` 的 `GlobalExceptionHandler` |
| token 過期（401） | 自動登出 | `api/http.js` 回應攔截器 |
| 程式 bug 造成渲染錯誤 | 「糟糕，畫面出錯了」＋重新整理 | `components/ErrorBoundary.jsx` |

**自己試試看**（假後端模式，瀏覽器 Console）：

```js
localStorage.setItem('mock.fail', '500')      // 所有 API 回 500，畫面顯示追蹤碼
localStorage.setItem('mock.fail', 'network')  // 模擬連不到伺服器
localStorage.removeItem('mock.fail')          // 恢復
```

## 版本顯示：回報問題時對得到程式碼

頁尾（圖中編號 13）顯示兩行：

```text
前端 v0.1.0（285628b）      ← package.json 的版本 + 建置當下的 git commit
後端 v0.0.1-SNAPSHOT（9f3c1a2）  ← 呼叫 GET /api/version 取得（mock 模式顯示 vmock）
```

- 前端：`vite.config.js` 在建置時用 `define` 注入 `__APP_VERSION__`、`__GIT_COMMIT__`、`__BUILD_TIME__`；沒有 git（例如下載 zip）時 commit 顯示 `unknown`。
- 後端：Maven 建置時產生 `build-info.properties` 與 `git.properties`，`GET /api/version` 回傳 `{version, commit, branch, buildTime}`（公開，不需登入）；啟動時 console 也會印出版本與 commit。
- 用途：使用者回報錯誤時附上頁尾兩行與「追蹤碼」，就能對應到正確的程式碼與 log。發版時改 `package.json`／`pom.xml` 的版本號並打 git tag（例如 `v0.2.0`）。

## 登入流程（JWT）

```mermaid
sequenceDiagram
    participant U as 使用者
    participant L as LoginPage
    participant A as AuthContext
    participant H as axios 攔截器
    participant S as 後端
    U->>L: 輸入 Email / 密碼
    L->>L: 前端驗證格式
    L->>A: login()
    A->>S: POST /api/auth/login
    S-->>A: { token, expiresIn, user }
    A->>A: token → localStorage，user → state
    U->>H: 之後任何 API 呼叫
    H->>S: Authorization: Bearer token
    S-->>H: 401（token 過期/無效）
    H->>A: 清除 token，發出 auth:expired
    A->>A: 登出 → RequireAuth 導向 /login
```

### token 存放位置的取捨（規格 §5 要求說明）

| 方案 | 優點 | 缺點 |
|---|---|---|
| **localStorage（本範例）** | 重新整理仍保持登入、實作最簡單 | 若網站有 XSS，token 會被腳本讀走 |
| sessionStorage | 關分頁就登出，暴露期較短 | 每次開新分頁都要重新登入；同樣怕 XSS |
| HttpOnly Cookie | JS 讀不到，抗 XSS | 需後端配合，並要處理 CSRF |

教學範例選 localStorage 求簡單；正式產品建議 HttpOnly Cookie＋CSRF 防護，並縮短 token 有效期。

另外：前端的 `RequireAuth`、「後台」連結只是**使用者體驗**，不是安全機制；真正的授權永遠由後端驗證 JWT 與角色。

## 補充技巧（前面單元沒教的）

這些技巧已寫進對應章節（`userEvent`、`useCallback`/`useReducer`、`NavLink`/`state`、攔截器與錯誤畫面），索引見 [專題用到的技巧](../docs/techniques.md)，索引見 [講義第 6 節](../docs/frontend.md)。

## 練習（延伸）

1. 商品詳情頁加上數量選擇器，再加入購物車。
2. 購物車存到 `localStorage`，重新整理不消失。
3. 訂單頁加上「訂單明細」頁 `/orders/:id`（用 `shopApi.getOrder`），並處理 403/404。
4. 後台商品編輯視窗目前沒有欄位驗證提示（例如價格為負數時只靠後端 400）；請補上前端驗證，並處理商品名稱重複的情況。

## 對應講義

[docs/frontend.md](../docs/frontend.md)
