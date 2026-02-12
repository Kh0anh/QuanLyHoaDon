package com.khanh.quanlyhoadon.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Vector;

public class ConfigUtil {

	private static final String CONFIG_FILE_NAME = "config.properties";

	private static final String DEFAULT_DON_VI = "Cái,Chiếc,Hộp,Thùng,Chai,Lọ,Gói,Túi,Kg,Mét,Bộ,Cặp,Ram,Cuộn";

	public static Vector<String> getDanhSachDonVi() {
		File file = new File(CONFIG_FILE_NAME);

		if (!file.exists()) {
			System.out.println("Không thấy file config, tạo file mặc định.");
			initConfig(file);
		}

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

			listDonVi = convertList(DEFAULT_DON_VI);
		}

		return listDonVi;
	}

	private static Vector<String> convertList(String rawString) {
		Vector<String> list = new Vector<>();

		String[] items = rawString.split(",");
		for (String item : items) {
			list.add(item.trim());
		}

		return list;
	}

	private static void initConfig(File file) {
		Properties prop = new Properties();
		prop.setProperty("donvi", DEFAULT_DON_VI);

		try (FileOutputStream fos = new FileOutputStream(file);
				OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {

			prop.store(osw, "File cấu hình - Bạn có thể thêm đơn vị tính vào danh sách bên dưới:");
			System.out.println("Đã tạo file " + CONFIG_FILE_NAME + " thành công!");

		} catch (IOException e) {
			e.printStackTrace();
			System.err.println("Không thể tạo file config!");
		}
	}
}