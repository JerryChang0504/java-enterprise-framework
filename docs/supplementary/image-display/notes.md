# 圖片呈現方式

> 原始講義：https://hackmd.io/oc3sIiL9SZSy7DHznUvQPg

## 學習目標

- 理解為什麼不能直接用伺服器檔案路徑顯示圖片
- 能設定 Resource Handler 或靜態資源路徑來提供外部圖片

## 課堂重點

- 錯誤做法：把伺服器或本機檔案系統路徑（如 `/Users/.../book1.png`）直接寫進 `<img>` 的 `src`，瀏覽器無法存取檔案系統路徑，只能透過 HTTP 網址讀取圖片
- 正確做法一：實作 `WebMvcConfigurer`，覆寫 `addResourceHandlers`，把某個 URL 模式（如 `/images/**`）對應到本機資料夾，資料夾路徑用 `file:` 前綴並可從設定值（如 `upload.directory`）讀取
- 在 Thymeleaf 可用 `th:src="@{/images/{file}(file=${book.imageName})}"`，依資料庫存的檔名組出圖片網址，例如 `abc.png` 會變成 `http://localhost:8080/images/abc.png`
- 正確做法二：設定 `spring.web.resources.static-locations` 指向一個 `file:` 路徑，該資料夾會被視為額外的靜態資源來源，檔案可直接從根路徑（`/`）存取

## 常見問題

- 圖片 404 時，優先檢查 Resource Handler 對應的 URL 前綴與實際存放路徑是否一致
