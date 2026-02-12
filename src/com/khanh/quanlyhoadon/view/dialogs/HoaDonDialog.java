package com.khanh.quanlyhoadon.view.dialogs;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.toedter.calendar.JDateChooser;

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
    private boolean isEditMode = false;
    private boolean isSuccess = false;
    private List<ChiTietHoaDon> listChiTiet;

    private JTextField txtKhachHang;
    private KhachHang selectedKhachHang = null;
    private List<KhachHang> listKhachHangCache;
    private JPopupMenu popupKhachHang;

    private boolean isAdjusting = false;

    private final Color COLOR_ERROR = new Color(255, 220, 220);

    private JDateChooser txtNgayLap;
    private final String DATE_FORMAT = "HH:mm dd/MM/yyyy";

    private JLabel lblTongTien;
    private JTextArea txtGhiChu;
    private JTable tableChiTiet;
    private DefaultTableModel tableModel;

    public HoaDonDialog(Frame parent, HoaDon hoaDonEdit, HoaDonService hoaDonService, boolean isEditMode) {
        super(parent, determineTitle(hoaDonEdit, isEditMode), true);
        this.hoaDonEdit = hoaDonEdit;
        this.hoaDonService = hoaDonService;
        this.isEditMode = isEditMode;
        
        this.khachHangService = new KhachHangService();
        this.sanPhamService = new SanPhamService();
        this.listChiTiet = new ArrayList<>();
        this.listKhachHangCache = new ArrayList<>();
        this.popupKhachHang = new JPopupMenu();

        setSize(1000, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(parent);

        initUI();
        loadData();
    }
    
    private static String determineTitle(HoaDon hd, boolean isEdit) {
        if (hd == null) return "Tạo Hóa Đơn Mới";
        if (isEdit) return "Chỉnh Sửa Hóa Đơn - " + hd.getMaHoaDon();
        return "Chi Tiết Hóa Đơn - " + hd.getMaHoaDon();
    }

    private void initUI() {
        JPanel pnlMain = new JPanel(new BorderLayout(10, 10));
        pnlMain.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlInfo = new JPanel(new GridBagLayout());
        pnlInfo.setBorder(BorderFactory.createTitledBorder("Thông tin chung"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtKhachHang = new JTextField();
        txtKhachHang.setPreferredSize(new Dimension(300, 32));
        txtKhachHang.setFont(new Font("Arial", Font.BOLD, 13));
        txtKhachHang.setToolTipText("Nhập Mã, Tên hoặc SĐT để tìm kiếm...");

        txtNgayLap = new JDateChooser();
        txtNgayLap.setPreferredSize(new Dimension(300, 32));
        txtNgayLap.setDateFormatString(DATE_FORMAT);
        txtNgayLap.setDate(new Date());

        txtGhiChu = new JTextArea(2, 20);
        txtGhiChu.setLineWrap(true);

        gbc.gridx = 0; gbc.gridy = 0;
        pnlInfo.add(new JLabel("Khách hàng (*):"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        pnlInfo.add(txtKhachHang, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        pnlInfo.add(new JLabel("Ngày lập:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.5;
        pnlInfo.add(txtNgayLap, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        pnlInfo.add(new JLabel("Ghi chú:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        pnlInfo.add(new JScrollPane(txtGhiChu), gbc);

        pnlMain.add(pnlInfo, BorderLayout.NORTH);

        JPanel pnlList = new JPanel(new BorderLayout(5, 5));
        pnlList.setBorder(BorderFactory.createTitledBorder("Danh sách sản phẩm"));

        JPanel pnlTools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnThemSP = new JButton("Thêm Sản Phẩm");
        btnThemSP.setPreferredSize(new Dimension(120, 32));
        btnThemSP.setBackground(new Color(0, 153, 76));
        btnThemSP.setForeground(Color.WHITE);

        JButton btnXoaSP = new JButton("Xóa Sản Phẩm");
        btnXoaSP.setPreferredSize(new Dimension(120, 32));
        btnXoaSP.setBackground(new Color(204, 0, 0));
        btnXoaSP.setForeground(Color.WHITE);

        pnlTools.add(btnThemSP);
        pnlTools.add(btnXoaSP);

        String[] cols = { "Mã", "Hình Ảnh", "Tên Sản Phẩm", "Đơn Giá", "Số Lượng", "Thành Tiền" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 1 ? ImageIcon.class : Object.class;
            }
        };
        tableChiTiet = new JTable(tableModel);
        tableChiTiet.setRowHeight(60);

        tableChiTiet.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableChiTiet.getColumnModel().getColumn(1).setPreferredWidth(60);
        tableChiTiet.getColumnModel().getColumn(2).setPreferredWidth(250);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tableChiTiet.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        tableChiTiet.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        tableChiTiet.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        pnlList.add(pnlTools, BorderLayout.NORTH);
        pnlList.add(new JScrollPane(tableChiTiet), BorderLayout.CENTER);

        pnlMain.add(pnlList, BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new BorderLayout());
        JPanel pnlTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTongTien = new JLabel("0 VNĐ");
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 16));
        lblTongTien.setForeground(new Color(204, 0, 0));
        pnlTotal.add(new JLabel("Tổng tiền: "));
        pnlTotal.add(lblTongTien);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.CENTER));

        String btnText = "Thêm Hóa Đơn";
        if (hoaDonEdit != null && isEditMode) {
            btnText = "Cập Nhật";
        }
        
        JButton btnLuu = new JButton(btnText);
        btnLuu.setPreferredSize(new Dimension(120, 32));
        btnLuu.setBackground(new Color(0, 102, 204));
        btnLuu.setForeground(Color.WHITE);

        JButton btnHuy = new JButton("Thoát");
        btnHuy.setPreferredSize(new Dimension(120, 32));

        pnlAction.add(btnLuu);
        pnlAction.add(btnHuy);

        pnlBottom.add(pnlTotal, BorderLayout.NORTH);
        pnlBottom.add(pnlAction, BorderLayout.CENTER);

        pnlMain.add(pnlBottom, BorderLayout.SOUTH);
        add(pnlMain);

        btnThemSP.addActionListener(e -> themSanPhamVaoBang());
        btnXoaSP.addActionListener(e -> xoaSanPhamKhoiBang());
        btnLuu.addActionListener(e -> luuHoaDon());
        btnHuy.addActionListener(e -> dispose());

        setupSearchKhachHang();

        if (hoaDonEdit != null) {
            if (!isEditMode) {
                txtKhachHang.setEnabled(false);
                btnThemSP.setEnabled(false);
                btnXoaSP.setEnabled(false);
                btnLuu.setVisible(false);
                txtNgayLap.setEnabled(false);
                txtGhiChu.setEditable(false);
            } else {
            }
        }
    }

    private void setupSearchKhachHang() {
        txtKhachHang.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterKhachHang();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterKhachHang();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterKhachHang();
            }
        });

        txtKhachHang.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    popupKhachHang.show(txtKhachHang, 0, txtKhachHang.getHeight());
                    popupKhachHang.requestFocus();
                }
            }
        });
    }

    private void filterKhachHang() {

        if (isAdjusting)
            return;

        String keyword = txtKhachHang.getText().trim().toLowerCase();

        if (keyword.isEmpty()) {
            txtKhachHang.setBackground(Color.WHITE);
            selectedKhachHang = null;
        } else {

            if (selectedKhachHang != null) {
                String fullInfo = String.format("%s - %s (Mã: %d)", selectedKhachHang.getHoTen(),
                        selectedKhachHang.getSoDienThoai(), selectedKhachHang.getMaKhachHang());

                if (txtKhachHang.getText().equals(fullInfo)) {
                    txtKhachHang.setBackground(Color.WHITE);
                } else {
                    txtKhachHang.setBackground(COLOR_ERROR);
                    selectedKhachHang = null;
                }
            } else {
                txtKhachHang.setBackground(COLOR_ERROR);
            }
        }

        popupKhachHang.setVisible(false);
        popupKhachHang.removeAll();

        if (keyword.isEmpty())
            return;

        int count = 0;
        for (KhachHang kh : listKhachHangCache) {
            String ten = kh.getHoTen().toLowerCase();
            String sdt = kh.getSoDienThoai();
            String ma = String.valueOf(kh.getMaKhachHang());

            if (ten.contains(keyword) || sdt.contains(keyword) || ma.contains(keyword)) {
                String displayText = String.format("%s - %s (Mã: %d)", kh.getHoTen(), kh.getSoDienThoai(),
                        kh.getMaKhachHang());
                JMenuItem item = new JMenuItem(displayText);
                item.addActionListener(e -> {

                    isAdjusting = true;
                    selectedKhachHang = kh;
                    txtKhachHang.setText(displayText);
                    txtKhachHang.setBackground(Color.WHITE);
                    popupKhachHang.setVisible(false);
                    isAdjusting = false;

                });
                popupKhachHang.add(item);
                count++;
                if (count >= 10)
                    break;
            }
        }

        if (count > 0) {
            popupKhachHang.setPopupSize(txtKhachHang.getWidth(), popupKhachHang.getPreferredSize().height);
            popupKhachHang.show(txtKhachHang, 0, txtKhachHang.getHeight());
            txtKhachHang.requestFocus();
        }
    }

    private void loadData() {
        listKhachHangCache = khachHangService.layTatCaKhachHang();

        if (hoaDonEdit != null) {
            for (KhachHang kh : listKhachHangCache) {
                if (kh.getMaKhachHang() == hoaDonEdit.getMaKhachHang()) {
                    isAdjusting = true;
                    selectedKhachHang = kh;
                    String fullInfo = String.format("%s - %s (Mã: %d)", kh.getHoTen(), kh.getSoDienThoai(),
                            kh.getMaKhachHang());
                    txtKhachHang.setText(fullInfo);
                    txtKhachHang.setBackground(Color.WHITE);
                    isAdjusting = false;
                    break;
                }
            }

            try {
                Date date = new SimpleDateFormat(DATE_FORMAT).parse(hoaDonEdit.getNgayLap());
                txtNgayLap.setDate(date);
            } catch (ParseException e) {
                try {
                    Date date = new SimpleDateFormat("yyyy-MM-dd").parse(hoaDonEdit.getNgayLap());
                    txtNgayLap.setDate(date);
                } catch(Exception ex) {
                    txtNgayLap.setDate(new Date());
                }
            }

            txtGhiChu.setText(hoaDonEdit.getGhiChu());
            listChiTiet = hoaDonService.layChiTietHoaDon(hoaDonEdit.getMaHoaDon());
            if (listChiTiet == null) listChiTiet = new ArrayList<>();
            updateTable();
        }
    }

    private void themSanPhamVaoBang() {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        ChonSanPhamDialog dialog = new ChonSanPhamDialog(parentFrame, sanPhamService);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            SanPham selectedSP = dialog.getSelectedSanPham();
            int soLuong = dialog.getSoLuong();

            if (selectedSP != null) {
                if (selectedSP.getSoLuongTonKho() < soLuong) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "Kho chỉ còn " + selectedSP.getSoLuongTonKho() + " " + selectedSP.getDonVi()
                                    + ". Bạn có chắc muốn xuất bán " + soLuong + "?",
                            "Cảnh báo tồn kho", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (confirm != JOptionPane.YES_OPTION)
                        return;
                }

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
            SanPham sp = sanPhamService.layTatCaSanPham().stream().filter(s -> s.getMaSanPham() == ct.getMaSanPham())
                    .findFirst().orElse(null);

            ImageIcon icon = null;
            if (sp != null) {
                icon = resizeImage(sp.getHinhAnh(), 50, 50);
            }

            tableModel.addRow(
                    new Object[] { ct.getMaSanPham(), icon, ct.getTenSanPham(), FormatterUtil.formatVND(ct.getDonGia()),
                            ct.getSoLuong(), FormatterUtil.formatVND(ct.getThanhTien()) });
            total += ct.getThanhTien();
        }
        lblTongTien.setText(FormatterUtil.formatVND(total));
    }

    private void luuHoaDon() {

        if (selectedKhachHang == null) {
            String txt = txtKhachHang.getText().trim();

            if (txt.contains("(Mã:") && txt.endsWith(")")) {
                try {
                    int startIndex = txt.lastIndexOf("(Mã:") + 5;
                    int endIndex = txt.length() - 1;
                    String idStr = txt.substring(startIndex, endIndex).trim();
                    int id = Integer.parseInt(idStr);

                    for (KhachHang kh : listKhachHangCache) {
                        if (kh.getMaKhachHang() == id) {
                            selectedKhachHang = kh;
                            break;
                        }
                    }
                } catch (Exception e) {

                }
            }
        }

        if (listChiTiet.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hóa đơn phải có ít nhất 1 sản phẩm!", "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        HoaDon hd = new HoaDon();
        if (selectedKhachHang != null) {
            hd.setMaKhachHang(selectedKhachHang.getMaKhachHang());  
        } else {
            hd.setMaKhachHang(null);
        }

        Date selectedDate = txtNgayLap.getDate();
        if (selectedDate == null)
            selectedDate = new Date();
        String strDate = new SimpleDateFormat(DATE_FORMAT).format(selectedDate);
        hd.setNgayLap(strDate);

        hd.setGhiChu(txtGhiChu.getText().trim());

        double tongTien = listChiTiet.stream().mapToDouble(ChiTietHoaDon::getThanhTien).sum();
        hd.setTongTien(tongTien);

        String msg;
        if (isEditMode && hoaDonEdit != null) {
            hd.setMaHoaDon(hoaDonEdit.getMaHoaDon());
            msg = hoaDonService.capNhatHoaDon(hd, listChiTiet);
        } else {
            msg = hoaDonService.taoHoaDonMoi(hd, listChiTiet);
        }

        JOptionPane.showMessageDialog(this, msg);
        if (msg.toLowerCase().contains("thành công")) {
            isSuccess = true;
            dispose();
        }
    }

    private ImageIcon resizeImage(String imagePath, int width, int height) {
        if (imagePath == null || imagePath.isEmpty())
            return null;
        try {
            File f = new File(imagePath);
            if (!f.exists())
                return null;
            ImageIcon icon = new ImageIcon(imagePath);
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isSuccess() {
        return isSuccess;
    }
}