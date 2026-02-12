package com.khanh.quanlyhoadon.model;

public class KhachHang {

	private int maKhachHang;
	private String hoTen;
	private String soDienThoai;
	private String email;
	private String diaChi;
	private String ghiChu;

	private String ngayTao;

	private int trangThai;

	public KhachHang() {
	}

	public KhachHang(int maKhachHang, String hoTen, String soDienThoai, String email, String diaChi, String ghiChu,
			String ngayTao, int trangThai) {
		this.maKhachHang = maKhachHang;
		this.hoTen = hoTen;
		this.soDienThoai = soDienThoai;
		this.email = email;
		this.diaChi = diaChi;
		this.ghiChu = ghiChu;
		this.ngayTao = ngayTao;
		this.trangThai = trangThai;
	}

	public KhachHang(String hoTen, String soDienThoai, String email, String diaChi, String ghiChu, int trangThai) {
		this.hoTen = hoTen;
		this.soDienThoai = soDienThoai;
		this.email = email;
		this.diaChi = diaChi;
		this.ghiChu = ghiChu;
		this.trangThai = trangThai;
	}

	public int getMaKhachHang() {
		return maKhachHang;
	}

	public void setMaKhachHang(int maKhachHang) {
		this.maKhachHang = maKhachHang;
	}

	public String getHoTen() {
		return hoTen;
	}

	public void setHoTen(String hoTen) {
		this.hoTen = hoTen;
	}

	public String getSoDienThoai() {
		return soDienThoai;
	}

	public void setSoDienThoai(String soDienThoai) {
		this.soDienThoai = soDienThoai;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDiaChi() {
		return diaChi;
	}

	public void setDiaChi(String diaChi) {
		this.diaChi = diaChi;
	}

	public String getGhiChu() {
		return ghiChu;
	}

	public void setGhiChu(String ghiChu) {
		this.ghiChu = ghiChu;
	}

	public String getNgayTao() {
		return ngayTao;
	}

	public void setNgayTao(String ngayTao) {
		this.ngayTao = ngayTao;
	}

	public int getTrangThai() {
		return trangThai;
	}

	public void setTrangThai(int trangThai) {
		this.trangThai = trangThai;
	}

	@Override
	public String toString() {
		return hoTen + " (" + soDienThoai + ")";
	}
}