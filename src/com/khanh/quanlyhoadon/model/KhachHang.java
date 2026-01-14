package com.khanh.quanlyhoadon.model;

public class KhachHang {
	
    private int maKhachHang;
    private String hoTen;       // Bắt buộc, độ dài 2-50 ký tự
    private String soDienThoai; // Bắt buộc, 10 chữ số, dùng để định danh khách hàng
    private String email;       // Tùy chọn, cần đúng định dạng email
    private String diaChi;      // Tùy chọn, tối đa 255 ký tự
    private String ghiChu;
    
    // SQLite lưu trữ ngày giờ dưới dạng TEXT (ISO-8601: yyyy-MM-dd HH:mm:ss)
    private String ngayTao; 
    
    // 1: Hoạt động, 0: Ngưng hoạt động (Thay vì xóa vĩnh viễn dữ liệu lịch sử)
    private int trangThai; 

    public KhachHang() {
    }

    // Constructor đầy đủ khi tải từ DB
    public KhachHang(int maKhachHang, String hoTen, String soDienThoai, String email, String diaChi, String ghiChu, String ngayTao, int trangThai) {
        this.maKhachHang = maKhachHang;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.diaChi = diaChi;
        this.ghiChu = ghiChu;
        this.ngayTao = ngayTao;
        this.trangThai = trangThai;
    }

    // Constructor dùng cho nghiệp vụ "Thêm mới" (DB tự sinh ID và Ngày tạo)
    public KhachHang(String hoTen, String soDienThoai, String email, String diaChi, String ghiChu, int trangThai) {
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.diaChi = diaChi;
        this.ghiChu = ghiChu;
        this.trangThai = trangThai;
    }

    public int getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(int maKhachHang) { this.maKhachHang = maKhachHang; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public String getNgayTao() { return ngayTao; }
    public void setNgayTao(String ngayTao) { this.ngayTao = ngayTao; }

    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }

    // Định dạng hiển thị: "Tên (SĐT)"
    @Override
    public String toString() {
        return hoTen + " (" + soDienThoai + ")";
    }
}