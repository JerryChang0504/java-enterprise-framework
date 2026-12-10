# Unit 18 專案架構與部署（React）：測試流程說明

> 對應範例：[`examples/unit-18-react-build-deploy`](README.md)　｜　對應講義：[講義](../../docs/unit-18-react-build-deploy/README.md)

## 1. 這份測試在驗證什麼

驗證 `StatusBanner` 三種狀態與 `HomePage` 在 API 成功／失敗時的畫面。 共 **5 個測試**。

### 測試範圍圖

```mermaid
flowchart LR
    A["Vitest"]:::tool
    B["React Testing Library"]:::tool
    C["HomePage／StatusBanner／useMembers"]:::real
    D["假的 memberApi（vi.mock）"]:::fake
    A --> B
    B --> C
    C --> D
    classDef tool fill:#dbeafe,stroke:#2563eb,color:#111
    classDef real fill:#dcfce7,stroke:#16a34a,color:#111
    classDef fake fill:#fef9c3,stroke:#ca8a04,color:#111
```

圖例：🟦 測試工具　🟩 真的被執行的程式　🟨 被「假物件／模擬」取代的部分。

- 這個範例的 `npm run build` 也是一種檢查（編譯能過），但它**不會**驗證畫面邏輯；畫面邏輯由這裡的測試負責。

## 2. 測試流程

```mermaid
flowchart TD
    A["確認前置工具已安裝"] --> B["進入範例資料夾"]
    B --> B2["npm install（第一次）"]
    B2 --> C["執行 npm test"]
    C --> D{"全部通過？"}
    D -- 是 --> E["看到成功訊息"]
    E --> F["選做：故意弄壞程式，確認測試會變紅"]
    D -- 否 --> G["讀失敗的測試名稱與訊息"]
    G --> H["對照第 6 節排查"]
    H --> I["只重跑失敗的測試"]
    I --> C
```

## 3. 逐步操作

### 前置條件

- Node.js 20 以上（`node -v` 確認）
- npm（隨 Node.js 安裝，`npm -v` 確認）
- 第一次需要網路下載套件
- **不需要**啟動後端、資料庫或瀏覽器

**步驟 1**　開啟終端機，進入範例資料夾：

```bash
cd examples/unit-18-react-build-deploy
```

**步驟 2**　第一次執行要先安裝套件（之後不用重複）：

```bash
npm install
```

**步驟 3**　執行全部測試：

```bash
npm test
```

**步驟 4**　確認結果。預期看到（數字以 **5** 個測試為準）：

```text
 ✓ src/home.test.jsx (5 tests)
 ...
 Test Files  1 passed (1)
      Tests  5 passed (5)
```

**步驟 5**　想只重跑某一部分時：

```bash
npx vitest run src/App.test.jsx   # 只跑某個檔案
npx vitest run -t "關鍵字"            # 只跑名稱含關鍵字的測試
```

**步驟 6**　（選做）監看模式：存檔就自動重跑測試，開發時很方便：

```bash
npx vitest
```

## 4. 驗證「測試真的有用」：故意弄壞一行程式

測試全綠不代表測試有效。做一個小實驗：**暫時**改壞程式，測試應該要變紅，確認後再還原。

1. 開啟 `src/components/StatusBanner.jsx`
2. 把 `<p>載入中...</p>` 改成 `<p>載入…</p>`
3. 重新執行 `npm test`
4. 預期看到 **紅燈**，失敗的測試包含：`StatusBanner > loading 時顯示「載入中」`
5. 把程式**還原**（`git checkout -- <檔案>` 或手動改回來），再跑一次，應該回到全部通過。

## 5. 測試案例清單

**`src/home.test.jsx`**

| 區塊 | 測試名稱 |
|---|---|
| StatusBanner | loading 時顯示「載入中」 |
| StatusBanner | 有 error 時顯示錯誤訊息 |
| StatusBanner | 沒有 loading 也沒有 error 時什麼都不顯示 |
| HomePage | 成功載入後列出會員 |
| HomePage | API 失敗時顯示錯誤，不顯示會員清單 |

標有「邊界情況」的測試，是專門檢查「空值、錯誤輸入、極端數量」這類容易出錯的情況。

## 6. 失敗時怎麼排查

| 看到的現象 | 可能原因 | 處理方式 |
|---|---|---|
| `npm: command not found` | 沒安裝 Node.js | 安裝 Node.js 20 後重開終端機 |
| `Cannot find module ...` / `vitest: not found` | 還沒執行 `npm install` | 在範例資料夾執行 `npm install` |
| 套件下載失敗（`ETIMEDOUT`、`ENOTFOUND`） | 網路或公司代理問題 | 確認能連 npm registry，或設定 npm proxy |
| `Found multiple elements ...` | 上一個測試的畫面沒有清掉 | 確認 `src/setupTests.js` 有 `afterEach(cleanup)`（本範例已設定） |
| `Unable to find an element ...` | 畫面文字被改了，或資料還在非同步載入 | 用 `await screen.findByText(...)` 等待；確認文字是否被修改 |
| 只有改過程式才失敗 | 測試抓到你剛改的行為 | 讀失敗訊息的 `Expected / Received`，決定是程式錯還是測試要更新 |

## 7. 想多練習？

- 在 `StatusBanner` 加上「重試」按鈕後，補測試。
- 每寫一個新功能，先問自己：「正常情況」「錯誤輸入」「空值或邊界」各要不要一個測試？

## 相關文件

- [範例 README](README.md)
- [對應講義](../../docs/unit-18-react-build-deploy/README.md)
- [所有範例的測試總覽](../README.md#所有範例的測試總覽)
