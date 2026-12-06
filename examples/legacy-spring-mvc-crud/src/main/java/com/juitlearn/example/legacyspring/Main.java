package com.juitlearn.example.legacyspring;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 這個範例的啟動進入點，扮演著跟其他範例的 {@code @SpringBootApplication}
 * 進入點一樣的角色：在 VS Code 直接對這支 {@code main} 方法按「Run」，或在
 * 專案目錄下執行 {@code mvn compile exec:java}，就能啟動。
 *
 * <p>這裡已經有 Spring 的 IoC 容器（{@code ContextLoaderListener} +
 * {@code DispatcherServlet} 會在 Tomcat 啟動、載入 web.xml 時自動建立），
 * 但還是沒有 Spring Boot，所以跟 legacy-jsp-servlet-crud 一樣，
 * 內嵌伺服器本身要自己手動組裝：
 * (1) 用最原始的 JDBC 把資料庫初始化好（Spring Framework 本身不提供
 *     {@code spring.sql.init} 這種自動執行 schema.sql／data.sql 的機制，
 *     那是 Spring Boot 才有的功能）；
 * (2) 把 {@code db.type} 這個 JVM 參數同時轉成 Spring 的
 *     {@code spring.profiles.active}，讓 applicationContext.xml 裡
 *     對應的 {@code <beans profile="...">} 區塊生效；
 * (3) 建立一個內嵌的 Tomcat，指到 {@code src/main/webapp} 當作網站根目錄；
 * (4) 把 Maven 編譯出來的 {@code target/classes}（Controller／Service／Dao 等類別）
 *     掛進 Tomcat 的 {@code WEB-INF/classes} 虛擬路徑，Spring 才找得到這些類別。
 * 第 (3)(4) 步與 legacy-jsp-servlet-crud 完全相同——這正是本範例要凸顯的重點：
 * Spring Framework solve 了容器內的 DI／MVC／JdbcTemplate，但「容器本身怎麼跑起來」
 * 這件事，Spring Framework 並不管，要到 Spring Boot 才會被自動化掉。</p>
 */
public final class Main {

    /** 內嵌 Tomcat 監聽的連接埠，跟其他範例一致，預設 8080。 */
    private static final int PORT = 8080;

    private Main() {
    }

    /**
     * 程式進入點：決定資料庫類型、同步到 Spring Profile、初始化資料庫，
     * 最後啟動內嵌 Tomcat 並等待連線。
     *
     * @param args 命令列參數（本範例未使用）
     * @throws Exception 初始化資料庫或啟動伺服器失敗時拋出
     */
    public static void main(String[] args) throws Exception {
        // 單一旗標同時控制「這支 Main 自己要連哪個資料庫」與
        // 「Spring 容器要套用哪個 Bean Profile」，兩邊才不會不同步。
        // 用法跟 legacy-jsp-servlet-crud 的 JdbcUtil 完全一樣：
        // mvn compile exec:java -Ddb.type=mysql
        String dbType = System.getProperty("db.type", "h2");
        System.setProperty("spring.profiles.active", dbType);

        initDatabase(dbType);

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(PORT);
        // 內嵌 Tomcat 需要一個工作目錄放暫存檔，用系統暫存資料夾即可，不影響專案本身。
        tomcat.setBaseDir(Files.createTempDirectory("legacy-spring-mvc-crud").toString());
        tomcat.getConnector();

        // 網站根目錄指到 src/main/webapp（JSP、web.xml、dispatcher-servlet.xml 都放這裡），
        // 假設是在專案根目錄下執行（VS Code Run／mvn exec:java 都是這樣）。
        String webappDir = Paths.get("src/main/webapp").toAbsolutePath().toString();
        Context context = tomcat.addWebapp("", webappDir);

        // 把 Maven 編譯出來的 class 檔（target/classes）掛到 WEB-INF/classes，
        // 這樣 ProductController／ProductService／ProductDao 才能被 Tomcat 找到並載入——
        // 跟 legacy-jsp-servlet-crud 的理由完全相同。
        String classesDir = Paths.get("target/classes").toAbsolutePath().toString();
        WebResourceRoot resources = new StandardRoot(context);
        resources.addPreResources(
                new DirResourceSet(resources, "/WEB-INF/classes", classesDir, "/"));
        context.setResources(resources);

        // 讓這個 webapp 的 class loader 優先委派給目前執行 Main 的 classpath
        // （Maven／IDE 已經準備好的 Spring、H2、JSTL 等相依套件），
        // 並明確指定「父 class loader」就是載入 Main 的那一個——
        // 跟 legacy-jsp-servlet-crud 一樣，這是修正「webapp 啟動失敗、所有網址都回 404」
        // 這個 class loader 問題的關鍵兩行。
        ((StandardContext) context).setDelegate(true);
        context.setParentClassLoader(Main.class.getClassLoader());

        tomcat.start();
        System.out.println("legacy-spring-mvc-crud 啟動完成（db.type=" + dbType
                + "）：http://localhost:" + PORT + "/products");
        tomcat.getServer().await();
    }

