package com.khanh.quanlyhoadon.view.dialogs;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

import com.khanh.quanlyhoadon.model.SanPham;
import com.khanh.quanlyhoadon.service.SanPhamService;
import com.khanh.quanlyhoadon.util.FormatterUtil;

public class ChonSanPhamDialog extends JDialog {

    private SanPhamService sanPhamService;
    private List<SanPham> listAllSanPham;
    
    private JTextField txtTimKiem;
    private JTable tableSanPham;
    private DefaultTableModel tableModel;
    
    // Thêm Label hiển thị ảnh to bên phải
    private JLabel lblAnhChiTiet;
    
    private JLabel lblMaSP, lblTenSP, lblDonVi, lblDonGia, lblTonKho;
    private JSpinner spnSoLuong;
    private JButton btnThem;
    
    private SanPham selectedSanPham = null;
    private boolean isConfirmed = false;

    public ChonSanPhamDialog(Frame parent, SanPhamService service) {
        super(parent, "Tìm Kiếm & Chọn Sản Phẩm", true);
        this.sanPhamService = service;
        this.listAllSanPham = service.layTatCaSanPham();

        setSize(1000, 600); // Tăng kích thước một chút để chứa ảnh
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initUI();
    }

    private void initUI() {
        JPanel pnlMain = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // --- KHU VỰC TRÁI (2/3): TÌM KIẾM & DANH SÁCH ---
        JPanel pnlLeft = new JPanel(new BorderLayout(10, 10));
        pnlLeft.setBorder(BorderFactory.createTitledBorder("Danh sách sản phẩm"));
        
        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(200, 35));
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTimKiem.setToolTipText("Nhập Tên hoặc Mã sản phẩm để lọc...");
        
        JPanel pnlSearch = new JPanel(new BorderLayout());
        pnlSearch.add(new JLabel("Tìm kiếm: "), BorderLayout.WEST);
        pnlSearch.add(txtTimKiem, BorderLayout.CENTER);
        pnlSearch.setBorder(new EmptyBorder(5, 5, 5, 5));

