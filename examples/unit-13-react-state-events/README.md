# Unit 13 - State、事件處理與表單

## 這個範例示範什麼

一個可運作的 Todo List，練習重點：

- `useState` 管理一個物件陣列（`todos`）
- 受控表單元件（`text` 這個 State 搭配 `<input>`）
- 事件處理（`onSubmit`／`onChange`／`onClick`）
- 列表渲染與正確使用 `key`（用 `todo.id` 而不是陣列 index）
- 新增／刪除／切換完成狀態都是「建立新陣列」而不是直接改動原本的 `todos`

## 怎麼執行

```bash
npm install
npm run dev
```

打開終端機顯示的網址（預設 `http://localhost:5173`），新增幾筆待辦事項、打勾、刪除看看。

## 對應講義

[docs/unit-13-react-state-events/README.md](../../docs/unit-13-react-state-events/README.md)
