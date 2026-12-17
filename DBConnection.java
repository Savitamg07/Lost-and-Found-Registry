package com.lostfound.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Provides JDBC connections to the MySQL database using settings
 * loaded from db.properties.
 */
public class DBConnection {

    private static final Properties PROPERTIES = new Properties();
    private static String url;
    private static String username;
    private static String password;
    private static String driver;
    private static String adminRegistrationCode;

    static {
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("db.properties not found on classpath.");
            }
            PROPERTIES.load(input);
            driver = PROPERTIES.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            url = PROPERTIES.getProperty("db.url");
            username = PROPERTIES.getProperty("db.username");
            password = PROPERTIES.getProperty("db.password", "");
            adminRegistrationCode = PROPERTIES.getProperty("admin.registration.code", "CAMPUS-ADMIN-2026");

            Class.forName(driver);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load db.properties: " + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Add mysql-connector-j JAR to WEB-INF/lib.", e);
        }
    }

    private DBConnection() {
        // Utility class
    }

    /**
     * Opens and returns a new JDBC Connection to lost_found_registry.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Returns the configured admin registration secret code.
     */
    public static String getAdminRegistrationCode() {
        return adminRegistrationCode;
    }
}
