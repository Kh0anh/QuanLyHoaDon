package com.khanh.quanlyhoadon.main;

import java.awt.EventQueue;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import com.khanh.quanlyhoadon.view.MainFrame;

public class Main {
	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				UIManager.put("Button.minimumWidth", 120);
				UIManager.put("Button.minimumHeight", 40);
				FlatLightLaf.setup();

				MainFrame frame = new MainFrame();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
