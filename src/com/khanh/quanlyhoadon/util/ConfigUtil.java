package com.khanh.quanlyhoadon.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Vector;

public class ConfigUtil {

    // Path file config
    private static final String CONFIG_FILE_NAME = "config.properties";
    
    // Danh sách đơn vị
    private static final String DEFAULT_DON_VI = "Cái,Chiếc,Hộp,Thùng,Chai,Lọ,Gói,Túi,Kg,Mét,Bộ,Cặp,Ram,Cuộn";

    /**
     * Đọc danh sách đơn vị. 
     * Nếu chưa có file config -> Tự tạo -> Sau đó đọc lại.
     */
    public static Vector<String> getDanhSachDonVi() {
        File file = new File(CONFIG_FILE_NAME);

        // Kiểm tra nếu file không tồn tại thì tạo mới ngay
        if (!file.exists()) {
            System.out.println("Không thấy file config, tạo file mặc định.");
            initConfig(file);
        }

        // Đọc dữ liệu từ file
        Vector<String> listDonVi = new Vector<>();
        Properties prop = new Properties();

        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            
            prop.load(isr);
            String rawString = prop.getProperty("donvi");

            if (rawString != null && !rawString.isEmpty()) {
                listDonVi = convertList(rawString);
            }

        } catch (IOException e) {
            e.printStackTrace();
            
            // Nếu lỗi đọc file thì trả về list cứng trong code
            listDonVi = convertList(DEFAULT_DON_VI);
        }

        return listDonVi;
    }
    
    // Chuyển từ string danh sách , sang Vector String
    private static Vector<String> convertList(String rawString) {
    	Vector<String> list = new Vector<>();
    	
    	String[] items = rawString.split(",");
        for (String item : items) {
        	list.add(item.trim());
        }
        
        return list;
    }

    /**
     * Khởi tạo file config.properties với nội dung mặc định
     */
    private static void initConfig(File file) {
        Properties prop = new Properties();
        prop.setProperty("donvi", DEFAULT_DON_VI);

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            
            // Ghi file kèm theo dòng chú thích (Comment)
            prop.store(osw, "File cấu hình - Bạn có thể thêm đơn vị tính vào danh sách bên dưới:");
            System.out.println("Đã tạo file " + CONFIG_FILE_NAME + " thành công!");
            
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Không thể tạo file config!");
        }
    }
}