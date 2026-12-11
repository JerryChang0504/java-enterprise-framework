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

> 📎 延伸：axios 攔截器（自動帶 token、401 登出）、假後端 adapter、Vite 代理，見 [unit-17b 補充 6.4~6.6](../unit-17b-shop-frontend/README.md)；完整期末專題前端參考實作見 `examples/unit-17b-shop-frontend`。

## 常見問題

- **瀏覽器 Console 出現 CORS 相關錯誤**：確認後端的允許來源（`allowedOrigins`）跟前端開發伺服器的網址（含 port）完全一致；修改後端設定後記得重新啟動 Spring Boot。
- **`import.meta.env.VITE_API_BASE_URL` 是 `undefined`**：確認 `.env` 檔案放在專案根目錄、變數名稱有 `VITE_` 前綴，而且改了 `.env` 之後有重新啟動 `npm run dev`（Vite 只在啟動時讀取 `.env`）。
- **資料新增/刪除後畫面沒更新**：串接 API 的操作成功後，記得重新呼叫一次查詢 API（或直接更新本地 State），跟單純的本地端 State 操作（`unit-13`）不同，後端資料的變化不會自動反映到前端畫面上。

## 練習案例

對應 `examples/unit-17-react-api-integration/`：串接 `unit-06-restful-api` 的 Member CRUD API，實作會員清單顯示、新增會員表單、刪除會員按鈕，並正確處理 loading／error 狀態。
