package com.khanh.quanlyhoadon.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.khanh.quanlyhoadon.config.DatabaseHelper;
import com.khanh.quanlyhoadon.model.SanPham;

public class SanPhamDAO {

	public List<SanPham> layTatCa() {
		List<SanPham> list = new ArrayList<>();
		String sql = "SELECT * FROM SanPham WHERE TrangThai = 1 ORDER BY MaSanPham DESC";
		try (Connection conn = DatabaseHelper.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next())
				list.add(mapRow(rs));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
	}

	public boolean them(SanPham sp) {
		String sql = "INSERT INTO SanPham(TenSanPham, DonGia, SoLuongTonKho, DonVi, HinhAnh, MoTa) VALUES(?, ?, ?, ?, ?, ?)";
		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, sp.getTenSanPham());
			pstmt.setDouble(2, sp.getDonGia());
			pstmt.setInt(3, sp.getSoLuongTonKho());
			pstmt.setString(4, sp.getDonVi());
			pstmt.setString(5, sp.getHinhAnh());
			pstmt.setString(6, sp.getMoTa());
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public boolean sua(SanPham sp) {
		String sql = "UPDATE SanPham SET TenSanPham=?, DonGia=?, SoLuongTonKho=?, DonVi=?, HinhAnh=?, MoTa=? WHERE MaSanPham=?";
		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, sp.getTenSanPham());
			pstmt.setDouble(2, sp.getDonGia());
			pstmt.setInt(3, sp.getSoLuongTonKho());
			pstmt.setString(4, sp.getDonVi());
			pstmt.setString(5, sp.getHinhAnh());
			pstmt.setString(6, sp.getMoTa());
			pstmt.setInt(7, sp.getMaSanPham());
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public boolean xoa(int maSanPham) {
		String sql = "UPDATE SanPham SET TrangThai = 0 WHERE MaSanPham = ?";
		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, maSanPham);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public boolean kiemTraCoGiaoDich(int maSanPham) {

		String sql = "SELECT COUNT(*) FROM ChiTietHoaDon WHERE MaSanPham = ?";

		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, maSanPham);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					int count = rs.getInt(1);

					return count > 0;
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return false;
	}

	public List<SanPham> timKiem(String tuKhoa) {
		List<SanPham> list = new ArrayList<>();
		String sql = "SELECT * FROM SanPham WHERE TrangThai=1 AND (TenSanPham LIKE ? OR MaSanPham LIKE ? OR MoTa LIKE ?)";
		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			String key = "%" + tuKhoa + "%";
			pstmt.setString(1, key);
			pstmt.setString(2, key);
			pstmt.setString(3, key);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
				list.add(mapRow(rs));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
	}

	public SanPham layTheoId(int id) {
		String sql = "SELECT * FROM SanPham WHERE MaSanPham = ?";
		try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
				return mapRow(rs);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	private SanPham mapRow(ResultSet rs) throws SQLException {
		return new SanPham(rs.getInt("MaSanPham"), rs.getString("TenSanPham"), rs.getDouble("DonGia"),
				rs.getInt("SoLuongTonKho"), rs.getString("DonVi"), rs.getString("HinhAnh"), rs.getString("MoTa"),
				rs.getInt("TrangThai"), rs.getString("NgayTao"));
	}
}