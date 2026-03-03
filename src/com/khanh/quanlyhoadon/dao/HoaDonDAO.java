package com.khanh.quanlyhoadon.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.khanh.quanlyhoadon.config.DatabaseHelper;
import com.khanh.quanlyhoadon.model.ChiTietHoaDon;
import com.khanh.quanlyhoadon.model.HoaDon;

public class HoaDonDAO {

	public List<HoaDon> layTatCa() {
		List<HoaDon> list = new ArrayList<>();
		String sql = "SELECT hd.*, kh.HoTen as TenKhachHang " + "FROM HoaDon hd "
				+ "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " + "ORDER BY hd.MaHoaDon DESC";

		try (Connection conn = DatabaseHelper.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				HoaDon hd = mapToHoaDon(rs);
				list.add(hd);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
	}

	public List<HoaDon> timKiem(String tuKhoa) {
		List<HoaDon> list = new ArrayList<>();
		String sql = "SELECT hd.*, kh.HoTen as TenKhachHang " + "FROM HoaDon hd "
				+ "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang "
				+ "WHERE kh.HoTen LIKE ? OR hd.MaHoaDon LIKE ? OR hd.GhiChu LIKE ?";

		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, "%" + tuKhoa + "%");
			pstmt.setString(2, "%" + tuKhoa + "%");
			pstmt.setString(3, "%" + tuKhoa + "%");

			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add(mapToHoaDon(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
	}

	public HoaDon layTheoMa(int maHoaDon) {
		String sql = "SELECT hd.*, kh.HoTen as TenKhachHang " + "FROM HoaDon hd "
				+ "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " + "WHERE hd.MaHoaDon = ?";
		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, maHoaDon);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				return mapToHoaDon(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public int taoHoaDon(HoaDon hd) {
		String sql = "INSERT INTO HoaDon(MaKhachHang, NgayLap, TongTien, GhiChu) VALUES(?, ?, ?, ?)";

		try (Connection conn = DatabaseHelper.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			pstmt.setObject(1, hd.getMaKhachHang());
			pstmt.setString(2, hd.getNgayLap());
			pstmt.setDouble(3, hd.getTongTien());
			pstmt.setString(4, hd.getGhiChu());

			int affectedRows = pstmt.executeUpdate();
			if (affectedRows > 0) {
				try (ResultSet rs = pstmt.getGeneratedKeys()) {
					if (rs.next()) {
						return rs.getInt(1);
					}
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return -1;
	}

	public boolean capNhatHoaDon(HoaDon hd, List<ChiTietHoaDon> listChiTietMoi) {
		Connection conn = null;
		PreparedStatement psGetOld = null;
		PreparedStatement psRestoreStock = null;
		PreparedStatement psUpdateHD = null;
		PreparedStatement psDeleteOldDetails = null;
		PreparedStatement psInsertDetail = null;
		PreparedStatement psDeductStock = null;

		try {
			conn = DatabaseHelper.getConnection();
			conn.setAutoCommit(false);

			String sqlGetOld = "SELECT MaSanPham, SoLuong FROM ChiTietHoaDon WHERE MaHoaDon = ?";
			psGetOld = conn.prepareStatement(sqlGetOld);
			psGetOld.setInt(1, hd.getMaHoaDon());
			var rs = psGetOld.executeQuery();

			String sqlRestoreStock = "UPDATE SanPham SET SoLuongTonKho = SoLuongTonKho + ? WHERE MaSanPham = ?";
			psRestoreStock = conn.prepareStatement(sqlRestoreStock);

			while (rs.next()) {
				int maSP = rs.getInt("MaSanPham");
				int soLuongCu = rs.getInt("SoLuong");

				psRestoreStock.setInt(1, soLuongCu);
				psRestoreStock.setInt(2, maSP);
				psRestoreStock.executeUpdate();
			}

			String sqlUpdateHD = "UPDATE HoaDon SET MaKhachHang=?, NgayLap=?, TongTien=?, GhiChu=? WHERE MaHoaDon=?";
			psUpdateHD = conn.prepareStatement(sqlUpdateHD);
			if (hd.getMaKhachHang() != null) {
				psUpdateHD.setInt(1, hd.getMaKhachHang());
			} else {
				psUpdateHD.setNull(1, java.sql.Types.INTEGER);
			}
			psUpdateHD.setString(2, hd.getNgayLap());
			psUpdateHD.setDouble(3, hd.getTongTien());
			psUpdateHD.setString(4, hd.getGhiChu());
			psUpdateHD.setInt(5, hd.getMaHoaDon());
			psUpdateHD.executeUpdate();

			String sqlDeleteOld = "DELETE FROM ChiTietHoaDon WHERE MaHoaDon = ?";
			psDeleteOldDetails = conn.prepareStatement(sqlDeleteOld);
			psDeleteOldDetails.setInt(1, hd.getMaHoaDon());
			psDeleteOldDetails.executeUpdate();

			String sqlInsertDetail = "INSERT INTO ChiTietHoaDon (MaHoaDon, MaSanPham, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";
			String sqlDeductStock = "UPDATE SanPham SET SoLuongTonKho = SoLuongTonKho - ? WHERE MaSanPham = ?";

			psInsertDetail = conn.prepareStatement(sqlInsertDetail);
			psDeductStock = conn.prepareStatement(sqlDeductStock);

			for (ChiTietHoaDon ct : listChiTietMoi) {
				psInsertDetail.setInt(1, hd.getMaHoaDon());
				psInsertDetail.setInt(2, ct.getMaSanPham());
				psInsertDetail.setInt(3, ct.getSoLuong());
				psInsertDetail.setDouble(4, ct.getDonGia());
				psInsertDetail.setDouble(5, ct.getThanhTien());
				psInsertDetail.executeUpdate();

				psDeductStock.setInt(1, ct.getSoLuong());
				psDeductStock.setInt(2, ct.getMaSanPham());
				psDeductStock.executeUpdate();
			}

			conn.commit();
			return true;

		} catch (Exception e) {
			e.printStackTrace();
			try {
				if (conn != null)
					conn.rollback();
			} catch (Exception ex) {
			}
			return false;
		} finally {
			try {
				if (psGetOld != null)
					psGetOld.close();
			} catch (Exception e) {
			}
			try {
				if (psRestoreStock != null)
					psRestoreStock.close();
			} catch (Exception e) {
			}
			try {
				if (psUpdateHD != null)
					psUpdateHD.close();
			} catch (Exception e) {
			}
			try {
				if (psDeleteOldDetails != null)
					psDeleteOldDetails.close();
			} catch (Exception e) {
			}
			try {
				if (psInsertDetail != null)
					psInsertDetail.close();
			} catch (Exception e) {
			}
			try {
				if (psDeductStock != null)
					psDeductStock.close();
			} catch (Exception e) {
			}
			try {
				if (conn != null)
					conn.close();
			} catch (Exception e) {
			}
		}
	}

	public boolean themChiTiet(ChiTietHoaDon ct) {
		String sql = "INSERT INTO ChiTietHoaDon(MaHoaDon, MaSanPham, SoLuong, DonGia, ThanhTien) VALUES(?, ?, ?, ?, ?)";
		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, ct.getMaHoaDon());
			pstmt.setInt(2, ct.getMaSanPham());
			pstmt.setInt(3, ct.getSoLuong());
			pstmt.setDouble(4, ct.getDonGia());
			pstmt.setDouble(5, ct.getThanhTien());

			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public List<ChiTietHoaDon> layChiTiet(int maHoaDon) {
		List<ChiTietHoaDon> list = new ArrayList<>();
		String sql = "SELECT ct.*, sp.TenSanPham, sp.DonVi " + "FROM ChiTietHoaDon ct "
				+ "JOIN SanPham sp ON ct.MaSanPham = sp.MaSanPham " + "WHERE ct.MaHoaDon = ?";

		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, maHoaDon);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				ChiTietHoaDon ct = new ChiTietHoaDon();
				ct.setMaHoaDon(rs.getInt("MaHoaDon"));
				ct.setMaSanPham(rs.getInt("MaSanPham"));
				ct.setTenSanPham(rs.getString("TenSanPham"));
				ct.setDonVi(rs.getString("DonVi"));
				ct.setSoLuong(rs.getInt("SoLuong"));
				ct.setDonGia(rs.getDouble("DonGia"));
				ct.setThanhTien(rs.getDouble("ThanhTien"));
				list.add(ct);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
	}

	public boolean xoa(int maHoaDon) {
		String sql = "DELETE FROM HoaDon WHERE MaHoaDon = ?";
		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, maHoaDon);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	private HoaDon mapToHoaDon(ResultSet rs) throws SQLException {
		HoaDon hd = new HoaDon();
		hd.setMaHoaDon(rs.getInt("MaHoaDon"));
		hd.setMaKhachHang(rs.getInt("MaKhachHang"));
		hd.setNgayLap(rs.getString("NgayLap"));
		hd.setTongTien(rs.getDouble("TongTien"));
		hd.setGhiChu(rs.getString("GhiChu"));
		hd.setTenKhachHang(rs.getString("TenKhachHang"));
		return hd;
	}
}