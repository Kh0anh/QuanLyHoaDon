package com.khanh.quanlyhoadon.util;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FormatterUtil {

    // Định dạng tiền Việt Nam: 150000 -> 150.000 đ
    private static final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    
    // Định dạng ngày hiển thị lên giao diện: 22/12/2025
    private static final SimpleDateFormat uiDateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    // Định dạng ngày lưu xuống SQLite: 2025-12-22 14:30:00 (Chuẩn ISO để dễ sắp xếp)
    private static final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * Chuyển số thành chuỗi tiền tệ VNĐ.
     */
    public static String formatVND(double amount) {
        return currencyFormat.format(amount);
    }

    /**
     * Chuyển chuỗi ngày từ Database (yyyy-MM-dd...) sang hiển thị UI (dd/MM/yyyy).
     */
    public static String dbDateToUiDate(String dbDate) {
    	// Kiểm tra giá trị đầu vào
        if (dbDate == null || dbDate.isEmpty()) return "";
        try {
            // Parse linh hoạt nếu giá trị đầu vào không khớp với Timedate
            // Ở đây ta giả định format chuẩn, nếu lỗi trả về chuỗi gốc
            Date date = dbDateFormat.parse(dbDate); 
            return uiDateFormat.format(date);
        } catch (Exception e) {
            // Thử parse dạng ngắn nếu dạng dài thất bại
            try {
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dbDate);
                return uiDateFormat.format(date);
            } catch (Exception ex) {
                return dbDate; // Trả về nguyên gốc nếu không parse được
            }
        }
    }
}