package com.lifeline.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Reusable database utility class managing the HikariCP connection pool
 * and providing JDBC connection retrieval, cleanup, and transaction support.
 */
public final class DatabaseUtil {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseUtil.class);
    private static volatile DataSource dataSource;
    private static final Object lock = new Object();

    private DatabaseUtil() {
        // Utility class
    }

    /**
     * Initializes or returns the existing DataSource instance.
     * Configuration precedence:
     * 1. Environment variables (DB_URL, DB_USERNAME, DB_PASSWORD)
     * 2. System properties (db.url, db.username, db.password)
     * 3. classpath:db.properties
     */
    public static DataSource getDataSource() {
        if (dataSource == null) {
            synchronized (lock) {
                if (dataSource == null) {
                    dataSource = initDataSource();
                }
            }
        }
        return dataSource;
    }

    /**
     * Allows setting a custom DataSource (e.g. In-memory H2 DataSource for unit/integration tests).
     */
    public static void setDataSource(DataSource customDataSource) {
        synchronized (lock) {
            if (dataSource instanceof HikariDataSource hds && !hds.isClosed()) {
                hds.close();
            }
            dataSource = customDataSource;
        }
    }

    private static DataSource initDataSource() {
        Properties props = new Properties();

        // 1. Load from db.properties if present
        try (InputStream is = DatabaseUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                props.load(is);
                logger.info("Loaded database configuration from classpath:db.properties");
            } else {
                logger.warn("db.properties not found on classpath, checking environment variables.");
            }
        } catch (Exception e) {
            logger.warn("Could not read db.properties: {}", e.getMessage());
        }

        // 2. Resolve configuration parameters with fallback
        String driver = getFirstNonBlank(
                System.getProperty("db.driver"),
                System.getenv("DB_DRIVER"),
                props.getProperty("db.driver"),
                "com.mysql.cj.jdbc.Driver"
        );

        String url = getFirstNonBlank(
                System.getProperty("db.url"),
                System.getenv("DB_URL"),
                props.getProperty("db.url"),
                "jdbc:mysql://localhost:3306/lifeline_blood_bank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8"
        );

        String username = getFirstNonBlank(
                System.getProperty("db.username"),
                System.getenv("DB_USERNAME"),
                props.getProperty("db.username"),
                "root"
        );

        String password = getFirstNonBlank(
                System.getProperty("db.password"),
                System.getenv("DB_PASSWORD"),
                props.getProperty("db.password"),
                "root"
        );

        int maxPoolSize = 10;
        try {
            String poolVal = getFirstNonBlank(
                    System.getProperty("db.pool.maximumPoolSize"),
                    System.getenv("DB_POOL_MAX_SIZE"),
                    props.getProperty("db.pool.maximumPoolSize")
            );
            if (poolVal != null) maxPoolSize = Integer.parseInt(poolVal.trim());
        } catch (NumberFormatException ignored) {}

        HikariConfig config = new HikariConfig();
        config.setDriverClassName(driver);
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(maxPoolSize);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setPoolName("LifeLineHikariPool");

        // Performance optimizations for MySQL
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("useServerPrepStmts", "true");

        logger.info("Initializing HikariCP connection pool for URL: {}", url);
        return new HikariDataSource(config);
    }

    private static String getFirstNonBlank(String... values) {
        if (values == null) return null;
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return null;
    }

    /**
     * Retrieves an active database connection from the connection pool.
     */
    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    /**
     * Safely closes a Connection, Statement, and ResultSet.
     */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        close(rs);
        close(stmt);
        close(conn);
    }

    public static void close(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                logger.error("Error closing ResultSet", e);
            }
        }
    }

    public static void close(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                logger.error("Error closing Statement", e);
            }
        }
    }

    public static void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.error("Error closing Connection", e);
            }
        }
    }

    /**
     * Safely rolls back a database transaction.
     */
    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                logger.error("Error during transaction rollback", e);
            }
        }
    }

    /**
     * Closes the DataSource pool when shutting down.
     */
    public static void shutdown() {
        synchronized (lock) {
            if (dataSource instanceof HikariDataSource hds && !hds.isClosed()) {
                hds.close();
                logger.info("HikariCP connection pool shut down successfully.");
            }
            dataSource = null;
        }
    }
}
