package com.khanh.quanlyhoadon.util;

import java.util.regex.Pattern;

public class ValidatorUtil {
    // Regex số điện thoại VN: Bắt đầu bằng 0, theo sau là 9 chữ số
    private static final String PHONE_REGEX = "^0\\d{9}$";
    
    // Regex Email cơ bản
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    public static boolean isValidPhoneNumber(String phone) {
        return phone != null && Pattern.matches(PHONE_REGEX, phone);
    }

    public static boolean isValidEmail(String email) {
        return Pattern.matches(EMAIL_REGEX, email);
    }
    
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}