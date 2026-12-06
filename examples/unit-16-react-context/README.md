# Unit 16 - Context API 狀態管理

## 這個範例示範什麼

建立兩個 Context：

- `ThemeContext`：淺色／深色主題切換（`src/context/ThemeContext.jsx`）
- `AuthContext`：模擬登入會員資訊（`src/context/AuthContext.jsx`）

並在兩個不同層級的元件（`Toolbar`、`UserBadge`）裡透過 `useTheme()` / `useAuth()` 讀取、修改這些全域狀態，示範不需要把資料一層層透過 props 往下傳（prop drilling）。

## 怎麼執行

```bash
npm install
npm run dev
```

打開終端機顯示的網址（預設 `http://localhost:5173`），試著切換主題、模擬登入／登出。

## 對應講義

[docs/unit-16-react-context/README.md](../../docs/unit-16-react-context/README.md)
