package com.khanh.quanlyhoadon.view.tabs;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import com.khanh.quanlyhoadon.model.KhachHang;
import com.khanh.quanlyhoadon.service.KhachHangService;
import com.khanh.quanlyhoadon.view.dialogs.KhachHangDialog;

public class TabKhachHang extends JPanel {

    private KhachHangService service;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtTimKiem;
    private Timer searchTimer;

    public TabKhachHang() {
        this.service = new KhachHangService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtTimKiem = new JTextField(30);
        txtTimKiem.setPreferredSize(new Dimension(300, 35));
        
        JButton btnLamMoi = new JButton("Xóa trắng");
        Component glue = Box.createHorizontalStrut(30);
        JButton btnThem = new JButton("Thêm Mới");
        btnThem.setBackground(new Color(0, 153, 76)); 
        btnThem.setForeground(Color.WHITE);
        JButton btnSua = new JButton("Sửa");
        btnSua.setBackground(new Color(255, 153, 51));
        JButton btnXoa = new JButton("Xóa");
        btnXoa.setBackground(new Color(204, 0, 0)); 
        btnXoa.setForeground(Color.WHITE);

        pnlTop.add(new JLabel("Tìm kiếm (Tên/SĐT):"));
        pnlTop.add(txtTimKiem);
        pnlTop.add(btnLamMoi);
        pnlTop.add(glue);
        pnlTop.add(btnThem);
        pnlTop.add(btnSua);
        pnlTop.add(btnXoa);

        add(pnlTop, BorderLayout.NORTH);

        String[] columns = {"Mã KH", "Họ Tên", "Số Điện Thoại", "Địa Chỉ", "Ghi Chú"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);

        add(new JScrollPane(table), BorderLayout.CENTER);

        searchTimer = new Timer(500, e -> loadData(txtTimKiem.getText().trim()));
        searchTimer.setRepeats(false);

        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { restartTimer(); }
            @Override public void removeUpdate(DocumentEvent e) { restartTimer(); }
            @Override public void changedUpdate(DocumentEvent e) { restartTimer(); }
            
            private void restartTimer() {
                if (searchTimer.isRunning()) searchTimer.stop();
                searchTimer.start();
            }
        });

        txtTimKiem.addActionListener(e -> loadData(txtTimKiem.getText().trim()));

        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            loadData(null);
        });

        btnThem.addActionListener(e -> showKhachHangDialog(null));
        btnSua.addActionListener(e -> thucHienSua());
        btnXoa.addActionListener(e -> thucHienXoa());

        table.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    thucHienXoa();
                }
            }
        });

        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem mnuSua = new JMenuItem("Sửa thông tin");
        JMenuItem mnuXoa = new JMenuItem("Xóa khách hàng");
        JMenuItem mnuLamMoi = new JMenuItem("Tải lại");

        mnuSua.addActionListener(e -> thucHienSua());
        mnuXoa.addActionListener(e -> thucHienXoa());
        mnuLamMoi.addActionListener(e -> loadData(null));

        popupMenu.add(mnuSua);
        popupMenu.add(mnuXoa);
        popupMenu.addSeparator();
        popupMenu.add(mnuLamMoi);

        table.setComponentPopupMenu(popupMenu);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    int r = table.rowAtPoint(e.getPoint());
                    if (r >= 0 && r < table.getRowCount()) {
                        table.setRowSelectionInterval(r, r);
                    } else {
                        table.clearSelection();
                    }
                }
            }
        });

        loadData(null);
    }

    private void thucHienSua() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int maKH = (int) table.getValueAt(row, 0);
            KhachHang kh = service.layTatCaKhachHang().stream()
                    .filter(k -> k.getMaKhachHang() == maKH).findFirst().orElse(null);
            showKhachHangDialog(kh);
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần sửa!");
        }
    }

    private void thucHienXoa() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int maKH = (int) table.getValueAt(row, 0);
            String tenKH = (String) table.getValueAt(row, 1);
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Bạn có chắc muốn xóa khách hàng: " + tenKH + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                String msg = service.xoaKhachHang(maKH);
                JOptionPane.showMessageDialog(this, msg);
                if (msg.contains("thành công")) {
                    loadData(null);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần xóa!");
        }
    }

    private void showKhachHangDialog(KhachHang khachHang) {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        KhachHangDialog dialog = new KhachHangDialog(parent, khachHang, service);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData(txtTimKiem.getText().trim());
        }
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        List<KhachHang> list = (keyword == null || keyword.isEmpty()) ? 
                               service.layTatCaKhachHang() : service.timKiemKhachHang(keyword);
        
        for (KhachHang kh : list) {
            tableModel.addRow(new Object[]{
                kh.getMaKhachHang(),
                kh.getHoTen(),
                kh.getSoDienThoai(),
                kh.getDiaChi(),
                kh.getGhiChu()
            });
        }
    }
}