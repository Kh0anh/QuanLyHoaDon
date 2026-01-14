package com.khanh.quanlyhoadon.view.dialogs;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.Vector;

import com.khanh.quanlyhoadon.model.SanPham;
import com.khanh.quanlyhoadon.service.SanPhamService;
import com.khanh.quanlyhoadon.util.*;

public class SanPhamDialog extends JDialog {

    private SanPhamService service;
    private SanPham sanPhamEdit;
    private boolean isSuccess = false; // Cờ báo hiệu lưu thành công để Tab cha load lại bảng

    private JTextField txtTen, txtDonGia;
    private JComboBox<String> cboDonVi;
    private JSpinner spnTonKho;
    private JTextArea txtMoTa;
    private JLabel lblPreview;
    private String currentImagePath = "";

    public SanPhamDialog(Frame parent, SanPham sanPhamEdit, SanPhamService service) {
        super(parent, sanPhamEdit == null ? "Thêm sản phẩm mới" : "Cập nhật sản phẩm", true);
        this.sanPhamEdit = sanPhamEdit;
        this.service = service;

        setMinimumSize(new Dimension(680, 440));
        setLocationRelativeTo(parent);
        
        initUI();
        fillData();
    }

    private void initUI() {
        JPanel pnlForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtTen = new JTextField(20);
        txtTen.setPreferredSize(new Dimension(300, 27));
        
        txtDonGia = new JTextField(20);
        txtDonGia.setPreferredSize(new Dimension(300, 27));
        
        spnTonKho = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
        spnTonKho.setPreferredSize(new Dimension(300, 27));
        
        // Lấy danh sách đơn vị từ config
        Vector<String> listDonVi = ConfigUtil.getDanhSachDonVi();
        cboDonVi = new JComboBox<>(listDonVi);
        cboDonVi.setPreferredSize(new Dimension(300, 27));
        
        txtMoTa = new JTextArea(6, 20); txtMoTa.setLineWrap(true);
        
        lblPreview = new JLabel("Chưa chọn ảnh", SwingConstants.CENTER);
        lblPreview.setPreferredSize(new Dimension(200, 200));
        lblPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        JButton btnChonAnh = new JButton("Chọn ảnh");

        // --- Layout ---
        // Cột 1: Thông tin
        gbc.gridx = 0; gbc.gridy = 0; pnlForm.add(new JLabel("Tên sản phẩm (*):"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; pnlForm.add(txtTen, gbc);

        gbc.gridx = 0; gbc.gridy = 1; pnlForm.add(new JLabel("Đơn giá (*):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; pnlForm.add(txtDonGia, gbc);

        gbc.gridx = 0; gbc.gridy = 2; pnlForm.add(new JLabel("Tồn kho:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; pnlForm.add(spnTonKho, gbc);

        gbc.gridx = 0; gbc.gridy = 3; pnlForm.add(new JLabel("Đơn vị:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; pnlForm.add(cboDonVi, gbc);

        gbc.gridx = 0; gbc.gridy = 4; pnlForm.add(new JLabel("Mô tả:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; pnlForm.add(new JScrollPane(txtMoTa), gbc);

        // Cột 2: Ảnh
        gbc.gridheight = 4; gbc.gridx = 2; gbc.gridy = 0; 
        pnlForm.add(lblPreview, gbc);

        gbc.gridheight = 1; gbc.gridx = 2; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        pnlForm.add(btnChonAnh, gbc);

        // Buttons
        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnLuu = new JButton("Lưu dữ liệu");
        btnLuu.setBackground(new Color(0, 123, 255)); 
        btnLuu.setForeground(Color.WHITE);
        JButton btnHuy = new JButton("Hủy bỏ");
        pnlBtn.add(btnLuu); pnlBtn.add(btnHuy);

        add(pnlForm, BorderLayout.CENTER);
        add(pnlBtn, BorderLayout.SOUTH);

        // --- Events ---
        btnChonAnh.addActionListener(e -> chonAnh());
        btnLuu.addActionListener(e -> luuDuLieu());
        btnHuy.addActionListener(e -> dispose());
    }

    private void fillData() {
        if (sanPhamEdit != null) {
            txtTen.setText(sanPhamEdit.getTenSanPham());
            txtDonGia.setText(String.valueOf((long) sanPhamEdit.getDonGia()));
            spnTonKho.setValue(sanPhamEdit.getSoLuongTonKho());
            cboDonVi.setSelectedItem(sanPhamEdit.getDonVi());
            txtMoTa.setText(sanPhamEdit.getMoTa());
            
            // Load ảnh cũ
            currentImagePath = sanPhamEdit.getHinhAnh();
            if (currentImagePath != null && !currentImagePath.isEmpty()) {
                lblPreview.setIcon(ImageUtil.resizeImage(currentImagePath, 200, 200));
                lblPreview.setText("");
            }
        } else {
        	// Mặc định chọn đơn vị đầu tiên
        	if (cboDonVi.getItemCount() > 0) {
                cboDonVi.setSelectedIndex(0);
            }
        }
    }

    private void chonAnh() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn hình ảnh sản phẩm");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Hình ảnh (JPG, PNG)", "jpg", "png", "jpeg"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            currentImagePath = file.getAbsolutePath();
            lblPreview.setIcon(ImageUtil.resizeImage(currentImagePath, 200, 200));
            lblPreview.setText("");
        }
    }

    private void luuDuLieu() {
        try {
            // Validate
            if (txtTen.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tên sản phẩm không được để trống!"); return;
            }
            double gia = Double.parseDouble(txtDonGia.getText().trim());
            if (gia < 0) { JOptionPane.showMessageDialog(this, "Giá không được âm!"); return; }
            
            // Lấy đơn vị từ comboBox
            String tenDonVi = "";
            Object selectedItem = cboDonVi.getSelectedItem();
            if (selectedItem != null) {
                tenDonVi = selectedItem.toString().trim();
            }
            if (tenDonVi.isEmpty()) { JOptionPane.showMessageDialog(this, "Bạn chưa chọn đơn vị!"); return; }
            
            // Bind data
            SanPham sp = new SanPham();
            sp.setTenSanPham(txtTen.getText().trim());
            sp.setDonGia(gia);
            sp.setSoLuongTonKho((int) spnTonKho.getValue());
            sp.setDonVi(tenDonVi);
            sp.setMoTa(txtMoTa.getText().trim());
            sp.setHinhAnh(currentImagePath);
            sp.setTrangThai(1);

            String msg;
            if (sanPhamEdit == null) {
                msg = service.themSanPham(sp);
            } else {
                sp.setMaSanPham(sanPhamEdit.getMaSanPham());
                msg = service.suaSanPham(sp);
            }

            JOptionPane.showMessageDialog(this, msg);
            
            if (msg.contains("thành công")) {
                isSuccess = true; // Đánh dấu thành công để parrent biết
                dispose();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Đơn giá phải là số!");
        }
    }

    // Getter để parrent kiểm tra
    public boolean isSuccess() {
        return isSuccess;
    }
}