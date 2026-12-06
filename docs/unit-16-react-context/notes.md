# 16. Context API 狀態管理

## 學習目標

- 理解「Props 逐層傳遞（prop drilling）」的痛點，以及 Context 如何解決它
- 能用 `createContext`／`useContext` 建立並讀取全域狀態
- 能判斷什麼情境適合用 Context、什麼情境不適合

## 課堂重點

- **Prop Drilling 問題**：當某個資料（例如目前登入的會員、UI 主題）要被很深層的子元件使用，但中間每一層元件其實都用不到它、只是幫忙往下傳，程式碼會變得又長又難維護，這種情況叫 prop drilling。
- **Context 解決的是「跨層級共享資料」**：
  ```jsx
  const ThemeContext = createContext('light'); // 第二個參數是預設值

  function App() {
    const [theme, setTheme] = useState('light');
    return (
      <ThemeContext.Provider value={{ theme, setTheme }}>
        <Toolbar />
      </ThemeContext.Provider>
    );
  }

  function ThemedButton() {
    const { theme } = useContext(ThemeContext); // 不管隔了幾層都能直接拿到
    return <button className={theme}>按鈕</button>;
  }
  ```
  `Provider` 包住的範圍內，所有子孫元件都能用 `useContext` 直接讀到 `value`，不需要一層層手動傳遞。
- **`useReducer` 搭配 Context**：當狀態的變化邏輯變複雜（多種動作、彼此有關聯），比起很多個 `useState`，用 `useReducer` 把「狀態」與「怎麼變化」集中寫在一個 reducer 函式裡會更清楚，再透過 Context 讓各處元件都能 `dispatch` 動作，是簡化版的「類似 Redux」模式，但不需要額外安裝套件。
- **本課程的兩個 Context 範例**：
  - `ThemeContext`：淺色／深色主題切換，示範「單純的全域設定值」
  - `AuthContext`：模擬登入會員資訊（先搭配 `unit-15` 的 mock 登入，`unit-17` 接上真實後端後會再強化）
- **何時該用 Context、何時不該用**：
  - 適合：真正「全域、跨很多元件層級」的資料，例如登入狀態、主題、語系
  - 不適合：只在兩三層內傳遞、或變化非常頻繁（例如每次打字都變）的狀態——Context 的值一變，所有讀取它的元件都會重新渲染，頻繁變動的局部狀態（例如表單輸入框）留在元件自己的 `useState` 反而效能更好
  - Context 不是用來取代所有狀態管理，而是解決「跨層級共享」這個特定問題；真正大型、複雜的全域狀態管理（例如 Redux、Zustand）本課程不深入，有興趣可自行延伸閱讀

## 常見問題

- **忘了包 `Provider`，`useContext` 拿到的是 `undefined`／預設值**：檢查元件樹上是不是真的被對應的 `<XxxContext.Provider>` 包住；`createContext()` 給的預設值只有在「完全沒有 Provider」時才會用到。
- **Context 一變，整棵樹都重新渲染，變慢了**：這是 Context 的已知取捨；常見緩解方式是把「會變動的值」跟「不太變動的值」拆成不同的 Context，或搭配 `useMemo` 避免每次都建立新的 `value` 物件。

## 練習案例

對應 `examples/unit-16-react-context/`：建立 `ThemeContext`（淺色／深色切換）與 `AuthContext`（模擬登入會員），並在至少兩個不同層級的元件中透過 `useContext` 讀取、修改這些全域狀態。
