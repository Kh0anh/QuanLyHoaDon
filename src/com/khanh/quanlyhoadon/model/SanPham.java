package com.khanh.quanlyhoadon.model;

public class SanPham {
	
    private int maSanPham;
    private String tenSanPham;    // Bắt buộc, không rỗng
    private double donGia;        // Giá bán hiện hành, phải >= 0
    private int soLuongTonKho;    // Kiểm tra số lượng khi lập hóa đơn (Logic trừ kho)
    private String donVi;         // Đơn vị tính (Hộp, Chai, Cái...)
    private String hinhAnh;       // Lưu tên file hoặc đường dẫn tương đối trong thư mục resources
    private String moTa;
    
    // 1: Đang kinh doanh, 0: Ngừng kinh doanh (Không hiện trong danh sách chọn khi lập hóa đơn)
    private int trangThai; 
    
	// SQLite lưu trữ ngày giờ dưới dạng TEXT (ISO-8601: yyyy-MM-dd HH:mm:ss)
    private String ngayTao;

    public SanPham() {
    }

    public SanPham(int maSanPham, String tenSanPham, double donGia, int soLuongTonKho, String donVi, String hinhAnh, String moTa, int trangThai, String ngayTao) {
        this.maSanPham = maSanPham;
        this.tenSanPham = tenSanPham;
        this.donGia = donGia;
        this.soLuongTonKho = soLuongTonKho;
        this.donVi = donVi;
        this.hinhAnh = hinhAnh;
        this.moTa = moTa;
        this.trangThai = trangThai;
        this.ngayTao = ngayTao;
    }

    public int getMaSanPham() { return maSanPham; }
    public void setMaSanPham(int maSanPham) { this.maSanPham = maSanPham; }

    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }

    public int getSoLuongTonKho() { return soLuongTonKho; }
    public void setSoLuongTonKho(int soLuongTonKho) { this.soLuongTonKho = soLuongTonKho; }

    public String getDonVi() { return donVi; }
    public void setDonVi(String donVi) { this.donVi = donVi; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }

    public String getNgayTao() { return ngayTao; }
    public void setNgayTao(String ngayTao) { this.ngayTao = ngayTao; }

    @Override
    public String toString() {
        return tenSanPham;
    }
}