package view;

import connectDB.ConnectDB;
import dao.HoaDon_DAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

public class InvoiceManagementPanel extends JPanel implements ActionListener {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTable tableHDBody;
    private DefaultTableModel modelHD;
    private JTextField txtSearch;
    private JComboBox<String> cbThoiGian;
    private JTextField txtTuNgay;
    private JTextField txtDenNgay;
    private JButton btnChonTuNgay;
    private JButton btnChonDenNgay;
    private JButton btnSearch;
    private JButton btnRefresh;
    private JLabel lblThongKe;
    private HoaDon_DAO hd_dao;

    // ===== MÀU DÙNG CHUNG =====
    private final Color MAU_NEN = new Color(244, 246, 249);
    private final Color MAU_CHU_DAM = new Color(18, 57, 88);
    private final Color MAU_CHU_THUONG = new Color(45, 62, 80);
    private final Color MAU_CHU_NHAT = new Color(122, 140, 160);
    private final Color MAU_VIEN = new Color(225, 230, 238);
    private final Color MAU_O_NHAP = new Color(246, 248, 251);
    private final Color MAU_CAM = new Color(255, 177, 75);

    public InvoiceManagementPanel() {
        try {
            ConnectDB.getInstance().connect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        hd_dao = new HoaDon_DAO();

        setLayout(new BorderLayout(10, 10));
        setBackground(MAU_NEN);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // TIÊU ĐỀ
        JPanel panelTop = new JPanel();
        panelTop.setLayout(new BoxLayout(panelTop, BoxLayout.Y_AXIS));
        panelTop.setOpaque(false);

        JLabel lblTitle = new JLabel("Danh sách hóa đơn");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(MAU_CHU_DAM);

        JLabel lblSub = new JLabel("Tra cứu danh sách và xem chi tiết hóa đơn từ cơ sở dữ liệu.");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(MAU_CHU_NHAT);

        panelTop.add(lblTitle);
        panelTop.add(Box.createVerticalStrut(5));
        panelTop.add(lblSub);
        panelTop.add(Box.createVerticalStrut(10));
        add(panelTop, BorderLayout.NORTH);

        // KHU VỰC GIỮA (BỘ LỌC + BẢNG)
        JPanel panelCenter = new JPanel(new BorderLayout(0, 16));
        panelCenter.setOpaque(false);

        // ----- Khối bộ lọc (thẻ trắng bo góc) -----
        RoundPanel panelFilter = new RoundPanel(20, Color.WHITE);
        panelFilter.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 14));
        panelFilter.setBorder(new EmptyBorder(4, 10, 4, 10));

        txtSearch = new RoundTextField(14, "Tìm mã HĐ hoặc khách hàng", true);
        txtSearch.setPreferredSize(new Dimension(280, 36));
        txtSearch.setToolTipText("Nhập mã hóa đơn hoặc tên khách hàng...");

        cbThoiGian = new JComboBox<>(new String[]{
            "20 gần đây nhất",
            "Hôm nay",
            "7 ngày qua",
            "30 ngày qua",
            "Tùy chọn ngày"
        });
        cbThoiGian.setPreferredSize(new Dimension(150, 36));
        cbThoiGian.setBackground(MAU_O_NHAP);
        cbThoiGian.setForeground(MAU_CHU_THUONG);
        cbThoiGian.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cbThoiGian.setBorder(BorderFactory.createLineBorder(MAU_VIEN));

        txtTuNgay = taoOChonNgay("Từ ngày (yyyy-MM-dd)");
        btnChonTuNgay = taoNutLich();

        txtDenNgay = taoOChonNgay("Đến ngày (yyyy-MM-dd)");
        btnChonDenNgay = taoNutLich();

        btnSearch = new RoundButton("Tìm kiếm", MAU_CAM, new Color(60, 40, 0));
        btnSearch.setPreferredSize(new Dimension(95, 36));

