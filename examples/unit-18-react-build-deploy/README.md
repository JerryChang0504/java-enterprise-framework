# Unit 18 - 專案架構與部署基礎

## 這個範例示範什麼

把前面幾個單元學到的零散片段，重新整理成一個結構清楚的專案骨架：

```text
src/
├─ components/   # 可重用的 UI 元件（StatusBanner）
├─ pages/        # 對應畫面的「頁面」元件（HomePage）
├─ hooks/        # 自訂 Hook（useMembers）
├─ services/     # API 呼叫（apiClient）
├─ App.jsx
└─ main.jsx
```

畫面本身延續 `unit-17` 串接 `unit-06-restful-api` 的做法（只讀清單，省略新增/刪除，練習重點在資料夾結構而非功能本身）。

## 怎麼執行

```bash
cd ../unit-06-restful-api && mvn spring-boot:run   # 另開一個終端機先啟動後端

cp .env.example .env
npm install
npm run dev
```

## 執行 Build

```bash
npm run build
```

會把 `src/` 底下的程式碼做語法轉換、打包、壓縮，輸出純靜態檔案（HTML/CSS/JS）到 `dist/` 資料夾；可以用 `npm run preview` 在本機快速驗證打包結果。

## 部署概念：Nginx 反向代理

正式環境常見的做法是：Nginx 把 `dist/` 的靜態檔案送給瀏覽器（所有非靜態檔案的路徑都導回 `index.html`，讓前端路由在重新整理時正常運作），同時把 `/api/` 開頭的請求反向代理轉給背後的 Spring Boot 服務——這樣前端跟它呼叫的 API 就是同一個來源，不需要再處理 CORS。這堂課只需要理解這個概念，實際的 Nginx 設定檔與容器化部署留給期末 `capstone-project` 實作。

## 測試

```bash
npm test
```

共 5 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-18-react-build-deploy/README.md](../../docs/unit-18-react-build-deploy/README.md)
