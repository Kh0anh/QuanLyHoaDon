package com.khanh.quanlyhoadon.util;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FormatterUtil {

    private static final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    private static final SimpleDateFormat uiDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    private static final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static String formatVND(double amount) {
        return currencyFormat.format(amount);
    }

    public static String dbDateToUiDate(String dbDate) {
        if (dbDate == null || dbDate.isEmpty()) return "";
        try {
            Date date = dbDateFormat.parse(dbDate); 
            return uiDateFormat.format(date);
        } catch (Exception e) {
            try {
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dbDate);
                return uiDateFormat.format(date);
            } catch (Exception ex) {
                return dbDate;
            }
        }
    }
}