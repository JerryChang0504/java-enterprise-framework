# 範例：exp-book-lab

> 原始講義：https://hackmd.io/2gpVVQFhQXStnnc8mtLNlw

## 學習目標

- 練習用 Spring Boot + Thymeleaf + Spring Data JPA 實作一個書籍管理的 CRUD 專案
- 練習圖片上傳、分頁查詢與部分欄位更新

## 範例重點

- 功能清單：登入、書籍列表、新增書籍、刪除書籍、編輯書籍
- 依賴：Spring Data JPA、Thymeleaf、Spring Web、DevTools、MySQL Connector、Lombok
- 設定檔：MySQL 連線資訊，以及存放圖片的 `upload.directory` 路徑
- 分層：Controller 處理請求、Service 放商業邏輯、Repository 繼承 `JpaRepository` 做資料存取
- 登入與 Session：`UserService` 把使用者名稱存進 Session 範圍的 `UserSession` Bean；登入檢查目前只是標了 TODO 的樁（永遠成功），正式使用前需要補完
- CRUD：列表／新增／編輯／刪除對應 `@GetMapping`／`@PostMapping`，操作後導向列表頁
- Entity 與 View Model 分離：`BookEntity` 對應資料庫，`BookVo` 承載表單與畫面資料，`BookServiceHelper` 負責兩者互轉
- 分頁與搜尋：`findByNameContaining` 支援關鍵字查詢，搭配 `PageRequest` 與 `Page.map()` 處理分頁並保留分頁資訊
- 圖片上傳：檔案存到本機資料夾，`WebConfig` 把 `/images/**` 對應到該資料夾作為靜態資源
- 部分更新：`updateBook` 只更新非空白欄位，表單留空時會保留原值
- 日期處理：用 `SimpleDateFormat` 以 `yyyy-MM-dd` 格式解析與格式化
- 資料庫：DDL 建立 `book` 資料表（自動遞增 ID），DML 附上兩筆測試資料

## 練習時可以留意的地方

- Controller 裡 `@ModelAttribute("username")` 方法與 `login` 方法的回傳值目前只是占位，需要自己補完整登入驗證
- `updateBook` 用 `orElse(null)` 處理查無資料的情況，沒有進一步例外處理
- 例外目前只用 `printStackTrace()` 印出，正式專案建議改成統一的例外處理機制
- 原始講義標題誤植為「exp-login-lab」，內容其實是 exp-book-lab，閱讀時留意對照
