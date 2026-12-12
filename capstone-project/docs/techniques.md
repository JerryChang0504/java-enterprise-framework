# 專題用到的技巧：在哪一章學

> 期末專題參考實作（[`../backend`](../backend)、[`../frontend`](../frontend)）用到幾個技巧，已寫進各單元講義（**通用寫法，章節內不含專題程式碼**）。做專題前先把對應章節讀過；專案裡用到的檔案列在右欄。

## 後端

| 技巧 | 章節 | 專案中的位置 |
|---|---|---|
| profile 切換資料庫、環境變數、`spring.sql.init`、`CommandLineRunner`、log 檔案與格式 | [unit-02：常用的 Boot 設定技巧](../../docs/unit-02-springboot-intro/README.md) | `application*.properties`、`DataInitializer` |
| 統一錯誤處理、500 兜底、追蹤碼 traceId、log 層級 | [unit-06：統一錯誤處理、500 兜底與 log](../../docs/unit-06-restful-api/README.md) | `GlobalExceptionHandler`、`TraceLogFilter` |
| `@ActiveProfiles("h2")`、測試專用 Controller、驗證 log | [unit-06c：測試錯誤處理與 log](../../docs/unit-06c-testing/README.md) | `ErrorHandlingTest`、`BoomController` |
| JPA 關聯與 cascade | [unit-07：JPA 關聯與 cascade](../../docs/unit-07-db-access/README.md) | `ShopOrder`、`OrderItem` |
| 登入者只信 token、403 與 404 的判斷 | [unit-08b：兩個常見的安全細節](../../docs/unit-08b-security-jwt/README.md) | `OrderController`、`SecurityConfig` |

## 前端

| 技巧 | 章節 | 專案中的位置 |
|---|---|---|
| `userEvent`、`findBy` | [unit-13：測試表單操作用 userEvent](../../docs/unit-13-react-state-events/README.md) | `src/*.test.jsx` |
| `useCallback`／`useMemo`、`useReducer` | [unit-14：useCallback／useMemo 與 useReducer](../../docs/unit-14-react-hooks/README.md) | `ProductListPage.jsx`、`CartContext.jsx` |
| `NavLink`、導向夾帶 `state`、登入後回原頁 | [unit-15：NavLink、導向 state](../../docs/unit-15-react-router/README.md) | `RequireAuth.jsx`、`LoginPage.jsx` |
| axios 攔截器、錯誤畫面、假後端切換、Vite 代理 | [unit-17：攔截器、假後端、代理與錯誤畫面](../../docs/unit-17-react-api-integration/README.md) | `api/http.js`、`ErrorBoundary.jsx` |
| UI 套件（Bootstrap／React-Bootstrap 等） | [附錄：React UI 套件](../../docs/appendix/react-ui-libraries/README.md) | `Navbar.jsx`、`ProductCard.jsx` |
