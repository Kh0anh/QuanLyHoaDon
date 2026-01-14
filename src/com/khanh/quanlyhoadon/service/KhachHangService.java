package com.khanh.quanlyhoadon.service;

import java.util.List;
import com.khanh.quanlyhoadon.dao.KhachHangDAO;
import com.khanh.quanlyhoadon.model.KhachHang;

public class KhachHangService {

    private KhachHangDAO khachHangDAO;

    public KhachHangService() {
        this.khachHangDAO = new KhachHangDAO();
    }

    public List<KhachHang> layTatCaKhachHang() {
        return khachHangDAO.layTatCa();
    }

    public List<KhachHang> timKiemKhachHang(String tuKhoa) {
        return khachHangDAO.timKiem(tuKhoa);
    }

    public String themKhachHang(KhachHang kh) {
        if (kh.getHoTen() == null || kh.getHoTen().trim().isEmpty()) {
            return "Tên khách hàng không được để trống!";
        }

        boolean ok = khachHangDAO.them(kh);
        return ok ? "Thêm khách hàng thành công!" : "Thêm thất bại, vui lòng thử lại.";
    }

    public String suaKhachHang(KhachHang kh) {
        if (kh.getMaKhachHang() <= 0) {
            return "Mã khách hàng không hợp lệ!";
        }
        if (kh.getHoTen().trim().isEmpty()) {
            return "Tên khách hàng không được để trống!";
        }

        boolean ok = khachHangDAO.sua(kh);
        return ok ? "Cập nhật khách hàng thành công!" : "Cập nhật thất bại!";
    }

    public String xoaKhachHang(int maKhachHang) {
        boolean daMuaHang = khachHangDAO.kiemTraCoGiaoDich(maKhachHang);
        
        if (daMuaHang) {
            return "Khách hàng này đã có hóa đơn, không thể xóa (Chỉ có thể sửa)!";
        }

        boolean ok = khachHangDAO.xoa(maKhachHang);
        return ok ? "Xóa khách hàng thành công!" : "Xóa thất bại!";
    }
}