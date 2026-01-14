package com.khanh.quanlyhoadon.util;

import java.awt.Image;
import java.io.File;

import javax.swing.ImageIcon;

public class ImageUtil {
	/**
     * Load và Resize ảnh từ đường dẫn file.
     * Trả về null nếu đường dẫn lỗi hoặc không tồn tại.
     */
    public static ImageIcon resizeImage(String imagePath, int width, int height) {
        if (imagePath == null || imagePath.isEmpty()) return null;
        try {
            File f = new File(imagePath);
            if (!f.exists()) return null; // File không tồn tại

            ImageIcon icon = new ImageIcon(imagePath);
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }
}
