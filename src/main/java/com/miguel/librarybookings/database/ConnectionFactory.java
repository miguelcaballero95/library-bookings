package com.miguel.librarybookings.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    private final String URL;
    private final String USER;
    private final String PASSWORD;

    public ConnectionFactory(String url, String user, String passowrd) {
        this.URL = url;
        this.USER = user;
        this.PASSWORD = passowrd;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
