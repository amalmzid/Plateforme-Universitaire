package com.univ.rest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Db {
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/universite_db?useUnicode=true&characterEncoding=UTF-8");
    private static final String USER = System.getProperty("db.user", "root");
    private static final String PASS = System.getProperty("db.password", "");

    private Db() {}

    public static Connection cx() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
