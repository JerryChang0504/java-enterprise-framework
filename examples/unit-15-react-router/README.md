# Unit 15 - React Router 路由管理

## 這個範例示範什麼

把 Unit 13 的 Todo List 擴充成多頁應用，使用 `react-router-dom` v6：

- `/`：待辦清單頁（`TodoListPage`）
- `/todos/:id`：單筆待辦的詳細頁（`TodoDetailPage`），示範動態路由參數 `useParams()`
- `/login`：登入頁（`LoginPage`），示範程式化導覽 `useNavigate()`
- `Layout` + `<Outlet />`：巢狀路由共用版面（NavBar 一直都在）
- `RequireAuth`：簡易路由保護，未登入會被導回 `/login`（登入狀態用 `localStorage` 模擬，還沒有真正的後端驗證）

## 專案結構

```
src/
├── main.jsx                  進入點，掛上 RouterProvider
├── router.jsx                路由表（路徑與頁面、受保護路由的對應）
├── index.css                 全域樣式
├── pages/                    對應網址的頁面
│   ├── LoginPage.jsx         登入頁
│   ├── TodoListPage.jsx      待辦清單頁
│   └── TodoDetailPage.jsx    單筆待辦詳情頁（動態路由參數）
├── components/               跨頁面共用元件
│   ├── Layout.jsx            共用版型（含 <Outlet />）
│   ├── NavBar.jsx            導覽列
│   └── RequireAuth.jsx       未登入時導向登入頁的守門元件
└── data/todoStore.js         以 localStorage 存放待辦資料
```

## 怎麼執行

```bash
npm install
npm run dev
```

打開終端機顯示的網址（預設 `http://localhost:5173`），會先被導到登入頁；輸入任意帳號登入後即可瀏覽清單與詳細頁。

## 測試

```bash
npm test
```

共 6 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-15-react-router/README.md](../../docs/unit-15-react-router/README.md)