    /**
     * 用最原始的 JDBC 連線，依序執行建表（schema.sql）與測試資料（data.sql）腳本，
     * 讓應用程式一啟動就有資料可以看。
     *
     * <p>這裡刻意直接用 {@link DriverManager} 連線，而不是透過 Spring 容器的
     * {@code dataSource} Bean——因為這段程式碼在 Spring 容器建立「之前」就要執行
     * （容器要等 Tomcat 載入 web.xml 的 ContextLoaderListener 才會啟動）。連線參數
     * 因此需要跟 applicationContext.xml 裡對應 profile 的 {@code dataSource} 設定
     * 手動保持一致；這正是「沒有 Spring Boot 自動初始化資料庫」所需付出的代價，
     * 也是 README.md 會特別點出的限制。</p>
     *
     * @param dbType 資料庫類型（{@code "h2"} 或 {@code "mysql"}）
     * @throws Exception 連線或執行 SQL 腳本失敗時拋出
     */
    private static void initDatabase(String dbType) throws Exception {
        boolean mysql = "mysql".equalsIgnoreCase(dbType);
        Path scriptDir = Paths.get("src/main/resources/sql/" + (mysql ? "mysql" : "h2"));

        try (Connection conn = mysql
                ? DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/gjun?createDatabaseIfNotExist=true"
                                + "&useSSL=false&allowPublicKeyRetrieval=true"
                                + "&characterEncoding=UTF-8&serverTimezone=Asia/Taipei",
                        "root", "1234")
                : DriverManager.getConnection(
                        "jdbc:h2:mem:legacyspringdb;DB_CLOSE_DELAY=-1", "sa", "")) {
            runScript(conn, scriptDir.resolve("schema.sql"));
            if (isProductTableEmpty(conn)) {
                runScript(conn, scriptDir.resolve("data.sql"));
            }
        }
    }

    /**
     * 檢查 {@code product} 資料表是否沒有任何資料。
     *
     * @param conn 資料庫連線
     * @return 沒有任何商品時回傳 {@code true}
     * @throws Exception 查詢失敗時拋出
     */
    private static boolean isProductTableEmpty(Connection conn) throws Exception {
        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM product")) {
            rs.next();
            return rs.getLong(1) == 0;
        }
    }

    /**
     * 讀取一個純文字的 SQL 腳本檔，用分號切開後逐一執行。
     *
     * @param conn       要執行腳本的資料庫連線
     * @param scriptPath SQL 腳本檔案路徑
     * @throws Exception 讀檔或執行 SQL 失敗時拋出
     */
    private static void runScript(Connection conn, Path scriptPath) throws Exception {
        String sql = Files.readString(scriptPath);
        try (Statement statement = conn.createStatement()) {
            for (String part : sql.split(";")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        }
    }
}
