# 18. 專案架構與部署基礎

## 學習目標

- 能把前面各單元零散的練習，整理成一個資料夾結構清楚、可維護的專案骨架
- 理解 `npm run build` 的產出內容與用途
- 理解前端靜態檔案如何搭配反向代理（Nginx）與後端 API 一起部署

## 課堂重點

- **資料夾結構慣例**：專案變大之後，所有檔案都塞在 `src/` 底下會難以維護，業界常見的慣例是按「職責」分資料夾：
  ```text
  src/
  ├─ components/   # 可重用的 UI 元件（Button、Card、NavBar…）
  ├─ pages/        # 對應路由的「頁面」元件（ListPage、DetailPage、LoginPage…）
  ├─ hooks/        # 自訂 Hook（useFetch、useAuth…）
  ├─ services/     # API 呼叫、第三方整合（apiClient.js…）
  ├─ context/       # Context 與 Provider
  ├─ App.jsx
  └─ main.jsx
  ```
  這個慣例跟後端 `unit-04` 教的 Controller／Service／Repository 分層思維是同一種精神：依職責分離，讓同類型的程式碼放在一起、好找也好維護。
- **環境變數檔案慣例**：`.env`（實際使用，通常加進 `.gitignore` 不進版控，因為可能包含環境相關設定）搭配 `.env.example`（進版控，列出需要哪些變數、給預設或範例值，讓其他人 clone 下來知道要自己建立 `.env`）。
- **`npm run build` 做了什麼**：Vite 會把 `src/` 底下的程式碼做語法轉換、打包、壓縮，連同 `index.html` 一起輸出到 `dist/` 資料夾，產生的是**純靜態檔案**（HTML/CSS/JS），不需要 Node.js 執行環境就能被任何靜態網頁伺服器服務；可以用 `npm run preview` 在本機快速驗證打包結果跟開發模式下是否一致。
- **部署概念：Nginx 反向代理**：正式環境常見的架構是：
  - Nginx（或其他靜態伺服器）負責把 `dist/` 的靜態檔案送給瀏覽器，並把所有「非靜態檔案」的路徑都導回 `index.html`（讓 `react-router-dom` 的前端路由可以在重新整理時正常運作，呼應 `unit-15` 提到的 404 問題）
  - 同時，Nginx 可以把 `/api/` 開頭的請求「反向代理」轉給背後的 Spring Boot 服務（例如轉給 `http://localhost:8080`），這樣瀏覽器端看到的永遠是同一個網域，**不需要再處理 CORS**（因為前端跟它呼叫的 API 現在是同一個來源）
  - 這堂課只需要理解這個架構概念，實際的 Nginx 設定檔與容器化部署留給課程後段的期末專案（`capstone-project`）實作

## 常見問題

- **`dist/` 資料夾打開是空白頁**：多半是打包後的資源路徑設定問題（`vite.config.js` 的 `base` 選項），如果不是部署在網域根目錄，需要調整這個設定。
- **開發模式正常、`build` 後行為不一致**：檢查是否有依賴只在開發模式才生效的程式碼（例如直接讀取 `import.meta.env.DEV`），或環境變數在打包時沒有正確設定。
- **為什麼不整堂課都用反向代理，`unit-17` 卻直接用 CORS**：教學順序上先讓學員理解「瀏覽器為什麼會擋跨來源請求、後端怎麼開放」（`unit-17`）這個基礎觀念，再進到「正式部署其實可以用反向代理繞開這個問題」（這堂課）的進階概念，順序上由淺入深。

## 延伸：容器化

本單元的「建置＋反向代理」概念，在 [`unit-18-container-deploy`](../unit-18-container-deploy/README.md) 用 Docker 與 `docker compose` 真正實作：前端（Vite build + Nginx）、後端（Spring Boot）、資料庫（MySQL）三個容器一行指令啟動。

## 練習案例

對應 `examples/unit-18-react-build-deploy/`：把前面單元的練習（Todo 清單、Context、API 串接片段）重新整理進 `components/`／`pages/`／`hooks/`／`services/` 資料夾，加上 `.env.example`，並成功執行一次 `npm run build`，檢視 `dist/` 的產出內容。
