package com.khanh.quanlyhoadon.service;

import java.util.List;
import com.khanh.quanlyhoadon.dao.SanPhamDAO;
import com.khanh.quanlyhoadon.model.SanPham;

public class SanPhamService {

    private SanPhamDAO sanPhamDAO;

    public SanPhamService() {
        this.sanPhamDAO = new SanPhamDAO();
    }

    public List<SanPham> layTatCaSanPham() {
        return sanPhamDAO.layTatCa();
    }

    public List<SanPham> timKiemSanPham(String tuKhoa) {
        return sanPhamDAO.timKiem(tuKhoa);
    }

    public String themSanPham(SanPham sp) {
        // Validate dữ liệu đầu vào
        if (sp.getTenSanPham() == null || sp.getTenSanPham().trim().isEmpty()) {
            return "Lỗi: Tên sản phẩm không được để trống!";
        }
        if (sp.getDonGia() < 0) {
            return "Lỗi: Đơn giá không được nhỏ hơn 0!";
        }
        if (sp.getSoLuongTonKho() < 0) {
            return "Lỗi: Số lượng tồn kho không hợp lệ!";
        }

        // Gọi DAO lưu xuống DB
        boolean ketQua = sanPhamDAO.them(sp);
        return ketQua ? "Thêm sản phẩm thành công!" : "Thêm thất bại! Vui lòng thử lại.";
    }

    public String suaSanPham(SanPham sp) {
        // Validate
        if (sp.getMaSanPham() <= 0) {
            return "Lỗi: Mã sản phẩm không hợp lệ!";
        }
        if (sp.getTenSanPham().trim().isEmpty()) {
            return "Lỗi: Tên sản phẩm không được để trống!";
        }
        if (sp.getDonGia() < 0) {
            return "Lỗi: Đơn giá không được âm!";
        }

        // Gọi DAO cập nhật
        boolean ketQua = sanPhamDAO.sua(sp);
        return ketQua ? "Cập nhật thành công!" : "Cập nhật thất bại!";
    }

    public String xoaSanPham(int maSanPham) {
        // Logic kiểm tra ràng buộc
        // Nếu sản phẩm đã từng được bán (có trong bảng ChiTietHoaDon)
        // Không có người dùng xóa tránh lỗi
        boolean daPhatSinhGiaoDich = sanPhamDAO.kiemTraCoGiaoDich(maSanPham);
        
        if (daPhatSinhGiaoDich) {
            // Thay vì xóa, ta chỉ khóa lại (Soft Delete)
            // Bạn cần đảm bảo model SanPham có trường TrangThai
            return "Không thể xóa vì sản phẩm này đã có hóa đơn!\nHãy chọn 'Sửa' và đổi trạng thái sang 'Ngừng kinh doanh'.";
        }

        boolean ketQua = sanPhamDAO.xoa(maSanPham);
        return ketQua ? "Đã xóa sản phẩm thành công!" : "Xóa thất bại!";
    }
}