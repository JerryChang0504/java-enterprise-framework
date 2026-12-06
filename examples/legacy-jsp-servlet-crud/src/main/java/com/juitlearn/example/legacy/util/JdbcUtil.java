package com.juitlearn.example.legacy.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC 連線的集中管理處：連線字串、帳號、密碼與「開連線」的動作都放在這裡，
 * {@code Main}（啟動時初始化資料庫）與 {@code ProductDao}（執行 CRUD）共用同一份設定。
 *
 * <p>
 * 這是傳統 J2EE 很常見的手寫工具類別（常叫 {@code DBUtil}／{@code JdbcUtil}）。
 * 它仍然沒有連線池——每次 {@link #getConnection()} 都是新開一條連線，由呼叫端負責關閉。
 * 對照 Spring Boot：這就是 {@code application.properties} 裡
 * {@code spring.datasource.*}
 * 加上自動配置的 {@code DataSource} 所做的事。
 * </p>
 *
 * <h2>切換資料庫（H2 ⇄ MySQL）</h2>
 * 只要改 {@link #DB_TYPE} 這個旗標，連線字串、帳號密碼與 SQL 腳本資料夾都會一起切換，
 * 其他程式碼（{@code ProductDao}、Servlet、JSP）完全不用動。有兩種方式：
 * <ol>
 * <li>直接把 {@code DB_TYPE} 的預設值由 {@code "h2"} 改成 {@code "mysql"}；</li>
 * <li>不改程式碼，啟動時加 JVM 參數：{@code mvn compile exec:java -Ddb.type=mysql}
 * （VS Code 則在 launch.json 的 {@code vmArgs} 加 {@code -Ddb.type=mysql}）。</li>
 * </ol>
 * 使用 MySQL 前請先安裝並啟動 MySQL，並依你的環境修改下方 {@code MYSQL_USER}／{@code MYSQL_PASSWORD}。
 */
public final class JdbcUtil {

  /**
   * 資料庫類型旗標：{@code "h2"}（預設，in-memory，免安裝）或 {@code "mysql"}。
   * 可用 JVM 參數 {@code -Ddb.type=mysql} 覆蓋，不必改程式碼。
   */
  private static final String DB_TYPE = System.getProperty("db.type", "h2");

  // ---------- H2 設定 ----------

  /** H2 in-memory 連線字串；DB_CLOSE_DELAY=-1 讓資料庫在 JVM 存活期間都不會被關閉。 */
  private static final String H2_URL = "jdbc:h2:mem:legacydb;DB_CLOSE_DELAY=-1";

  /** H2 預設帳號。 */
  private static final String H2_USER = "sa";

  /** H2 預設密碼（空字串）。 */
  private static final String H2_PASSWORD = "";

  // ---------- MySQL 設定 ----------

  /**
   * MySQL 連線字串。{@code createDatabaseIfNotExist=true} 會在資料庫不存在時自動建立 legacydb，
   * 不必先手動 CREATE DATABASE；{@code characterEncoding=UTF-8} 避免中文亂碼。
   */
  private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/gjun"
      + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
      + "&characterEncoding=UTF-8&serverTimezone=Asia/Taipei";

  /** MySQL 帳號：請改成你自己的。 */
  private static final String MYSQL_USER = "root";

  /** MySQL 密碼：請改成你自己的。 */
  private static final String MYSQL_PASSWORD = "1234";

  private JdbcUtil() {
  }

  /**
   * 目前是否使用 MySQL。
   *
   * @return {@code DB_TYPE} 為 {@code mysql}（不分大小寫）時回傳 {@code true}
   */
  public static boolean isMysql() {
    return "mysql".equalsIgnoreCase(DB_TYPE);
  }

  /**
   * 取得目前資料庫對應的 SQL 腳本資料夾，供 {@code Main} 執行 {@code schema.sql}／{@code data.sql}。
   *
   * @return {@code src/main/resources/sql/mysql} 或
   *         {@code src/main/resources/sql/h2}
   */
  public static String getScriptDir() {
    return "src/main/resources/sql/" + (isMysql() ? "mysql" : "h2");
  }

  /**
   * 開啟一個新的資料庫連線，依 {@code DB_TYPE} 旗標連到 H2 或 MySQL。
   *
   * @return 新建立的 JDBC 連線，使用完畢須由呼叫端自行關閉（配合 try-with-resources）
   * @throws SQLException 連線失敗時拋出
   */
  public static Connection getConnection() throws SQLException {
    if (isMysql()) {
      return DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD);
    }
    return DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
  }
}
