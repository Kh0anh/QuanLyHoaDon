package com.khanh.quanlyhoadon.view.tabs;

import java.awt.*;
import java.text.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.*;
import javax.swing.table.*;

import org.jfree.chart.*;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import com.toedter.calendar.JDateChooser;

import com.khanh.quanlyhoadon.model.*;
import com.khanh.quanlyhoadon.service.*;
import com.khanh.quanlyhoadon.util.*;

public class TabThongKe extends JPanel {

	private HoaDonService hoaDonService;

	private JDateChooser dateTuNgay, dateDenNgay;
	private JLabel lblDoanhThu, lblSoHoaDon, lblKhachMua;

	private JPanel pnlChartContainer;

	private final DateTimeFormatter DB_DATE_FORMAT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
	private final DateTimeFormatter CHART_LABEL_FORMAT = DateTimeFormatter.ofPattern("dd/MM");

	public TabThongKe() {
		this.hoaDonService = new HoaDonService();

		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));


		JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
		pnlTop.setBorder(BorderFactory.createTitledBorder("Bộ lọc thời gian"));

		dateTuNgay = new JDateChooser();
		dateTuNgay.setDateFormatString("dd/MM/yyyy");
		dateTuNgay.setPreferredSize(new Dimension(150, 32));

		LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
		dateTuNgay.setDate(Date.from(firstDayOfMonth.atStartOfDay(ZoneId.systemDefault()).toInstant()));

		dateDenNgay = new JDateChooser();
		dateDenNgay.setDateFormatString("dd/MM/yyyy");
		dateDenNgay.setPreferredSize(new Dimension(150, 32));
		dateDenNgay.setDate(new Date());

		JButton btnThongKe = new JButton("Xem Báo Cáo");
		btnThongKe.setFont(new Font("Arial", Font.BOLD, 14));
		btnThongKe.setBackground(new Color(0, 123, 255));
		btnThongKe.setForeground(Color.WHITE);
		btnThongKe.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnThongKe.setPreferredSize(new Dimension(150, 32));

		pnlTop.add(new JLabel("Từ ngày:"));
		pnlTop.add(dateTuNgay);
		pnlTop.add(new JLabel("Đến ngày:"));
		pnlTop.add(dateDenNgay);
		pnlTop.add(btnThongKe);

		add(pnlTop, BorderLayout.NORTH);

		JPanel pnlCenter = new JPanel(new BorderLayout(0, 20));

		JPanel pnlCards = new JPanel(new GridLayout(1, 3, 20, 0));

		lblDoanhThu = new JLabel("0 đ", SwingConstants.CENTER);
		lblSoHoaDon = new JLabel("0", SwingConstants.CENTER);
		lblKhachMua = new JLabel("0", SwingConstants.CENTER);

		pnlCards.add(createCard("TỔNG DOANH THU", lblDoanhThu, new Color(255, 159, 67)));
		pnlCards.add(createCard("TỔNG HÓA ĐƠN", lblSoHoaDon, new Color(46, 204, 113)));
		pnlCards.add(createCard("KHÁCH MUA HÀNG", lblKhachMua, new Color(52, 152, 219)));

		pnlChartContainer = new JPanel(new BorderLayout());
		pnlChartContainer.setBorder(BorderFactory.createTitledBorder("Biểu đồ biến động doanh thu"));
		pnlChartContainer.setBackground(Color.WHITE);

		pnlCenter.add(pnlCards, BorderLayout.NORTH);
		pnlCenter.add(pnlChartContainer, BorderLayout.CENTER);

		add(pnlCenter, BorderLayout.CENTER);

		btnThongKe.addActionListener(e -> thucHienThongKe());

		SwingUtilities.invokeLater(this::thucHienThongKe);
	}

	private JPanel createCard(String title, JLabel valueLabel, Color bgColor) {
		JPanel card = new JPanel(new BorderLayout());
		card.setBackground(bgColor);
		card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(bgColor.darker(), 1),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));

		JLabel lblTitle = new JLabel(title.toUpperCase(), SwingConstants.CENTER);
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lblTitle.setForeground(new Color(245, 245, 245));

		valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
		valueLabel.setForeground(Color.WHITE);

		card.add(lblTitle, BorderLayout.NORTH);
		card.add(valueLabel, BorderLayout.CENTER);

		card.setPreferredSize(new Dimension(200, 120));
		return card;
	}

	private void thucHienThongKe() {
		Date d1 = dateTuNgay.getDate();
		Date d2 = dateDenNgay.getDate();

		if (d1 == null || d2 == null) {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ ngày bắt đầu và kết thúc!");
			return;
		}

		if (d1.after(d2)) {
			JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được lớn hơn ngày kết thúc!");
			return;
		}

		LocalDate start = d1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate end = d2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

		List<HoaDon> allHoaDon = hoaDonService.layTatCaHoaDon();
		List<HoaDon> filteredList = new ArrayList<>();

		for (HoaDon hd : allHoaDon) {
			try {
				LocalDateTime hdDateTime = LocalDateTime.parse(hd.getNgayLap(), DB_DATE_FORMAT);
				LocalDate hdDate = hdDateTime.toLocalDate();

				if ((hdDate.isEqual(start) || hdDate.isAfter(start)) && (hdDate.isEqual(end) || hdDate.isBefore(end))) {
					filteredList.add(hd);
				}
			} catch (Exception e) {
			}
		}

		double tongDoanhThu = 0;
		Set<Integer> uniqueKhachHang = new HashSet<>();

		for (HoaDon hd : filteredList) {
			tongDoanhThu += hd.getTongTien();
			uniqueKhachHang.add(hd.getMaKhachHang());
		}

		lblDoanhThu.setText(FormatterUtil.formatVND(tongDoanhThu));
		lblSoHoaDon.setText(String.valueOf(filteredList.size()));
		lblKhachMua.setText(String.valueOf(uniqueKhachHang.size()));

		capNhatBieuDo(filteredList, start, end);
	}

	private void capNhatBieuDo(List<HoaDon> listHD, LocalDate start, LocalDate end) {
		DefaultCategoryDataset dataset = new DefaultCategoryDataset();

		Map<LocalDate, Double> revenueMap = new HashMap<>();

		long daysBetween = ChronoUnit.DAYS.between(start, end);
		if (daysBetween > 31) {
			for (HoaDon hd : listHD) {
				try {
					LocalDate date = LocalDateTime.parse(hd.getNgayLap(), DB_DATE_FORMAT).toLocalDate();
					revenueMap.put(date, revenueMap.getOrDefault(date, 0.0) + hd.getTongTien());
				} catch (Exception e) {
				}
			}

			List<LocalDate> sortedDates = new ArrayList<>(revenueMap.keySet());
			Collections.sort(sortedDates);

			for (LocalDate date : sortedDates) {
				dataset.addValue(revenueMap.get(date), "Doanh thu", date.format(CHART_LABEL_FORMAT));
			}

		} else {
			for (int i = 0; i <= daysBetween; i++) {
				revenueMap.put(start.plusDays(i), 0.0);
			}

			for (HoaDon hd : listHD) {
				try {
					LocalDate date = LocalDateTime.parse(hd.getNgayLap(), DB_DATE_FORMAT).toLocalDate();
					if (revenueMap.containsKey(date)) {
						revenueMap.put(date, revenueMap.get(date) + hd.getTongTien());
					}
				} catch (Exception e) {
				}
			}

			for (int i = 0; i <= daysBetween; i++) {
				LocalDate current = start.plusDays(i);
				dataset.addValue(revenueMap.get(current), "Doanh thu", current.format(CHART_LABEL_FORMAT));
			}
		}

		JFreeChart barChart = ChartFactory.createBarChart("DOANH THU THEO NGÀY",
				"Thời gian",
				"Doanh thu (VNĐ)",
				dataset, PlotOrientation.VERTICAL, false, true, false);

		customizeChart(barChart);

		ChartPanel chartPanel = new ChartPanel(barChart);
		chartPanel.setMouseWheelEnabled(true);
		
		chartPanel.setMaximumDrawWidth(20000);
		chartPanel.setMaximumDrawHeight(20000);
		chartPanel.setMinimumDrawWidth(0);
		chartPanel.setMinimumDrawHeight(0);

		pnlChartContainer.removeAll();
		pnlChartContainer.add(chartPanel, BorderLayout.CENTER);
		pnlChartContainer.validate();
		pnlChartContainer.repaint();
	}

	private void customizeChart(JFreeChart chart) {
		chart.setBackgroundPaint(Color.WHITE);
		chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 18));

		CategoryPlot plot = chart.getCategoryPlot();
		plot.setBackgroundPaint(Color.WHITE);
		plot.setRangeGridlinePaint(new Color(220, 220, 220));
		plot.setOutlineVisible(false);

		BarRenderer renderer = (BarRenderer) plot.getRenderer();
		renderer.setSeriesPaint(0, new Color(0, 123, 255));
		renderer.setBarPainter(new StandardBarPainter());
		renderer.setShadowVisible(false);
		renderer.setMaximumBarWidth(0.1);

		renderer.setBaseItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("#,###")));
		renderer.setBaseItemLabelsVisible(true);
		renderer.setBaseItemLabelFont(new Font("Segoe UI", Font.PLAIN, 11));

		NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
		rangeAxis.setNumberFormatOverride(new DecimalFormat("#,###"));
		rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		rangeAxis.setUpperMargin(0.15);

		plot.getDomainAxis().setLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
		plot.getDomainAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
		plot.getRangeAxis().setLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
		plot.getRangeAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
	}
}