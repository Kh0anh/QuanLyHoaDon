package com.khanh.quanlyhoadon.model;

import java.util.ArrayList;
import java.util.List;

public class HoaDon {

	private int maHoaDon;
	private String ngayLap;
	private Integer maKhachHang;
	private String ghiChu;

	private double tongTien;

	private String tenKhachHang;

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

	public int getMaHoaDon() {
		return maHoaDon;
	}

	public void setMaHoaDon(int maHoaDon) {
		this.maHoaDon = maHoaDon;
	}

	public String getNgayLap() {
		return ngayLap;
	}

	public void setNgayLap(String ngayLap) {
		this.ngayLap = ngayLap;
	}

	public Integer getMaKhachHang() {
		return maKhachHang;
	}

	public void setMaKhachHang(Integer maKhachHang) {
		this.maKhachHang = maKhachHang;
	}

	public String getGhiChu() {
		return ghiChu;
	}

	public void setGhiChu(String ghiChu) {
		this.ghiChu = ghiChu;
	}

	public double getTongTien() {
		return tongTien;
	}

	public void setTongTien(double tongTien) {
		this.tongTien = tongTien;
	}

	public String getTenKhachHang() {
		return tenKhachHang;
	}

	public void setTenKhachHang(String tenKhachHang) {
		this.tenKhachHang = tenKhachHang;
	}

	public List<ChiTietHoaDon> getListChiTiet() {
		return listChiTiet;
	}

	public void setListChiTiet(List<ChiTietHoaDon> listChiTiet) {
		this.listChiTiet = listChiTiet;
	}

	public void addChiTiet(ChiTietHoaDon chiTiet) {
		this.listChiTiet.add(chiTiet);
	}
}