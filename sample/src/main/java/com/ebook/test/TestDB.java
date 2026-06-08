package com.ebook.test;

import com.ebook.model.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class TestDB {

    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn != null) {
                System.out.println("✅ Database Connected Successfully!");
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("❌ Database Connection Failed!");
            System.out.println(e.getMessage());
        }
    }
}