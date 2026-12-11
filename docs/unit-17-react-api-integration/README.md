# 17. 串接後端 RESTful API

## 學習目標

- 能用 axios 封裝 API 呼叫，處理非同步資料流程與錯誤狀態
- 理解 CORS 是什麼、為什麼瀏覽器會擋跨來源請求、怎麼排解
- 能把 React 前端跟本課程 Java/Spring 後端的 RESTful API 串接起來，看到前後端真正一起動起來

## 課堂重點

- **為什麼要封裝 API 呼叫**：如果每個元件都各自寫一次 `fetch(...)`，Base URL、錯誤處理、Headers 設定會散落各處、難以維護。本課程統一用 axios 建立一個共用的 API client（`src/services/apiClient.js`），集中管理 Base URL 與共用設定。
- **非同步資料流程**：串接 API 必然是非同步的，畫面需要同時處理三種狀態：
  - `loading`：資料還在路上，通常顯示讀取中的提示
  - `data`：拿到資料後渲染正式內容
  - `error`：請求失敗（網路問題、後端錯誤、驗證失敗）時顯示錯誤訊息，而不是讓畫面空白或整個當掉
  延續 `unit-14` 學過的 `useFetch` 概念，這裡進一步串接真實後端、並加上新增／刪除等會修改資料的操作（不只是讀取）。
- **環境變數管理 API 位址**：後端網址不應該寫死在程式碼裡（開發機、測試機、正式機網址通常不同）。Vite 的慣例是用 `.env` 檔案 + `import.meta.env.VITE_XXX`：
  ```text
  # .env
  VITE_API_BASE_URL=http://localhost:8080
  ```
  ```js
  const apiClient = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL });
  ```
  注意：Vite 只會把**以 `VITE_` 開頭**的環境變數打包進前端程式碼，這是刻意的安全設計，避免不小心把敏感的後端環境變數（資料庫密碼等）打包進瀏覽器看得到的程式碼。
- **CORS（跨來源資源共用）是什麼**：瀏覽器基於安全性，預設不允許網頁對「不同來源（protocol + domain + port 任一不同）」的伺服器發出某些類型的請求，除非該伺服器明確回應「允許」。開發時 React（`http://localhost:5173`）與 Spring Boot（`http://localhost:8080`）是不同的 port，所以算不同來源，瀏覽器會先擋下來，這是瀏覽器的保護機制，不是網路斷線或程式寫錯。
- **後端怎麼開放 CORS**：Spring Boot 可以在 Controller 上加 `@CrossOrigin`，或像本範例一樣用全域的 `WebMvcConfigurer` 設定允許的來源，統一管理比每個 Controller 各自標註更不容易遺漏：
  ```java
  @Configuration
  public class WebConfig implements WebMvcConfigurer {
      @Override
      public void addCorsMappings(CorsRegistry registry) {
          registry.addMapping("/api/**")
                  .allowedOrigins("http://localhost:5173")
                  .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
      }
  }
  ```
  `unit-06-restful-api` 範例已經加上這段設定，`unit-17-react-api-integration` 的前端才能直接呼叫它，不需要額外的代理伺服器。
- **Token（JWT）驗證銜接（概念介紹）**：正式系統通常會在登入成功後，由後端發回一組 JWT（JSON Web Token），前端把它存起來（例如 `localStorage` 或記憶體），之後每次打 API 都在 Header 帶上 `Authorization: Bearer <token>`；後端驗證 Token 有效才放行。後端怎麼簽發與驗證 JWT，請先學 [unit-08b Spring Security + JWT](../unit-08b-security-jwt/README.md)；這堂課負責前端的部分：登入後保存 token、在每個請求帶上 `Authorization` Header、收到 401 時導回登入頁。


## 補充：攔截器、假後端、代理與錯誤畫面

> 對應範例：[`unit-17b-shop-frontend`](../../examples/unit-17b-shop-frontend)（前端）搭配 [`unit-17c-shop-backend`](../../examples/unit-17c-shop-backend)（後端）

### 1. axios 攔截器（interceptor）

每次請求／回應都先經過它，共通邏輯只寫一次：請求攔截器自動加 `Authorization: Bearer token`；回應攔截器遇到 401（token 過期）就清掉 token 並通知登出。登入失敗本身也是 401，要排除，否則會誤觸登出。

```js
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('shop.token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
```

### 2. 錯誤畫面：使用者看到什麼

| 狀況 | 使用者看到 | 怎麼做到 |
|---|---|---|
| 後端沒開／網路斷 | 「無法連線到伺服器…」 | axios 沒有 `response` → `errorMessage()` 判斷 |
| 4xx（密碼錯、庫存不足、404） | 後端的 `message`，顯示在該頁的紅色提示 | 讀 `{ code, message }` |
| 5xx（後端非預期錯誤） | 「系統發生錯誤，請稍後再試（追蹤碼 xxxx）」 | 後端回傳 `traceId`，不洩漏內部細節 |
| 401（token 過期） | 自動登出並導向登入頁 | 回應攔截器 |
| 渲染時丟例外（程式 bug） | 整頁備援畫面與「重新整理」 | `ErrorBoundary`（只能用 class 元件寫） |

重點：**API 失敗**用 `try/catch`（或 `useAsync` 的 `error`）顯示在頁面上；**渲染錯誤**才由 `ErrorBoundary` 接。兩者互補，缺一不可。使用者把追蹤碼回報給你，你就能到後端 log 查（見 [unit-06 的補充](../unit-06-restful-api/README.md)）。

### 3. 假後端與一鍵切換

把 axios 真正送出請求的那一層（adapter）換成自己寫的函式，前端就能在不連網路時拿到符合規格的回應（含 401/403/404/409/500）。用 Vite 的 `--mode` 載入不同 `.env` 檔：`npm run dev`（`.env.mock`，`VITE_USE_MOCK=true`）用假後端；`npm run dev:api`（`.env.api`，`VITE_USE_MOCK=false`）連真後端。假後端能用 `localStorage.setItem('mock.fail', '500')` 模擬故障，練習錯誤畫面。

### 4. Vite 開發代理（CORS 的另一種解法）

```js
// vite.config.js
server: { proxy: { '/api': 'http://localhost:8080' } }
```

瀏覽器只跟 Vite 說話，由 Vite 把 `/api` 轉給後端，看起來同一個來源，就沒有 CORS 問題；正式部署時由 Nginx 做同樣的事（見 unit-18）。

## 常見問題

- **瀏覽器 Console 出現 CORS 相關錯誤**：確認後端的允許來源（`allowedOrigins`）跟前端開發伺服器的網址（含 port）完全一致；修改後端設定後記得重新啟動 Spring Boot。
- **`import.meta.env.VITE_API_BASE_URL` 是 `undefined`**：確認 `.env` 檔案放在專案根目錄、變數名稱有 `VITE_` 前綴，而且改了 `.env` 之後有重新啟動 `npm run dev`（Vite 只在啟動時讀取 `.env`）。
- **資料新增/刪除後畫面沒更新**：串接 API 的操作成功後，記得重新呼叫一次查詢 API（或直接更新本地 State），跟單純的本地端 State 操作（`unit-13`）不同，後端資料的變化不會自動反映到前端畫面上。

## 練習案例

對應 `examples/unit-17-react-api-integration/`：串接 `unit-06-restful-api` 的 Member CRUD API，實作會員清單顯示、新增會員表單、刪除會員按鈕，並正確處理 loading／error 狀態。
