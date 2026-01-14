package com.khanh.quanlyhoadon.view.tabs;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;

import com.khanh.quanlyhoadon.model.SanPham;
import com.khanh.quanlyhoadon.service.SanPhamService;
import com.khanh.quanlyhoadon.util.*;
import com.khanh.quanlyhoadon.view.dialogs.*;

public class TabSanPham extends JPanel {
    
    private SanPhamService service;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtTimKiem;

    public TabSanPham() {
        this.service = new SanPhamService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- 1. Công cụ ---
        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtTimKiem = new JTextField(20);
        txtTimKiem.setPreferredSize(new Dimension(400, 27));
        JButton btnTim = new JButton("Tìm");
        JButton btnLamMoi = new JButton("Xóa");
        
        Component glue = Box.createHorizontalStrut(30); 
        
        JButton btnThem = new JButton("Thêm mới");
        btnThem.setBackground(new Color(0, 153, 76)); btnThem.setForeground(Color.WHITE);
        JButton btnSua = new JButton("Sửa");
        btnSua.setBackground(new Color(255, 153, 51));
        JButton btnXoa = new JButton("Xóa");
        btnXoa.setBackground(new Color(204, 0, 0)); btnXoa.setForeground(Color.WHITE);

        pnlTop.add(new JLabel("Tìm kiếm:")); pnlTop.add(txtTimKiem);
        pnlTop.add(btnTim); pnlTop.add(btnLamMoi); pnlTop.add(glue);
        pnlTop.add(btnThem); pnlTop.add(btnSua); pnlTop.add(btnXoa);
        add(pnlTop, BorderLayout.NORTH);

        // --- 2. Bảng ---
        String[] columns = {"Mã sản phẩm", "Hình ảnh", "Tên sản phẩm", "Đơn giá", "Tồn kho", "Đơn vị", "Mô tả"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override // Không cho sửa trực tiếp
            public boolean isCellEditable(int row, int column) { return false; }
            @Override // Báo cho JTable biết cột 1 chứa Ảnh để nó vẽ đúng
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 1 ? ImageIcon.class : Object.class;
            }
        };
        table = new JTable(tableModel);
        // Tăng chiều cao dòng để hiển thị vừa ảnh thumbnail
        table.setRowHeight(70); 
        
        // Căn phải cho cột Tiền và Tồn kho
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

        // Chỉnh độ rộng cột
        table.getColumnModel().getColumn(0).setPreferredWidth(50);  // Mã
        table.getColumnModel().getColumn(1).setPreferredWidth(80);  // Ảnh
        table.getColumnModel().getColumn(2).setPreferredWidth(200); // Tên

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Xử lý event ---
        loadData(null);
        
        // Sự kiện nút Tìm kiếm
        btnTim.addActionListener(e -> loadData(txtTimKiem.getText()));
        
        // Sự kiện nút Xóa trắng ô tìm kiếm
        btnLamMoi.addActionListener(e -> { txtTimKiem.setText(""); loadData(null); });
        
        // Sự kiện nhấn Enter trên ô tìm kiếm sẽ bắt đầu search
        txtTimKiem.addActionListener(e -> loadData(txtTimKiem.getText()));

        // Nút Thêm: Gọi Dialog mới
        btnThem.addActionListener(e -> {
        	showSanPhamDialog(null);
        });

        // Nút Sửa
        btnSua.addActionListener(e -> thucHienSua());

        // Nút Xóa
        btnXoa.addActionListener(e -> thucHienXoa());

        // Sự kiện nhấn phím Delete trên ListView sẽ thực hiện xóa item
        table.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    thucHienXoa();
                }
            }
        });

        // --- ContextMenu ---
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem mnuSua = new JMenuItem("Sửa sản phẩm");
        JMenuItem mnuXoa = new JMenuItem("Xóa sản phẩm");
        JMenuItem mnuLamMoi = new JMenuItem("Tải lại danh sách");

        mnuSua.addActionListener(e -> thucHienSua());
        mnuXoa.addActionListener(e -> thucHienXoa());
        mnuLamMoi.addActionListener(e -> loadData(null));

        popupMenu.add(mnuSua);
        popupMenu.add(mnuXoa);
        popupMenu.addSeparator();
        popupMenu.add(mnuLamMoi);

        // Gán popup menu vào bảng và xử lý chọn dòng khi click chuột phải
        table.setComponentPopupMenu(popupMenu);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                // Nếu là click chuột phải
                if (SwingUtilities.isRightMouseButton(e)) {
                    int r = table.rowAtPoint(e.getPoint());
                    if (r >= 0 && r < table.getRowCount()) {
                        // Chọn dòng ngay tại vị trí chuột click
                        table.setRowSelectionInterval(r, r);
                    } else {
                        table.clearSelection();
                    }
                    // Hiển thị menu nếu click vào vùng hợp lệ
                    int row = table.getSelectedRow();
                    if (row < 0) return;
                }
            }
        });
    }
    
    // Hàm sửa sẽ thực hiện gọi Dialog sửa với item đã select trên ListView
    private void thucHienSua() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int maSP = (int) table.getValueAt(row, 0);
            SanPham sp = service.layTatCaSanPham().stream()
                    .filter(s -> s.getMaSanPham() == maSP).findFirst().orElse(null);
            showSanPhamDialog(sp);
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa!");
        }
    }

    // Hàm xóa sẽ thực hiện xóa item đã select trên ListView
    private void thucHienXoa() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int maSP = (int) table.getValueAt(row, 0);
            String tenSP = (String) table.getValueAt(row, 2); // Cột tên giờ là index 2
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Xóa sản phẩm: " + tenSP + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                JOptionPane.showMessageDialog(this, service.xoaSanPham(maSP));
                loadData(null);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!");
        }
    }
    
    private void showSanPhamDialog(SanPham sanPham) {
    	// Lấy Frame cha để Dialog hiện đúng chỗ modal
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
         SanPhamDialog dialog = new SanPhamDialog(parent, sanPham, service);
         dialog.setVisible(true);
         
         // Khi dialog đóng, kiểm tra nếu thành công thì load lại bảng
         if (dialog.isSuccess()) {
             loadData(null);
         }
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        List<SanPham> list = (keyword == null || keyword.isEmpty()) ? 
                             service.layTatCaSanPham() : service.timKiemSanPham(keyword);
        
        for (SanPham sp : list) {
            // Load và resize ảnh nhỏ cho bảng (60x60 pixel)
            ImageIcon thumbnail = ImageUtil.resizeImage(sp.getHinhAnh(), 60, 60);
            
            tableModel.addRow(new Object[]{
                sp.getMaSanPham(),
                thumbnail, // Dữ liệu cột 2 là ImageIcon
                sp.getTenSanPham(),
                FormatterUtil.formatVND(sp.getDonGia()),
                sp.getSoLuongTonKho(),
                sp.getDonVi(),
                sp.getMoTa()
            });
        }
    }
}