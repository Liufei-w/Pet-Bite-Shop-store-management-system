package view;

import app.UserSession;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class ServiceManagementPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> cbStatus;
    private JComboBox<String> cbSort;
    private JButton btnAdd;
    private JLabel lblThongKe;

    // ===== MÀU DÙNG CHUNG =====
    private final Color MAU_CHU_THUONG = new Color(45, 62, 80);
    private final Color MAU_CHU_NHAT = new Color(122, 140, 160);
    private final Color MAU_VIEN = new Color(225, 230, 238);
    private final Color MAU_O_NHAP = new Color(246, 248, 251);
    private final Color MAU_CAM = new Color(245, 166, 35);

    public ServiceManagementPanel() {
        setBackground(AppTheme.MAIN_BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ===== TIÊU ĐỀ =====
        JPanel topInfo = new JPanel(new GridLayout(2, 1, 0, 4));
        topInfo.setOpaque(false);
        topInfo.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel lblTitle = new JLabel("Danh sách dịch vụ");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(AppTheme.PRIMARY);

        JLabel lblDesc = new JLabel("Quản lý thông tin dịch vụ, thời gian thực hiện và trạng thái cung cấp");
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblDesc.setForeground(MAU_CHU_NHAT);

        topInfo.add(lblTitle);
        topInfo.add(lblDesc);
        add(topInfo, BorderLayout.NORTH);

        // ===== KHU VỰC GIỮA (BỘ LỌC + BẢNG) =====
        JPanel panelCenter = new JPanel(new BorderLayout(0, 16));
        panelCenter.setOpaque(false);

        // ----- Khối bộ lọc (thẻ trắng bo góc) -----
        RoundPanel cardFilter = new RoundPanel(20, Color.WHITE);
        cardFilter.setLayout(new BorderLayout());
        cardFilter.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel searchFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchFilter.setOpaque(false);

        txtSearch = new RoundTextField(22, "Tìm kiếm theo mã hoặc tên", true);
        txtSearch.setPreferredSize(new Dimension(290, 38));

        cbStatus = new JComboBox<>(new String[]{"Tất cả trạng thái", "Đang cung cấp", "Ngừng cung cấp"});
        cbStatus.setPreferredSize(new Dimension(160, 38));
        taoKieuCombo(cbStatus);

        cbSort = new JComboBox<>(new String[]{"Sắp xếp: Mới nhất", "Sắp xếp: Cũ nhất", "Giá tăng dần", "Giá giảm dần"});
        cbSort.setPreferredSize(new Dimension(165, 38));
        taoKieuCombo(cbSort);

        searchFilter.add(txtSearch);
        searchFilter.add(cbStatus);
        searchFilter.add(cbSort);

        btnAdd = new RoundButton("+ Thêm", MAU_CAM, Color.WHITE);
        btnAdd.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnAdd.setPreferredSize(new Dimension(150, 42));
        if (!UserSession.getInstance().laChuCuaHang()) {
            btnAdd.setVisible(false);
        }

        cardFilter.add(searchFilter, BorderLayout.WEST);
        cardFilter.add(btnAdd, BorderLayout.EAST);

        panelCenter.add(cardFilter, BorderLayout.NORTH);

        // ----- Khối bảng (thẻ trắng bo góc) -----
        String[] columns = {"Mã DV", "Tên dịch vụ", "Giá dịch vụ", "Thời gian TH", "Mô tả", "Trạng thái", "Thao tác"};
        Object[][] data = {
            {"DV261005001", "Tắm & sấy thú cưng", "150.000 đ", "60 phút", "Chăm sóc vệ sinh cơ bản", "Đang cung cấp", "Sửa"},
            {"DV261005002", "Cắt tỉa lông", "180.000 đ", "75 phút", "Làm đẹp và tạo kiểu lông", "Đang cung cấp", "Sửa"},
            {"DV261005003", "Vệ sinh tai", "70.000 đ", "30 phút", "Làm sạch tai cho thú cưng", "Đang cung cấp", "Sửa"},
            {"DV261005004", "Cắt móng", "50.000 đ", "20 phút", "Cắt móng và kiểm tra nhẹ", "Đang cung cấp", "Sửa"},
            {"DV261005005", "Combo chăm sóc cơ bản", "280.000 đ", "120 phút", "Tắm, sấy, cắt móng, vệ sinh tai", "Ngừng cung cấp", "Sửa"},
            {"DV261005006", "Xịt dưỡng lông", "40.000 đ", "15 phút", "Bổ sung dưỡng chất cho lông", "Đang cung cấp", "Sửa"}
        };

        model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // không cho sửa trực tiếp trên bảng
            }
        };
        table = new JTable(model);
        taoKieuBang();

        RoundPanel cardTable = new RoundPanel(20, Color.WHITE);
        cardTable.setLayout(new BorderLayout(0, 8));
        cardTable.setBorder(new EmptyBorder(16, 18, 12, 18));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);
        cardTable.add(scrollPane, BorderLayout.CENTER);

        // ----- Dòng dưới bảng: thống kê + nút phân trang -----
        JPanel panelFooter = new JPanel(new BorderLayout());
        panelFooter.setOpaque(false);

        int tong = model.getRowCount();
        lblThongKe = new JLabel("Hiển thị 1–" + tong + " / " + tong);
        lblThongKe.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblThongKe.setForeground(MAU_CHU_NHAT);
        panelFooter.add(lblThongKe, BorderLayout.WEST);

        JPanel panelTrang = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        panelTrang.setOpaque(false);
        panelTrang.add(taoNutTrang("<", false));
        panelTrang.add(taoNutTrang("1", true));
        panelTrang.add(taoNutTrang("2", false));
        panelTrang.add(taoNutTrang(">", false));
        panelFooter.add(panelTrang, BorderLayout.EAST);

        cardTable.add(panelFooter, BorderLayout.SOUTH);

        panelCenter.add(cardTable, BorderLayout.CENTER);
        add(panelCenter, BorderLayout.CENTER);
    }

    // ================== TẠO KIỂU CHO BẢNG ==================
    private void taoKieuBang() {
        table.setRowHeight(48);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(240, 246, 252));
        table.setSelectionForeground(MAU_CHU_THUONG);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // header
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(100, 42));
        table.getTableHeader().setDefaultRenderer(new TableCellRenderer() {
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
        int[] width = {110, 170, 100, 100, 220, 130, 80};
        for (int i = 0; i < width.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(width[i]);
        }

        // renderer từng cột
        TextRenderer textRenderer = new TextRenderer();
        for (int i = 0; i < 5; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(textRenderer);
        }
        table.getColumnModel().getColumn(5).setCellRenderer(new PillRenderer(true));
        table.getColumnModel().getColumn(6).setCellRenderer(new PillRenderer(false));
        if (!UserSession.getInstance().laChuCuaHang()) {
            table.removeColumn(table.getColumnModel().getColumn(6));
        }
    }

    private void taoKieuCombo(JComboBox<String> cb) {
        cb.setBackground(MAU_O_NHAP);
        cb.setForeground(MAU_CHU_THUONG);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setBorder(BorderFactory.createLineBorder(MAU_VIEN));
    }

    private JButton taoNutTrang(String text, boolean dangChon) {
        JButton btn;
        if (dangChon) {
            btn = new RoundButton(text, AppTheme.PRIMARY, Color.WHITE);
        } else {
            btn = new RoundButton(text, new Color(240, 243, 247), MAU_CHU_THUONG);
        }
        btn.setPreferredSize(new Dimension(36, 34));
        return btn;
    }

    // =====================================================
    // CÁC LỚP PHỤ CHỈ DÙNG ĐỂ LÀM ĐẸP GIAO DIỆN
    // =====================================================

    // Panel nền trắng bo góc
    private class RoundPanel extends JPanel {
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
                if (text.toLowerCase().contains("ngừng")) {
                    pill.setPill(text, new Color(253, 228, 228), new Color(220, 80, 80));
                } else {
                    pill.setPill(text, new Color(224, 247, 232), new Color(30, 140, 75));
                }
            } else {
                pill.setPill(text, new Color(255, 240, 214), new Color(190, 105, 0));
            }

            panel.setBackground(isSelected ? new Color(240, 246, 252) : Color.WHITE);
            panel.setBorder(new MatteBorder(0, 0, 1, 0, new Color(236, 239, 244)));
            return panel;
        }
    }
}