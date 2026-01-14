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
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean them(SanPham sp) {
        String sql = "INSERT INTO SanPham(TenSanPham, DonGia, SoLuongTonKho, DonVi, HinhAnh, MoTa) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
        		PreparedStatement pstmt = conn.prepareStatement(sql)) {
        	pstmt.setString(1, sp.getTenSanPham());
            pstmt.setDouble(2, sp.getDonGia());
            pstmt.setInt(3, sp.getSoLuongTonKho());
            pstmt.setString(4, sp.getDonVi());
            pstmt.setString(5, sp.getHinhAnh());
            pstmt.setString(6, sp.getMoTa());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean sua(SanPham sp) {
        String sql = "UPDATE SanPham SET TenSanPham=?, DonGia=?, SoLuongTonKho=?, DonVi=?, HinhAnh=?, MoTa=? WHERE MaSanPham=?";
        try (Connection conn = DatabaseHelper.getConnection();
        		PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, sp.getTenSanPham());
            pstmt.setDouble(2, sp.getDonGia());
            pstmt.setInt(3, sp.getSoLuongTonKho());
            pstmt.setString(4, sp.getDonVi());
            pstmt.setString(5, sp.getHinhAnh());
            pstmt.setString(6, sp.getMoTa());
            pstmt.setInt(7, sp.getMaSanPham());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean xoa(int maSanPham) {
        String sql = "UPDATE SanPham SET TrangThai = 0 WHERE MaSanPham = ?";
        try (Connection conn = DatabaseHelper.getConnection();
        		PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maSanPham);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // --- Hàm bổ trợ ---

    /**
     * Kiểm tra xem sản phẩm đã từng được bán trong hóa đơn nào chưa.
     * @param maSanPham Mã sản phẩm cần kiểm tra
     * @return true nếu đã có giao dịch, false nếu chưa bán lần nào.
     */
    public boolean kiemTraCoGiaoDich(int maSanPham) {
        // Câu lệnh SQL: Đếm số dòng trong bảng Chi Tiết Hóa Đơn có chứa MaSanPham này
        String sql = "SELECT COUNT(*) FROM ChiTietHoaDon WHERE MaSanPham = ?";
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maSanPham);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    // Nếu số lượng tìm thấy > 0 nghĩa là đã từng bán
                    return count > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Nếu có lỗi hoặc không tìm thấy, trả về false
        return false;
    }
    
    /**
     * Tìm kiếm sản phẩm theo từ khóa
     * Tìm theo Mã (ID) hoặc Tên gần đúng
     */
    public List<SanPham> timKiem(String tuKhoa) {
        List<SanPham> list = new ArrayList<>();
        String sql = "SELECT * FROM SanPham WHERE TrangThai=1 AND (TenSanPham LIKE ? OR MaSanPham LIKE ?)";
        try (Connection conn = DatabaseHelper.getConnection();
        		PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String key = "%" + tuKhoa + "%";
            pstmt.setString(1, key);
            pstmt.setString(2, key);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Lấy sản phẩm theo id
     */
    public SanPham layTheoId(int id) {
        String sql = "SELECT * FROM SanPham WHERE MaSanPham = ?";
        try (Connection conn = DatabaseHelper.getConnection();
        		PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private SanPham mapRow(ResultSet rs) throws SQLException {
        return new SanPham(
            rs.getInt("MaSanPham"),
            rs.getString("TenSanPham"),
            rs.getDouble("DonGia"),
            rs.getInt("SoLuongTonKho"),
            rs.getString("DonVi"),
            rs.getString("HinhAnh"),
            rs.getString("MoTa"),
            rs.getInt("TrangThai"),
            rs.getString("NgayTao")
        );
    }
}