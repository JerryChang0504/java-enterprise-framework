# MyBatis 框架應用

> 原始講義：https://hackmd.io/JZrNH8OuRYSOmHT_ejMFsQ

## 學習目標

- 理解 MyBatis 與 JPA 在開發方式上的差異
- 熟悉註解式與 XML Mapper 兩種寫法，以及動態 SQL 與快取機制

## 課堂重點

- MyBatis 是半自動的 Java 持久化框架：POJO、SQL、映射都由開發者自己撰寫，透過 XML 或註解把 Java 方法對應到 SQL 語句
- 依賴：使用 `mybatis-spring-boot-starter` 整合 Spring Boot
- 註解式 CRUD（適合簡單 SQL）：定義 POJO（如 `BookDto`）承載查詢結果；建立 `@Mapper` 介面，用 `@Select`／`@Insert`／`@Update`／`@Delete` 搭配 SQL，`#{param}` 佔位符的作用類似 JDBC 的 `?`；新增／更新／刪除回傳影響筆數；開啟 `map-underscore-to-camel-case` 可自動把 `BUY_DATE` 對應成 `buyDate`；多表資料需分別執行新增（子表需要父表產生的主鍵）；用 `@Options(useGeneratedKeys = true, keyProperty = "id")` 取得自動產生的主鍵；`@MapperScan` 可一次註冊多個 Mapper 介面
- XML Mapper（適合複雜或動態 SQL）：Mapper 介面不寫 SQL 註解，改用 `mybatis.mapper-locations` 設定 XML 位置；XML 的 `namespace` 需對應介面完整類別名稱，`id` 對應方法名稱；`<select>`／`<insert>`／`<update>`／`<delete>` 搭配 `resultType`、`parameterType`、`useGeneratedKeys`；`<set>` 用在更新語句中可跳過空白欄位並正確處理逗號；`<resultMap>` 處理欄位名稱不一致、巢狀物件、以及一對多結果（`<collection>`，用 `<id>` 辨識不同的父物件）；`type-aliases-package` 可避免寫完整類別名稱
- 動態 SQL：`<if>` 依條件加入 SQL；`<choose>`／`<when>`／`<otherwise>` 類似 switch；`<where>` 只在需要時加上 WHERE 並自動去除多餘的 AND／OR；`<foreach>` 可依集合組出 IN 條件
- 快取：一級快取預設開啟，範圍是單一 SqlSession；二級快取預設關閉，範圍是 Mapper namespace，需加上 `<cache/>` 並讓物件實作 Serializable；新增／更新／刪除會清除快取
- Oracle 沒有自動遞增欄位，需改用序列取號（`SEQ_NAME.NEXTVAL`）
- 常見設定：駝峰命名對應、SQL 輸出到主控台、Mapper XML 位置、型別別名

## 常見問題

- 選擇註解式還是 XML Mapper，主要看 SQL 複雜度：簡單 SQL 用註解較快，複雜或需要動態組合的 SQL 建議改用 XML