        // Cột: Mã, Ảnh, Tên, Giá, Tồn
        String[] cols = {"Mã", "Hình ảnh", "Tên Sản Phẩm", "Đơn Giá", "Tồn"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                // Cột 1 là Ảnh (ImageIcon)
                return columnIndex == 1 ? ImageIcon.class : Object.class;
            }
        };
        tableSanPham = new JTable(tableModel);
        tableSanPham.setRowHeight(60); // Tăng chiều cao dòng để chứa ảnh thumbnail
        
        // Chỉnh độ rộng cột
        tableSanPham.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableSanPham.getColumnModel().getColumn(1).setPreferredWidth(60); // Cột ảnh
        tableSanPham.getColumnModel().getColumn(2).setPreferredWidth(250);
        
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tableSanPham.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        tableSanPham.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

        pnlLeft.add(pnlSearch, BorderLayout.NORTH);
        pnlLeft.add(new JScrollPane(tableSanPham), BorderLayout.CENTER);

        // --- KHU VỰC PHẢI (1/3): CHI TIẾT & ACTION ---
        JPanel pnlRight = new JPanel(new BorderLayout());
        pnlRight.setBorder(BorderFactory.createTitledBorder("Chi tiết chọn"));
        
        JPanel pnlInfo = new JPanel(new GridBagLayout());
        GridBagConstraints gbcInfo = new GridBagConstraints();
        gbcInfo.insets = new Insets(5, 5, 5, 5);
        gbcInfo.fill = GridBagConstraints.HORIZONTAL;
        gbcInfo.weightx = 1.0;
        
        // 1. Ảnh lớn chi tiết (Nằm trên cùng)
        lblAnhChiTiet = new JLabel("No Image", SwingConstants.CENTER);
        lblAnhChiTiet.setPreferredSize(new Dimension(180, 180));
        lblAnhChiTiet.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        gbcInfo.gridx = 0; gbcInfo.gridy = 0; 
        gbcInfo.gridwidth = 2; // Chiếm trọn bề ngang
        pnlInfo.add(lblAnhChiTiet, gbcInfo);

        // 2. Các thông tin text
        lblMaSP = createValueLabel();
        lblTenSP = createValueLabel(); 
        lblTenSP.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTenSP.setForeground(new Color(0, 102, 204));
        
        lblDonVi = createValueLabel();
        lblDonGia = createValueLabel();
        lblDonGia.setForeground(Color.RED);
        lblDonGia.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        lblTonKho = createValueLabel();
        
        gbcInfo.gridwidth = 1; // Trả về mặc định
        addInfoRow(pnlInfo, gbcInfo, 1, "Mã SP:", lblMaSP);
        addInfoRow(pnlInfo, gbcInfo, 2, "Tên SP:", lblTenSP);
        addInfoRow(pnlInfo, gbcInfo, 3, "Đơn vị:", lblDonVi);
        addInfoRow(pnlInfo, gbcInfo, 4, "Đơn giá:", lblDonGia);
        addInfoRow(pnlInfo, gbcInfo, 5, "Tồn kho:", lblTonKho);
        
        JSeparator sep = new JSeparator();
        gbcInfo.gridx = 0; gbcInfo.gridy = 6; gbcInfo.gridwidth = 2;
        pnlInfo.add(sep, gbcInfo);

        gbcInfo.gridwidth = 1;
        gbcInfo.gridx = 0; gbcInfo.gridy = 7;
        pnlInfo.add(new JLabel("Số lượng xuất:"), gbcInfo);
        
        spnSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        spnSoLuong.setPreferredSize(new Dimension(100, 30));
        spnSoLuong.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbcInfo.gridx = 1; gbcInfo.gridy = 7;
        pnlInfo.add(spnSoLuong, gbcInfo);

        JPanel pnlButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        pnlButtons.setBorder(new EmptyBorder(20, 10, 10, 10));
        
        btnThem = new JButton("Thêm");
        btnThem.setBackground(new Color(0, 153, 76));
        btnThem.setForeground(Color.WHITE);
        btnThem.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnThem.setEnabled(false); 
        
        JButton btnHuy = new JButton("Hủy");
        btnHuy.setBackground(new Color(204, 0, 0));
        btnHuy.setForeground(Color.WHITE);

        pnlButtons.add(btnThem);
        pnlButtons.add(btnHuy);

        pnlRight.add(pnlInfo, BorderLayout.NORTH);
        pnlRight.add(pnlButtons, BorderLayout.SOUTH);

        // --- ADD VÀO MAIN PANEL ---
        // Left Panel chiếm 2/3 (weightx = 0.7)
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.7;
        pnlMain.add(pnlLeft, gbc);

        // Right Panel chiếm 1/3 (weightx = 0.3)
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 0.3;
        pnlMain.add(pnlRight, gbc);

        add(pnlMain);

        // --- EVENTS ---
        loadDataToTable("");

        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { loadDataToTable(txtTimKiem.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { loadDataToTable(txtTimKiem.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { loadDataToTable(txtTimKiem.getText()); }
        });

        tableSanPham.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetail();
            }
        });
        
        tableSanPham.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && btnThem.isEnabled()) {
                    btnThem.doClick();
                }
            }
        });

        btnThem.addActionListener(e -> {
            if (selectedSanPham == null) return;
            isConfirmed = true;
            dispose();
        });

        btnHuy.addActionListener(e -> dispose());
    }

    private void addInfoRow(JPanel pnl, GridBagConstraints gbc, int row, String label, JLabel valueLabel) {
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        pnl.add(new JLabel(label), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        gbc.weightx = 1.0;
        pnl.add(valueLabel, gbc);
    }

    private JLabel createValueLabel() {
        JLabel lbl = new JLabel("---");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return lbl;
    }

    private void loadDataToTable(String keyword) {
        tableModel.setRowCount(0);
        String key = keyword.toLowerCase().trim();
        
        List<SanPham> filteredList = listAllSanPham.stream()
                .filter(sp -> key.isEmpty() || 
                              sp.getTenSanPham().toLowerCase().contains(key) || 
                              String.valueOf(sp.getMaSanPham()).contains(key))
                .collect(Collectors.toList());

        for (SanPham sp : filteredList) {
            // Resize ảnh nhỏ (50x50) cho Table
            ImageIcon icon = resizeImage(sp.getHinhAnh(), 50, 50);

            tableModel.addRow(new Object[]{
                sp.getMaSanPham(),
                icon, // Cột 2 chứa ImageIcon
                sp.getTenSanPham(),
                FormatterUtil.formatVND(sp.getDonGia()),
                sp.getSoLuongTonKho()
            });
        }
    }

    private void showDetail() {
        int row = tableSanPham.getSelectedRow();
        if (row >= 0) {
            int maSP = (int) tableSanPham.getValueAt(row, 0);
            selectedSanPham = listAllSanPham.stream()
                    .filter(s -> s.getMaSanPham() == maSP).findFirst().orElse(null);
            
            if (selectedSanPham != null) {
                // Load ảnh lớn (180x180) cho Detail
                ImageIcon iconBig = resizeImage(selectedSanPham.getHinhAnh(), 180, 180);
                if (iconBig != null) {
                    lblAnhChiTiet.setText("");
                    lblAnhChiTiet.setIcon(iconBig);
                } else {
                    lblAnhChiTiet.setIcon(null);
                    lblAnhChiTiet.setText("No Image");
                }

                lblMaSP.setText(String.valueOf(selectedSanPham.getMaSanPham()));
                lblTenSP.setText("<html>" + selectedSanPham.getTenSanPham() + "</html>");
                lblDonVi.setText(selectedSanPham.getDonVi());
                lblDonGia.setText(FormatterUtil.formatVND(selectedSanPham.getDonGia()));
                lblTonKho.setText(String.valueOf(selectedSanPham.getSoLuongTonKho()));
                
                spnSoLuong.setValue(1);
                btnThem.setEnabled(true);
            }
        } else {
            clearDetail();
        }
    }

    private void clearDetail() {
        selectedSanPham = null;
        lblAnhChiTiet.setIcon(null);
        lblAnhChiTiet.setText("No Image");
        lblMaSP.setText("---");
        lblTenSP.setText("---");
        lblDonVi.setText("---");
        lblDonGia.setText("---");
        lblTonKho.setText("---");
        btnThem.setEnabled(false);
    }
    
    // Hàm tiện ích Resize ảnh
    private ImageIcon resizeImage(String imagePath, int width, int height) {
        if (imagePath == null || imagePath.isEmpty()) return null;
        try {
            File f = new File(imagePath);
            if (!f.exists()) return null;

            ImageIcon icon = new ImageIcon(imagePath);
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isConfirmed() { return isConfirmed; }
    public SanPham getSelectedSanPham() { return selectedSanPham; }
    public int getSoLuong() { return (int) spnSoLuong.getValue(); }
}