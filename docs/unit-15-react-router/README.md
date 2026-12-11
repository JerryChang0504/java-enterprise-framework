# 15. React Router 路由管理

## 學習目標

- 理解 SPA（單頁應用）為什麼需要前端路由，以及它跟傳統多頁網站的差異
- 能用 `react-router-dom` v6 設定基本路由、巢狀路由與動態參數路由
- 能實作簡易的「路由保護」（未登入導回登入頁）

## 課堂重點

- **為什麼 SPA 需要前端路由**：React 應用程式本質上只有一個 `index.html`，所有畫面切換都是 JavaScript 在前端換掉畫面內容，瀏覽器網址列卻看起來像是換了頁面——這件事就是「前端路由」在做的：監聽網址變化、決定要渲染哪個元件，而不需要真的跟伺服器要一份新的 HTML。
- **安裝與基本設定**（`react-router-dom` v6）：
  ```jsx
  import { createBrowserRouter, RouterProvider } from 'react-router-dom';

  const router = createBrowserRouter([
    { path: '/', element: <TodoListPage /> },
    { path: '/todos/:id', element: <TodoDetailPage /> },
    { path: '/login', element: <LoginPage /> },
  ]);

  // main.jsx
  createRoot(document.getElementById('root')).render(<RouterProvider router={router} />);
  ```
- **動態路由參數**：路徑裡的 `:id` 是動態區段，在對應元件內用 `useParams()` 取得：`const { id } = useParams();`，常用來依 id 去抓取單筆資料的詳細頁。
- **巢狀路由**：`createBrowserRouter` 的路由物件可以用 `children` 表達巢狀關係，父層路由的元件裡用 `<Outlet />` 標示子路由要渲染的位置，適合「共用版面（Layout）+ 內層頁面」的情境。
- **程式化導覽（Navigation）**：
  - 畫面上的連結用 `<Link to="/todos/1">查看</Link>`（取代 `<a href>`，避免整頁刷新）
  - 程式邏輯裡（例如表單送出成功後）要跳頁，用 `useNavigate()`：`const navigate = useNavigate(); navigate('/login');`
- **簡易路由保護**：在正式專案裡路由保護通常跟後端驗證（Token）搭配；本課程先用「本地狀態／`localStorage` 模擬登入狀態」的簡化版本，示範寫法：
  ```jsx
  function RequireAuth({ children }) {
    const isLoggedIn = Boolean(localStorage.getItem('mockUser'));
    return isLoggedIn ? children : <Navigate to="/login" replace />;
  }
  ```
  把需要登入才能看的頁面包在 `<RequireAuth>` 裡即可；真正的登入驗證會在 `unit-17-react-api-integration` 串接後端後進一步完善。


## 補充：`NavLink`、導向時夾帶 `state`、登入後回原頁面

> 對應範例：[`unit-17b-shop-frontend`](../../examples/unit-17b-shop-frontend)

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

## 常見問題

- **重新整理頁面後路由跑掉／404**：`createBrowserRouter` 搭配的是瀏覽器原生 History API，部署到正式環境（例如 Nginx）時，若伺服器沒有把所有路徑都導回 `index.html`，使用者重新整理非首頁的網址會直接 404；這點會在 `unit-18-react-build-deploy` 的部署章節說明如何設定。
- **`useParams()` 拿到的值是 `undefined`**：確認路由設定的 `path` 字串跟 `<Link to>` 實際拼出來的網址是否一致（例如少了斜線、拼錯動態參數名稱）。
- **`<Link>` 跟 `<a>` 的差異**：`<Link>` 會攔截點擊事件，改用前端路由切換畫面而不重新整理整頁；一般外部連結（跳到別的網站）還是要用原生 `<a>`。

## 練習案例

對應 `examples/unit-15-react-router/`：把 `unit-13` 的 Todo List 擴充為多頁應用——清單頁（`/`）、單筆詳細頁（`/todos/:id`）、登入頁（`/login`），並用 `RequireAuth` 示範簡易路由保護。
