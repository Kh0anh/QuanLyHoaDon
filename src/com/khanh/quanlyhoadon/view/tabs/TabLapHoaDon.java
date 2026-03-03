package com.khanh.quanlyhoadon.view.tabs;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.khanh.quanlyhoadon.model.ChiTietHoaDon;
import com.khanh.quanlyhoadon.model.HoaDon;
import com.khanh.quanlyhoadon.model.KhachHang;
import com.khanh.quanlyhoadon.model.SanPham;
import com.khanh.quanlyhoadon.service.HoaDonService;
import com.khanh.quanlyhoadon.service.KhachHangService;
import com.khanh.quanlyhoadon.service.SanPhamService;
import com.khanh.quanlyhoadon.util.FormatterUtil;

public class TabLapHoaDon extends JPanel {

	private SanPhamService sanPhamService;
	private KhachHangService khachHangService;
	private HoaDonService hoaDonService;

	private JTextField txtTimKiemSP;
	private JTable tableSanPham;
	private DefaultTableModel modelSanPham;
	private List<SanPham> listSanPhamCache;

	private JTextField txtTimKiemKH;
	private JPopupMenu popupKhachHang;
	private KhachHang selectedKhachHang = null;
	private boolean isAdjustingKH = false;
	private List<KhachHang> listKhachHangCache;

	private JTable tableGioHang;
	private DefaultTableModel modelGioHang;
	private List<ChiTietHoaDon> listGioHang;
	private boolean isUpdatingCart = false;

	private JLabel lblTongTien;
	private JTextArea txtGhiChu;

	private final Color COLOR_ERROR = new Color(255, 220, 220);

	public TabLapHoaDon() {
		this.sanPhamService = new SanPhamService();
		this.khachHangService = new KhachHangService();
		this.hoaDonService = new HoaDonService();

		this.listSanPhamCache = new ArrayList<>();
		this.listKhachHangCache = new ArrayList<>();
		this.listGioHang = new ArrayList<>();
		this.popupKhachHang = new JPopupMenu();

		setLayout(new BorderLayout());
		initUI();
		loadDataSanPham();
		loadDataKhachHang();
	}

