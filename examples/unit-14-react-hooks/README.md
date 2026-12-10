# Unit 14 - Hooks 進階

## 這個範例示範什麼

封裝一個 `useFetch(url)` 自訂 Hook（`src/hooks/useFetch.js`），處理 `loading`／`error`／`data` 三種狀態，並在 `App.jsx` 用它呼叫一個公開的測試 API（[JSONPlaceholder](https://jsonplaceholder.typicode.com/)）顯示使用者清單。

練習重點：

- `useEffect` 的相依陣列（`[url]`）
- 清除函式（cleanup）如何避免「過期的請求」更新到已經不相關的 State
- 自訂 Hook 如何把「狀態 + 邏輯」包成可重用的一個函式

## 專案結構

```
src/
├── main.jsx                  進入點，把 <App /> 掛到 #root
├── App.jsx                   使用 useState／useEffect／useFetch 的示範畫面
├── index.css                 全域樣式
└── hooks/
    └── useFetch.js           自訂 Hook：封裝資料請求與 loading／error 狀態
```

## ⚠️ 需要網際網路

這個範例會打真實的公開 API（`https://jsonplaceholder.typicode.com/users`）。如果在沒有網路（或網路受限）的環境執行，畫面會顯示錯誤訊息，這是預期行為，不代表程式碼有問題；程式邏輯在有網路的環境下可以正常運作。

## 怎麼執行

```bash
npm install
npm run dev
```

打開終端機顯示的網址（預設 `http://localhost:5173`）。

## 測試

```bash
npm test
```

共 5 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-14-react-hooks/README.md](../../docs/unit-14-react-hooks/README.md)
