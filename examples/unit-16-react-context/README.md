# Unit 16 - Context API 狀態管理

## 這個範例示範什麼

建立兩個 Context：

- `ThemeContext`：淺色／深色主題切換（`src/context/ThemeContext.jsx`）
- `AuthContext`：模擬登入會員資訊（`src/context/AuthContext.jsx`）

並在兩個不同層級的元件（`Toolbar`、`UserBadge`）裡透過 `useTheme()` / `useAuth()` 讀取、修改這些全域狀態，示範不需要把資料一層層透過 props 往下傳（prop drilling）。

## 專案結構

```
src/
├── main.jsx                  進入點，把 <App /> 掛到 #root
├── App.jsx                   根元件，在這裡用 ThemeProvider／AuthProvider 包住子元件
├── index.css                 全域樣式
├── context/                  Context 與對應的 Provider／Hook
│   ├── AuthContext.jsx       登入狀態
│   └── ThemeContext.jsx      主題（亮／暗）
└── components/               透過 useContext 取用全域狀態的元件
    ├── Toolbar.jsx
    └── UserBadge.jsx
```

## 怎麼執行

```bash
npm install
npm run dev
```

打開終端機顯示的網址（預設 `http://localhost:5173`），試著切換主題、模擬登入／登出。

## 測試

```bash
npm test
```

共 4 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-16-react-context/README.md](../../docs/unit-16-react-context/README.md)
