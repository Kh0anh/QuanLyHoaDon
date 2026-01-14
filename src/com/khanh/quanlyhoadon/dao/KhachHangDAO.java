package com.khanh.quanlyhoadon.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.khanh.quanlyhoadon.config.DatabaseHelper;
import com.khanh.quanlyhoadon.model.KhachHang;

public class KhachHangDAO {

    public List<KhachHang> layTatCa() {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang ORDER BY MaKhachHang DESC";
        
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                list.add(mapResultSetToKhachHang(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<KhachHang> timKiem(String tuKhoa) {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE HoTen LIKE ? OR SoDienThoai LIKE ?";
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String key = "%" + tuKhoa + "%";
            pstmt.setString(1, key);
            pstmt.setString(2, key);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToKhachHang(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean them(KhachHang kh) {
        String sql = "INSERT INTO KhachHang(HoTen, SoDienThoai, DiaChi, GhiChu) VALUES(?, ?, ?, ?)";
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, kh.getHoTen());
            pstmt.setString(2, kh.getSoDienThoai());
            pstmt.setString(3, kh.getDiaChi());
            pstmt.setString(4, kh.getGhiChu());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean sua(KhachHang kh) {
        String sql = "UPDATE KhachHang SET HoTen=?, SoDienThoai=?, DiaChi=?, GhiChu=? WHERE MaKhachHang=?";
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, kh.getHoTen());
            pstmt.setString(2, kh.getSoDienThoai());
            pstmt.setString(3, kh.getDiaChi());
            pstmt.setString(4, kh.getGhiChu());
            pstmt.setInt(5, kh.getMaKhachHang());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoa(int maKhachHang) {
        String sql = "DELETE FROM KhachHang WHERE MaKhachHang = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maKhachHang);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean kiemTraCoGiaoDich(int maKhachHang) {
        String sql = "SELECT COUNT(*) FROM HoaDon WHERE MaKhachHang = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maKhachHang);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private KhachHang mapResultSetToKhachHang(ResultSet rs) throws SQLException {
        KhachHang kh = new KhachHang();
        kh.setMaKhachHang(rs.getInt("MaKhachHang"));
        kh.setHoTen(rs.getString("HoTen"));
        kh.setSoDienThoai(rs.getString("SoDienThoai"));
        kh.setDiaChi(rs.getString("DiaChi"));
        kh.setGhiChu(rs.getString("GhiChu"));
        return kh;
    }
}