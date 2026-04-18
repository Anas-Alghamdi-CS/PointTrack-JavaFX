package com.example.project;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/StudentClub";
    private static final String USER = "root"; // اسم مستخدم قاعدة البيانات
    private static final String PASSWORD = ""; // كلمة المرور الخاصة بقاعدة البيانات

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
