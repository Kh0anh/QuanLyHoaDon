package com.khanh.quanlyhoadon.service;

import java.util.List;

import com.khanh.quanlyhoadon.dao.HoaDonDAO;
import com.khanh.quanlyhoadon.dao.SanPhamDAO;
import com.khanh.quanlyhoadon.model.ChiTietHoaDon;
import com.khanh.quanlyhoadon.model.HoaDon;
import com.khanh.quanlyhoadon.model.SanPham;

public class HoaDonService {

	private HoaDonDAO hoaDonDAO;
	private SanPhamDAO sanPhamDAO;

	public HoaDonService() {
		this.hoaDonDAO = new HoaDonDAO();
		this.sanPhamDAO = new SanPhamDAO();
	}

	public List<HoaDon> layTatCaHoaDon() {
		return hoaDonDAO.layTatCa();
	}

	public List<HoaDon> timKiemHoaDon(String tuKhoa) {
		return hoaDonDAO.timKiem(tuKhoa);
	}

	public HoaDon layHoaDonTheoMa(int maHD) {
		return hoaDonDAO.layTheoMa(maHD);
	}

	public List<ChiTietHoaDon> layChiTietHoaDon(int maHD) {
		return hoaDonDAO.layChiTiet(maHD);
	}

	public String taoHoaDonMoi(HoaDon hd, List<ChiTietHoaDon> listChiTiet) {
		if (listChiTiet == null || listChiTiet.isEmpty()) {
			return "Hóa đơn phải có ít nhất 1 sản phẩm!";
		}

		for (ChiTietHoaDon ct : listChiTiet) {
			SanPham sp = getSanPhamById(ct.getMaSanPham());
			if (sp != null && sp.getSoLuongTonKho() < ct.getSoLuong()) {
				return "Sản phẩm " + sp.getTenSanPham() + " không đủ hàng! Tồn: " + sp.getSoLuongTonKho();
			}
		}

		int maHDMoi = hoaDonDAO.taoHoaDon(hd);
		if (maHDMoi == -1) {
			return "Lỗi hệ thống: Không thể tạo hóa đơn!";
		}

		for (ChiTietHoaDon ct : listChiTiet) {
			ct.setMaHoaDon(maHDMoi);
			hoaDonDAO.themChiTiet(ct);

			SanPham sp = getSanPhamById(ct.getMaSanPham());
			if (sp != null) {
				int tonKhoMoi = sp.getSoLuongTonKho() - ct.getSoLuong();
				sp.setSoLuongTonKho(tonKhoMoi);
				sanPhamDAO.sua(sp);
			}
		}

		return "Tạo hóa đơn thành công!";
	}
	
	public String capNhatHoaDon(HoaDon hd, List<ChiTietHoaDon> listChiTiet) {
	    if (hd == null || listChiTiet == null || listChiTiet.isEmpty()) {
	        return "Dữ liệu hóa đơn không hợp lệ!";
	    }

	    boolean result = hoaDonDAO.capNhatHoaDon(hd, listChiTiet);
	    if (result) {
	        return "Cập nhật hóa đơn thành công!";
	    } else {
	        return "Cập nhật thất bại! Vui lòng kiểm tra lại (Có thể do lỗi kết nối hoặc tồn kho không đủ).";
	    }
	}

	public String xoaHoaDon(int maHD) {
		List<ChiTietHoaDon> listCt = hoaDonDAO.layChiTiet(maHD);

		for (ChiTietHoaDon ct : listCt) {
			SanPham sp = getSanPhamById(ct.getMaSanPham());
			if (sp != null) {
				int tonKhoMoi = sp.getSoLuongTonKho() + ct.getSoLuong();
				sp.setSoLuongTonKho(tonKhoMoi);
				sanPhamDAO.sua(sp);
			}
		}

		boolean ok = hoaDonDAO.xoa(maHD);
		return ok ? "Xóa hóa đơn thành công!" : "Xóa thất bại!";
	}

	private SanPham getSanPhamById(int maSP) {
		List<SanPham> list = sanPhamDAO.layTatCa();
		for (SanPham sp : list) {
			if (sp.getMaSanPham() == maSP) {
				return sp;
			}
		}
		return null;
	}
}