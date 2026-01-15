package com.khanh.quanlyhoadon.model;

import java.util.ArrayList;
import java.util.List;

public class HoaDon {
	
    private int maHoaDon;
    private String ngayLap;
    private int maKhachHang; // FK tham chiếu bảng KhachHang
    private String ghiChu;
    
    // Tổng tiền của hóa đơn
    private double tongTien;
    
    // Field tạm để hiển thị tên khách hàng Listview
    private String tenKhachHang;
    
    // Danh sách chi tiết, dùng để truyền trọn gói dữ liệu hóa đơn xuống DAO để xử lý
    // Field này không map trực tiếp vào bảng HoaDon trong DB
    private List<ChiTietHoaDon> listChiTiet = new ArrayList<>();

    public HoaDon() {
    }

    public HoaDon(int maHoaDon, String ngayLap, int maKhachHang, String ghiChu, double tongTien) {
        this.maHoaDon = maHoaDon;
        this.ngayLap = ngayLap;
        this.maKhachHang = maKhachHang;
        this.ghiChu = ghiChu;
        this.tongTien = tongTien;
    }

    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public String getNgayLap() { return ngayLap; }
    public void setNgayLap(String ngayLap) { this.ngayLap = ngayLap; }

    public int getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(int maKhachHang) { this.maKhachHang = maKhachHang; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }
    
    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }

    public List<ChiTietHoaDon> getListChiTiet() { return listChiTiet; }
    public void setListChiTiet(List<ChiTietHoaDon> listChiTiet) { this.listChiTiet = listChiTiet; }
    
    // Helper method để thêm chi tiết khi build hóa đơn từ UI
    public void addChiTiet(ChiTietHoaDon chiTiet) {
        this.listChiTiet.add(chiTiet);
    }
}