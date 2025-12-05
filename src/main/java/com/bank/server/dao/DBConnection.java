package com.bank.server.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/bankingsystem";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        
        // ← THÊM: Set transaction isolation level cho an toàn
        conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
        
        return conn;
    }
}