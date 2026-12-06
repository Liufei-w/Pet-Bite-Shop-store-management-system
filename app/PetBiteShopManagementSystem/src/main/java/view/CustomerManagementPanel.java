
package view;

import dao.KhachHang_DAO;
import dao.PetData;
import entity.KhachHang;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class CustomerManagementPanel extends JPanel {

    private static final String MA_KHACH_VANG_LAI = "KH000000000";

    private static final Color MAU_HOAT_DONG = new Color(21, 128, 61);
    private static final Color MAU_NGUNG_HOAT_DONG = new Color(180, 83, 9);

    private final KhachHang_DAO dao = new KhachHang_DAO();

    private final ArrayList<KhachHang> danhSach = new ArrayList<>();
    private final ArrayList<KhachHang> hienThi = new ArrayList<>();

    private final JTextField txtSearch = taoOTimKiem();

    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[]{
                    "Tất cả trạng thái",
                    "Hoạt động",
                    "Ngừng hoạt động"
            }
    );

    private final JComboBox<String> cbSort = new JComboBox<>(
            new String[]{
                    "Mới nhất",
                    "Cũ nhất",
                    "Tên A-Z"
            }
    );

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                    "Mã KH",
                    "Họ và tên",
                    "Giới tính",
                    "SĐT",
                    "Địa chỉ",
                    "Trạng thái"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    private final JLabel lblCount = new JLabel("Chưa tải dữ liệu");

    private final JLabel lblTongKhachHang = new JLabel("--");
    private final JLabel lblHoatDong = new JLabel("--");
    private final JLabel lblNgungHoatDong = new JLabel("--");

    private final JButton btnAdd = button("+ Thêm khách hàng", true);
    private final JButton btnEdit = button("Sửa", false);
    private final JButton btnStatus = button("Đổi trạng thái", false);
    private final JButton btnDelete = button("Xóa", false);
    private final JButton btnRefresh = button("Làm mới", false);

    private boolean busy;

    public CustomerManagementPanel() {
        khoiTaoGiaoDien();
        dangKySuKien();
        updateButtons();
    }

    // ==================== GIAO DIỆN ====================

    private void khoiTaoGiaoDien() {
        setBackground(AppTheme.MAIN_BG);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(taoPanelThongKe(), BorderLayout.NORTH);
        add(taoPanelDanhSach(), BorderLayout.CENTER);
    }

    private JPanel taoPanelThongKe() {
        JPanel panelThongKe = new JPanel(
                new GridLayout(1, 3, 14, 0)
        );

        panelThongKe.setOpaque(false);
        panelThongKe.setPreferredSize(new Dimension(0, 100));

        panelThongKe.add(taoTheThongKe(
                "Tổng khách hàng",
                lblTongKhachHang,
                AppTheme.SIDEBAR_BG,
                new Color(232, 239, 245),
                "total"
        ));

        panelThongKe.add(taoTheThongKe(
                "Đang hoạt động",
                lblHoatDong,
                MAU_HOAT_DONG,
                new Color(220, 252, 231),
                "active"
        ));

        panelThongKe.add(taoTheThongKe(
                "Ngừng hoạt động",
                lblNgungHoatDong,
                MAU_NGUNG_HOAT_DONG,
                new Color(255, 241, 217),
                "inactive"
        ));

        return panelThongKe;
    }

    private JPanel taoTheThongKe(
            String tieuDe,
            JLabel lblSoLuong,
            Color mauChu,
            Color mauNenIcon,
            String loaiIcon
    ) {
        JPanel card = new JPanel(new BorderLayout(14, 0)) {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.WHITE);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        16, 16
                );

                g2.setColor(AppTheme.BORDER);

                g2.drawRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        16, 16
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);
        card.setBorder(
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        );

        JPanel panelIcon = new JPanel(new GridBagLayout());
        panelIcon.setOpaque(false);

        panelIcon.add(taoIconThongKe(
                mauChu,
                mauNenIcon,
                loaiIcon
        ));

        JLabel lblTieuDe = new JLabel(tieuDe);

        lblTieuDe.setFont(AppTheme.FONT_PLAIN);
        lblTieuDe.setForeground(new Color(100, 116, 139));

        lblSoLuong.setFont(
                AppTheme.FONT_TITLE.deriveFont(Font.BOLD, 30f)
        );

        lblSoLuong.setForeground(mauChu);

        JPanel panelNoiDung = new JPanel(
                new GridLayout(2, 1, 0, 2)
        );

        panelNoiDung.setOpaque(false);
        panelNoiDung.add(lblTieuDe);
        panelNoiDung.add(lblSoLuong);

        card.add(panelIcon, BorderLayout.WEST);
        card.add(panelNoiDung, BorderLayout.CENTER);

        return card;
    }

    private JPanel taoIconThongKe(
            Color mauIcon,
            Color mauNen,
            String loaiIcon
    ) {
        JPanel icon = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(mauNen);

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        14, 14
                );

                g2.setColor(mauIcon);

                g2.setStroke(new BasicStroke(
                        2f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

                // Vẽ phần đầu và thân người
                g2.drawOval(13, 10, 12, 12);
                g2.drawRoundRect(8, 26, 22, 15, 10, 10);

                if ("active".equals(loaiIcon)) {
                    g2.drawLine(32, 23, 36, 27);
                    g2.drawLine(36, 27, 43, 18);

                } else if ("inactive".equals(loaiIcon)) {
                    g2.drawLine(33, 23, 43, 23);

                } else {
                    g2.drawArc(29, 11, 10, 11, -90, 180);
                    g2.drawArc(28, 26, 14, 15, -90, 180);
                }

                g2.dispose();
            }
        };

        icon.setOpaque(false);
        icon.setPreferredSize(new Dimension(52, 52));

        return icon;
    }

    private JPanel taoPanelDanhSach() {
        JPanel panelDanhSach = new JPanel(new BorderLayout(0, 14));

        panelDanhSach.setBackground(Color.WHITE);

        panelDanhSach.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AppTheme.BORDER),
                        BorderFactory.createEmptyBorder(18, 18, 14, 18)
                )
        );

        JPanel panelTren = new JPanel(new BorderLayout(0, 12));
        panelTren.setOpaque(false);

        panelTren.add(taoPanelTieuDe(), BorderLayout.NORTH);
        panelTren.add(taoPanelTimKiem(), BorderLayout.CENTER);

        panelDanhSach.add(panelTren, BorderLayout.NORTH);
        panelDanhSach.add(taoPanelBang(), BorderLayout.CENTER);
        panelDanhSach.add(taoPanelThaoTac(), BorderLayout.SOUTH);

        return panelDanhSach;
    }

    private JPanel taoPanelTieuDe() {
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 5));
        titles.setOpaque(false);

        JLabel title = new JLabel("Danh sách khách hàng");

        title.setFont(
                AppTheme.FONT_TITLE.deriveFont(Font.BOLD, 20f)
        );

        title.setForeground(AppTheme.SIDEBAR_BG);

        JLabel desc = new JLabel(
                "Tra cứu và quản lý thông tin khách hàng"
        );

        desc.setForeground(new Color(100, 116, 139));
        desc.setFont(AppTheme.FONT_PLAIN);

        titles.add(title);
        titles.add(desc);

        return titles;
    }

    private JTextField taoOTimKiem() {
        JTextField textField = new JTextField() {

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.WHITE);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        12, 12
                );

                if (hasFocus()) {
                    g2.setColor(AppTheme.SIDEBAR_BG);
                } else {
                    g2.setColor(AppTheme.BORDER);
                }

                g2.drawRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        12, 12
                );

                g2.dispose();

                super.paintComponent(g);

                Graphics2D g3 = (Graphics2D) g.create();

                g3.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                int viTriY = getHeight() / 2 - 8;

                g3.setColor(new Color(100, 116, 139));

                g3.setStroke(new BasicStroke(
                        1.6f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

                g3.drawOval(12, viTriY, 12, 12);

                g3.drawLine(
                        22, viTriY + 10,
                        28, viTriY + 16
                );

                // Hiển thị gợi ý khi ô tìm kiếm trống
                if (getText().isEmpty()) {
                    g3.setFont(getFont());
                    g3.setColor(new Color(100, 116, 139));

                    FontMetrics fm = g3.getFontMetrics();

                    int y = (getHeight() - fm.getHeight()) / 2
                            + fm.getAscent();

                    Insets insets = getInsets();

                    g3.clipRect(
                            insets.left,
                            0,
                            Math.max(0, getWidth()
                                    - insets.left - insets.right),
                            getHeight()
                    );

                    g3.drawString(
                            "Tìm theo mã, họ tên hoặc SĐT...",
                            insets.left,
                            y
                    );
                }

                g3.dispose();
            }
        };

        textField.setOpaque(false);
        textField.setFont(AppTheme.FONT_PLAIN);
        textField.setForeground(AppTheme.SIDEBAR_BG);
        textField.setPreferredSize(new Dimension(320, 38));

        textField.setBorder(
                BorderFactory.createEmptyBorder(0, 36, 0, 12)
        );

        textField.setToolTipText(
                "Tìm theo mã, họ tên hoặc số điện thoại"
        );

        textField.getAccessibleContext().setAccessibleName(
                "Tìm kiếm khách hàng"
        );

        textField.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                textField.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                textField.repaint();
            }
        });

        return textField;
    }

    private void tuyChinhComboBox(
            JComboBox<String> comboBox,
            int chieuRong
    ) {
        comboBox.setFont(AppTheme.FONT_PLAIN);
        comboBox.setForeground(AppTheme.SIDEBAR_BG);
        comboBox.setBackground(Color.WHITE);
        comboBox.setOpaque(false);

        comboBox.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        comboBox.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {
                JButton arrowButton = new JButton() {

                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();

                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON
                        );

                        g2.setColor(new Color(100, 116, 139));

                        g2.setStroke(new BasicStroke(
                                1.6f,
                                BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND
                        ));

                        int x = getWidth() / 2;
                        int y = getHeight() / 2;

                        g2.drawLine(x - 4, y - 2, x, y + 2);
                        g2.drawLine(x, y + 2, x + 4, y - 2);

                        g2.dispose();
                    }
                };

                arrowButton.setBorderPainted(false);
                arrowButton.setContentAreaFilled(false);
                arrowButton.setFocusPainted(false);
                arrowButton.setFocusable(false);
                arrowButton.setOpaque(false);

                return arrowButton;
            }

            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.WHITE);

                g2.fillRoundRect(
                        0, 0,
                        c.getWidth() - 1,
                        c.getHeight() - 1,
                        12, 12
                );

                if (comboBox.hasFocus()
                        || comboBox.isPopupVisible()) {

                    g2.setColor(AppTheme.SIDEBAR_BG);

                } else {
                    g2.setColor(AppTheme.BORDER);
                }

                g2.drawRoundRect(
                        0, 0,
                        c.getWidth() - 1,
                        c.getHeight() - 1,
                        12, 12
                );

                g2.dispose();

                super.paint(g, c);
            }

            @Override
            public void paintCurrentValueBackground(
                    Graphics g,
                    Rectangle bounds,
                    boolean hasFocus
            ) {
                // Nền đã được vẽ trong paint()
            }
        });

        comboBox.setBorder(
                BorderFactory.createEmptyBorder(0, 10, 0, 5)
        );

        comboBox.setPreferredSize(new Dimension(chieuRong, 38));

        comboBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                JLabel label = (JLabel)
                        super.getListCellRendererComponent(
                                list,
                                value,
                                index,
                                isSelected,
                                cellHasFocus
                        );

                label.setFont(AppTheme.FONT_PLAIN);
                label.setForeground(AppTheme.SIDEBAR_BG);

                if (index == -1) {
                    label.setOpaque(false);

                    label.setBorder(
                            BorderFactory.createEmptyBorder(0, 2, 0, 2)
                    );

                } else {
                    label.setOpaque(true);

                    label.setBorder(
                            BorderFactory.createEmptyBorder(8, 10, 8, 10)
                    );

                    if (isSelected) {
                        label.setBackground(new Color(232, 239, 245));
                    } else {
                        label.setBackground(Color.WHITE);
                    }
                }

                return label;
            }
        });

        comboBox.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                comboBox.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                comboBox.repaint();
            }
        });

        comboBox.addActionListener(e -> comboBox.repaint());
    }

    private JPanel taoPanelTimKiem() {
        JPanel filters = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 6)
        );

        filters.setOpaque(false);

        tuyChinhComboBox(cbStatus, 160);
        tuyChinhComboBox(cbSort, 115);

        cbStatus.setToolTipText(
                "Lọc khách hàng theo trạng thái"
        );

        cbSort.setToolTipText(
                "Sắp xếp danh sách khách hàng"
        );

        cbStatus.getAccessibleContext().setAccessibleName(
                "Lọc trạng thái khách hàng"
        );

        cbSort.getAccessibleContext().setAccessibleName(
                "Sắp xếp khách hàng"
        );

        filters.add(txtSearch);
        filters.add(cbStatus);
        filters.add(cbSort);
        filters.add(btnRefresh);
        filters.add(btnAdd);

        return filters;
    }

    // ==================== BẢNG KHÁCH HÀNG ====================

    private JScrollPane taoPanelBang() {
        table.setFont(AppTheme.FONT_PLAIN);
        table.setForeground(new Color(51, 65, 85));
        table.setBackground(Color.WHITE);

        table.setRowHeight(40);
        table.setFillsViewportHeight(true);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);

        table.setSelectionBackground(new Color(225, 237, 249));
        table.setSelectionForeground(AppTheme.SIDEBAR_BG);

        table.setGridColor(new Color(232, 238, 244));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        tuyChinhTieuDeBang();
        tuyChinhDongDuLieu();
        dieuChinhDoRongCot();
        tuyChinhCotTrangThai();

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER)
        );

        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        return scroll;
    }

    private void tuyChinhTieuDeBang() {
        JTableHeader header = table.getTableHeader();

        header.setFont(AppTheme.FONT_BOLD);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));

        header.setBackground(new Color(237, 242, 247));
        header.setForeground(AppTheme.SIDEBAR_BG);

        header.setDefaultRenderer(
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {
                        JLabel label = (JLabel)
                                super.getTableCellRendererComponent(
                                        table,
                                        value,
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column
                                );

                        label.setOpaque(true);
                        label.setBackground(new Color(237, 242, 247));
                        label.setForeground(new Color(71, 97, 122));
                        label.setFont(AppTheme.FONT_BOLD);

                        label.setText(
                                value == null
                                        ? ""
                                        : value.toString()
                                                .toUpperCase(Locale.ROOT)
                        );

                        label.setBorder(
                                BorderFactory.createCompoundBorder(
                                        BorderFactory.createMatteBorder(
                                                0, 0, 1, 0,
                                                AppTheme.BORDER
                                        ),
                                        BorderFactory.createEmptyBorder(
                                                0, 12, 0, 12
                                        )
                                )
                        );

                        if (column == 0
                                || column == 2
                                || column == 3
                                || column == 5) {

                            label.setHorizontalAlignment(
                                    SwingConstants.CENTER
                            );

                        } else {
                            label.setHorizontalAlignment(
                                    SwingConstants.LEFT
                            );
                        }

                        return label;
                    }
                }
        );
    }

    private void tuyChinhDongDuLieu() {
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {
                        JLabel label = (JLabel)
                                super.getTableCellRendererComponent(
                                        table,
                                        value,
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column
                                );

                        label.setOpaque(true);
                        label.setFont(AppTheme.FONT_PLAIN);

                        if (isSelected) {
                            label.setBackground(
                                    table.getSelectionBackground()
                            );

                            label.setForeground(
                                    table.getSelectionForeground()
                            );

                        } else {
                            if (row % 2 == 0) {
                                label.setBackground(Color.WHITE);
                            } else {
                                label.setBackground(
                                        new Color(248, 250, 252)
                                );
                            }

                            label.setForeground(new Color(51, 65, 85));
                        }

                        if (column == 0
                                || column == 2
                                || column == 3
                                || column == 5) {

                            label.setHorizontalAlignment(
                                    SwingConstants.CENTER
                            );

                        } else {
                            label.setHorizontalAlignment(
                                    SwingConstants.LEFT
                            );
                        }

                        if (hasFocus) {
                            label.setBorder(
                                    BorderFactory.createCompoundBorder(
                                            BorderFactory.createLineBorder(
                                                    AppTheme.SIDEBAR_BG
                                            ),
                                            BorderFactory.createEmptyBorder(
                                                    0, 11, 0, 11
                                            )
                                    )
                            );

                        } else {
                            label.setBorder(
                                    BorderFactory.createEmptyBorder(
                                            0, 12, 0, 12
                                    )
                            );
                        }

                        String noiDung = value == null
                                ? ""
                                : value.toString();

                        if (noiDung.isEmpty()) {
                            label.setToolTipText(null);
                        } else {
                            label.setToolTipText(noiDung);
                        }

                        return label;
                    }
                };

        table.setDefaultRenderer(Object.class, renderer);
    }

    private void dieuChinhDoRongCot() {
        int[] doRong = {
                125,
                180,
                90,
                130,
                300,
                175
        };

        int[] doRongToiThieu = {
                110,
                130,
                75,
                110,
                160,
                155
        };

        for (int i = 0; i < doRong.length; i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setMinWidth(doRongToiThieu[i]);

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(doRong[i]);
        }
    }

    private void tuyChinhCotTrangThai() {
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {
                        super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column
                        );

                        setFont(
                                AppTheme.FONT_PLAIN.deriveFont(Font.BOLD)
                        );

                        setHorizontalAlignment(SwingConstants.CENTER);
                        setOpaque(true);

                        if (isSelected) {
                            setBackground(table.getSelectionBackground());

                        } else if (row % 2 == 0) {
                            setBackground(Color.WHITE);

                        } else {
                            setBackground(new Color(248, 250, 252));
                        }

                        if (hasFocus) {
                            setBorder(
                                    BorderFactory.createLineBorder(
                                            AppTheme.SIDEBAR_BG
                                    )
                            );
                        } else {
                            setBorder(BorderFactory.createEmptyBorder());
                        }

                        setToolTipText(
                                value == null ? null : value.toString()
                        );

                        return this;
                    }

                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();

                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON
                        );

                        g2.setColor(getBackground());
                        g2.fillRect(0, 0, getWidth(), getHeight());

                        String trangThai = getText();

                        if (trangThai == null || trangThai.isEmpty()) {
                            g2.dispose();
                            return;
                        }

                        Color mauNen;
                        Color mauChu;

                        if ("Hoạt động".equals(trangThai)) {
                            mauNen = new Color(220, 252, 231);
                            mauChu = MAU_HOAT_DONG;
                        } else {
                            mauNen = new Color(241, 245, 249);
                            mauChu = new Color(71, 85, 105);
                        }

                        g2.setFont(getFont());

                        FontMetrics fm = g2.getFontMetrics();

                        int chieuRongChu = fm.stringWidth(trangThai);

                        int chieuRongNhan = chieuRongChu + 34;
                        int chieuCaoNhan = 26;

                        chieuRongNhan = Math.min(
                                chieuRongNhan,
                                getWidth() - 12
                        );

                        chieuCaoNhan = Math.min(
                                chieuCaoNhan,
                                getHeight() - 6
                        );

                        if (chieuRongNhan <= 0 || chieuCaoNhan <= 0) {
                            g2.dispose();
                            return;
                        }

                        int x = (getWidth() - chieuRongNhan) / 2;
                        int y = (getHeight() - chieuCaoNhan) / 2;

                        g2.setColor(mauNen);

                        g2.fillRoundRect(
                                x, y,
                                chieuRongNhan,
                                chieuCaoNhan,
                                chieuCaoNhan,
                                chieuCaoNhan
                        );

                        g2.setColor(mauChu);

                        g2.fillOval(
                                x + 10,
                                (getHeight() - 6) / 2,
                                6, 6
                        );

                        int viTriChuY =
                                (getHeight() - fm.getHeight()) / 2
                                + fm.getAscent();

                        g2.clipRect(
                                x + 22,
                                y,
                                Math.max(0, chieuRongNhan - 29),
                                chieuCaoNhan
                        );

                        g2.drawString(
                                trangThai,
                                x + 22,
                                viTriChuY
                        );

                        g2.dispose();
                    }
                };

        table.getColumnModel()
                .getColumn(5)
                .setCellRenderer(renderer);
    }

    // ==================== NÚT THAO TÁC ====================

    private JPanel taoPanelThaoTac() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        bottom.add(lblCount, BorderLayout.WEST);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        actions.setOpaque(false);

        actions.add(btnEdit);
        actions.add(btnStatus);
        actions.add(btnDelete);

        bottom.add(actions, BorderLayout.EAST);

        return bottom;
    }

    private static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);

        button.setUI(new BasicButtonUI());
        button.setFont(AppTheme.FONT_BOLD);
        button.setFocusPainted(true);
        button.setOpaque(true);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AppTheme.BORDER),
                        BorderFactory.createEmptyBorder(8, 16, 8, 16)
                )
        );

        if (primary) {
            button.setBackground(AppTheme.PRIMARY);
            button.setForeground(AppTheme.SIDEBAR_BG);

        } else if (text.equals("Sửa")) {
            button.setBackground(new Color(219, 234, 254));
            button.setForeground(new Color(29, 78, 216));

        } else if (text.equals("Đổi trạng thái")) {
            button.setBackground(new Color(255, 237, 213));
            button.setForeground(new Color(180, 83, 9));

        } else if (text.equals("Xóa")) {
            button.setBackground(new Color(254, 226, 226));
            button.setForeground(new Color(185, 28, 28));

        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(AppTheme.SIDEBAR_BG);
        }

        int chieuRong = button.getPreferredSize().width;

        button.setPreferredSize(
                new Dimension(chieuRong, 38)
        );

        return button;
    }

    // ==================== SỰ KIỆN ====================

    private void dangKySuKien() {
        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filter();
                        txtSearch.repaint();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filter();
                        txtSearch.repaint();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filter();
                        txtSearch.repaint();
                    }
                }
        );

        cbStatus.addActionListener(e -> filter());
        cbSort.addActionListener(e -> filter());

        btnRefresh.addActionListener(e -> reload());
        btnAdd.addActionListener(e -> edit(null));

        btnEdit.addActionListener(e -> {
            KhachHang khachHang = selected();

            if (editable(khachHang)) {
                edit(khachHang);
            }
        });

        btnStatus.addActionListener(e -> changeStatus());
        btnDelete.addActionListener(e -> delete());

        table.getSelectionModel().addListSelectionListener(
                e -> updateButtons()
        );

        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentShown(ComponentEvent e) {
                reload();
            }
        });
    }

    // ==================== DỮ LIỆU ====================

    public void reload() {
        if (busy) {
            return;
        }

        busy = true;
        updateButtons();

        lblCount.setText("Đang tải dữ liệu...");
        datLaiThongKe();

        new SwingWorker<ArrayList<KhachHang>, Void>() {

            @Override
            protected ArrayList<KhachHang> doInBackground() {
                return dao.getAllKhachHang();
            }

            @Override
            protected void done() {
                try {
                    danhSach.clear();
                    danhSach.addAll(get());

                    capNhatThongKe();
                    filter();

                } catch (Exception ex) {
                    danhSach.clear();
                    filter();

                    datLaiThongKe();
                    lblCount.setText("Không tải được dữ liệu");

                    error(ex);

                } finally {
                    busy = false;
                    updateButtons();
                }
            }
        }.execute();
    }

    private void datLaiThongKe() {
        lblTongKhachHang.setText("--");
        lblHoatDong.setText("--");
        lblNgungHoatDong.setText("--");
    }

    private void capNhatThongKe() {
        int tongKhachHang = danhSach.size();
        int soHoatDong = 0;
        int soNgungHoatDong = 0;

        for (KhachHang khachHang : danhSach) {
            if (khachHang.isTrangThai()) {
                soHoatDong++;
            } else {
                soNgungHoatDong++;
            }
        }

        lblTongKhachHang.setText(
                String.valueOf(tongKhachHang)
        );

        lblHoatDong.setText(
                String.valueOf(soHoatDong)
        );

        lblNgungHoatDong.setText(
                String.valueOf(soNgungHoatDong)
        );
    }

    private String chuanHoaChuoi(String chuoi) {
        if (chuoi == null) {
            return "";
        }

        String ketQua = chuoi.trim()
                .toLowerCase(Locale.ROOT);

        ketQua = Normalizer.normalize(
                ketQua,
                Normalizer.Form.NFD
        );

        ketQua = ketQua.replaceAll("\\p{M}+", "");
        ketQua = ketQua.replace('đ', 'd');

        return ketQua;
    }

    private void filter() {
        String tuKhoa = chuanHoaChuoi(txtSearch.getText());

        int trangThai = cbStatus.getSelectedIndex();

        hienThi.clear();

        for (KhachHang khachHang : danhSach) {

            if (trangThai == 1 && !khachHang.isTrangThai()) {
                continue;
            }

            if (trangThai == 2 && khachHang.isTrangThai()) {
                continue;
            }

            String maKH = chuanHoaChuoi(
                    khachHang.getMaKH()
            );

            String hoTen = chuanHoaChuoi(
                    khachHang.getHoTen()
            );

            String soDienThoai = chuanHoaChuoi(
                    khachHang.getSoDienThoai()
            );

            if (maKH.contains(tuKhoa)
                    || hoTen.contains(tuKhoa)
                    || soDienThoai.contains(tuKhoa)) {

                hienThi.add(khachHang);
            }
        }

        Comparator<KhachHang> theoMa = Comparator.comparing(
                KhachHang::getMaKH
        );

        int kieuSapXep = cbSort.getSelectedIndex();

        if (kieuSapXep == 1) {
            hienThi.sort(theoMa);

        } else if (kieuSapXep == 2) {
            Collator collator = Collator.getInstance(
                    Locale.forLanguageTag("vi-VN")
            );

            hienThi.sort(
                    Comparator.comparing(KhachHang::getHoTen, collator)
                            .thenComparing(theoMa)
            );

        } else {
            hienThi.sort(theoMa.reversed());
        }

        model.setRowCount(0);

        for (KhachHang khachHang : hienThi) {
            String tenTrangThai;

            if (khachHang.isTrangThai()) {
                tenTrangThai = "Hoạt động";
            } else {
                tenTrangThai = "Ngừng hoạt động";
            }

            model.addRow(new Object[]{
                    khachHang.getMaKH(),
                    khachHang.getHoTen(),
                    khachHang.getGioiTinh(),
                    khachHang.getSoDienThoai(),
                    khachHang.getDiaChi(),
                    tenTrangThai
            });
        }

        lblCount.setText(
                "Hiển thị " + hienThi.size()
                + " / " + danhSach.size()
                + " khách hàng"
        );

        updateButtons();
    }

    private KhachHang selected() {
        int dongChon = table.getSelectedRow();

        if (dongChon < 0) {
            return null;
        }

        int viTri = table.convertRowIndexToModel(dongChon);

        if (viTri < 0 || viTri >= hienThi.size()) {
            return null;
        }

        return hienThi.get(viTri);
    }

    private boolean editable(KhachHang khachHang) {
        if (khachHang == null) {
            return false;
        }

        return !MA_KHACH_VANG_LAI.equals(khachHang.getMaKH());
    }

    private void updateButtons() {
        boolean choPhepThaoTac = !busy && editable(selected());

        btnEdit.setEnabled(choPhepThaoTac);
        btnStatus.setEnabled(choPhepThaoTac);
        btnDelete.setEnabled(choPhepThaoTac);

        btnAdd.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);

        if (choPhepThaoTac) {
            btnEdit.setBackground(new Color(219, 234, 254));
            btnStatus.setBackground(new Color(255, 237, 213));
            btnDelete.setBackground(new Color(254, 226, 226));

        } else {
            Color mauVoHieuHoa = new Color(241, 245, 249);

            btnEdit.setBackground(mauVoHieuHoa);
            btnStatus.setBackground(mauVoHieuHoa);
            btnDelete.setBackground(mauVoHieuHoa);
        }
    }

    // ==================== THÊM VÀ SỬA ====================

    private void edit(KhachHang khachHangCu) {
        boolean themMoi = khachHangCu == null;

        JTextField txtHoTen = new JTextField(24);
        JTextField txtSoDienThoai = new JTextField();
        JTextField txtDiaChi = new JTextField();

        JComboBox<String> cbGioiTinh = new JComboBox<>(
                new String[]{"", "Nam", "Nữ", "Khác"}
        );

        String maKhachHang = "Tự động khi lưu";
        String tieuDe = "Thêm khách hàng";

        if (!themMoi) {
            maKhachHang = khachHangCu.getMaKH();
            tieuDe = "Sửa khách hàng";

            txtHoTen.setText(khachHangCu.getHoTen());
            txtSoDienThoai.setText(khachHangCu.getSoDienThoai());
            txtDiaChi.setText(khachHangCu.getDiaChi());

            if (khachHangCu.getGioiTinh() != null) {
                cbGioiTinh.setSelectedItem(
                        khachHangCu.getGioiTinh()
                );
            }
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        form.add(new JLabel("Mã khách hàng"));
        form.add(new JLabel(maKhachHang));

        form.add(new JLabel("Họ tên *"));
        form.add(txtHoTen);

        form.add(new JLabel("Số điện thoại *"));
        form.add(txtSoDienThoai);

        form.add(new JLabel("Giới tính"));
        form.add(cbGioiTinh);

        form.add(new JLabel("Địa chỉ"));
        form.add(txtDiaChi);

        while (true) {
            int luaChon = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    tieuDe,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (luaChon != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                String hoTen = PetData.text(
                        txtHoTen.getText(), 50, true
                );

                String soDienThoai = txtSoDienThoai.getText().trim();

                String diaChi = PetData.text(
                        txtDiaChi.getText(), 200, false
                );

                String gioiTinh = PetData.text(
                        (String) cbGioiTinh.getSelectedItem(),
                        10,
                        false
                );

                if (!soDienThoai.matches("0[35789]\\d{8}")) {
                    throw new IllegalArgumentException(
                            "Số điện thoại gồm 10 số, bắt đầu 03, 05, 07, 08 hoặc 09."
                    );
                }

                if (themMoi) {
                    dao.themKhachHang(
                            hoTen,
                            soDienThoai,
                            gioiTinh,
                            diaChi
                    );

                } else {
                    KhachHang khachHangMoi = new KhachHang(
                            khachHangCu.getMaKH(),
                            hoTen,
                            soDienThoai,
                            gioiTinh,
                            diaChi,
                            khachHangCu.isTrangThai()
                    );

                    boolean thanhCong = dao.capNhatKhachHang(
                            khachHangMoi
                    );

                    if (!thanhCong) {
                        throw new IllegalStateException(
                                "Không tìm thấy khách hàng."
                        );
                    }
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Lưu thành công."
                );

                reload();
                return;

            } catch (RuntimeException ex) {
                error(ex);
            }
        }
    }

    // ==================== ĐỔI TRẠNG THÁI ====================

    private void changeStatus() {
        KhachHang khachHang = selected();

        if (!editable(khachHang)) {
            return;
        }

        boolean trangThaiMoi = !khachHang.isTrangThai();

        String thongBao;

        if (trangThaiMoi) {
            thongBao = "Kích hoạt lại khách hàng?";
        } else {
            thongBao = "Ngừng hoạt động khách hàng?";
        }

        int luaChon = JOptionPane.showConfirmDialog(
                this,
                thongBao,
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            KhachHang khachHangMoi = new KhachHang(khachHang);

            khachHangMoi.setTrangThai(trangThaiMoi);

            boolean thanhCong = dao.capNhatKhachHang(
                    khachHangMoi
            );

            if (!thanhCong) {
                throw new IllegalStateException(
                        "Không tìm thấy khách hàng."
                );
            }

            reload();

        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    // ==================== XÓA KHÁCH HÀNG ====================

    private void delete() {
        KhachHang khachHang = selected();

        if (!editable(khachHang)) {
            return;
        }

        String thongBao = "Xóa khách hàng " + khachHang.getMaKH()
                + "? Chỉ xóa được nếu chưa có dữ liệu liên kết.";

        int luaChon = JOptionPane.showConfirmDialog(
                this,
                thongBao,
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean thanhCong = dao.deleteKhachHang(
                    khachHang.getMaKH()
            );

            if (!thanhCong) {
                throw new IllegalStateException(
                        "Không tìm thấy khách hàng."
                );
            }

            reload();

        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void error(Throwable ex) {
        Throwable loi = ex;

        if (ex instanceof ExecutionException && ex.getCause() != null) {
            loi = ex.getCause();
        }

        JOptionPane.showMessageDialog(
                this,
                loi.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
