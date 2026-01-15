package com.khanh.quanlyhoadon.view.tabs;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import com.khanh.quanlyhoadon.model.HoaDon;
import com.khanh.quanlyhoadon.service.HoaDonService;
import com.khanh.quanlyhoadon.util.FormatterUtil;
import com.khanh.quanlyhoadon.view.dialogs.HoaDonDialog;

public class TabQuanLyHoaDon extends JPanel {

    private HoaDonService service;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtTimKiem;
    private Timer searchTimer;

    public TabQuanLyHoaDon() {
        this.service = new HoaDonService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtTimKiem = new JTextField(30);
        txtTimKiem.setPreferredSize(new Dimension(300, 35));

        JButton btnLamMoi = new JButton("Xóa trắng");
        Component glue = Box.createHorizontalStrut(30);
        JButton btnThem = new JButton("Tạo Hóa Đơn");
        btnThem.setBackground(new Color(0, 153, 76));
        btnThem.setForeground(Color.WHITE);
        JButton btnXem = new JButton("Xem Chi Tiết");
        btnXem.setBackground(new Color(0, 123, 255));
        btnXem.setForeground(Color.WHITE);
        JButton btnXoa = new JButton("Xóa");
        btnXoa.setBackground(new Color(204, 0, 0));
        btnXoa.setForeground(Color.WHITE);

        pnlTop.add(new JLabel("Tìm kiếm (Mã/Tên KH):"));
        pnlTop.add(txtTimKiem);
        pnlTop.add(btnLamMoi);
        pnlTop.add(glue);
        pnlTop.add(btnThem);
        pnlTop.add(btnXem);
        pnlTop.add(btnXoa);

        add(pnlTop, BorderLayout.NORTH);

        String[] columns = {"Mã HĐ", "Khách Hàng", "Ngày Lập", "Tổng Tiền", "Ghi Chú"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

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

        btnThem.addActionListener(e -> showHoaDonDialog(null));
        btnXem.addActionListener(e -> thucHienXem());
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
        JMenuItem mnuXem = new JMenuItem("Xem chi tiết / Sửa");
        JMenuItem mnuXoa = new JMenuItem("Xóa hóa đơn");
        JMenuItem mnuTaiLai = new JMenuItem("Tải lại danh sách");

        mnuXem.addActionListener(e -> thucHienXem());
        mnuXoa.addActionListener(e -> thucHienXoa());
        mnuTaiLai.addActionListener(e -> loadData(null));

        popupMenu.add(mnuXem);
        popupMenu.add(mnuXoa);
        popupMenu.addSeparator();
        popupMenu.add(mnuTaiLai);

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
            
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    thucHienXem();
                }
            }
        });

        loadData(null);
    }

    private void thucHienXem() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int maHD = (int) table.getValueAt(row, 0);
            HoaDon hd = service.layHoaDonTheoMa(maHD);
            showHoaDonDialog(hd);
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần xem!");
        }
    }

    private void thucHienXoa() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int maHD = (int) table.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Bạn có chắc muốn xóa hóa đơn mã: " + maHD + "?\nLưu ý: Không thể phục hồi.", 
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                String msg = service.xoaHoaDon(maHD);
                JOptionPane.showMessageDialog(this, msg);
                if (msg.contains("thành công")) {
                    loadData(null);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần xóa!");
        }
    }

    private void showHoaDonDialog(HoaDon hoaDon) {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        // HoaDonDialog này sẽ rất khác các Dialog trước vì nó cần chọn Khách và thêm nhiều SP
        HoaDonDialog dialog = new HoaDonDialog(parent, hoaDon, service);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData(txtTimKiem.getText().trim());
        }
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        List<HoaDon> list = (keyword == null || keyword.isEmpty()) ? 
                            service.layTatCaHoaDon() : service.timKiemHoaDon(keyword);
        
        for (HoaDon hd : list) {
            tableModel.addRow(new Object[]{
                hd.getMaHoaDon(),
                hd.getTenKhachHang(),
                hd.getNgayLap(),
                FormatterUtil.formatVND(hd.getTongTien()),
                hd.getGhiChu()
            });
        }
    }
}