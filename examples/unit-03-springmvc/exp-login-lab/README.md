# 範例：exp-login-lab

> 原始講義：https://hackmd.io/55dkut16QE6cqAbymyNU4g

## 學習目標

- 練習以傳統 SpringMVC + JSP 實作登入／註冊流程
- 熟悉 Controller / Service / Repository / Entity 的分層寫法

## 範例重點

- 設定：View 從 `/WEB-INF/views/` 解析、`.jsp` 後綴，連線本機 MySQL `course` 資料庫，開啟 SQL log，`ddl-auto` 設為 `none`
- Controller：`/` 顯示登入頁；`POST /login` 交給 `LoginService.checkLogin` 判斷並導向成功或失敗頁面；`/registerPage` 顯示註冊表單
- Service：`checkLogin` 是示範用的寫死帳密判斷（帳號 `aaa`／密碼 `111`）；`registeUser` 把表單資料複製進 Entity、保存上傳檔名，再呼叫 Repository 儲存
- Repository：繼承 `JpaRepository` 取得基本 CRUD，並宣告 `findByUsername`（Spring Data 依方法名稱自動產生查詢）
- Model／Entity：`UserVo` 承載表單資料（含大頭貼的 `MultipartFile`）；`UsersEntity` 對應 `users` 資料表，ID 自動產生
- JSP：登入表單送出帳密；註冊表單使用 `multipart/form-data` 支援檔案上傳
- SQL：提供測試用的 `users` 資料表種子資料

## 練習時可以留意的地方

- `/registerPage` 被對應了兩次，實際啟動會造成路由衝突
- 表單送到 `/register`，但範例沒有對應的 POST 處理方法，需要自己補上
- Service 裡用到的 `usersRepository` 並未宣告／注入，需要自行補齊
- 帳密目前是明碼比對與明碼輸入框，正式環境應改用雜湊加鹽後比對
