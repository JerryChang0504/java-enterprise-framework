# 11. React 開發環境建置

## 學習目標

- 能在本機安裝 Node.js 與套件管理工具，理解版本管理的重要性
- 能用 Vite 建立一個全新的 React 專案並成功啟動開發伺服器
- 熟悉 VS Code 在 React 開發上常用的擴充套件與專案目錄結構

## 課堂重點

- **Node.js 與套件管理工具**：React 專案的建置工具（Vite、ESLint 等）都跑在 Node.js 上。建議安裝 Node.js 20 LTS（長期支援版），用 `node -v` / `npm -v` 確認版本。套件管理工具預設用 npm（隨 Node.js 附帶），不強制要求 pnpm／yarn，但三者觀念相通：都是讀 `package.json` 來安裝、管理相依套件。
- **為什麼用 Vite 而不是 Create React App（CRA）**：CRA 已停止積極維護，啟動與熱更新速度也明顯慢於 Vite。Vite 用原生 ES Module 開發時隨需編譯，啟動秒開、熱更新（HMR）幾乎即時；正式打包則改用 Rollup 產生最佳化過的靜態檔案。
- **建立專案**：`npm create vite@latest my-app -- --template react`，選擇 `react` 模板（非 TypeScript 版本，符合課程初階設定）。建立後 `cd my-app && npm install && npm run dev` 即可啟動開發伺服器（預設 `http://localhost:5173`）。
- **專案目錄結構導覽**：
  - `index.html`：整個 SPA 唯一的 HTML 進入點，裡面有 `<div id="root"></div>` 作為 React 掛載點
  - `src/main.jsx`：應用程式進入點，呼叫 `createRoot` 把 `<App />` 掛到 `#root`
  - `src/App.jsx`：最外層的根元件
  - `vite.config.js`：Vite 建置設定（這堂課只會用到 `@vitejs/plugin-react`）
  - `package.json`：記錄專案名稱、腳本（`dev`/`build`/`preview`）與相依套件版本
- **三個基本指令**：`npm run dev`（啟動本機開發伺服器，含熱更新）、`npm run build`（打包成可部署的靜態檔案，輸出到 `dist/`）、`npm run preview`（在本機用簡易伺服器預覽 `build` 後的結果，驗證跟 `dev` 模式行為是否一致）。
- **VS Code 擴充套件建議**：
  - *ES7+ React/Redux/React-Native snippets*：打 `rfc` 等片語即可快速產生函式型元件骨架
  - *Prettier - Code formatter*：統一程式碼格式，建議搭配「存檔時自動格式化」設定
  - 內建的 JavaScript/TypeScript 語言服務已足夠應付本課程的 `.jsx` 檔案，不需要額外安裝 TypeScript 相關套件

## 常見問題

- **`npm install` 跑很久或失敗**：通常是網路或 npm registry 連線問題，確認網路正常後重新執行；公司網路如果有 proxy，需要另外設定 `npm config set proxy`。
- **開啟 `http://localhost:5173` 卻是空白頁**：先看終端機有沒有紅字錯誤訊息；多半是 JSX 語法錯誤（例如忘記 return、標籤沒有正確閉合）。
- **跟 Spring Boot 範例的關係**：React 範例與 Java/Spring 範例是兩條獨立但最終會匯流的學習路徑——`unit-17-react-api-integration` 會示範如何讓 React 前端呼叫 `unit-06-restful-api` 的後端 API。

## 練習案例

對應 `examples/unit-11-react-env-setup/`：用 Vite 建立第一個 React 專案（預設模板），成功執行 `npm run dev` 並在瀏覽器看到畫面即算完成，練習重點在「跑得起來」而非寫程式。
