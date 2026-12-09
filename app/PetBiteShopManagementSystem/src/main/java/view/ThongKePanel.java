package view;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import dao.ThongKe_DAO;
import entity.SanPham;

public class ThongKePanel extends JPanel implements ActionListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String currentScreenCode;
    private ThongKe_DAO thongKeDAO = new ThongKe_DAO();

    // Components lọc dữ liệu & Panel chứa thanh lọc
    private JPanel panelFilter;
    private JComboBox<String> cboKieuThoiGian;
    private JTextField txtTuNgay, txtDenNgay;
    private JButton btnThongKe, btnXuatExcel;

    // Thẻ Card tổng quan
    private JLabel lblValCard1, lblTitleCard1;
    private JLabel lblValCard2, lblTitleCard2;
    private JLabel lblValCard3, lblTitleCard3;
    private JLabel lblValCard4, lblTitleCard4;

    // Bảng chi tiết
    private JTable tblChiTiet;
    private DefaultTableModel modelTable;
    private RevenueChart chartRevenue;
    private JPanel chartWrapper;
    private JButton btnXemThem;
    private JLabel lblPageInfo;
    private ArrayList<Object[]> allRows = new ArrayList<>();
    private int displayedCount = 0;

    public ThongKePanel(String screenCode) {
        this.currentScreenCode = screenCode;
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.MAIN_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        panelFilter = createFilterPanel();
        updateDateRangeBySelection();
        add(panelFilter, BorderLayout.NORTH);
        add(createMainContentPanel(), BorderLayout.CENTER);
        
        setupScreenMode(screenCode);
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                new EmptyBorder(5, 10, 5, 10)
        ));

        cboKieuThoiGian = new JComboBox<>(new String[]{"Hôm nay", "Theo Tháng", "Theo Năm", "Tùy chọn khoảng"});
        cboKieuThoiGian.setFont(AppTheme.FONT_PLAIN);
        
        // Bắt sự kiện thay đổi lựa chọn thời gian trên ComboBox để tự động cập nhật mốc ngày
        cboKieuThoiGian.addActionListener(e -> updateDateRangeBySelection());

        LocalDate now = LocalDate.now();
        txtTuNgay = new JTextField(now.withDayOfMonth(1).toString(), 9);
        txtDenNgay = new JTextField(now.toString(), 9);
        txtTuNgay.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        txtDenNgay.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(4, 8, 4, 8)));

        btnThongKe = createButton("Xem thống kê", AppTheme.SIDEBAR_BG, Color.WHITE);
        btnXuatExcel = createButton("Xuất Excel", new Color(40, 167, 69), Color.WHITE);

        btnThongKe.addActionListener(this);
        btnXuatExcel.addActionListener(this);

        panel.add(createLabel("Thời gian:"));
        panel.add(cboKieuThoiGian);
        panel.add(createLabel("Từ ngày:"));
        panel.add(txtTuNgay);
        panel.add(createLabel("Đến ngày:"));
        panel.add(txtDenNgay);
        panel.add(btnThongKe);
        panel.add(btnXuatExcel);

        return panel;
    }

    private JPanel createMainContentPanel() {
        JPanel panelMain = new JPanel();
        panelMain.setLayout(new BoxLayout(panelMain, BoxLayout.Y_AXIS));
        panelMain.setOpaque(false);

        // Cards Tổng Quan
        JPanel panelCards = new JPanel(new GridLayout(1, 4, 16, 0));
        panelCards.setOpaque(false);
        panelCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));

        lblTitleCard1 = createCardTitle("TỔNG");
        lblValCard1 = createCardValue("0", AppTheme.SIDEBAR_BG);
        panelCards.add(createCardPanel(lblTitleCard1, lblValCard1, AppTheme.SIDEBAR_BG));

        lblTitleCard2 = createCardTitle("THÔNG SỐ 2");
        lblValCard2 = createCardValue("0", new Color(23, 162, 184));
        panelCards.add(createCardPanel(lblTitleCard2, lblValCard2, new Color(23, 162, 184)));

        lblTitleCard3 = createCardTitle("THÔNG SỐ 3");
        lblValCard3 = createCardValue("0", new Color(255, 165, 0));
        panelCards.add(createCardPanel(lblTitleCard3, lblValCard3, new Color(255, 165, 0)));

        lblTitleCard4 = createCardTitle("THÔNG SỐ 4");
        lblValCard4 = createCardValue("0", new Color(220, 53, 69));
        panelCards.add(createCardPanel(lblTitleCard4, lblValCard4, new Color(220, 53, 69)));

        panelMain.add(panelCards);
        panelMain.add(Box.createRigidArea(new Dimension(0, 16)));

        chartRevenue = new RevenueChart();
        chartRevenue.setPreferredSize(new Dimension(0, 200));
        chartRevenue.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        chartRevenue.setAlignmentX(Component.CENTER_ALIGNMENT);

        chartWrapper = new JPanel(new BorderLayout());
        chartWrapper.setOpaque(false);
        chartWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        chartWrapper.add(chartRevenue, BorderLayout.CENTER);
        panelMain.add(chartWrapper);
        panelMain.add(Box.createRigidArea(new Dimension(0, 16)));

        // Bảng Chi Tiết bọc trong BorderLayout
        JPanel panelTableContainer = new JPanel(new BorderLayout());
        panelTableContainer.setOpaque(false);

        modelTable = new DefaultTableModel();
        tblChiTiet = new JTable(modelTable);
        tblChiTiet.setFont(AppTheme.FONT_PLAIN);
        tblChiTiet.setRowHeight(36);
        tblChiTiet.setShowGrid(false);
        tblChiTiet.setIntercellSpacing(new Dimension(0, 0));
        tblChiTiet.setFillsViewportHeight(true);
        tblChiTiet.setBackground(Color.WHITE);
        tblChiTiet.setSelectionBackground(new Color(240, 246, 252));
        tblChiTiet.setSelectionForeground(new Color(45, 62, 80));
        tblChiTiet.getTableHeader().setReorderingAllowed(false);
        tblChiTiet.getTableHeader().setPreferredSize(new Dimension(100, 38));
        tblChiTiet.getTableHeader().setDefaultRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setOpaque(true);
                lbl.setBackground(new Color(240, 244, 250));
                lbl.setForeground(new Color(45, 62, 80));
                lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblChiTiet);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER, 1));
        panelTableContainer.add(scrollPane, BorderLayout.CENTER);

        btnXemThem = createButton("Xem thêm", new Color(228, 232, 238), AppTheme.SIDEBAR_BG);
        btnXemThem.addActionListener(e -> {
            displayedCount += 10;
            renderPage();
        });
        lblPageInfo = new JLabel("");
        lblPageInfo.setFont(AppTheme.FONT_PLAIN);
        lblPageInfo.setForeground(AppTheme.SIDEBAR_BG);
        JPanel pMore = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        pMore.setOpaque(false);
        pMore.add(lblPageInfo);
        pMore.add(btnXemThem);
        panelTableContainer.add(pMore, BorderLayout.SOUTH);

        panelMain.add(panelTableContainer);

        return panelMain;
    }

    /** Tự động điền ngày tháng tương ứng khi người dùng chọn ComboBox */
    private void updateDateRangeBySelection() {
        String selected = (String) cboKieuThoiGian.getSelectedItem();
        LocalDate now = LocalDate.now();

        if (selected == null) return;

        switch (selected) {
            case "Hôm nay":
                txtTuNgay.setText(now.toString());
                txtDenNgay.setText(now.toString());
                txtTuNgay.setEnabled(false);
                txtDenNgay.setEnabled(false);
                break;
            case "Theo Tháng":
                txtTuNgay.setText(now.withDayOfMonth(1).toString());
                txtDenNgay.setText(now.toString());
                txtTuNgay.setEnabled(false);
                txtDenNgay.setEnabled(false);
                break;
            case "Theo Năm":
                txtTuNgay.setText(now.minusYears(4).withDayOfYear(1).toString());
                txtDenNgay.setText(now.toString());
                txtTuNgay.setEnabled(false);
                txtDenNgay.setEnabled(false);
                break;
            case "Tùy chọn khoảng":
                txtTuNgay.setEnabled(true);
                txtDenNgay.setEnabled(true);
                break;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();

        if (o.equals(btnThongKe)) {
            loadDataToTable();
        } else if (o.equals(btnXuatExcel)) {
            JOptionPane.showMessageDialog(this, "Chức năng xuất Excel đang được phát triển!");
        }
    }

    public void loadDataToTable() {
        String tuNgay = txtTuNgay.getText().trim();
        String denNgay = txtDenNgay.getText().trim();
        modelTable.setRowCount(0);
        allRows.clear();
        displayedCount = 0;

        DecimalFormat dfMoney = new DecimalFormat("#,##0 VNĐ");

        if (currentScreenCode.equals("STAT_REVENUE")) {
            ArrayList<Object[]> list = thongKeDAO.getThongKeDoanhThu(tuNgay, denNgay);
            double tongTienChuaVAT = 0;
            double tongThanhTien = 0;
            double tongHoanTra = 0;

            for (Object[] row : list) {
                allRows.add(row);
                String loai = (String) row[3];
                double thanhTien = (double) row[6];
                double chuaVAT = (double) row[5];

                if (loai.equals("Bán hàng")) {
                    tongTienChuaVAT += chuaVAT;
                    tongThanhTien += thanhTien;
                } else if (loai.equals("Trả hàng")) {
                    tongHoanTra += Math.abs(thanhTien);
                }
            }

            lblTitleCard1.setText("TỔNG DOANH THU (CHƯA VAT)");
            lblValCard1.setText(dfMoney.format(tongTienChuaVAT));

            lblTitleCard2.setText("TỔNG THANH TOÁN (GỒM VAT)");
            lblValCard2.setText(dfMoney.format(tongThanhTien));

            lblTitleCard3.setText("TỔNG TIỀN HOÀN TRẢ");
            lblValCard3.setText(dfMoney.format(tongHoanTra));

            lblTitleCard4.setText("DOANH THU THỰC TẾ");
            lblValCard4.setText(dfMoney.format(tongTienChuaVAT - tongHoanTra));

            Map<String, Double> byDate = new LinkedHashMap<>();
            boolean theoNam = "Theo Năm".equals(cboKieuThoiGian.getSelectedItem());
            for (Object[] row : list) {
                String ngay = String.valueOf(row[2]);
                String key = theoNam ? (ngay.length() >= 4 ? ngay.substring(0, 4) : ngay)
                                    : (ngay.length() > 10 ? ngay.substring(0, 10) : ngay);
                byDate.merge(key, (double) row[6], Double::sum);
            }
            chartRevenue.setData(byDate, theoNam ? "Doanh thu theo năm (VNĐ)" : "Doanh thu theo ngày (VNĐ)", "VNĐ");

        } else if (currentScreenCode.equals("STAT_PRODUCTS")) {
            chartRevenue.clearData();
            ArrayList<Object[]> list = thongKeDAO.getThongKeSanPham(tuNgay, denNgay);
            int tongSlBan = 0;
            int tongSlTra = 0;
            int tongSlThucTe = 0;

            for (Object[] row : list) {
                allRows.add(row);
                tongSlBan += (int) row[4];
                tongSlTra += (int) row[5];
                tongSlThucTe += (int) row[6];
            }

            lblTitleCard1.setText("TỔNG SL BÁN THỰC TẾ");
            lblValCard1.setText(tongSlThucTe + " SP");

            lblTitleCard2.setText("TỔNG SL ĐÃ BÁN");
            lblValCard2.setText(tongSlBan + " SP");

            lblTitleCard3.setText("TỔNG SL KHÁCH TRẢ");
            lblValCard3.setText(tongSlTra + " SP");

            lblTitleCard4.setText("SẢN PHẨM GHI NHẬN");
            lblValCard4.setText(list.size() + " Mặt hàng");

            Map<String, Double> byProd = new LinkedHashMap<>();
            for (Object[] row : allRows) {
                byProd.merge(String.valueOf(row[2]), (double) (int) row[6], Double::sum);
            }
            chartRevenue.setData(byProd, "Số lượng bán thực tế theo sản phẩm", "SP");

        } else if (currentScreenCode.equals("STAT_SERVICES")) {
            chartRevenue.clearData();
            ArrayList<Object[]> list = thongKeDAO.getThongKeDichVu(tuNgay, denNgay);
            int tongLuot = 0;
            double tongDoanhThuDV = 0;

            for (Object[] row : list) {
                allRows.add(row);
                tongLuot += (int) row[4];
                tongDoanhThuDV += (double) row[5];
            }

            lblTitleCard1.setText("TỔNG LƯỢT DỊCH VỤ");
            lblValCard1.setText(tongLuot + " Lượt");

            lblTitleCard2.setText("TỔNG DOANH THU DỊCH VỤ");
            lblValCard2.setText(dfMoney.format(tongDoanhThuDV));

            lblTitleCard3.setText("DỊCH VỤ CUNG CẤP");
            lblValCard3.setText(list.size() + " Dịch vụ");

            lblTitleCard4.setText("TRẠNG THÁI");
            lblValCard4.setText("Hoàn thành");

            Map<String, Double> bySvc = new LinkedHashMap<>();
            for (Object[] row : allRows) {
                bySvc.merge(String.valueOf(row[2]), (double) row[5], Double::sum);
            }
            chartRevenue.setData(bySvc, "Doanh thu dịch vụ theo loại", "VNĐ");

        } else if (currentScreenCode.equals("STAT_INVENTORY")) {
            chartRevenue.clearData();
            ArrayList<SanPham> list = thongKeDAO.getBaoCaoTonKho();
            int stt = 1;
            int totalTon = 0;

            for (SanPham sp : list) {
                Object[] row = new Object[] {
                    stt++,
                    sp.getMaSP(),
                    sp.getTenSP(),
                    sp.getDonViTinh(),
                    sp.getGiaBan() != null ? dfMoney.format(sp.getGiaBan()) : "0 VNĐ",
                    sp.getSoLuongTon()
                };
                allRows.add(row);
                totalTon += sp.getSoLuongTon();
            }

            lblTitleCard1.setText("TỔNG LOẠI SẢN PHẨM");
            lblValCard1.setText(list.size() + " Loại");

            lblTitleCard2.setText("TỔNG SỐ LƯỢNG TỒN");
            lblValCard2.setText(totalTon + " Sản phẩm");

            lblTitleCard3.setText("TRẠNG THÁI KHO");
            lblValCard3.setText("Ổn định");

            lblTitleCard4.setText("CẬP NHẬT LÚC");
            lblValCard4.setText("Hôm nay");
        }
        renderPage();
    }

    private void renderPage() {
        modelTable.setRowCount(0);
        int end = Math.min(displayedCount + 10, allRows.size());
        if (displayedCount == 0) displayedCount = 10;
        end = Math.min(displayedCount, allRows.size());
        for (int i = 0; i < end; i++) {
            modelTable.addRow(allRows.get(i));
        }
        if (btnXemThem != null) {
            btnXemThem.setVisible(end < allRows.size());
        }
        if (lblPageInfo != null) {
            lblPageInfo.setText("Hiển thị " + end + "/" + allRows.size() + " hoá đơn");
        }
    }

    public void setupScreenMode(String screenCode) {
        this.currentScreenCode = screenCode;
        modelTable.setRowCount(0);
        
        // Ẩn thanh lọc thời gian nếu là màn hình Báo cáo tồn kho
        boolean isInventory = screenCode.equals("STAT_INVENTORY");
        if (panelFilter != null) {
            panelFilter.setVisible(!isInventory);
        }
        if (chartWrapper != null) {
            chartWrapper.setVisible(screenCode.equals("STAT_REVENUE"));
        }

        switch (screenCode) {
            case "STAT_REVENUE":
                modelTable.setColumnIdentifiers(new String[]{"STT", "Mã HĐ / Phiếu", "Ngày tạo", "Loại", "Khách hàng", "Tiền chưa VAT", "Thành tiền"});
                loadDataToTable();
                break;
            case "STAT_PRODUCTS":
                modelTable.setColumnIdentifiers(new String[]{"STT", "Mã SP", "Tên sản phẩm", "ĐVT", "SL Bán", "SL Trả", "SL Thực tế"});
                loadDataToTable();
                break;
            case "STAT_SERVICES":
                modelTable.setColumnIdentifiers(new String[]{"STT", "Mã DV", "Tên dịch vụ", "Đơn giá", "Số lượt", "Doanh thu DV"});
                loadDataToTable();
                break;
            case "STAT_INVENTORY":
                modelTable.setColumnIdentifiers(new String[]{"STT", "Mã SP", "Tên sản phẩm", "ĐVT", "Đơn giá bán", "Số lượng tồn"});
                loadDataToTable();
                break;
        }
    }

    // --- Helper UI Methods ---
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.FONT_BOLD);
        label.setForeground(AppTheme.SIDEBAR_BG);
        return label;
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1, true),
                new EmptyBorder(6, 14, 6, 14)));
        return btn;
    }

    private JLabel createCardTitle(String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(new Color(120, 130, 140));
        lbl.setBorder(new EmptyBorder(8, 12, 0, 0));
        return lbl;
    }

    private JLabel createCardValue(String value, Color color) {
        JLabel lbl = new JLabel(value, SwingConstants.LEFT);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        lbl.setForeground(color);
        lbl.setBorder(new EmptyBorder(0, 12, 8, 0));
        return lbl;
    }

    private JPanel createCardPanel(JLabel lblTitle, JLabel lblValue, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createLineBorder(AppTheme.BORDER, 1)
        ));
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }
    static class RevenueChart extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private Map<String, Double> data = new LinkedHashMap<>();
        private String title = "";
        private String unit = "";
        void setData(Map<String, Double> d, String t, String u) { data = (d == null) ? new LinkedHashMap<>() : d; title = t == null ? "" : t; unit = u == null ? "" : u; repaint(); }
        void clearData() { data.clear(); title = ""; unit = ""; repaint(); }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(Color.WHITE); g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(225, 230, 238)); g2.drawRect(0, 0, w - 1, h - 1);
            if (data == null || data.isEmpty()) {
                g2.setColor(new Color(122, 140, 160)); g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
                String msg = "Chua co du lieu. Bam \"Xem thong ke\" de hien thi bieu do.";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
                return;
            }
            g2.setColor(new Color(18, 57, 88)); g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            FontMetrics tfm = g2.getFontMetrics();
            g2.drawString(title, (w - tfm.stringWidth(title)) / 2, 24);
            int padL = 75, padR = 20, padT = 44, padB = 46;
            int plotW = w - padL - padR, plotH = h - padT - padB;
            double max = 0;
            for (double v : data.values()) if (v > max) max = v;
            if (max <= 0) max = 1;
            g2.setColor(new Color(200, 205, 215));
            g2.drawLine(padL, padT, padL, padT + plotH);
            g2.drawLine(padL, padT + plotH, padL + plotW, padT + plotH);
            // Y-axis ticks + unit
            g2.setColor(new Color(120, 130, 140));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            for (int t = 0; t <= 4; t++) {
                int y = padT + plotH - (int)(t / 4.0 * plotH);
                double val = max * t / 4.0;
                String lab = String.format("%,.0f", val);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(lab, padL - fm.stringWidth(lab) - 4, y + 3);
                g2.setColor(new Color(235, 238, 243));
                g2.drawLine(padL, y, padL + plotW, y);
                g2.setColor(new Color(120, 130, 140));
            }
            if (unit != null && !unit.isEmpty()) {
                g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                g2.drawString(unit, 8, padT - 6);
            }
            int n = data.size();
            int barW = Math.max(8, plotW / Math.max(1, n) - 6);
            int i = 0;
            for (Map.Entry<String, Double> e : data.entrySet()) {
                double v = e.getValue();
                int barH = (int) (v / max * plotH);
                int x = padL + i * (plotW / Math.max(1, n)) + 3;
                int y = padT + plotH - barH;
                g2.setColor(new Color(29, 108, 219));
                g2.fillRoundRect(x, y, barW, barH, 6, 6);
                g2.setColor(new Color(18, 57, 88));
                g2.setFont(new Font("SansSerif", Font.PLAIN, n > 12 ? 8 : 9));
                String lbl = e.getKey();
                if (lbl.length() > 10) lbl = lbl.substring(5);
                FontMetrics fm = g2.getFontMetrics();
                int tx = x + (barW - fm.stringWidth(lbl)) / 2;
                int ty = padT + plotH + 14;
                if (n > 12) {
                    // rotate label to avoid overlap for yearly/dense data
                    AffineTransform old = g2.getTransform();
                    g2.rotate(-Math.PI / 4, x + barW / 2.0, ty);
                    g2.drawString(lbl, x + (barW - fm.stringWidth(lbl)) / 2, ty);
                    g2.setTransform(old);
                } else {
                    g2.drawString(lbl, tx, ty);
                }
                i++;
            }
        }
    }}