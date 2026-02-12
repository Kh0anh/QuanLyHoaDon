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

	private static final String DB_URL = "jdbc:sqlite:database.sqlite3";

	private static final String SCRIPT_PATH = "/database/schema.sql";

	public static Connection getConnection() throws SQLException {
		Connection conn = DriverManager.getConnection(DB_URL);
		try (Statement stmt = conn.createStatement()) {
			stmt.execute("PRAGMA foreign_keys = ON;");
		}
		return conn;
	}

	public static void initDatabase() {
		try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

			InputStream is = DatabaseHelper.class.getResourceAsStream(SCRIPT_PATH);

			if (is == null) {
				System.err.println("Không tìm thấy schema tại: " + SCRIPT_PATH);
				return;
			}

			String sqlScript = new BufferedReader(new InputStreamReader(is)).lines().collect(Collectors.joining("\n"));

			String[] commands = sqlScript.split(";");

			for (String command : commands) {
				if (command.trim().isEmpty())
					continue;
				stmt.execute(command);
			}

			System.out.println("Đã khởi tạo DB thành công");

		} catch (Exception e) {
			System.err.println("Lỗi khởi tạo DB: " + e.getMessage());
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {

		initDatabase();
	}
}