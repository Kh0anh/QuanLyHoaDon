package com.khanh.quanlyhoadon.view;

import java.awt.EventQueue;

import javax.swing.*;
import com.khanh.quanlyhoadon.view.tabs.*;

public class MainFrame extends JFrame {
	
	private JTabbedPane tabbedPane;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					MainFrame frame = new MainFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public MainFrame() {
		setTitle("Quản lý Hóa đơn");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        // Thêm các tab chức năng vào
        tabbedPane.addTab("Thống kê", new ImageIcon(), new TabThongKe(), "Xem báo cáo doanh thu");
        tabbedPane.addTab("Lập Hóa Đơn", new ImageIcon(), new TabLapHoaDon(), "Tạo hóa đơn bán hàng mới");
        tabbedPane.addTab("Quản lý Hóa đơn", new ImageIcon(), new TabQuanLyHoaDon(), "Xem lịch sử hóa đơn");
        tabbedPane.addTab("Khách hàng", new ImageIcon(), new TabKhachHang(), "Quản lý thông tin khách hàng");
        tabbedPane.addTab("Sản phẩm", new ImageIcon(), new TabSanPham(), "Quản lý kho hàng");

        this.add(tabbedPane);

	}

}
