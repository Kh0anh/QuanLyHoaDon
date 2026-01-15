package com.khanh.quanlyhoadon.view.tabs;

import java.awt.*;
import java.text.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import javax.swing.*;
import javax.swing.table.*;

import org.jfree.chart.*;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import com.toedter.calendar.JDateChooser;

import com.khanh.quanlyhoadon.model.*;
import com.khanh.quanlyhoadon.service.*;
import com.khanh.quanlyhoadon.util.*;

public class TabThongKe extends JPanel {

    // Service lấy số liệu
    private ThongKeService thongKeService;
    private HoaDonService hoaDonService;

    // Components giao diện
    private JDateChooser dateTuNgay, dateDenNgay;
    private JLabel lblDoanhThu, lblSoHoaDon, lblKhachMoi;
    private JTable tableChiTiet;
    private DefaultTableModel tableModel;
    
    // Panel chứa biểu đồ
    private JPanel pnlChartContainer;

    public TabThongKe() {
        this.thongKeService = new ThongKeService();
        this.hoaDonService = new HoaDonService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- 1. Công cụ ---
        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlTop.setBorder(BorderFactory.createTitledBorder("Bộ lọc thời gian"));

        dateTuNgay = new JDateChooser();
        dateTuNgay.setDateFormatString("dd/MM/yyyy");
        dateTuNgay.setPreferredSize(new Dimension(150, 30));
        
        // Mặc định chọn ngày đầu tháng
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        dateTuNgay.setDate(Date.from(firstDayOfMonth.atStartOfDay(ZoneId.systemDefault()).toInstant()));

        dateDenNgay = new JDateChooser();
        dateDenNgay.setDateFormatString("dd/MM/yyyy");
        dateDenNgay.setPreferredSize(new Dimension(150, 30));
        dateDenNgay.setDate(new Date()); // Mặc định hôm nay

        JButton btnThongKe = new JButton("Xem Báo Cáo");
        btnThongKe.setFont(new Font("Arial", Font.BOLD, 14));
        btnThongKe.setBackground(new Color(0, 123, 255));
        btnThongKe.setForeground(Color.WHITE);
        btnThongKe.setCursor(new Cursor(Cursor.HAND_CURSOR));

        pnlTop.add(new JLabel("Từ ngày:"));
        pnlTop.add(dateTuNgay);
        pnlTop.add(new JLabel("Đến ngày:"));
        pnlTop.add(dateDenNgay);
        pnlTop.add(btnThongKe);

        add(pnlTop, BorderLayout.NORTH);

        // --- 2. Content ---
        JPanel pnlCenter = new JPanel(new BorderLayout(0, 20));

        // 2a. Các Card thống kê
        JPanel pnlCards = new JPanel(new GridLayout(1, 3, 20, 0)); // 1 hàng, 3 cột, cách nhau 20px
        
        lblDoanhThu = new JLabel("0 đ", SwingConstants.CENTER);
        lblSoHoaDon = new JLabel("0", SwingConstants.CENTER);
        lblKhachMoi = new JLabel("0", SwingConstants.CENTER);

        // Màu sắc: Cam (Doanh thu), Xanh lá (Hóa đơn), Xanh dương nhạt (Khách)
        pnlCards.add(createCard("TỔNG DOANH THU", lblDoanhThu, new Color(255, 159, 67)));
        pnlCards.add(createCard("TỔNG HÓA ĐƠN", lblSoHoaDon, new Color(46, 204, 113)));
        pnlCards.add(createCard("KHÁCH HÀNG MỚI", lblKhachMoi, new Color(52, 152, 219)));

        // 2b. Biểu đồ doanh thu
        pnlChartContainer = new JPanel(new BorderLayout());
        pnlChartContainer.setBorder(BorderFactory.createTitledBorder("Biểu đồ biến động doanh thu"));
        pnlChartContainer.setBackground(Color.WHITE);

        pnlCenter.add(pnlCards, BorderLayout.NORTH);
        pnlCenter.add(pnlChartContainer, BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);

        // --- Event ---
        btnThongKe.addActionListener(e -> refresh());
        
        // Load dữ liệu lần đầu khi mở tab
        refresh();
    }

    /**
     * Hàm vẽ giao diện cho Card
     */
    private JPanel createCard(String title, JLabel valueLabel, Color bgColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createLineBorder(bgColor.darker(), 2, true)); // Viền bo tròn

        // Tiêu đề card
        JLabel lblTitle = new JLabel(title.toUpperCase(), SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Giá trị số liệu
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(Color.WHITE);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        card.setPreferredSize(new Dimension(200, 120));
        return card;
    }
    
