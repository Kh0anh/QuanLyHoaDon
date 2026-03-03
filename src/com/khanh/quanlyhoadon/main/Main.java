package com.khanh.quanlyhoadon.main;

import java.awt.EventQueue;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;
import com.khanh.quanlyhoadon.config.DatabaseHelper;
import com.khanh.quanlyhoadon.util.ConfigUtil;
import com.khanh.quanlyhoadon.view.MainFrame;

public class Main {
	public static void main(String[] args) {
		DatabaseHelper.initDatabase();
		
		EventQueue.invokeLater(() -> {
			try {
				FlatLightLaf.setup();

				MainFrame frame = new MainFrame();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}