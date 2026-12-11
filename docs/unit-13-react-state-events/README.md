# 13. State、事件處理與表單

## 學習目標

- 理解 State 與 Props 的差異，能用 `useState` 管理元件內部狀態
- 能處理使用者互動事件（點擊、輸入），並寫出受控表單元件
- 能用條件渲染與列表渲染（含正確的 `key`）畫出動態清單

## 課堂重點

- **State vs Props**：Props 是外部傳入、元件自己不能改的資料；State 是元件「自己的」、會隨使用者互動而改變的資料。State 改變時，React 會重新執行該元件的函式、重新計算畫面（Re-render）。
- **`useState` 基礎**：
  ```jsx
  const [count, setCount] = useState(0);
  // count：目前的狀態值；setCount：唯一正確的更新狀態方式
  ```
  絕對不要直接改 `count = count + 1`，一定要呼叫 `setCount(count + 1)`，React 才知道要重新渲染；需要依賴「前一個值」更新時，建議用函式寫法 `setCount(prev => prev + 1)`，避免連續呼叫時讀到過期的值。
- **事件綁定**：React 的事件用 camelCase（`onClick`、`onChange`、`onSubmit`），綁定的是函式本身而不是呼叫結果：`<button onClick={handleClick}>`（不是 `onClick={handleClick()}`，那樣會在渲染當下就執行）。
- **受控表單元件（Controlled Component）**：`<input>` 的 `value` 由 State 控制，`onChange` 把使用者輸入同步回 State，兩者形成一個封閉迴圈，所以叫「受控」：
  ```jsx
  const [text, setText] = useState('');
  <input value={text} onChange={(e) => setText(e.target.value)} />
  ```
  好處是輸入值隨時可以在 React 這一側讀取、驗證、清空，不需要另外去操作 DOM。
- **條件渲染**：依狀態決定要不要顯示某段 UI，常見寫法是三元運算子（`condition ? <A /> : <B />`）或邏輯 `&&`（`condition && <A />`，condition 為 false 時什麼都不渲染）。
- **列表渲染與 `key`**：用 `array.map()` 把資料陣列轉成一串 JSX 元素，每個元素要給一個穩定且唯一的 `key`（通常是資料的 id，**不要用陣列 index**，尤其當清單會新增/刪除/重新排序時，用 index 當 key 會讓 React 誤判哪個元素被改變，導致畫面錯亂或表單內容跑掉）。

## 補充：測試表單操作用 `userEvent`

> 對應範例：[`unit-17b-shop-frontend`](../../examples/unit-17b-shop-frontend)

前面的測試用 `fireEvent` 直接丟一個事件；`@testing-library/user-event` 會模擬「真人」的操作（逐字輸入、點擊前先聚焦），更接近實際行為。它的操作都是非同步的，要 `await`：

```jsx
const user = userEvent.setup();
await user.type(screen.getByLabelText('Email'), 'user@demo.com');
await user.click(screen.getByRole('button', { name: '登入' }));
expect(await screen.findByRole('alert')).toHaveTextContent('Email 或密碼錯誤');
```

畫面是**非同步更新**（等 API 回來）時，用 `await screen.findBy...`（會等到元素出現）；`getBy...` 是立刻找、找不到就失敗；`queryBy...` 找不到回傳 null，用來斷言「不存在」。

## 常見問題

- **改了 State，畫面卻沒更新**：檢查是不是直接改了物件/陣列內容而沒有呼叫 `set` 函式（例如 `todos.push(item)` 後沒有 `setTodos(...)`）；State 更新必須建立新的物件/陣列（例如 `setTodos([...todos, item])`），React 才會偵測到變化。
- **輸入框打字會「卡頓」或游標跳到最後**：通常是 `key` 用了 index、或在渲染過程中做了太重的運算；也可能是把 `<input>` 元件定義在父元件內部（每次渲染都是全新的元件型別），改成提到外層或抽成獨立元件即可解決。
- **`setCount(count + 1)` 連續呼叫兩次只加了一次**：State 更新是非同步、會被批次處理的，若要連續疊加請用函式寫法 `setCount(prev => prev + 1)`。

## 練習案例

對應 `examples/unit-13-react-state-events/`：實作一個 Todo List，支援新增、刪除、標記完成（切換樣式），練習 `useState`、受控輸入框、列表渲染與 `key` 的正確使用方式。