	private void initUI() {
		JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createLeftPanel(), createRightPanel());
		splitPane.setDividerLocation(750);
		splitPane.setResizeWeight(0.65);
		add(splitPane, BorderLayout.CENTER);
	}

	private JPanel createLeftPanel() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(BorderFactory.createTitledBorder("Danh sách sản phẩm"));

		JPanel pnlSearch = new JPanel(new BorderLayout(5, 5));
		pnlSearch.setBorder(new EmptyBorder(5, 5, 5, 5));
		pnlSearch.add(new JLabel("Tìm sản phẩm: "), BorderLayout.WEST);

		txtTimKiemSP = new JTextField();
		txtTimKiemSP.setPreferredSize(new Dimension(200, 32));
		pnlSearch.add(txtTimKiemSP, BorderLayout.CENTER);

		JButton btnXoaTimKiem = new JButton("Xóa");
		btnXoaTimKiem.setPreferredSize(new Dimension(80, 32));
		btnXoaTimKiem.addActionListener(e -> {
			txtTimKiemSP.setText("");
			txtTimKiemSP.requestFocus();
			filterSanPham();
		});
		pnlSearch.add(btnXoaTimKiem, BorderLayout.EAST);

		String[] cols = { "Mã", "Hình Ảnh", "Tên Sản Phẩm", "Đơn Giá", "Tồn", "Chọn" };
		modelSanPham = new DefaultTableModel(cols, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return col == 5;
			}

			@Override
			public Class<?> getColumnClass(int columnIndex) {
				return columnIndex == 1 ? ImageIcon.class : Object.class;
			}
		};

		tableSanPham = new JTable(modelSanPham);
		tableSanPham.setRowHeight(60);

		tableSanPham.getColumnModel().getColumn(0).setPreferredWidth(40);
		tableSanPham.getColumnModel().getColumn(1).setPreferredWidth(60);
		tableSanPham.getColumnModel().getColumn(2).setPreferredWidth(200);
		tableSanPham.getColumnModel().getColumn(3).setPreferredWidth(80);
		tableSanPham.getColumnModel().getColumn(4).setPreferredWidth(40);
		tableSanPham.getColumnModel().getColumn(5).setPreferredWidth(80);

		tableSanPham.getColumnModel().getColumn(5)
				.setCellRenderer(new PanelButtonRenderer("Thêm", new Color(0, 153, 76), new Dimension(64, 28)));
		tableSanPham.getColumnModel().getColumn(5)
				.setCellEditor(new PanelButtonEditor("Thêm", new Color(0, 153, 76), new Dimension(64, 28), () -> {
					addToCart();
				}));

		DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
		rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
		tableSanPham.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
		tableSanPham.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

		panel.add(pnlSearch, BorderLayout.NORTH);
		panel.add(new JScrollPane(tableSanPham), BorderLayout.CENTER);

		txtTimKiemSP.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filterSanPham();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filterSanPham();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filterSanPham();
			}
		});

		tableSanPham.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2 && tableSanPham.getSelectedColumn() != 5) {
					addToCart();
				}
			}
		});

		return panel;
	}

	private JPanel createRightPanel() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(BorderFactory.createTitledBorder("Thông tin hóa đơn"));

		JPanel pnlKhachHang = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnlKhachHang.add(new JLabel("Khách hàng:"), gbc);

		txtTimKiemKH = new JTextField();
		txtTimKiemKH.setFont(new Font("Arial", Font.BOLD, 13));
		txtTimKiemKH.setToolTipText("Tìm tên hoặc SĐT...");

		txtTimKiemKH.setPreferredSize(new Dimension(200, 32));
		txtTimKiemKH.setMinimumSize(new Dimension(200, 32));

		gbc.gridx = 1;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		pnlKhachHang.add(txtTimKiemKH, gbc);

		JButton btnClearKH = new JButton("Xóa");
		btnClearKH.setPreferredSize(new Dimension(60, 32));
		btnClearKH.setMargin(new Insets(2, 2, 2, 2));
		gbc.gridx = 2;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnlKhachHang.add(btnClearKH, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		pnlKhachHang.add(new JLabel("Ghi chú:"), gbc);

		txtGhiChu = new JTextArea(3, 32);
		txtGhiChu.setLineWrap(true);

		JScrollPane scrollGhiChu = new JScrollPane(txtGhiChu);
		scrollGhiChu.setPreferredSize(new Dimension(200, 60));
		scrollGhiChu.setMinimumSize(new Dimension(200, 60));

		gbc.gridx = 1;
		gbc.gridy = 1;
		gbc.gridwidth = 2;
		pnlKhachHang.add(scrollGhiChu, gbc);

		String[] cols = { "Tên sản phẩm", "", "Số lượng", "", "Thành tiền", "" };
		modelGioHang = new DefaultTableModel(cols, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return col == 1 || col == 2 || col == 3 || col == 5;
			}
		};
		tableGioHang = new JTable(modelGioHang);
		tableGioHang.setRowHeight(30);

		tableGioHang.getColumnModel().getColumn(0).setPreferredWidth(140);
		tableGioHang.getColumnModel().getColumn(1).setPreferredWidth(25);
		tableGioHang.getColumnModel().getColumn(2).setPreferredWidth(50);
		tableGioHang.getColumnModel().getColumn(3).setPreferredWidth(25);
		tableGioHang.getColumnModel().getColumn(4).setPreferredWidth(80);
		tableGioHang.getColumnModel().getColumn(5).setPreferredWidth(60);

		tableGioHang.getColumnModel().getColumn(1)
				.setCellRenderer(new PanelButtonRenderer("-", new Color(255, 153, 5), new Dimension(25, 25)));
		tableGioHang.getColumnModel().getColumn(1)
				.setCellEditor(new PanelButtonEditor("-", new Color(255, 193, 7), new Dimension(25, 25), () -> {
					changeQuantity(-1);
				}));

		tableGioHang.getColumnModel().getColumn(3)
				.setCellRenderer(new PanelButtonRenderer("+", new Color(0, 123, 255), new Dimension(25, 25)));
		tableGioHang.getColumnModel().getColumn(3)
				.setCellEditor(new PanelButtonEditor("+", new Color(0, 123, 255), new Dimension(25, 25), () -> {
					changeQuantity(1);
				}));

		tableGioHang.getColumnModel().getColumn(5)
				.setCellRenderer(new PanelButtonRenderer("x", new Color(220, 53, 69), new Dimension(25, 25)));
		tableGioHang.getColumnModel().getColumn(5)
				.setCellEditor(new PanelButtonEditor("x", new Color(220, 53, 69), new Dimension(25, 25), () -> {
					removeSelectedItem();
				}));

		DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(JLabel.CENTER);
		tableGioHang.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

		tableGioHang.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

		JPanel pnlBottom = new JPanel(new BorderLayout());
		JPanel pnlTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		lblTongTien = new JLabel("0 VNĐ");
		lblTongTien.setFont(new Font("Arial", Font.BOLD, 16));
		lblTongTien.setForeground(Color.RED);
		pnlTotal.add(new JLabel("Tổng cộng: "));
		pnlTotal.add(lblTongTien);

		JPanel pnlBtn = new JPanel(new GridLayout(1, 2, 10, 0));

		JButton btnThanhToan = new JButton("Tạo hóa đơn");
		btnThanhToan.setBackground(new Color(0, 102, 204));
		btnThanhToan.setForeground(Color.WHITE);
		btnThanhToan.setFont(new Font("Arial", Font.BOLD, 16));
		btnThanhToan.setPreferredSize(new Dimension(120, 52));

		JButton btnXoaHoaDon = new JButton("Xóa hóa đơn");
		btnXoaHoaDon.setBackground(new Color(204, 0, 0));
		btnXoaHoaDon.setForeground(Color.WHITE);
		btnXoaHoaDon.setFont(new Font("Arial", Font.BOLD, 16));
		btnXoaHoaDon.setPreferredSize(new Dimension(120, 52));

		pnlBtn.add(btnXoaHoaDon);
		pnlBtn.add(btnThanhToan);
		pnlBottom.add(pnlTotal, BorderLayout.NORTH);
		pnlBottom.add(pnlBtn, BorderLayout.SOUTH);

		panel.add(pnlKhachHang, BorderLayout.NORTH);
		panel.add(new JScrollPane(tableGioHang), BorderLayout.CENTER);
		panel.add(pnlBottom, BorderLayout.SOUTH);

		setupCustomerSearch();

		btnClearKH.addActionListener(e -> {
			isAdjustingKH = true;
			selectedKhachHang = null;
			txtTimKiemKH.setText("");
			txtTimKiemKH.setBackground(Color.WHITE);
			isAdjustingKH = false;
		});

		btnThanhToan.addActionListener(e -> thucHienThanhToan());

		btnXoaHoaDon.addActionListener(e -> {
			if (listGioHang.isEmpty() && selectedKhachHang == null)
				return;
			int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa toàn bộ thông tin hóa đơn này?",
					"Xác nhận", JOptionPane.YES_NO_OPTION);
			if (confirm == JOptionPane.YES_OPTION) {
				resetForm();
			}
		});

		modelGioHang.addTableModelListener(e -> {
			if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 2) {
				if (!isUpdatingCart) {
					int row = e.getFirstRow();
					Object newVal = modelGioHang.getValueAt(row, 2);
					updateQuantityCart(row, newVal);
				}
			}
		});

		return panel;
	}

	private void changeQuantity(int delta) {
		int row = tableGioHang.getSelectedRow();
		if (row < 0)
			return;

		ChiTietHoaDon item = listGioHang.get(row);
		int currentQty = item.getSoLuong();
		int newQty = currentQty + delta;

		updateQuantityCart(row, newQty);
	}

	private void removeSelectedItem() {
		int row = tableGioHang.getSelectedRow();
		if (row >= 0) {
			listGioHang.remove(row);
			updateGioHangTable();
		}
	}

	private void updateQuantityCart(int row, Object newValue) {
		isUpdatingCart = true;
		try {
			int newSL = Integer.parseInt(newValue.toString());
			ChiTietHoaDon item = listGioHang.get(row);

			SanPham sp = listSanPhamCache.stream().filter(s -> s.getMaSanPham() == item.getMaSanPham()).findFirst()
					.orElse(null);

			if (sp != null) {
				if (newSL <= 0) {
					modelGioHang.setValueAt(1, row, 2);
					item.setSoLuong(1);
					item.setThanhTien(item.getDonGia());
					modelGioHang.setValueAt(FormatterUtil.formatVND(item.getThanhTien()), row, 4);
				} else if (newSL > sp.getSoLuongTonKho()) {
					JOptionPane.showMessageDialog(this, "Kho chỉ còn " + sp.getSoLuongTonKho() + " sản phẩm!");
					item.setSoLuong(sp.getSoLuongTonKho());
					item.setThanhTien(item.getSoLuong() * item.getDonGia());

					modelGioHang.setValueAt(item.getSoLuong(), row, 2);
					modelGioHang.setValueAt(FormatterUtil.formatVND(item.getThanhTien()), row, 4);
				} else {
					item.setSoLuong(newSL);
					item.setThanhTien(newSL * item.getDonGia());
					modelGioHang.setValueAt(newSL, row, 2);
					modelGioHang.setValueAt(FormatterUtil.formatVND(item.getThanhTien()), row, 4);
				}
				updateTotalLabel();
			}
		} catch (NumberFormatException ex) {
			modelGioHang.setValueAt(listGioHang.get(row).getSoLuong(), row, 2);
		}
		isUpdatingCart = false;
	}

	private void updateTotalLabel() {
		double total = listGioHang.stream().mapToDouble(ChiTietHoaDon::getThanhTien).sum();
		lblTongTien.setText(FormatterUtil.formatVND(total));
	}

	private void loadDataSanPham() {
		filterSanPham();
	}
	
	private void loadNewCache() {
		listSanPhamCache = sanPhamService.layTatCaSanPham();
	}

	private void filterSanPham() {
		String key = txtTimKiemSP.getText().toLowerCase().trim();
		modelSanPham.setRowCount(0);
		loadNewCache();
		List<SanPham> filtered = listSanPhamCache.stream().filter(sp -> key.isEmpty()
				|| sp.getTenSanPham().toLowerCase().contains(key) || String.valueOf(sp.getMaSanPham()).contains(key))
				.collect(Collectors.toList());

		for (SanPham sp : filtered) {
			ImageIcon icon = resizeImage(sp.getHinhAnh(), 50, 50);
			modelSanPham.addRow(new Object[] { sp.getMaSanPham(), icon, sp.getTenSanPham(),
					FormatterUtil.formatVND(sp.getDonGia()), sp.getSoLuongTonKho(), "Thêm" });
		}
	}

	private void addToCart() {
		int row = tableSanPham.getSelectedRow();
		if (row < 0)
			return;

		int maSP = (int) tableSanPham.getValueAt(row, 0);
		SanPham sp = listSanPhamCache.stream().filter(s -> s.getMaSanPham() == maSP).findFirst().orElse(null);

		if (sp != null) {
			if (sp.getSoLuongTonKho() <= 0) {
				JOptionPane.showMessageDialog(this, "Sản phẩm này đã hết hàng!", "Hết hàng",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			ChiTietHoaDon existingItem = null;
			for (ChiTietHoaDon item : listGioHang) {
				if (item.getMaSanPham() == maSP) {
					existingItem = item;
					break;
				}
			}

			if (existingItem != null) {
				if (existingItem.getSoLuong() >= sp.getSoLuongTonKho()) {
					JOptionPane.showMessageDialog(this, "Kho chỉ còn " + sp.getSoLuongTonKho() + " sản phẩm!",
							"Cảnh báo", JOptionPane.WARNING_MESSAGE);
					return;
				}
				existingItem.setSoLuong(existingItem.getSoLuong() + 1);
				existingItem.setThanhTien(existingItem.getSoLuong() * existingItem.getDonGia());
			} else {
				ChiTietHoaDon newItem = new ChiTietHoaDon();
				newItem.setMaSanPham(sp.getMaSanPham());
				newItem.setTenSanPham(sp.getTenSanPham());
				newItem.setDonVi(sp.getDonVi());
				newItem.setDonGia(sp.getDonGia());
				newItem.setSoLuong(1);
				newItem.setThanhTien(sp.getDonGia());
				listGioHang.add(newItem);
			}
			updateGioHangTable();
		}
	}

	private void updateGioHangTable() {
		isUpdatingCart = true;
		modelGioHang.setRowCount(0);
		double total = 0;
		for (ChiTietHoaDon item : listGioHang) {
			modelGioHang.addRow(new Object[] { item.getTenSanPham(), "-", item.getSoLuong(), "+",
					FormatterUtil.formatVND(item.getThanhTien()), "Xóa" });
			total += item.getThanhTien();
		}
		lblTongTien.setText(FormatterUtil.formatVND(total));
		isUpdatingCart = false;
	}

	private void loadDataKhachHang() {
		listKhachHangCache = khachHangService.layTatCaKhachHang();
	}

	private void setupCustomerSearch() {
		txtTimKiemKH.getDocument().addDocumentListener(new DocumentListener() {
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

		txtTimKiemKH.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_DOWN) {
					popupKhachHang.show(txtTimKiemKH, 0, txtTimKiemKH.getHeight());
					popupKhachHang.requestFocus();
				}
			}
		});
	}

	private void filterKhachHang() {
		if (isAdjustingKH)
			return;
		String key = txtTimKiemKH.getText().toLowerCase().trim();

		if (key.isEmpty()) {
			txtTimKiemKH.setBackground(Color.WHITE);
			selectedKhachHang = null;
			loadDataKhachHang();
		} else {
			if (selectedKhachHang != null) {
				String info = String.format("%s - %s", selectedKhachHang.getHoTen(),
						selectedKhachHang.getSoDienThoai());
				if (txtTimKiemKH.getText().equals(info)) {
					txtTimKiemKH.setBackground(Color.WHITE);
				} else {
					txtTimKiemKH.setBackground(COLOR_ERROR);
					selectedKhachHang = null;
				}
			} else {
				txtTimKiemKH.setBackground(COLOR_ERROR);
			}
		}

		popupKhachHang.setVisible(false);
		popupKhachHang.removeAll();
		if (key.isEmpty())
			return;

		int count = 0;
		for (KhachHang kh : listKhachHangCache) {
			if (kh.getHoTen().toLowerCase().contains(key) || kh.getSoDienThoai().contains(key)) {
				String display = String.format("%s - %s", kh.getHoTen(), kh.getSoDienThoai());
				JMenuItem item = new JMenuItem(display);
				item.addActionListener(e -> {
					isAdjustingKH = true;
					selectedKhachHang = kh;
					txtTimKiemKH.setText(display);
					txtTimKiemKH.setBackground(Color.WHITE);
					popupKhachHang.setVisible(false);
					isAdjustingKH = false;
				});
				popupKhachHang.add(item);
				count++;
				if (count >= 5)
					break;
			}
		}
		if (count > 0) {
			popupKhachHang.setPopupSize(txtTimKiemKH.getWidth(), popupKhachHang.getPreferredSize().height);
			popupKhachHang.show(txtTimKiemKH, 0, txtTimKiemKH.getHeight());
			txtTimKiemKH.requestFocus();
		}
	}

	private void thucHienThanhToan() {
		if (listGioHang.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Giỏ hàng đang trống!", "Lỗi", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận thanh toán hóa đơn: " + lblTongTien.getText() + "?",
				"Thanh Toán", JOptionPane.YES_NO_OPTION);

		if (confirm == JOptionPane.YES_OPTION) {
			HoaDon hd = new HoaDon();
			if (selectedKhachHang != null) {
				hd.setMaKhachHang(selectedKhachHang.getMaKhachHang());
			} else {
				hd.setMaKhachHang(null);
			}
			hd.setNgayLap(new SimpleDateFormat("HH:mm dd/MM/yyyy").format(new Date()));
			hd.setGhiChu(txtGhiChu.getText().trim());
			hd.setTongTien(listGioHang.stream().mapToDouble(ChiTietHoaDon::getThanhTien).sum());

			String msg = hoaDonService.taoHoaDonMoi(hd, listGioHang);
			JOptionPane.showMessageDialog(this, msg);

			if (msg.contains("thành công")) {
				resetForm();
			}
		}
	}

	private void resetForm() {
		listGioHang.clear();
		updateGioHangTable();
		txtGhiChu.setText("");
		isAdjustingKH = true;
		selectedKhachHang = null;
		txtTimKiemKH.setText("");
		txtTimKiemKH.setBackground(Color.WHITE);
		isAdjustingKH = false;
		loadDataSanPham();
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

	class PanelButtonRenderer extends JPanel implements TableCellRenderer {
		private JButton button;

		public PanelButtonRenderer(String label, Color color, Dimension size) {
			setLayout(new GridBagLayout());
			setOpaque(true);

			button = new JButton(label);
			button.setPreferredSize(size);
			button.setBackground(color);
			button.setForeground(Color.WHITE);
			button.setFont(new Font("Arial", Font.BOLD, 12));
			button.setFocusable(false);

			add(button);
		}

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
				int row, int column) {

			if (isSelected) {
				setBackground(table.getSelectionBackground());
			} else {
				setBackground(table.getBackground());
			}
			return this;
		}
	}

	class PanelButtonEditor extends AbstractCellEditor implements TableCellEditor {
		private JPanel panel;
		private JButton button;
		private Runnable action;

		public PanelButtonEditor(String label, Color color, Dimension size, Runnable action) {
			this.action = action;

			panel = new JPanel(new GridBagLayout());
			panel.setOpaque(true);

			button = new JButton(label);
			button.setPreferredSize(size);
			button.setBackground(color);
			button.setForeground(Color.WHITE);
			button.setFont(new Font("Arial", Font.BOLD, 12));
			button.setFocusable(false);

			button.addActionListener(e -> {
				fireEditingStopped();
				action.run();
			});

			panel.add(button);
		}

		@Override
		public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
				int column) {

			panel.setBackground(table.getSelectionBackground());
			return panel;
		}

		@Override
		public Object getCellEditorValue() {
			return "";
		}
	}
}