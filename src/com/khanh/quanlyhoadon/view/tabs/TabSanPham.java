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
	private Timer searchTimer;

	public TabSanPham() {
		this.service = new SanPhamService();
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
		txtTimKiem = new JTextField(20);
		txtTimKiem.setPreferredSize(new Dimension(120, 32));
		JButton btnLamMoi = new JButton("Xóa");
		btnLamMoi.setPreferredSize(new Dimension(120, 32));

		Component glue = Box.createHorizontalStrut(30);

		JButton btnThem = new JButton("Thêm mới");
		btnThem.setPreferredSize(new Dimension(120, 32));
		btnThem.setBackground(new Color(0, 153, 76));
		btnThem.setForeground(Color.WHITE);
		JButton btnSua = new JButton("Sửa");
		btnSua.setPreferredSize(new Dimension(120, 32));
		btnSua.setBackground(new Color(255, 153, 51));
		JButton btnXoa = new JButton("Xóa");
		btnXoa.setPreferredSize(new Dimension(120, 32));
		btnXoa.setBackground(new Color(204, 0, 0));
		btnXoa.setForeground(Color.WHITE);

		pnlTop.add(new JLabel("Tìm kiếm:"));
		pnlTop.add(txtTimKiem);
		pnlTop.add(btnLamMoi);
		pnlTop.add(glue);
		pnlTop.add(btnThem);
		pnlTop.add(btnSua);
		pnlTop.add(btnXoa);
		add(pnlTop, BorderLayout.NORTH);

		String[] columns = { "Mã sản phẩm", "Hình ảnh", "Tên sản phẩm", "Đơn giá", "Tồn kho", "Đơn vị", "Mô tả" };
		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}

			@Override
			public Class<?> getColumnClass(int columnIndex) {
				return columnIndex == 1 ? ImageIcon.class : Object.class;
			}
		};
		table = new JTable(tableModel);

		table.setRowHeight(45);

		DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
		rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
		table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
		table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

		table.getColumnModel().getColumn(0).setPreferredWidth(50);
		table.getColumnModel().getColumn(1).setPreferredWidth(50);
		table.getColumnModel().getColumn(2).setPreferredWidth(200);

		add(new JScrollPane(table), BorderLayout.CENTER);

		loadData(null);

		searchTimer = new Timer(200, e -> loadData(txtTimKiem.getText().trim()));
		searchTimer.setRepeats(false);

		txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				restartTimer();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				restartTimer();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				restartTimer();
			}

			private void restartTimer() {
				if (searchTimer.isRunning())
					searchTimer.stop();
				searchTimer.start();
			}
		});

		txtTimKiem.addActionListener(e -> loadData(txtTimKiem.getText().trim()));

		btnLamMoi.addActionListener(e -> {
			txtTimKiem.setText("");
			loadData(null);
		});

		txtTimKiem.addActionListener(e -> loadData(txtTimKiem.getText()));

		btnThem.addActionListener(e -> {
			showSanPhamDialog(null);
		});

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

					int row = table.getSelectedRow();
					if (row < 0)
						return;
				}
			}
		});
	}

	private void thucHienSua() {
		int row = table.getSelectedRow();
		if (row >= 0) {
			int maSP = (int) table.getValueAt(row, 0);
			SanPham sp = service.layTatCaSanPham().stream().filter(s -> s.getMaSanPham() == maSP).findFirst()
					.orElse(null);
			showSanPhamDialog(sp);
		} else {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa!");
		}
	}

	private void thucHienXoa() {
		int row = table.getSelectedRow();
		if (row >= 0) {
			int maSP = (int) table.getValueAt(row, 0);
			String tenSP = (String) table.getValueAt(row, 2);
			int confirm = JOptionPane.showConfirmDialog(this, "Xóa sản phẩm: " + tenSP + "?", "Xác nhận",
					JOptionPane.YES_NO_OPTION);
			if (confirm == JOptionPane.YES_OPTION) {
				JOptionPane.showMessageDialog(this, service.xoaSanPham(maSP));
				loadData(null);
			}
		} else {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!");
		}
	}

	private void showSanPhamDialog(SanPham sanPham) {

		Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
		SanPhamDialog dialog = new SanPhamDialog(parent, sanPham, service);
		dialog.setVisible(true);

		if (dialog.isSuccess()) {
			loadData(null);
		}
	}

	private void loadData(String keyword) {
		tableModel.setRowCount(0);
		List<SanPham> list = (keyword == null || keyword.isEmpty()) ? service.layTatCaSanPham()
				: service.timKiemSanPham(keyword);

		for (SanPham sp : list) {

			ImageIcon thumbnail = ImageUtil.resizeImage(sp.getHinhAnh(), 40, 40);

			tableModel.addRow(new Object[] { sp.getMaSanPham(), thumbnail, sp.getTenSanPham(),
					FormatterUtil.formatVND(sp.getDonGia()), sp.getSoLuongTonKho(), sp.getDonVi(), sp.getMoTa() });
		}
	}
}