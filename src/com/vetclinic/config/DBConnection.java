package com.vetclinic.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages MySQL JDBC connections using configuration from config/db.properties.
 * Supports overriding via environment variables: VET_DB_URL, VET_DB_USER, VET_DB_PASSWORD.
 */
public final class DBConnection {

    private static final String DEFAULT_CONFIG_PATH = "config/db.properties";
    private static final String LOCAL_OVERRIDE_PATH = "config/db.local.properties";

    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/vet_clinic_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String driver;
    private static String url;
    private static String username;
    private static String password;
    private static boolean initialized = false;

    private DBConnection() {
    }

    private static synchronized void loadConfig() {
        if (initialized) {
            return;
        }

        Properties props = new Properties();
        loadPropertiesIfExists(props, DEFAULT_CONFIG_PATH);
        loadPropertiesIfExists(props, LOCAL_OVERRIDE_PATH);

        driver = getSetting("VET_DB_DRIVER", props, "db.driver", DEFAULT_DRIVER);
        url = getSetting("VET_DB_URL", props, "db.url", DEFAULT_URL);
        username = getSetting("VET_DB_USER", props, "db.username", DEFAULT_USER);
        password = getSetting("VET_DB_PASSWORD", props, "db.password", DEFAULT_PASSWORD);

        initialized = true;
    }

    private static void loadPropertiesIfExists(Properties props, String path) {
        try (InputStream in = new FileInputStream(path)) {
            props.load(in);
        } catch (IOException ignored) {
            // Optional file or running from a different directory; fallback defaults apply.
        }
    }

    private static String getSetting(String envKey, Properties props, String propKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String propVal = props.getProperty(propKey);
        if (propVal != null) {
            return propVal.trim();
        }
        return fallback;
    }

    /**
     * Opens and returns a new JDBC Connection to the configured MySQL database.
     */
    public static Connection getConnection() throws SQLException {
        loadConfig();
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver (" + driver + ") not found on classpath. "
                            + "Place mysql-connector-j-*.jar inside the lib/ folder and run again.",
                    e
            );
        }
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Returns the configured JDBC URL (without exposing the password).
     */
    public static String getUrl() {
        loadConfig();
        return url;
    }

    /**
     * Returns the configured database username.
     */
    public static String getUsername() {
        loadConfig();
        return username;
    }

    /**
     * Tests connectivity to MySQL and returns true if successful.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(5);
        } catch (SQLException e) {
            System.err.println("[DB Error] " + e.getMessage());
            return false;
        }
    }
}
