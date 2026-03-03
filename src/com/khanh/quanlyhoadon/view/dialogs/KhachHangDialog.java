package com.khanh.quanlyhoadon.view.dialogs;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import com.khanh.quanlyhoadon.model.KhachHang;
import com.khanh.quanlyhoadon.service.KhachHangService;
import com.khanh.quanlyhoadon.util.ValidatorUtil;

public class KhachHangDialog extends JDialog {

	private KhachHangService service;
	private KhachHang khachHangEdit;
	private boolean isSuccess = false;

	private JTextField txtHoTen, txtSoDienThoai;
	private JTextArea txtDiaChi, txtGhiChu;
	
	private final Color COLOR_ERROR = new Color(255, 220, 220);

	public KhachHangDialog(Frame parent, KhachHang khachHangEdit, KhachHangService service) {
		super(parent, khachHangEdit == null ? "Thêm Khách Hàng" : "Cập Nhật Khách Hàng", true);
		this.khachHangEdit = khachHangEdit;
		this.service = service;

		setSize(500, 450);
		setMinimumSize(new Dimension(450, 400));
		setLocationRelativeTo(parent);

		initUI();
		fillData();
	}

	private void initUI() {
		JPanel pnlForm = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 5, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		txtHoTen = new JTextField(20);
		txtHoTen.setPreferredSize(new Dimension(150, 32));
		txtSoDienThoai = new JTextField(20);
		txtSoDienThoai.setPreferredSize(new Dimension(150, 32));
		txtDiaChi = new JTextArea(3, 20);
		txtDiaChi.setPreferredSize(new Dimension(150, 32));
		txtDiaChi.setLineWrap(true);
		txtGhiChu = new JTextArea(3, 20);
		txtGhiChu.setLineWrap(true);
		txtGhiChu.setPreferredSize(new Dimension(150, 32));

		gbc.gridx = 0;
		gbc.gridy = 0;
		pnlForm.add(new JLabel("Họ tên (*):"), gbc);
		gbc.gridx = 1;
		gbc.gridy = 0;
		pnlForm.add(txtHoTen, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		pnlForm.add(new JLabel("Số điện thoại (*):"), gbc);
		gbc.gridx = 1;
		gbc.gridy = 1;
		pnlForm.add(txtSoDienThoai, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		pnlForm.add(new JLabel("Địa chỉ:"), gbc);
		gbc.gridx = 1;
		gbc.gridy = 2;
		pnlForm.add(new JScrollPane(txtDiaChi), gbc);

		gbc.gridx = 0;
		gbc.gridy = 3;
		pnlForm.add(new JLabel("Ghi chú:"), gbc);
		gbc.gridx = 1;
		gbc.gridy = 3;
		pnlForm.add(new JScrollPane(txtGhiChu), gbc);

		JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
		JButton btnLuu = new JButton("Lưu Dữ Liệu");
		btnLuu.setPreferredSize(new Dimension(120, 32));
		btnLuu.setBackground(new Color(0, 123, 255));
		btnLuu.setForeground(Color.WHITE);
		JButton btnHuy = new JButton("Hủy Bỏ");
		btnHuy.setPreferredSize(new Dimension(120, 32));

		pnlBtn.add(btnLuu);
		pnlBtn.add(btnHuy);

		add(pnlForm, BorderLayout.CENTER);
		add(pnlBtn, BorderLayout.SOUTH);

		btnLuu.addActionListener(e -> luuDuLieu());
		btnHuy.addActionListener(e -> dispose());
		
		txtSoDienThoai.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filterSoDienThoai();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filterSoDienThoai();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filterSoDienThoai();
			}
		});
	}

	private void fillData() {
		if (khachHangEdit != null) {
			txtHoTen.setText(khachHangEdit.getHoTen());
			txtSoDienThoai.setText(khachHangEdit.getSoDienThoai());
			txtDiaChi.setText(khachHangEdit.getDiaChi());
			txtGhiChu.setText(khachHangEdit.getGhiChu());
		}
	}
	
	private void filterSoDienThoai() {
		String soDienThoai = txtSoDienThoai.getText().trim();
		
		if (!ValidatorUtil.isValidPhoneNumber(soDienThoai)) {
			txtSoDienThoai.setBackground(COLOR_ERROR);
			return;
		} else {
			txtSoDienThoai.setBackground(Color.WHITE);
			return;
		}
	}

	private void luuDuLieu() {
		String ten = txtHoTen.getText().trim();
		String soDienThoai = txtSoDienThoai.getText().trim();
		if (ten.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Họ tên không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			txtHoTen.requestFocus();
			return;
		}
		
		if (!ValidatorUtil.isValidPhoneNumber(soDienThoai)) {
			JOptionPane.showMessageDialog(this, "Số điện thoại không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			txtHoTen.requestFocus();
			return;
		}
		
		if (soDienThoai.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Số điện thoại không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			txtHoTen.requestFocus();
			return;
		}

		KhachHang kh = new KhachHang();
		kh.setHoTen(ten);
		kh.setSoDienThoai(soDienThoai);
		kh.setDiaChi(txtDiaChi.getText().trim());
		kh.setGhiChu(txtGhiChu.getText().trim());

		String msg;
		if (khachHangEdit == null) {
			msg = service.themKhachHang(kh);
		} else {
			kh.setMaKhachHang(khachHangEdit.getMaKhachHang());
			msg = service.suaKhachHang(kh);
		}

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