# 14. Hooks 進階

## 學習目標

- 理解 `useEffect` 的執行時機與相依陣列（dependency array）的意義
- 能判斷「什麼時候該用 `useEffect`」與常見的濫用情境
- 能把重複的狀態邏輯封裝成自訂 Hook（Custom Hook）

## 課堂重點

- **`useEffect` 解決什麼問題**：React 元件的本體（函式）應該專心「描述畫面長相」；任何跟畫面渲染無關的「副作用」（打 API、操作 DOM、訂閱/取消訂閱事件、計時器）都應該放進 `useEffect`，在渲染完成之後才執行。
- **相依陣列（dependency array）決定了 Effect 多久跑一次**：
  - 不給相依陣列：每次渲染完都執行（通常是錯誤用法）
  - 給空陣列 `[]`：只在元件第一次掛載（mount）時執行一次，常用於「元件出現時打一次 API」
  - 給 `[id]`：只有在 `id` 改變時才重新執行，常用於「依參數重新載入資料」
  - `useEffect` 可以回傳一個「清除函式」（cleanup function），會在下一次 Effect 執行前、或元件卸載時被呼叫，用來取消訂閱、清除計時器，避免記憶體洩漏
- **常見陷阱**：
  - **過期的閉包（stale closure）**：`useEffect` 裡用到的變數，是「那一次渲染當下」的值；如果相依陣列沒有正確列出用到的變數，Effect 內部拿到的可能是舊值，導致邏輯跟畫面不同步。規則很單純：Effect 內用到的每一個外部變數，原則上都要放進相依陣列（可以讓 ESLint 的 `react-hooks/exhaustive-deps` 規則幫忙檢查）。
  - **無限迴圈**：在 `useEffect` 裡呼叫會改變「它自己相依陣列裡的值」的 `set` 函式，卻沒有適當的條件判斷，會造成「渲染 → Effect 執行 → 改 State → 再次渲染 → Effect 又執行」的無窮迴圈。
  - **忘記清除**：在 Effect 裡設定 `setInterval` 或訂閱事件，卻沒有在清除函式裡呼叫 `clearInterval` / 取消訂閱，會在元件重複掛載卸載時造成多個計時器同時跑、記憶體持續增加。
- **自訂 Hook（Custom Hook）**：當好幾個元件都需要同一段「狀態 + 邏輯」的組合（例如都要「呼叫 API、管理 loading/error/data 三種狀態」），可以把這段邏輯抽成一個以 `use` 開頭命名的函式，內部照樣呼叫 `useState`/`useEffect`，回傳需要的值：
  ```jsx
  function useFetch(url) {
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
      let cancelled = false;
      setLoading(true);
      fetch(url)
        .then((res) => res.json())
        .then((json) => { if (!cancelled) setData(json); })
        .catch((err) => { if (!cancelled) setError(err); })
        .finally(() => { if (!cancelled) setLoading(false); });
      return () => { cancelled = true; }; // 清除函式：避免元件卸載後還設定已不存在的 State
    }, [url]);

    return { data, loading, error };
  }
  ```
  自訂 Hook 的好處是「邏輯可以重用，但每個使用它的元件各自擁有獨立的一份 State」——這跟共用一個全域變數完全不同。

## 補充：`useCallback`／`useMemo` 與 `useReducer`

**問題**：上面的 `useFetch(url)` 只能 GET 一個網址。實務上常把「要做什麼」整個交給呼叫者，寫成接收「函式」的版本（這裡叫 `useAsync`）：

```jsx
function useAsync(fn) {                       // fn：一個會回傳 Promise 的函式
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    fn().then((d) => { if (!cancelled) { setData(d); setError(null); } })
        .catch((e) => { if (!cancelled) setError(e); })
        .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [fn]);                                   // 重點：fn 放進相依陣列
  return { data, loading, error };
}
```

`fn` 在相依陣列裡，而元件每次渲染都會產生「新的」函式物件，React 以為相依變了，又重新呼叫 API → 無限迴圈。

```jsx
// ❌ 每次渲染都是新函式 → useEffect 一直重跑
const { data } = useAsync(() => api.list({ keyword, page }));
// ✅ 只有 keyword 或 page 改變才產生新函式
const load = useCallback(() => api.list({ keyword, page }), [keyword, page]);
const { data } = useAsync(load);
```

- `useCallback(fn, deps)`：快取「函式」；`useMemo(() => 值, deps)`：快取「計算結果」。常見用途是 Context 的 `value`：用 `useMemo` 包起來，避免每次渲染都換新物件、讓所有使用 Context 的元件跟著重繪。
- **別濫用**：沒有效能或無限迴圈問題時不需要，過度使用只會讓程式更難讀。
- **`useReducer`**：狀態有多種「動作」且彼此相關（購物車的加入／改數量／移除／清空）時，用 `(舊狀態, 動作) => 新狀態` 的**純函式** reducer 集中邏輯；因為不依賴 React，測試不用渲染畫面：`expect(cartReducer([], { type: 'add', product })).toHaveLength(1)`。

## 常見問題

- **`useEffect` 到底要不要加相依陣列**：原則上該加的都加（讓 Effect 內用到的值保持最新），真的需要「只跑一次」才用空陣列，並清楚知道這麼做的取捨。
- **自訂 Hook 跟一般函式的差別**：自訂 Hook 內部呼叫了其他 Hook（`useState`/`useEffect`），因此只能在元件或其他 Hook 內呼叫，且名稱必須以 `use` 開頭，這是 React 用來檢查「Hooks 規則」（不能在條件式/迴圈裡呼叫 Hook）的依據。

## 練習案例

對應 `examples/unit-14-react-hooks/`：封裝一個 `useFetch(url)` 自訂 Hook，處理 loading／error／data 三種狀態，並用它呼叫一個公開的測試 API 顯示使用者清單。
