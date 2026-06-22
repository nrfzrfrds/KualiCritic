/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kualicritic.util;

/**
 *
 * @author user
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place that opens a JDBC connection to the MySQL database used by
 * phpMyAdmin (kualicritic_db). Update DB_USER / DB_PASSWORD / DB_URL below to
 * match your local MySQL / XAMPP / WAMP setup.
 */
public class DBConnection {

    private static final String DB_URL
            = "jdbc:mysql://localhost:3306/kualicritic_db?useSSL=false&serverTimezone=UTC&permitMysqlScheme";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // default XAMPP/phpMyAdmin root password is empty
    
    // JDBC Driver
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(JDBC_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }

    private DBConnection() {
        // utility class - no instances
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
