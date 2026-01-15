package com.khanh.quanlyhoadon.view.dialogs;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.khanh.quanlyhoadon.model.ChiTietHoaDon;
import com.khanh.quanlyhoadon.model.HoaDon;
import com.khanh.quanlyhoadon.model.KhachHang;
import com.khanh.quanlyhoadon.model.SanPham;
import com.khanh.quanlyhoadon.service.HoaDonService;
import com.khanh.quanlyhoadon.service.KhachHangService;
import com.khanh.quanlyhoadon.service.SanPhamService;
import com.khanh.quanlyhoadon.util.FormatterUtil;

public class HoaDonDialog extends JDialog {

    private HoaDonService hoaDonService;
    private KhachHangService khachHangService;
    private SanPhamService sanPhamService;

    private HoaDon hoaDonEdit;
    private boolean isSuccess = false;
    private List<ChiTietHoaDon> listChiTiet;

    private JComboBox<KhachHang> cboKhachHang;
    private JTextField txtNgayLap;
    private JLabel lblTongTien;
    private JTextArea txtGhiChu;
    private JTable tableChiTiet;
    private DefaultTableModel tableModel;

    public HoaDonDialog(Frame parent, HoaDon hoaDonEdit, HoaDonService hoaDonService) {
        super(parent, hoaDonEdit == null ? "Tạo Hóa Đơn Mới" : "Chi Tiết Hóa Đơn", true);
        this.hoaDonEdit = hoaDonEdit;
        this.hoaDonService = hoaDonService;
        this.khachHangService = new KhachHangService();
        this.sanPhamService = new SanPhamService();
        this.listChiTiet = new ArrayList<>();

        setSize(900, 600);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(parent);

        initUI();
        loadData();
    }

