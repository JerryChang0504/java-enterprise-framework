# Unit 13 - State、事件處理與表單

## 這個範例示範什麼

一個可運作的 Todo List，練習重點：

- `useState` 管理一個物件陣列（`todos`）
- 受控表單元件（`text` 這個 State 搭配 `<input>`）
- 事件處理（`onSubmit`／`onChange`／`onClick`）
- 列表渲染與正確使用 `key`（用 `todo.id` 而不是陣列 index）
- 新增／刪除／切換完成狀態都是「建立新陣列」而不是直接改動原本的 `todos`

## 專案結構

```
src/
├── main.jsx                  進入點，把 <App /> 掛到 #root
├── App.jsx                   持有待辦清單的 state 與事件處理
├── index.css                 全域樣式
└── components/
    └── TodoItem.jsx          單一待辦項目，透過 props 接收資料與事件
```

## 怎麼執行

```bash
npm install
npm run dev
```

打開終端機顯示的網址（預設 `http://localhost:5173`），新增幾筆待辦事項、打勾、刪除看看。

## 測試

```bash
npm test
```

共 5 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-13-react-state-events/README.md](../../docs/unit-13-react-state-events/README.md)
