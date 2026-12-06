# 12. JSX 與元件化思維

## 學習目標

- 理解 JSX 的語法規則與其背後的本質（`React.createElement` 的語法糖）
- 能寫出函式型元件，並透過 Props 讓元件可重用、可設定
- 具備「把一個頁面拆成多個元件」的拆分思維

## 課堂重點

- **JSX 是什麼**：JSX 讓我們在 JavaScript 裡用類似 HTML 的語法描述畫面長相，實際上會被 Babel／Vite 編譯成 `React.createElement(type, props, children)` 的函式呼叫。所以 JSX 本質上還是 JavaScript，可以在 `{ }` 裡嵌入任意運算式。
- **JSX 語法規則**：
  - 只能回傳**一個**最外層節點（多個節點要包在 `<div>` 或 `<>...</>`（Fragment）裡）
  - 屬性用 camelCase（`className` 不是 `class`、`onClick` 不是 `onclick`）
  - `{ }` 內可以放變數、函式呼叫、三元運算式，但不能直接放 `if` 陳述式（要嘛先算好變數，要嘛用三元運算式／邏輯運算子 `&&`）
- **函式型元件**：本課程統一使用函式型元件（Function Component），不使用舊式的 Class Component——現在 React 官方文件與生態系（Hooks）都以函式型元件為主。一個元件就是一個「回傳 JSX 的函式」：
  ```jsx
  function Greeting({ name }) {
    return <h1>Hello, {name}!</h1>;
  }
  ```
- **Props 傳遞慣例**：Props 是從父元件傳給子元件的唯讀資料，概念上類似函式參數。子元件不可以直接修改收到的 props（單向資料流）。解構寫法 `function Card({ title, children })` 比 `props.title` 更常見、更易讀。`children` 是特殊 prop，代表標籤內夾的內容：`<Card>這段文字</Card>`。
- **元件拆分原則**：
  - 一個元件只負責一件事（單一職責），檔案與畫面複雜度才不會失控
  - 會重複出現的畫面區塊（卡片、按鈕、表單欄位）優先抽成獨立元件
  - 拆分依據通常是「畫面上的視覺區塊」，例如 `Header`／`ProfileCard`／`Footer`，而不是隨意按程式碼行數切
  - 元件檔名與元件名稱一致（大寫開頭，因為 JSX 用大小寫判斷是 HTML 標籤還是元件）

## 常見問題

- **`props is not defined` 或改了 props 沒反應**：React 的 props 是唯讀的，不能直接賦值（`props.name = 'x'` 無效且會被警告）；需要改變畫面要透過下一堂課的 `useState`。
- **元件沒有顯示出來**：檢查元件名稱是否大寫開頭（`profileCard` 會被當成 HTML 標籤 `<profilecard>` 而非元件）。
- **`{}`裡面不能寫 `if`**：記得 `{ }` 只能放「運算式」，`if...else` 是「陳述式」，要改用三元運算子 `condition ? A : B` 或邏輯運算子 `condition && <A />`。

## 練習案例

對應 `examples/unit-12-react-basics/`：把一份靜態的個人簡介頁面（HTML 寫法）拆解為 `Header`、`ProfileCard`、`Footer` 三個元件，透過 Props 傳入姓名、頭銜、簡介文字等內容。
