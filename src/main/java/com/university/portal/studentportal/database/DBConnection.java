package com.university.portal.studentportal.database;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnection {

    private static final String PROPS_FILE = "/application.properties";
    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream in = DBConnection.class.getResourceAsStream(PROPS_FILE)) {
            Properties props = new Properties();
            if (in != null) {
                props.load(in);
                url = props.getProperty("db.url").trim();
                user = props.getProperty("db.user").trim();
                password = props.getProperty("db.password").trim();
            } else {
                System.err.println("Could not find " + PROPS_FILE + " on classpath.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws Exception {
        // Driver auto-registered via JDBC SPI for modern connectors; otherwise Class.forName(...) may be used.
        return DriverManager.getConnection(url, user, password);
    }

    // Quick test method
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Connected to database: " + conn.getMetaData().getURL());
            } else {
                System.out.println("Failed to obtain connection.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