    /**
     * Hàm vẽ giao diện cho Chart
     */
    private void customizeChart(JFreeChart chart) {
        // Màu nền trắng
        chart.setBackgroundPaint(Color.WHITE);
        
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY); // Đường kẻ ngang mờ

        // Chỉnh cột
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(70, 130, 180)); // Màu cột xanh
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter()); // Bỏ hiệu ứng bóng 3D
        renderer.setMaximumBarWidth(0.04);
       
        
        // Hiển thị số tiền trên đầu cột
        renderer.setBaseItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("#,###")));
        renderer.setBaseItemLabelsVisible(true);
        renderer.setBaseItemLabelPaint(Color.BLACK);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setNumberFormatOverride(new DecimalFormat("#,###")); // Format trục Y hiển thị số tiền 100.000 thay vì 100000
        rangeAxis.setUpperMargin(0.10); // Thêm khoảng trống so với giá trị lớn nhất
    }
    
    /**
     * Tải dữ liệu cho các Card và Chart
     */
    private void refresh() {
        Date d1 = dateTuNgay.getDate();
        Date d2 = dateDenNgay.getDate();
        if (d1 == null || d2 == null) return;
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String tuNgay = sdf.format(d1);
        String denNgay = sdf.format(d2);

        // 1. Cập nhật số liệu tổng quan (Cards)
//        double[] stats = service.layThongKeTongquat(tuNgay, denNgay);
//        lblSoHoaDon.setText(String.valueOf((int)stats[0]));
//        lblDoanhThu.setText(FormatterUtil.formatVND(stats[1]));
//        lblKhachMoi.setText(String.valueOf((int)stats[2]));

        // 2. VẼ BIỂU ĐỒ
        veBieuDoCot(tuNgay, denNgay);
    }
    
    private void veBieuDoCot(String tuNgay, String denNgay) {
        // Chuẩn bị Dataset
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        //Map<String, Double> data = service.layDuLieuBieuDo(tuNgay, denNgay);
        Map<String, Double> data = taoDuLieuMauTuDong(2);
        
        // Duyệt map và thêm vào dataset
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), "Doanh Thu", entry.getKey());
        }

        // B. Tạo biểu đồ Bar Chart
        JFreeChart barChart = ChartFactory.createBarChart(
                "BIỂU ĐỒ DOANH THU THEO NGÀY", // Tiêu đề
                "Thời gian",                    // Nhãn trục hoành (X)
                "Doanh thu (VNĐ)",              // Nhãn trục tung (Y)
                dataset,                        // Dữ liệu
                PlotOrientation.VERTICAL,       // Hướng biểu đồ
                false, true, false);

        // Tùy chỉnh giao diện biểu đồ cho đẹp
        customizeChart(barChart);

        ChartPanel chartPanel = new ChartPanel(barChart);
        
        // Đặt kích thước tối đa cao để tránh kéo dãn ảnh
        chartPanel.setMaximumDrawWidth(20000);
        chartPanel.setMaximumDrawHeight(20000);
        
        // Đặt kích thước tối thiếu về 0 tránh lỗi khi thu nhỏ
        chartPanel.setMinimumDrawWidth(0);
        chartPanel.setMinimumDrawHeight(0);
        
        pnlChartContainer.removeAll(); // Xóa biểu đồ cũ
        pnlChartContainer.add(chartPanel, BorderLayout.CENTER); //  Đưa vào Panel
        pnlChartContainer.validate(); // Render lại giao diện
        
    }
    
    private Map<String, Double> taoDuLieuMauTuDong(int soNgay) {
        Map<String, Double> data = new LinkedHashMap<>();
        
        // Bắt đầu từ ngày mùng 1 tháng hiện tại
        LocalDate currentDate = LocalDate.now().withDayOfMonth(1); 
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
        Random rand = new Random();

        for (int i = 0; i < soNgay; i++) {
            String keyNgay = currentDate.format(formatter);
            
            // Random doanh thu từ 500k đến 5 triệu
            // Công thức: min + (max - min) * random()
            double doanhThu = 500000 + (4500000 * rand.nextDouble());
            
            // Giả lập: Cuối tuần (Thứ 7, CN) doanh thu cao hơn
            if (currentDate.getDayOfWeek().getValue() >= 6) {
                doanhThu *= 1.5; // Tăng 50%
            }

            data.put(keyNgay, doanhThu);
            
            // Tăng lên 1 ngày
            currentDate = currentDate.plusDays(1);
        }

        return data;
    }
}