package com.feedback.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the G18 SQLite database (G18_learning.db).
 */
public class DatabaseConnection {

    private static final String DEFAULT_DB_URL = "jdbc:sqlite:src/main/resources/G18_learning.db";
    private final String dbUrl;

    public DatabaseConnection() {
        this(DEFAULT_DB_URL);
    }

    public DatabaseConnection(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }
}
