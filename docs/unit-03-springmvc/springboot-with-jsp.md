# Spring Boot 搭配 JSP

> 原始講義：https://hackmd.io/awVwVjfsRMmx8-ZQJXOHqA

## 學習目標

- 了解在 Spring Boot 專案中整合 JSP 的額外設定
- 熟悉 JSTL 的基本用法

## 課堂重點

- 官方建議使用 Thymeleaf，因為 JSP 容易混雜 Java 與 HTML、不利維護與測試；但維護既有 JSP 專案或團隊熟悉 JSP 時仍可考慮使用
- 需加入 `spring-boot-starter-web`（已含 Spring MVC，不需 `web.xml`／`servlet.xml`）與 `tomcat-embed-jasper`（JSP 解析引擎，因為內嵌 Tomcat 預設不支援 JSP），且 `tomcat-embed-jasper` 不建議手動指定版本
- Spring Boot 的 starter 專案預設沒有 `webapp` 資料夾，需自行建立 `src/main/webapp/WEB-INF/views/` 並把 JSP 檔案放進去
- 在 `application.properties` 設定 View 前後綴：`spring.mvc.view.prefix=/WEB-INF/views/`、`spring.mvc.view.suffix=.jsp`
- Controller 寫法與標準 SpringMVC 相同；若手動對應 `"/"`，會覆蓋 Spring Boot 預設的 welcome page 機制
- 使用 JSTL：Spring 6 以後需加入 Jakarta 版本的 JSTL API（3.0.2）與 Glassfish 實作（3.0.1），並在 JSP 宣告 `c` taglib，搭配 `<c:forEach>` 與 `${...}` 顯示資料

## 常見問題

- 若畫面空白或抓不到 JSP，先確認 `webapp/WEB-INF/views/` 路徑與 `view.prefix`／`view.suffix` 設定是否一致
