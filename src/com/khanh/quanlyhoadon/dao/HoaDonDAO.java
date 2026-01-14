package com.khanh.quanlyhoadon.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.khanh.quanlyhoadon.config.DatabaseHelper;
import com.khanh.quanlyhoadon.model.ChiTietHoaDon;
import com.khanh.quanlyhoadon.model.HoaDon;

public class HoaDonDAO {
	/**
     * Lưu toàn bộ hóa đơn và chi tiết vào DB.
     * Sử dụng Transaction để đảm bảo toàn vẹn dữ liệu.
     * @param hoaDon Đối tượng hóa đơn chứa cả List<ChiTietHoaDon>
     * @return true nếu thành công, false nếu thất bại.
     */
    public boolean luuHoaDon(HoaDon hoaDon) {
        Connection conn = null;
        PreparedStatement psHoaDon = null;
        PreparedStatement psChiTiet = null;
        PreparedStatement psTruTonKho = null;
        ResultSet rs = null;

        try {
            conn = DatabaseHelper.getConnection();
            
            // Tắt chế độ tự động lưu
            conn.setAutoCommit(false);

            // Query thêm bảng HoaDon
            String sqlHoaDon = "INSERT INTO HoaDon(MaKhachHang, GhiChu, TongTien) VALUES(?, ?, ?)";
            // Set chế độ lấy mã hóa đơn vừa sinh ra
            psHoaDon = conn.prepareStatement(sqlHoaDon, Statement.RETURN_GENERATED_KEYS);
            
            psHoaDon.setInt(1, hoaDon.getMaKhachHang());
            psHoaDon.setString(2, hoaDon.getGhiChu());
            psHoaDon.setDouble(3, hoaDon.getTongTien());
            
            int affectedRows = psHoaDon.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Lưu hóa đơn thất bại, không có dòng nào được thêm.");
            }

            // Lấy mã hóa đơn vừa sinh ra
            int maHoaDonMoi = 0;
            rs = psHoaDon.getGeneratedKeys();
            if (rs.next()) {
                maHoaDonMoi = rs.getInt(1);
                hoaDon.setMaHoaDon(maHoaDonMoi); // Cập nhật mã hóa đơn lại vào object
            } else {
                throw new SQLException("Lưu hóa đơn thất bại, không lấy được ID.");
            }

            // Query thêm Chi Tiết và Trừ Kho
            String sqlChiTiet = "INSERT INTO ChiTietHoaDon(MaHoaDon, MaSanPham, SoLuong, DonGia, ThanhTien) VALUES(?, ?, ?, ?, ?)";
            String sqlTruKho = "UPDATE SanPham SET SoLuongTonKho = SoLuongTonKho - ? WHERE MaSanPham = ?";
            
            psChiTiet = conn.prepareStatement(sqlChiTiet);
            psTruTonKho = conn.prepareStatement(sqlTruKho);

            // Duyệt danh sách chi tiết để batch query
            for (ChiTietHoaDon ct : hoaDon.getListChiTiet()) {
                // Thêm chi tiết
                psChiTiet.setInt(1, maHoaDonMoi);
                psChiTiet.setInt(2, ct.getMaSanPham());
                psChiTiet.setInt(3, ct.getSoLuong());
                psChiTiet.setDouble(4, ct.getDonGia());
                psChiTiet.setDouble(5, ct.getSoLuong() * ct.getDonGia()); // Tính thành tiền
                psChiTiet.addBatch();
                
                // Trừ tồn kho
                psTruTonKho.setInt(1, ct.getSoLuong());
                psTruTonKho.setInt(2, ct.getMaSanPham());
                psTruTonKho.addBatch();
            }

            // Thực thi Batch
            psChiTiet.executeBatch();
            psTruTonKho.executeBatch();

            conn.commit();
            System.out.println("Đã lưu hóa đơn thành công! ID: " + maHoaDonMoi);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            // Rollback nếu có lỗi thì hủy tất cả
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            // Đóng kết nối
            try {
                if (rs != null) rs.close();
                if (psHoaDon != null) psHoaDon.close();
                if (psChiTiet != null) psChiTiet.close();
                if (psTruTonKho != null) psTruTonKho.close();
                if (conn != null) {
                    conn.setAutoCommit(true); // Trả về mặc định
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Lấy danh sách hóa đơn để hiển thị lên bảng "Quản lý hóa đơn".
     * Cần JOIN với bảng KhachHang để lấy tên hiển thị thay vì chỉ hiện ID.
     */
    public List<HoaDon> layDanhSachHoaDon() {
        List<HoaDon> list = new ArrayList<>();
        // LEFT JOIN để lấy cả hóa đơn mà khách hàng đã bị xóa hoặc null
        String sql = "SELECT hd.*, kh.HoTen " +
                     "FROM HoaDon hd " +
                     "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
                     "ORDER BY hd.NgayLap DESC";
                     
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHoaDon(rs.getInt("MaHoaDon"));
                hd.setNgayLap(rs.getString("NgayLap"));
                hd.setMaKhachHang(rs.getInt("MaKhachHang"));
                hd.setTongTien(rs.getDouble("TongTien"));
                hd.setGhiChu(rs.getString("GhiChu"));
                
                // Mẹo: Lưu tên khách hàng vào GhiChu tạm thời hoặc
                // tạo thêm field "tenKhachHang" trong Model HoaDon (Transient) để hiển thị.
                // Ở đây tôi giả sử bạn đã thêm field tenKhachHang vào Model HoaDon (nếu chưa thì thêm vào Model nhé)
                // hd.setTenKhachHang(rs.getString("HoTen")); 
                
                list.add(hd);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Lấy chi tiết các sản phẩm của 1 hóa đơn.
     * Dùng khi người dùng bấm "Xem chi tiết".
     */
    public List<ChiTietHoaDon> layChiTietHoaDon(int maHoaDon) {
        List<ChiTietHoaDon> list = new ArrayList<>();
        // JOIN bảng SanPham để lấy tên sản phẩm hiển thị
        String sql = "SELECT ct.*, sp.TenSanPham " +
                     "FROM ChiTietHoaDon ct " +
                     "JOIN SanPham sp ON ct.MaSanPham = sp.MaSanPham " +
                     "WHERE ct.MaHoaDon = ?";
                     
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maHoaDon);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ChiTietHoaDon ct = new ChiTietHoaDon();
                ct.setMaHoaDon(rs.getInt("MaHoaDon"));
                ct.setMaSanPham(rs.getInt("MaSanPham"));
                ct.setSoLuong(rs.getInt("SoLuong"));
                ct.setDonGia(rs.getDouble("DonGia"));
                ct.setThanhTien(rs.getDouble("ThanhTien"));
                ct.setTenSanPham(rs.getString("TenSanPham")); // Set tên SP để hiển thị UI
                list.add(ct);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    /**
     * Tìm hóa đơn theo khoảng thời gian.
     * dateFrom, dateTo format: yyyy-MM-dd
     */
    public List<HoaDon> timKiemTheoNgay(String dateFrom, String dateTo) {
        List<HoaDon> list = new ArrayList<>();
        // Dùng hàm date() của SQLite để so sánh ngày
        String sql = "SELECT * FROM HoaDon WHERE date(NgayLap) BETWEEN date(?) AND date(?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dateFrom);
            pstmt.setString(2, dateTo);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHoaDon(rs.getInt("MaHoaDon"));
                hd.setNgayLap(rs.getString("NgayLap"));
                hd.setMaKhachHang(rs.getInt("MaKhachHang"));
                hd.setTongTien(rs.getDouble("TongTien"));
                hd.setGhiChu(rs.getString("GhiChu"));
                list.add(hd);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}