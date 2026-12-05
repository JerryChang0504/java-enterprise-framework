# Java 企業框架實務

以 **Spring 技術棧**（Spring Framework、Spring Boot、Spring MVC、Spring Data JPA、MyBatis、AOP、Spring Batch）為主軸的企業級 Java 後端開發課程，總時數 **96 小時**。

本 Repository 為課程教材 Repo，內含講義、課堂範例、練習題，以及期末實作專案的入口文件。期末實作專案的程式碼放在另外兩個獨立 Repo：

- 後端：[capstone-backend](https://github.com/JerryChang0504/capstone-backend)
- 前端：[capstone-frontend](https://github.com/JerryChang0504/capstone-frontend)

## 目錄結構

```text
java-enterprise-framework/
├─ docs/
│  ├─ unit-00-env-setup/ ~ unit-10-spring-batch/   # 教學講義：逐單元說明文件
│  ├─ appendix/            # 附錄：DB 連線設定、MySQL／Oracle 安裝、Java 工具語法
│  └─ supplementary/       # 補充教材：設計模式、Stream API、Logger 等進階主題
├─ examples/       # 課堂範例：老師 demo / 學生跟打的小程式
├─ exercises/      # 學員練習題與參考解答
└─ capstone-project/
   ├─ README.md    # 連結到 capstone-backend / capstone-frontend
   └─ docs/        # 專案規格、API 文件、ER 圖（前後端共用）
```

## 課程單元

| 階段 | 單元 | 主題 |
|---|---|---|
| 環境與版控 | unit-00 | 環境設定、Git 介紹 |
| Spring 核心與 Boot | unit-01 ~ 02 | Spring 框架介紹、SpringBoot 介紹 |
| Web 層與樣板引擎 | unit-03 ~ 05 | SpringMVC、專案分層與 JPA 連線、Thymeleaf |
| API 與資料存取 | unit-06 ~ 07 | RESTful API、JdbcTemplate／Spring Data JPA／MyBatis |
| 進階整合 | unit-08 ~ 10 | Transaction、AOP、Spring Batch |

各單元對應的講義原始連結，請見 `docs/` 下各 `unit-NN/notes.md`。

## 附錄（docs/appendix/）

- DB 連線設定
- 安裝 MySQL
- 安裝 Oracle
- Java 工具語法

## 補充教材（docs/supplementary/）

- 設計模式
- 物件之間的關聯
- Oracle 資料庫使用設定
- 資料驗證
- Java Stream API
- BigDecimal 使用方式
- Logger 日誌
- 專案環境分工與打包
- 圖片呈現方式
- Spring Data JPA 關聯資料
- Java HTTP 後端調用 API
- EC

## 環境需求

- JDK 17+（Spring Boot 3.x / Spring 6 要求）
- Maven 或 Gradle
- Node.js（供期末專案前端使用）
- IDE：**VS Code**（開發示範主力，含 Extension Pack for Java + Spring Boot Extension Pack）；另備 **Spring Tool Suite (STS)** 供 Eclipse 相容性示範，細節見 `docs/unit-00-env-setup/notes.md`
