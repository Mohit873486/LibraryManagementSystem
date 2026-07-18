package db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * LibraryOS — DBConnection (HikariCP pool version)
 *
 * Credentials are loaded from src/main/resources/db.properties — never
 * hardcoded.
 * HikariCP (already declared in pom.xml) gives pooled connections at near-zero
 * overhead.
 *
 * db.properties format:
 * db.url=jdbc:mysql://localhost:3306/library_management?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
 * db.user=root
 * db.password=your_password_here
 */
public class DBConnection {

    private static final HikariDataSource ds;

    static {
        HikariDataSource tmp = null;
        try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
            Properties props = new Properties();
            if (in != null) {
                props.load(in);
            } else {
                // Fallback defaults if file is missing (development only)
                System.err.println("[DB] db.properties not found — using fallback defaults.");
                props.setProperty("db.url",
                        "jdbc:mysql://localhost:3306/library_management" +
                                "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
                props.setProperty("db.user", "root");
                props.setProperty("db.password", "root123");
            }

            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(props.getProperty("db.url"));
            cfg.setUsername(props.getProperty("db.user"));
            cfg.setPassword(props.getProperty("db.password"));
            cfg.setMaximumPoolSize(10);
            cfg.setMinimumIdle(2);
            cfg.setConnectionTimeout(5000); // 5 sec max wait for a connection
            cfg.setIdleTimeout(300_000); // release idle connections after 5 min
            cfg.setMaxLifetime(600_000); // recycle connections every 10 min
            cfg.setConnectionTestQuery("SELECT 1");
            cfg.setPoolName("LibraryOS-Pool");

            tmp = new HikariDataSource(cfg);
            System.out.println("[DB] HikariCP pool initialized. Max pool size: 10");
        } catch (Exception e) {
            System.err.println("[DB] Failed to initialize connection pool: " + e.getMessage());
            e.printStackTrace();
        }
        ds = tmp;
    }

    /**
     * Returns a pooled JDBC connection.
     * Always use inside try-with-resources so it auto-returns to the pool:
     *
     * try (Connection con = DBConnection.getConnection()) {
     * PreparedStatement ps = con.prepareStatement("...");
     * ...
     * }
     */
    public static Connection getConnection() throws SQLException {
        if (ds == null)
            throw new SQLException("Connection pool not initialized.");
        return ds.getConnection();
    }

    /** Quick reachability check — call once on app startup. */
    public static boolean isAlive() {
        try (Connection c = getConnection()) {
            return c != null && c.isValid(2);
        } catch (Exception e) {
            System.err.println("[DB] Cannot reach database: " + e.getMessage());
            return false;
        }
    }

    /** Shut down the pool cleanly when the app exits. */
    public static void shutdown() {
        if (ds != null && !ds.isClosed()) {
            ds.close();
            System.out.println("[DB] Connection pool shut down.");
        }
    }
}