        btnRefresh = new RoundButton("Làm mới", new Color(228, 232, 238), MAU_CHU_THUONG);
        btnRefresh.setPreferredSize(new Dimension(90, 36));

        ActionListener openTuNgay = e -> {
            cbThoiGian.setSelectedItem("Tùy chọn ngày");
            capNhatTrangThaiONgay();
            moHopChonNgay(txtTuNgay, "Chọn từ ngày");
        };
        ActionListener openDenNgay = e -> {
            cbThoiGian.setSelectedItem("Tùy chọn ngày");
            capNhatTrangThaiONgay();
            moHopChonNgay(txtDenNgay, "Chọn đến ngày");
        };

        txtTuNgay.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openTuNgay.actionPerformed(null);
            }
        });
        btnChonTuNgay.addActionListener(openTuNgay);

        txtDenNgay.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openDenNgay.actionPerformed(null);
            }
        });
        btnChonDenNgay.addActionListener(openDenNgay);

        cbThoiGian.addActionListener(this);
        btnSearch.addActionListener(this);
        btnRefresh.addActionListener(this);
        txtSearch.addActionListener(this);

        panelFilter.add(txtSearch);
        panelFilter.add(taoNhan("Mốc thời gian:"));
        panelFilter.add(cbThoiGian);
        panelFilter.add(taoNhan("Từ ngày:"));
        panelFilter.add(txtTuNgay);
        panelFilter.add(btnChonTuNgay);
        panelFilter.add(taoNhan("Đến ngày:"));
        panelFilter.add(txtDenNgay);
        panelFilter.add(btnChonDenNgay);
        panelFilter.add(btnSearch);
        panelFilter.add(btnRefresh);

        panelCenter.add(panelFilter, BorderLayout.NORTH);

        // ----- Khối bảng (thẻ trắng bo góc) -----
        String[] colHeader = {"Mã HD", "Ngày lập", "Khách hàng", "NV lập", "PT thanh toán", "Tổng tiền", "Trạng thái", "Thao tác"};
        modelHD = new DefaultTableModel(colHeader, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // không cho sửa trực tiếp trên bảng
            }
        };
        tableHDBody = new JTable(modelHD);
        taoKieuBang();

        tableHDBody.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int row = tableHDBody.rowAtPoint(evt.getPoint());
                int col = tableHDBody.columnAtPoint(evt.getPoint());
                if (col == 7 && row >= 0) {
                    String maHD = tableHDBody.getValueAt(row, 0).toString();
                    xemChiTietHoaDon(maHD);
                }
            }
        });

        // đổi con trỏ thành bàn tay khi rê vào cột Thao tác
        tableHDBody.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = tableHDBody.rowAtPoint(e.getPoint());
                int col = tableHDBody.columnAtPoint(e.getPoint());
                if (col == 7 && row >= 0) {
                    tableHDBody.setCursor(new Cursor(Cursor.HAND_CURSOR));
                } else {
                    tableHDBody.setCursor(Cursor.getDefaultCursor());
                }
            }
        });

        RoundPanel cardTable = new RoundPanel(20, Color.WHITE);
        cardTable.setLayout(new BorderLayout(0, 8));
        cardTable.setBorder(new EmptyBorder(16, 18, 12, 18));

        JScrollPane scroll = new JScrollPane(tableHDBody);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        cardTable.add(scroll, BorderLayout.CENTER);

        // DÒNG THỐNG KÊ Ở DƯỚI CÙNG BẢNG
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        panelFooter.setOpaque(false);
        lblThongKe = new JLabel("Hiển thị 0 / 0 hóa đơn");
        lblThongKe.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblThongKe.setForeground(MAU_CHU_NHAT);
        panelFooter.add(lblThongKe);
        cardTable.add(panelFooter, BorderLayout.SOUTH);

        panelCenter.add(cardTable, BorderLayout.CENTER);
        add(panelCenter, BorderLayout.CENTER);

        capNhatTrangThaiONgay();
        DocDuLieuDatabaseVaoTable();
    }

    // ================== TẠO KIỂU CHO BẢNG ==================
    private void taoKieuBang() {
        tableHDBody.setRowHeight(48);
        tableHDBody.setShowGrid(false);
        tableHDBody.setIntercellSpacing(new Dimension(0, 0));
        tableHDBody.setFillsViewportHeight(true);
        tableHDBody.setBackground(Color.WHITE);
        tableHDBody.setSelectionBackground(new Color(240, 246, 252));
        tableHDBody.setSelectionForeground(MAU_CHU_THUONG);
        tableHDBody.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // header
        tableHDBody.getTableHeader().setReorderingAllowed(false);
        tableHDBody.getTableHeader().setPreferredSize(new Dimension(100, 42));
        tableHDBody.getTableHeader().setDefaultRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setOpaque(true);
                lbl.setBackground(new Color(240, 244, 250));
                lbl.setForeground(MAU_CHU_THUONG);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });

        // độ rộng cột
        int[] width = {110, 130, 150, 120, 120, 100, 140, 90};
        for (int i = 0; i < width.length; i++) {
            tableHDBody.getColumnModel().getColumn(i).setPreferredWidth(width[i]);
        }

        // renderer từng cột
        TextRenderer textRenderer = new TextRenderer();
        for (int i = 0; i < 6; i++) {
            tableHDBody.getColumnModel().getColumn(i).setCellRenderer(textRenderer);
        }
        tableHDBody.getColumnModel().getColumn(6).setCellRenderer(new PillRenderer(true));
        tableHDBody.getColumnModel().getColumn(7).setCellRenderer(new PillRenderer(false));
    }

    private JLabel taoNhan(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(MAU_CHU_NHAT);
        return lbl;
    }

    private void capNhatTrangThaiONgay() {
        boolean isCustom = "Tùy chọn ngày".equals(cbThoiGian.getSelectedItem());
        txtTuNgay.setEnabled(isCustom);
        txtDenNgay.setEnabled(isCustom);
        btnChonTuNgay.setEnabled(true);
        btnChonDenNgay.setEnabled(true);
        if (!isCustom) {
            txtTuNgay.setText("");
            txtDenNgay.setText("");
        }
    }

    private JTextField taoOChonNgay(String tooltip) {
        JTextField tf = new RoundTextField(10, null, false);
        tf.setPreferredSize(new Dimension(110, 36));
        tf.setToolTipText(tooltip);
        tf.setEditable(false);
        tf.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return tf;
    }

    private JButton taoNutLich() {
        JButton btn = new RoundButton("📅", new Color(240, 244, 248), MAU_CHU_THUONG);
        btn.setPreferredSize(new Dimension(38, 36));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setToolTipText("Mở lịch chọn ngày");
        return btn;
    }

    private void moHopChonNgay(JTextField targetField, String title) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(320, 290);
        dialog.setLocationRelativeTo(targetField);
        dialog.setLayout(new BorderLayout(8, 8));
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        LocalDate initialDate = LocalDate.now();
        if (!targetField.getText().trim().isEmpty()) {
            try {
                initialDate = LocalDate.parse(targetField.getText().trim());
            } catch (Exception ignored) {
            }
        }

        final YearMonth[] currentYM = {YearMonth.from(initialDate)};

        JPanel topBar = new JPanel(new BorderLayout());
        JButton btnPrev = new JButton("<");
        JButton btnNext = new JButton(">");
        JLabel lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setFont(new Font("SansSerif", Font.BOLD, 14));
        topBar.add(btnPrev, BorderLayout.WEST);
        topBar.add(lblMonthYear, BorderLayout.CENTER);
        topBar.add(btnNext, BorderLayout.EAST);

        JPanel gridDays = new JPanel(new GridLayout(0, 7, 4, 4));
        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(gridDays, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnToday = new JButton("Hôm nay");
        JButton btnClear = new JButton("Xóa");
        bottomBar.add(btnToday);
        bottomBar.add(btnClear);
        dialog.add(bottomBar, BorderLayout.SOUTH);

        DateTimeFormatter ymFmt = DateTimeFormatter.ofPattern("MM/yyyy");
        String[] thu = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};

        Runnable renderCalendar = () -> {
            gridDays.removeAll();
            lblMonthYear.setText(currentYM[0].format(ymFmt));

            for (String d : thu) {
                JLabel lblThu = new JLabel(d, SwingConstants.CENTER);
                lblThu.setFont(new Font("SansSerif", Font.BOLD, 12));
                lblThu.setForeground(new Color(90, 105, 120));
                gridDays.add(lblThu);
            }

            LocalDate firstDay = currentYM[0].atDay(1);
            int startOffset = firstDay.getDayOfWeek().getValue() - 1;
            int daysInMonth = currentYM[0].lengthOfMonth();

            for (int i = 0; i < startOffset; i++) {
                gridDays.add(new JLabel(""));
            }

            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate date = currentYM[0].atDay(day);
                JButton btnDay = new JButton(String.valueOf(day));
                btnDay.setMargin(new Insets(2, 2, 2, 2));
                btnDay.setFocusPainted(false);
                btnDay.setBackground(Color.WHITE);
                if (date.toString().equals(targetField.getText().trim())) {
                    btnDay.setBackground(MAU_CAM);
                }
                btnDay.addActionListener(ev -> {
                    targetField.setText(date.toString());
                    dialog.dispose();
                });
                gridDays.add(btnDay);
            }

            gridDays.revalidate();
            gridDays.repaint();
        };

        btnPrev.addActionListener(ev -> {
            currentYM[0] = currentYM[0].minusMonths(1);
            renderCalendar.run();
        });
        btnNext.addActionListener(ev -> {
            currentYM[0] = currentYM[0].plusMonths(1);
            renderCalendar.run();
        });
        btnToday.addActionListener(ev -> {
            targetField.setText(LocalDate.now().toString());
            dialog.dispose();
        });
        btnClear.addActionListener(ev -> {
            targetField.setText("");
            dialog.dispose();
        });

        renderCalendar.run();
        dialog.setVisible(true);
    }

    public void DocDuLieuDatabaseVaoTable() {
        capNhatBangTheoBoLoc();
    }

    private void capNhatBangTheoBoLoc() {
        String keyword = txtSearch.getText().trim();
        String mucThoiGian = (String) cbThoiGian.getSelectedItem();
        String tuNgay = txtTuNgay.getText().trim();
        String denNgay = txtDenNgay.getText().trim();

        modelHD.setRowCount(0);
        ArrayList<Object[]> list = hd_dao.locHoaDon(keyword, mucThoiGian, tuNgay, denNgay);
        for (Object[] row : list) {
            modelHD.addRow(row);
        }

        int tongHoaDon = hd_dao.demTongSoHoaDon();
        lblThongKe.setText("Hiển thị " + list.size() + " / " + tongHoaDon + " hóa đơn");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();

        if (o.equals(cbThoiGian)) {
            capNhatTrangThaiONgay();
            if (!"Tùy chọn ngày".equals(cbThoiGian.getSelectedItem())) {
                capNhatBangTheoBoLoc();
            }
        } else if (o.equals(btnSearch) || o.equals(txtSearch)) {
            String tu = txtTuNgay.getText().trim();
            String den = txtDenNgay.getText().trim();

            if (!tu.isEmpty() && !den.isEmpty() && tu.compareTo(den) > 0) {
                JOptionPane.showMessageDialog(this, "Từ ngày không được lớn hơn Đến ngày.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            capNhatBangTheoBoLoc();
        } else if (o.equals(btnRefresh)) {
            txtSearch.setText("");
            cbThoiGian.setSelectedIndex(0);
            capNhatTrangThaiONgay();
            capNhatBangTheoBoLoc();
        }
    }

    // =====================================================
    // CÁC LỚP PHỤ CHỈ DÙNG ĐỂ LÀM ĐẸP GIAO DIỆN
    // =====================================================

    // Panel nền trắng bo góc
    private class RoundPanel extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private int radius;
        private Color bg;

        public RoundPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(new Color(235, 238, 244));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Ô nhập bo tròn, có chữ gợi ý và biểu tượng tìm kiếm
    private class RoundTextField extends JTextField {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private String hint;
        private boolean coIcon;

        public RoundTextField(int columns, String hint, boolean coIcon) {
            super(columns);
            this.hint = hint;
            this.coIcon = coIcon;
            setOpaque(false);
            setFont(new Font("SansSerif", Font.PLAIN, 13));
            setForeground(MAU_CHU_THUONG);
            setBorder(new EmptyBorder(0, coIcon ? 34 : 12, 0, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(isEnabled() ? MAU_O_NHAP : new Color(236, 239, 243));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(MAU_VIEN);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

            FontMetrics fm = g2.getFontMetrics(getFont());
            int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;

            if (coIcon) {
                g2.setColor(MAU_CHU_NHAT);
                g2.drawString("🔎", 12, y);
            }
            if (hint != null && getText().isEmpty()) {
                g2.setFont(getFont());
                g2.setColor(new Color(160, 172, 186));
                g2.drawString(hint, getInsets().left, y);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Nút bo góc, đổi màu nhẹ khi rê chuột / nhấn
    private class RoundButton extends JButton {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private Color bg;

        public RoundButton(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = bg;
            if (getModel().isPressed()) {
                c = bg.darker().darker();
            } else if (getModel().isRollover()) {
                c = bg.darker();
            }
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Nhãn dạng viên thuốc (bo tròn hoàn toàn)
    private class PillLabel extends JLabel {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private Color bg = Color.LIGHT_GRAY;

        public PillLabel() {
            setOpaque(false);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setBorder(new EmptyBorder(4, 14, 4, 14));
        }

        public void setPill(String text, Color bg, Color fg) {
            setText(text);
            this.bg = bg;
            setForeground(fg);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Renderer cho các cột chữ bình thường
    private class TextRenderer extends DefaultTableCellRenderer {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		@Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setFont(new Font("SansSerif", Font.PLAIN, 13));
            setForeground(MAU_CHU_THUONG);
            setBackground(isSelected ? new Color(240, 246, 252) : Color.WHITE);
            setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, new Color(236, 239, 244)),
                    new EmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }

    // Renderer cho cột Trạng thái (isTrangThai = true) và cột Thao tác (false)
    private class PillRenderer implements TableCellRenderer {
        private boolean isTrangThai;
        private JPanel panel = new JPanel(new GridBagLayout());
        private PillLabel pill = new PillLabel();

        public PillRenderer(boolean isTrangThai) {
            this.isTrangThai = isTrangThai;
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.anchor = GridBagConstraints.WEST;
            gbc.weightx = 1;
            gbc.insets = new Insets(0, 6, 0, 0);
            panel.add(pill, gbc);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value == null ? "" : value.toString();

            if (isTrangThai) {
                if (text.toLowerCase().contains("đã thanh toán")) {
                    pill.setPill(text, new Color(224, 247, 232), new Color(30, 140, 75));
                } else {
                    pill.setPill(text, new Color(255, 240, 214), new Color(190, 105, 0));
                }
            } else {
                pill.setPill(text, new Color(255, 240, 214), new Color(190, 105, 0));
            }

            panel.setBackground(isSelected ? new Color(240, 246, 252) : Color.WHITE);
            panel.setBorder(new MatteBorder(0, 0, 1, 0, new Color(236, 239, 244)));
            return panel;
        }
    }

    private void xemChiTietHoaDon(String maHD) {
        Object[] hd = hd_dao.getHoaDonByMa(maHD);
        if (hd == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy hóa đơn " + maHD, "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Chi tiết hóa đơn " + maHD, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(760, 560);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(new EmptyBorder(15, 15, 15, 15));
        content.setBackground(Color.WHITE);

        JPanel pInfo = new JPanel(new GridLayout(0, 2, 8, 6));
        pInfo.setOpaque(false);
        DecimalFormat df = new DecimalFormat("#,##0");
        String ngayLap = String.valueOf(hd[1]);
        String tenKH = hd[9] == null ? "Khách vãng lai" : String.valueOf(hd[9]);
        BigDecimal tongTienHang = (BigDecimal) hd[6];
        BigDecimal thueSuat = (BigDecimal) hd[7];
        BigDecimal tongTien = (BigDecimal) hd[8];
        BigDecimal tienKhachDua = (BigDecimal) hd[4];
        BigDecimal tienThua = (BigDecimal) hd[5];

        pInfo.add(new JLabel("Mã hóa đơn:")); pInfo.add(new JLabel(String.valueOf(hd[0])));
        pInfo.add(new JLabel("Ngày lập:")); pInfo.add(new JLabel(ngayLap));
        pInfo.add(new JLabel("Khách hàng:")); pInfo.add(new JLabel(tenKH));
        pInfo.add(new JLabel("Nhân viên:")); pInfo.add(new JLabel(String.valueOf(hd[10])));
        pInfo.add(new JLabel("Phương thức TT:")); pInfo.add(new JLabel(String.valueOf(hd[3])));
        pInfo.add(new JLabel("Trạng thái:")); pInfo.add(new JLabel(String.valueOf(hd[2])));
        pInfo.add(new JLabel("Tiền hàng (chưa VAT):")); pInfo.add(new JLabel(df.format(tongTienHang) + " đ"));
        pInfo.add(new JLabel("Thuế suất VAT:")); pInfo.add(new JLabel(thueSuat.multiply(new BigDecimal("100")).toPlainString() + "%"));
        pInfo.add(new JLabel("Tổng thanh toán:")); pInfo.add(new JLabel(df.format(tongTien) + " đ"));
        if (tienKhachDua != null) {
            pInfo.add(new JLabel("Tiền khách đưa:")); pInfo.add(new JLabel(df.format(tienKhachDua) + " đ"));
            pInfo.add(new JLabel("Tiền thừa:")); pInfo.add(new JLabel(df.format(tienThua) + " đ"));
        }

        String[] cols = {"Loại", "Mã", "Tên", "SL", "Đơn giá", "Thành tiền"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ArrayList<Object[]> sp = hd_dao.getChiTietSanPhamByMaHD(maHD);
        for (Object[] r : sp) {
            BigDecimal thanhTien = (BigDecimal) r[4];
            model.addRow(new Object[]{"SP", r[0], r[1], r[2], df.format(r[3]) + " đ", df.format(thanhTien) + " đ"});
        }
        ArrayList<Object[]> dv = hd_dao.getChiTietDichVuByMaHD(maHD);
        for (Object[] r : dv) {
            BigDecimal donGia = (BigDecimal) r[3];
            int sl = (int) r[2];
            model.addRow(new Object[]{"DV", r[0], r[1], sl, df.format(donGia) + " đ", df.format(donGia.multiply(BigDecimal.valueOf(sl))) + " đ"});
        }

        JTable tbl = new JTable(model);
        tbl.setRowHeight(24);
        tbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(tbl);

        JButton btnDong = new JButton("Đóng");
        btnDong.addActionListener(e -> dialog.dispose());
        JPanel pBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pBottom.setOpaque(false);
        pBottom.add(btnDong);

        content.add(pInfo, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(pBottom, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }
}