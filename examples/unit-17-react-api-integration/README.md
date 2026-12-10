# Unit 17 - 串接後端 RESTful API

## 這個範例示範什麼

用 axios 封裝的 API client（`src/services/apiClient.js`）串接 `examples/unit-06-restful-api` 的 Member CRUD，實作：

- 會員清單顯示（`GET /api/members`）
- 新增會員表單（`POST /api/members`）
- 刪除會員按鈕（`DELETE /api/members/{id}`）
- 統一的 loading／error 狀態處理（`src/hooks/useMembers.js`）
- 用 `.env` / `import.meta.env.VITE_API_BASE_URL` 管理後端網址，不寫死在程式碼中

## 專案結構

```
src/
├── main.jsx                  進入點，把 <App /> 掛到 #root
├── App.jsx                   組合 MemberForm 與 MemberList
├── index.css                 全域樣式
├── services/apiClient.js     封裝對後端 /api/members 的 HTTP 呼叫
├── hooks/useMembers.js       自訂 Hook：管理會員資料、loading／error 與新增／刪除
└── components/
    ├── MemberForm.jsx        新增會員表單
    └── MemberList.jsx        會員列表
.env.example                  後端網址等環境變數範本
```

## 怎麼執行

**步驟 1：先啟動後端**

```bash
cd ../unit-06-restful-api
mvn spring-boot:run
```

後端預設跑在 `http://localhost:8080`（H2 in-memory，已經有種子資料）。

**步驟 2：設定並啟動這個前端專案**

```bash
cp .env.example .env    # 預設值就是指向 http://localhost:8080，通常不用改
npm install
npm run dev
```

打開終端機顯示的網址（預設 `http://localhost:5173`），畫面會直接呼叫步驟 1 啟動的後端。

## 關於 CORS

瀏覽器預設會擋下「不同來源」的請求——React（`http://localhost:5173`）跟 Spring Boot（`http://localhost:8080`）port 不同，算不同來源。為了讓這個範例能直接運作，`unit-06-restful-api` 已經加上一個全域 CORS 設定（`src/main/java/.../config/WebConfig.java`），允許 `http://localhost:5173` 呼叫它的 `/api/**` 路由。如果你改用其他 port 啟動前端，記得同步調整後端的 `allowedOrigins`。

## 測試

```bash
npm test
```

共 8 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-17-react-api-integration/README.md](../../docs/unit-17-react-api-integration/README.md)
