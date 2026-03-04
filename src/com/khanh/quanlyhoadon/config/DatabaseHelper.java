package com.khanh.quanlyhoadon.config;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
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

//			InputStream is = DatabaseHelper.class.getResourceAsStream(SCRIPT_PATH);
//
//			if (is == null) {
//				System.err.println("Không tìm thấy schema tại: " + SCRIPT_PATH);
//				return;
//			}
//
//			String sqlScript = new BufferedReader(new InputStreamReader(is)).lines().collect(Collectors.joining("\n"));
			
			String sqlScript = "PRAGMA foreign_keys = ON;\r\n"
					+ "\r\n"
					+ "-- 1. BẢNG KHÁCH HÀNG\r\n"
					+ "CREATE TABLE IF NOT EXISTS KhachHang (\r\n"
					+ "    MaKhachHang INTEGER PRIMARY KEY AUTOINCREMENT,\r\n"
					+ "    HoTen TEXT NOT NULL CHECK(length(HoTen) >= 2 AND length(HoTen) <= 50),\r\n"
					+ "    SoDienThoai TEXT NOT NULL UNIQUE CHECK(length(SoDienThoai) = 10),\r\n"
					+ "    Email TEXT,\r\n"
					+ "    DiaChi TEXT CHECK(length(DiaChi) <= 255),\r\n"
					+ "    GhiChu TEXT CHECK(length(GhiChu) <= 255),\r\n"
					+ "    NgayTao TEXT DEFAULT CURRENT_TIMESTAMP,\r\n"
					+ "    TrangThai INTEGER DEFAULT 1 NOT NULL -- 1: Hoạt động, 0: Ngưng hoạt động\r\n"
					+ ");\r\n"
					+ "\r\n"
					+ "-- 2. BẢNG SẢN PHẨM\r\n"
					+ "CREATE TABLE IF NOT EXISTS SanPham (\r\n"
					+ "    MaSanPham INTEGER PRIMARY KEY AUTOINCREMENT,\r\n"
					+ "    TenSanPham TEXT NOT NULL CHECK(length(TenSanPham) >= 2 AND length(TenSanPham) <= 100),\r\n"
					+ "    DonGia REAL NOT NULL CHECK(DonGia >= 0),\r\n"
					+ "    DonVi TEXT CHECK(length(DonVi) <= 20),\r\n"
					+ "    SoLuongTonKho INTEGER DEFAULT 0 CHECK(SoLuongTonKho >= 0),\r\n"
					+ "    HinhAnh TEXT,\r\n"
					+ "    MoTa TEXT CHECK(length(MoTa) <= 255),\r\n"
					+ "    TrangThai INTEGER DEFAULT 1 NOT NULL, -- 1: Hoạt động, 0: Ngưng bán\r\n"
					+ "    NgayTao TEXT DEFAULT CURRENT_TIMESTAMP\r\n"
					+ ");\r\n"
					+ "\r\n"
					+ "-- 3. BẢNG HÓA ĐƠN\r\n"
					+ "CREATE TABLE IF NOT EXISTS HoaDon (\r\n"
					+ "    MaHoaDon INTEGER PRIMARY KEY AUTOINCREMENT,\r\n"
					+ "    NgayLap TEXT DEFAULT CURRENT_TIMESTAMP NOT NULL,\r\n"
					+ "    MaKhachHang INTEGER,\r\n"
					+ "    GhiChu TEXT CHECK(length(GhiChu) <= 255),\r\n"
					+ "    TongTien REAL DEFAULT 0,\r\n"
					+ "    FOREIGN KEY (MaKhachHang) REFERENCES KhachHang(MaKhachHang)\r\n"
					+ "        ON DELETE SET NULL \r\n"
					+ "        ON UPDATE CASCADE\r\n"
					+ ");\r\n"
					+ "\r\n"
					+ "-- 4. BẢNG CHI TIẾT HÓA ĐƠN\r\n"
					+ "CREATE TABLE IF NOT EXISTS ChiTietHoaDon (\r\n"
					+ "    MaHoaDon INTEGER,\r\n"
					+ "    MaSanPham INTEGER,\r\n"
					+ "    SoLuong INTEGER NOT NULL CHECK(SoLuong > 0),\r\n"
					+ "    DonGia REAL NOT NULL CHECK(DonGia >= 0),\r\n"
					+ "    ThanhTien REAL,\r\n"
					+ "    PRIMARY KEY (MaHoaDon, MaSanPham),\r\n"
					+ "    FOREIGN KEY (MaHoaDon) REFERENCES HoaDon(MaHoaDon)\r\n"
					+ "        ON DELETE CASCADE \r\n"
					+ "        ON UPDATE CASCADE,\r\n"
					+ "    FOREIGN KEY (MaSanPham) REFERENCES SanPham(MaSanPham)\r\n"
					+ "        ON DELETE RESTRICT -- Không cho xóa SP nếu đã có trong hóa đơn\r\n"
					+ "        ON UPDATE CASCADE\r\n"
					+ ");";
			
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
}