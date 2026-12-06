package com.juitlearn.example.legacy;

import com.juitlearn.example.legacy.util.JdbcUtil;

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
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 這個範例的啟動進入點，扮演著跟其他範例的 {@code @SpringBootApplication}
 * 進入點一樣的角色：在 VS Code 直接對這支 {@code main} 方法按「Run」，或在
 * 專案目錄下執行 {@code mvn compile exec:java}，就能啟動。
 *
 * <p>這裡沒有 Spring Boot 幫忙組裝內嵌伺服器，所以要自己手動：
 * (1) 用最原始的 JDBC 把 H2 資料庫初始化好；
 * (2) 建立一個內嵌的 Tomcat，指到 {@code src/main/webapp} 當作網站根目錄；
 * (3) 把 Maven 編譯出來的 {@code target/classes}（{@link ProductServlet} 等類別）
 *     掛進 Tomcat 的 {@code WEB-INF/classes} 虛擬路徑，Servlet 才找得到。</p>
 */
public final class Main {

    /** 內嵌 Tomcat 監聽的連接埠，跟其他 Spring Boot 範例一致，預設 8080。 */
    private static final int PORT = 8080;

    private Main() {
    }

    /**
     * 程式進入點：先初始化資料庫，再啟動內嵌 Tomcat 並等待連線。
     *
     * @param args 命令列參數（本範例未使用）
     * @throws Exception 初始化資料庫或啟動伺服器失敗時拋出
     */
    public static void main(String[] args) throws Exception {
        initDatabase();

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(PORT);
        // 內嵌 Tomcat 需要一個工作目錄放暫存檔，用系統暫存資料夾即可，不影響專案本身。
        tomcat.setBaseDir(Files.createTempDirectory("legacy-jsp-servlet-crud").toString());
        tomcat.getConnector();

        // 網站根目錄指到 src/main/webapp（JSP、web.xml 都放這裡），
        // 假設是在專案根目錄下執行（VS Code Run／mvn exec:java 都是這樣）。
        String webappDir = Paths.get("src/main/webapp").toAbsolutePath().toString();
        Context context = tomcat.addWebapp("", webappDir);

        // 把 Maven 編譯出來的 class 檔（target/classes）掛到 WEB-INF/classes，
        // 這樣 ProductServlet 才能被 Tomcat 找到並載入——
        // 因為我們沒有照傳統 war 的樣子把 class 檔放在 src/main/webapp/WEB-INF/classes 底下。
        String classesDir = Paths.get("target/classes").toAbsolutePath().toString();
        WebResourceRoot resources = new StandardRoot(context);
        resources.addPreResources(
                new DirResourceSet(resources, "/WEB-INF/classes", classesDir, "/"));
        context.setResources(resources);

        // 讓這個 webapp 的 class loader 優先委派給目前執行 Main 的 classpath
        // （也就是 Maven／IDE 已經幫我們準備好的 H2、JSTL 等相依套件），
        // 不然 Tomcat 預設只會去 WEB-INF/lib 找，而我們沒有把 jar 複製到那裡。
        ((StandardContext) context).setDelegate(true);
        // 明確指定「父 class loader」就是載入 Main 的那一個：
        // 用 mvn exec:java 啟動時，Tomcat／H2／JSTL 的 jar 都在 Maven 建立的 class loader 裡，
        // 而不是 JVM 預設的 system class loader；不指定的話 webapp 會找不到 Tomcat 自己的類別
        // （例如解析 web.xml 時的 ServletDef），整個 webapp 啟動失敗，所有網址都回 404。
        context.setParentClassLoader(Main.class.getClassLoader());

        tomcat.start();
        System.out.println("legacy-jsp-servlet-crud 啟動完成：http://localhost:" + PORT + "/products");
        tomcat.getServer().await();
    }

    /**
     * 用最原始的 JDBC 連線，依序執行建表（schema.sql）與測試資料（data.sql）腳本，
     * 讓應用程式一啟動就有資料可以看。腳本資料夾（H2 或 MySQL）由 {@link JdbcUtil} 的旗標決定。
     *
     * <p>MySQL 的資料在重啟後仍會保留，所以測試資料只在 {@code product} 資料表是空的時候才灌，
     * 避免每次啟動都重複新增。H2 是 in-memory，啟動時一定是空的，行為與原本相同。</p>
     *
     * @throws Exception 連線或執行 SQL 腳本失敗時拋出
     */
    private static void initDatabase() throws Exception {
        Path scriptDir = Paths.get(JdbcUtil.getScriptDir());
        try (Connection conn = JdbcUtil.getConnection()) {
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
     * 讀取一個純文字的 SQL 腳本檔，用分號切開後逐一執行——這是手寫 JDBC
     * 最陽春的做法，沒有任何 SQL 腳本執行工具幫忙（例如 Spring Boot 的
     * {@code spring.sql.init}）。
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
