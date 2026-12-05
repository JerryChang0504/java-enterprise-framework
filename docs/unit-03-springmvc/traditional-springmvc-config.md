# 傳統配置 SpringMVC

> 原始講義：https://hackmd.io/UGKJzfuTSGiF4xc7i4lUpw

## 學習目標

- 了解不用 Spring Boot 時，SpringMVC 需要手動配置哪些項目
- 熟悉 `web.xml`、ViewResolver 等傳統設定方式

## 課堂重點

- 傳統設定需要手動處理：`web.xml`、`DispatcherServlet`、Spring 設定檔、ViewResolver
- 建立標準 Maven 專案，加入 `spring-webmvc`（會一併帶入 core／context／web／beans）與 `jakarta.servlet-api`（scope 為 provided，Spring 5 以前用 `javax` 命名空間）
- `web.xml` 註冊一個 `DispatcherServlet` 並對應到 `/`，作為前端控制器接收所有請求，並設定 `load-on-startup` 讓伺服器啟動時就載入
- Spring 預設會尋找 `{servlet-name}-servlet.xml`，也可用 `contextConfigLocation` 自訂路徑；設定檔重點包含 `component-scan`（掃描註解類別）、`annotation-config`（啟用 `@Autowired` 等註解）、`InternalResourceViewResolver`（把 View 名稱對應到 JSP 路徑）
- WEB-INF 下的 JSP 無法直接用網址存取，只能透過 Controller 轉導
- Controller 用 `@Controller` + `@RequestMapping`（或 `@GetMapping`／`@PostMapping`）對應 URL 與方法，支援 Ant 萬用字元
- 資料傳遞可用 `HttpServletRequest`、`@RequestParam`、`@PathVariable`、POJO 綁定；畫面資料傳遞用 `Model`、`@ModelAttribute`、`ModelAndView`
- 連結組字串時要加上 `${pageContext.request.contextPath}` 或 JSTL `<c:url>`，否則會漏掉 context path
- Session 範圍的 Bean 可用 Scoped Proxy（`TARGET_CLASS`）注入
- 中文亂碼問題：加入 `CharacterEncodingFilter` 設定 UTF-8 並開啟 `forceEncoding`，對應 `/*`
- Servlet 3.0+ 之後可用 `WebApplicationInitializer` 以程式碼註冊 Servlet／Filter，取代 `web.xml`；再搭配一個 `@Configuration` 類別（`@ComponentScan` + ViewResolver Bean）取代 XML 設定檔

## 常見問題

- 這份講義是給「理解 MVC 運作原理」用的參照教材，實際專案仍建議採用 Spring Boot 自動配置
