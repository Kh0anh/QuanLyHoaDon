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
        String sql = "SELECT hd.*, kh.HoTen as TenKhachHang " +
                     "FROM HoaDon hd " +
                     "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
                     "ORDER BY hd.MaHoaDon DESC";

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
        String sql = "SELECT hd.*, kh.HoTen as TenKhachHang " +
                     "FROM HoaDon hd " +
                     "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
                     "WHERE kh.HoTen LIKE ? OR hd.MaHoaDon LIKE ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + tuKhoa + "%");
            pstmt.setString(2, "%" + tuKhoa + "%");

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
        String sql = "SELECT hd.*, kh.HoTen as TenKhachHang " +
                     "FROM HoaDon hd " +
                     "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
                     "WHERE hd.MaHoaDon = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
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
            
            pstmt.setInt(1, hd.getMaKhachHang());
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

    public boolean themChiTiet(ChiTietHoaDon ct) {
        String sql = "INSERT INTO ChiTietHoaDon(MaHoaDon, MaSanPham, SoLuong, DonGia, ThanhTien) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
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
        String sql = "SELECT ct.*, sp.TenSanPham, sp.DonVi " +
                     "FROM ChiTietHoaDon ct " +
                     "JOIN SanPham sp ON ct.MaSanPham = sp.MaSanPham " +
                     "WHERE ct.MaHoaDon = ?";
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maHoaDon);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ChiTietHoaDon ct = new ChiTietHoaDon();
                ct.setMaChiTiet(rs.getInt("MaChiTiet"));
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
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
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