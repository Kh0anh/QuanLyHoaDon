package com.khanh.quanlyhoadon.config;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseHelper {
	// Đường dẫn database
    private static final String DB_URL = "jdbc:sqlite:database.sqlite3";
    // Đường dẫn chứa database schema sqlite3
    private static final String SCRIPT_PATH = "/database/schema.sql"; 

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /**
     * Khởi tạo database nếu không có.
     * Đọc file .sql từ resource và thực thi.
     */
    public static void initDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Đọc file từ schema từ resource
            InputStream is = DatabaseHelper.class.getResourceAsStream(SCRIPT_PATH);
            
            if (is == null) {
                System.err.println("Không tìm thấy schema tại: " + SCRIPT_PATH);
                return;
            }

            // Chuyển nội dung file thành String
            String sqlScript = new BufferedReader(new InputStreamReader(is))
                    .lines()
                    .collect(Collectors.joining("\n"));

            // Tách các lệnh bằng dấu chấm phẩy (để an toàn hơn khi chạy nhiều lệnh)
            String[] commands = sqlScript.split(";");

            for (String command : commands) {
                if (command.trim().isEmpty()) continue; // Bỏ qua dòng trống
                stmt.execute(command);
            }

            System.out.println("Đã khởi tạo DB thành công");

        } catch (Exception e) {
            System.err.println("Lỗi khởi tạo DB: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Unit Test
    public static void main(String[] args) {
    	// Test khởi tạo database
        initDatabase();
    }
}