    private void initUI() {
        JPanel pnlMain = new JPanel(new BorderLayout(10, 10));
        pnlMain.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlInfo = new JPanel(new GridBagLayout());
        pnlInfo.setBorder(BorderFactory.createTitledBorder("Thông tin chung"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboKhachHang = new JComboBox<>();
        txtNgayLap = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        txtGhiChu = new JTextArea(2, 20);
        txtGhiChu.setLineWrap(true);

        gbc.gridx = 0; gbc.gridy = 0;
        pnlInfo.add(new JLabel("Khách hàng:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        pnlInfo.add(cboKhachHang, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        pnlInfo.add(new JLabel("Ngày lập:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.5;
        pnlInfo.add(txtNgayLap, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        pnlInfo.add(new JLabel("Ghi chú:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        pnlInfo.add(new JScrollPane(txtGhiChu), gbc);

        pnlMain.add(pnlInfo, BorderLayout.NORTH);

        JPanel pnlList = new JPanel(new BorderLayout(5, 5));
        pnlList.setBorder(BorderFactory.createTitledBorder("Danh sách sản phẩm"));

        JPanel pnlTools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnThemSP = new JButton("Thêm Sản Phẩm");
        btnThemSP.setBackground(new Color(0, 153, 76)); btnThemSP.setForeground(Color.WHITE);
        JButton btnXoaSP = new JButton("Xóa Sản Phẩm");
        btnXoaSP.setBackground(new Color(204, 0, 0)); btnXoaSP.setForeground(Color.WHITE);
        
        pnlTools.add(btnThemSP);
        pnlTools.add(btnXoaSP);

        String[] cols = {"Mã SP", "Tên Sản Phẩm", "ĐVT", "Đơn Giá", "Số Lượng", "Thành Tiền"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableChiTiet = new JTable(tableModel);
        tableChiTiet.setRowHeight(25);
        
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tableChiTiet.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        tableChiTiet.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        tableChiTiet.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);
        
        tableChiTiet.getColumnModel().getColumn(1).setPreferredWidth(250);

        pnlList.add(pnlTools, BorderLayout.NORTH);
        pnlList.add(new JScrollPane(tableChiTiet), BorderLayout.CENTER);

        pnlMain.add(pnlList, BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new BorderLayout());
        JPanel pnlTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTongTien = new JLabel("0 VNĐ");
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 20));
        lblTongTien.setForeground(Color.RED);
        pnlTotal.add(new JLabel("TỔNG TIỀN: "));
        pnlTotal.add(lblTongTien);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnLuu = new JButton("Lưu Hóa Đơn");
        btnLuu.setPreferredSize(new Dimension(150, 40));
        btnLuu.setBackground(new Color(0, 123, 255)); btnLuu.setForeground(Color.WHITE);
        JButton btnHuy = new JButton("Thoát");
        btnHuy.setPreferredSize(new Dimension(100, 40));

        pnlBottom.add(pnlTotal, BorderLayout.NORTH);
        pnlBottom.add(pnlAction, BorderLayout.CENTER);

        pnlMain.add(pnlBottom, BorderLayout.SOUTH);
        add(pnlMain);

        btnThemSP.addActionListener(e -> themSanPhamVaoBang());
        btnXoaSP.addActionListener(e -> xoaSanPhamKhoiBang());
        btnLuu.addActionListener(e -> luuHoaDon());
        btnHuy.addActionListener(e -> dispose());
        
        if (hoaDonEdit != null) {
            cboKhachHang.setEnabled(false);
            btnThemSP.setEnabled(false);
            btnXoaSP.setEnabled(false);
            btnLuu.setEnabled(false);
            btnLuu.setVisible(false);
            this.setTitle("Xem Chi Tiết Hóa Đơn - " + hoaDonEdit.getMaHoaDon());
        }
    }

    private void loadData() {
        List<KhachHang> listKH = khachHangService.layTatCaKhachHang();
        for (KhachHang kh : listKH) {
            cboKhachHang.addItem(kh);
        }

        if (hoaDonEdit != null) {
            for (int i = 0; i < cboKhachHang.getItemCount(); i++) {
                KhachHang kh = cboKhachHang.getItemAt(i);
                if (kh.getMaKhachHang() == hoaDonEdit.getMaKhachHang()) {
                    cboKhachHang.setSelectedIndex(i);
                    break;
                }
            }
            txtNgayLap.setText(hoaDonEdit.getNgayLap());
            txtGhiChu.setText(hoaDonEdit.getGhiChu());
            
            listChiTiet = hoaDonService.layChiTietHoaDon(hoaDonEdit.getMaHoaDon());
            updateTable();
        }
    }

    private void themSanPhamVaoBang() {
        JPanel pnlAdd = new JPanel(new GridLayout(2, 2, 10, 10));
        JComboBox<SanPham> cboSP = new JComboBox<>();
        JSpinner spnSL = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));

        List<SanPham> listSP = sanPhamService.layTatCaSanPham();
        for (SanPham sp : listSP) cboSP.addItem(sp);

        pnlAdd.add(new JLabel("Chọn sản phẩm:")); pnlAdd.add(cboSP);
        pnlAdd.add(new JLabel("Số lượng:")); pnlAdd.add(spnSL);

        int result = JOptionPane.showConfirmDialog(this, pnlAdd, "Thêm sản phẩm", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            SanPham selectedSP = (SanPham) cboSP.getSelectedItem();
            int soLuong = (int) spnSL.getValue();
            
            if (selectedSP != null) {
                boolean exists = false;
                for (ChiTietHoaDon ct : listChiTiet) {
                    if (ct.getMaSanPham() == selectedSP.getMaSanPham()) {
                        ct.setSoLuong(ct.getSoLuong() + soLuong);
                        ct.setThanhTien(ct.getSoLuong() * ct.getDonGia());
                        exists = true;
                        break;
                    }
                }

                if (!exists) {
                    ChiTietHoaDon ct = new ChiTietHoaDon();
                    ct.setMaSanPham(selectedSP.getMaSanPham());
                    ct.setTenSanPham(selectedSP.getTenSanPham());
                    ct.setDonVi(selectedSP.getDonVi());
                    ct.setSoLuong(soLuong);
                    ct.setDonGia(selectedSP.getDonGia());
                    ct.setThanhTien(soLuong * selectedSP.getDonGia());
                    listChiTiet.add(ct);
                }
                updateTable();
            }
        }
    }

    private void xoaSanPhamKhoiBang() {
        int row = tableChiTiet.getSelectedRow();
        if (row >= 0) {
            listChiTiet.remove(row);
            updateTable();
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa khỏi danh sách!");
        }
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        double total = 0;
        for (ChiTietHoaDon ct : listChiTiet) {
            tableModel.addRow(new Object[]{
                ct.getMaSanPham(),
                ct.getTenSanPham(),
                ct.getDonVi(),
                FormatterUtil.formatVND(ct.getDonGia()),
                ct.getSoLuong(),
                FormatterUtil.formatVND(ct.getThanhTien())
            });
            total += ct.getThanhTien();
        }
        lblTongTien.setText(FormatterUtil.formatVND(total));
    }

    private void luuHoaDon() {
        if (listChiTiet.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hóa đơn phải có ít nhất 1 sản phẩm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        KhachHang kh = (KhachHang) cboKhachHang.getSelectedItem();
        if (kh == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng!");
            return;
        }

        HoaDon hd = new HoaDon();
        hd.setMaKhachHang(kh.getMaKhachHang());
        hd.setNgayLap(txtNgayLap.getText().trim());
        hd.setGhiChu(txtGhiChu.getText().trim());
        
        double tongTien = listChiTiet.stream().mapToDouble(ChiTietHoaDon::getThanhTien).sum();
        hd.setTongTien(tongTien);

        String msg = hoaDonService.taoHoaDonMoi(hd, listChiTiet);
        
        JOptionPane.showMessageDialog(this, msg);
        if (msg.contains("thành công")) {
            isSuccess = true;
            dispose();
        }
    }

    public boolean isSuccess() {
        return isSuccess;
    }
}