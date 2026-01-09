package com.khanh.quanlyhoadon.model;

public class ChiTietHoaDon {
    private int maHoaDon;  // Mã hóa đơn xác định dòng này thuộc về hóa đơn nào
    private int maSanPham; // Mã sản phẩm xác định đây là sản phẩm gì
    private int soLuong;   // Số nguyên > 0
    
    // Giá tại thời điểm bán. 
    // Cần lưu cứng để đảm bảo lịch sử giao dịch không đổi khi giá SanPham cập nhật.
    private double donGia; 
    
    // Field tính toán: soLuong * donGia
    private double thanhTien;
    
    // Field tạm.
    // Dùng để hiển thị tên sản phẩm lên JTable.
    private String tenSanPham;

    public ChiTietHoaDon() {
    }

    public ChiTietHoaDon(int maHoaDon, int maSanPham, int soLuong, double donGia, double thanhTien) {
        this.maHoaDon = maHoaDon;
        this.maSanPham = maSanPham;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.thanhTien = thanhTien;
    }

    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public int getMaSanPham() { return maSanPham; }
    public void setMaSanPham(int maSanPham) { this.maSanPham = maSanPham; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }

    public double getThanhTien() { return thanhTien; }
    public void setThanhTien(double thanhTien) { this.thanhTien = thanhTien; }

    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }
}