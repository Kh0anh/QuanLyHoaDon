package com.khanh.quanlyhoadon.model;

public class SanPham {

	private int maSanPham;
	private String tenSanPham;
	private double donGia;
	private int soLuongTonKho;
	private String donVi;
	private String hinhAnh;
	private String moTa;

	private int trangThai;

	private String ngayTao;

	public SanPham() {
	}

	public SanPham(int maSanPham, String tenSanPham, double donGia, int soLuongTonKho, String donVi, String hinhAnh,
			String moTa, int trangThai, String ngayTao) {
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

	public int getMaSanPham() {
		return maSanPham;
	}

	public void setMaSanPham(int maSanPham) {
		this.maSanPham = maSanPham;
	}

	public String getTenSanPham() {
		return tenSanPham;
	}

	public void setTenSanPham(String tenSanPham) {
		this.tenSanPham = tenSanPham;
	}

	public double getDonGia() {
		return donGia;
	}

	public void setDonGia(double donGia) {
		this.donGia = donGia;
	}

	public int getSoLuongTonKho() {
		return soLuongTonKho;
	}

	public void setSoLuongTonKho(int soLuongTonKho) {
		this.soLuongTonKho = soLuongTonKho;
	}

	public String getDonVi() {
		return donVi;
	}

	public void setDonVi(String donVi) {
		this.donVi = donVi;
	}

	public String getHinhAnh() {
		return hinhAnh;
	}

	public void setHinhAnh(String hinhAnh) {
		this.hinhAnh = hinhAnh;
	}

	public String getMoTa() {
		return moTa;
	}

	public void setMoTa(String moTa) {
		this.moTa = moTa;
	}

	public int getTrangThai() {
		return trangThai;
	}

	public void setTrangThai(int trangThai) {
		this.trangThai = trangThai;
	}

	public String getNgayTao() {
		return ngayTao;
	}

	public void setNgayTao(String ngayTao) {
		this.ngayTao = ngayTao;
	}

	@Override
	public String toString() {
		return tenSanPham;
	}
}