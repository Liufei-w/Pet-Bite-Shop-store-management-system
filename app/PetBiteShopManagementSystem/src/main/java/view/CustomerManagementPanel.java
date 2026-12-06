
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
            new String[]{"Tất cả trạng thái", "Hoạt động", "Ngừng hoạt động"}
    );

    private final JComboBox<String> cbSort = new JComboBox<>(
            new String[]{"Mới nhất", "Cũ nhất", "Tên A-Z"}
    );

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Mã KH", "Họ và tên", "Giới tính",
                "SĐT", "Địa chỉ", "Trạng thái"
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
    private boolean loiTaiDuLieu;
    private boolean daTaiDuLieu;

    public CustomerManagementPanel() {
        khoiTaoGiaoDien();
        dangKySuKien();
        updateButtons();
    }

    // Giao diện chính

    private void khoiTaoGiaoDien() {
        setBackground(AppTheme.MAIN_BG);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(taoPanelThongKe(), BorderLayout.NORTH);
        add(taoPanelDanhSach(), BorderLayout.CENTER);
    }

    private JPanel taoPanelThongKe() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 14, 0));

        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 100));

        panel.add(taoTheThongKe(
                "Tổng khách hàng",
                lblTongKhachHang,
                AppTheme.SIDEBAR_BG,
                new Color(232, 239, 245),
                "total"
        ));

        panel.add(taoTheThongKe(
                "Đang hoạt động",
                lblHoatDong,
                MAU_HOAT_DONG,
                new Color(220, 252, 231),
                "active"
        ));

        panel.add(taoTheThongKe(
                "Ngừng hoạt động",
                lblNgungHoatDong,
                MAU_NGUNG_HOAT_DONG,
                new Color(255, 241, 217),
                "inactive"
        ));

        return panel;
    }

    private JPanel taoTheThongKe(
            String tieuDe, JLabel lblSoLuong,
            Color mauChu, Color mauNenIcon, String loaiIcon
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
                        0, 0, getWidth() - 1,
                        getHeight() - 1, 16, 16
                );

                g2.setColor(AppTheme.BORDER);
                g2.drawRoundRect(
                        0, 0, getWidth() - 1,
                        getHeight() - 1, 16, 16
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
        panelIcon.add(taoIconThongKe(mauChu, mauNenIcon, loaiIcon));

        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(AppTheme.FONT_PLAIN);
        lblTieuDe.setForeground(new Color(100, 116, 139));

        lblSoLuong.setFont(
                AppTheme.FONT_TITLE.deriveFont(Font.BOLD, 30f)
        );
        lblSoLuong.setForeground(mauChu);

        JPanel panelNoiDung = new JPanel(new GridLayout(2, 1, 0, 2));
        panelNoiDung.setOpaque(false);
        panelNoiDung.add(lblTieuDe);
        panelNoiDung.add(lblSoLuong);

        card.add(panelIcon, BorderLayout.WEST);
        card.add(panelNoiDung, BorderLayout.CENTER);

        return card;
    }

    private JPanel taoIconThongKe(
            Color mauIcon, Color mauNen, String loaiIcon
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
                        0, 0, getWidth(), getHeight(), 14, 14
                );

                g2.setColor(mauIcon);
                g2.setStroke(new BasicStroke(
                        2f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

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
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(18, 18, 14, 18)
        ));

        JPanel panelTren = new JPanel(new BorderLayout(0, 12));
        panelTren.setOpaque(false);

        panelTren.add(taoPanelTieuDe(), BorderLayout.NORTH);
        panelTren.add(taoPanelTimKiem(), BorderLayout.CENTER);

        panel.add(panelTren, BorderLayout.NORTH);
        panel.add(taoPanelBang(), BorderLayout.CENTER);
        panel.add(taoPanelThaoTac(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel taoPanelTieuDe() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 5));
        panel.setOpaque(false);

        JLabel title = new JLabel("Danh sách khách hàng");
        title.setFont(AppTheme.FONT_TITLE.deriveFont(Font.BOLD, 20f));
        title.setForeground(AppTheme.SIDEBAR_BG);

        JLabel desc = new JLabel(
                "Tra cứu và quản lý thông tin khách hàng"
        );

        desc.setFont(AppTheme.FONT_PLAIN);
        desc.setForeground(new Color(100, 116, 139));

        panel.add(title);
        panel.add(desc);

        return panel;
    }

    // Tìm kiếm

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
                        0, 0, getWidth() - 1,
                        getHeight() - 1, 12, 12
                );

                if (hasFocus()) {
                    g2.setColor(AppTheme.SIDEBAR_BG);
                } else {
                    g2.setColor(AppTheme.BORDER);
                }

                g2.drawRoundRect(
                        0, 0, getWidth() - 1,
                        getHeight() - 1, 12, 12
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
                g3.drawLine(22, viTriY + 10, 28, viTriY + 16);

                if (getText().isEmpty()) {
                    g3.setFont(getFont());

                    FontMetrics fm = g3.getFontMetrics();

                    int y = (getHeight() - fm.getHeight()) / 2
                            + fm.getAscent();

                    Insets insets = getInsets();

                    g3.clipRect(
                            insets.left, 0,
                            Math.max(0, getWidth()
                                    - insets.left - insets.right),
                            getHeight()
                    );

                    g3.drawString(
                            "Tìm theo mã, họ tên hoặc SĐT...",
                            insets.left, y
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
            JComboBox<String> comboBox, int chieuRong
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
                        0, 0, c.getWidth() - 1,
                        c.getHeight() - 1, 12, 12
                );

                if (comboBox.hasFocus() || comboBox.isPopupVisible()) {
                    g2.setColor(AppTheme.SIDEBAR_BG);
                } else {
                    g2.setColor(AppTheme.BORDER);
                }

                g2.drawRoundRect(
                        0, 0, c.getWidth() - 1,
                        c.getHeight() - 1, 12, 12
                );

                g2.dispose();
                super.paint(g, c);
            }

            @Override
            public void paintCurrentValueBackground(
                    Graphics g, Rectangle bounds, boolean hasFocus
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
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus
            ) {
                JLabel label = (JLabel)
                        super.getListCellRendererComponent(
                                list, value, index,
                                isSelected, cellHasFocus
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

        cbStatus.setToolTipText("Lọc khách hàng theo trạng thái");
        cbSort.setToolTipText("Sắp xếp danh sách khách hàng");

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

    // Bảng khách hàng

    private JScrollPane taoPanelBang() {
        table.setFont(AppTheme.FONT_PLAIN);
        table.setForeground(new Color(51, 65, 85));
        table.setBackground(Color.WHITE);

        table.setRowHeight(40);
        table.setFillsViewportHeight(true);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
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

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column
            ) {
                JLabel label = (JLabel)
                        super.getTableCellRendererComponent(
                                table, value, isSelected,
                                hasFocus, row, column
                        );

                label.setOpaque(true);
                label.setBackground(new Color(237, 242, 247));
                label.setForeground(new Color(71, 97, 122));
                label.setFont(AppTheme.FONT_BOLD);

                label.setText(
                        value == null ? ""
                                : value.toString().toUpperCase(Locale.ROOT)
                );

                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, AppTheme.BORDER
                        ),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));

                if (column == 0 || column == 2
                        || column == 3 || column == 5) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                }

                return label;
            }
        });
    }

    private void tuyChinhDongDuLieu() {
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column
            ) {
                JLabel label = (JLabel)
                        super.getTableCellRendererComponent(
                                table, value, isSelected,
                                hasFocus, row, column
                        );

                label.setOpaque(true);
                label.setFont(AppTheme.FONT_PLAIN);

                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                } else {
                    if (row % 2 == 0) {
                        label.setBackground(Color.WHITE);
                    } else {
                        label.setBackground(new Color(248, 250, 252));
                    }

                    label.setForeground(new Color(51, 65, 85));
                }

                if (column == 0 || column == 2
                        || column == 3 || column == 5) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                }

                if (hasFocus) {
                    label.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    AppTheme.SIDEBAR_BG
                            ),
                            BorderFactory.createEmptyBorder(0, 11, 0, 11)
                    ));
                } else {
                    label.setBorder(
                            BorderFactory.createEmptyBorder(0, 12, 0, 12)
                    );
                }

                String noiDung = value == null ? "" : value.toString();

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
        int[] doRong = {125, 180, 90, 130, 300, 175};
        int[] doRongToiThieu = {110, 130, 75, 110, 160, 155};

        for (int i = 0; i < doRong.length; i++) {
            table.getColumnModel().getColumn(i)
                    .setMinWidth(doRongToiThieu[i]);

            table.getColumnModel().getColumn(i)
                    .setPreferredWidth(doRong[i]);
        }
    }

    private void tuyChinhCotTrangThai() {
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column
            ) {
                super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column
                );

                setFont(AppTheme.FONT_PLAIN.deriveFont(Font.BOLD));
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
                    setBorder(BorderFactory.createLineBorder(
                            AppTheme.SIDEBAR_BG
                    ));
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

                int chieuRongNhan = fm.stringWidth(trangThai) + 34;
                int chieuCaoNhan = 26;

                chieuRongNhan = Math.min(
                        chieuRongNhan, getWidth() - 12
                );

                chieuCaoNhan = Math.min(
                        chieuCaoNhan, getHeight() - 6
                );

                if (chieuRongNhan <= 0 || chieuCaoNhan <= 0) {
                    g2.dispose();
                    return;
                }

                int x = (getWidth() - chieuRongNhan) / 2;
                int y = (getHeight() - chieuCaoNhan) / 2;

                g2.setColor(mauNen);

                g2.fillRoundRect(
                        x, y, chieuRongNhan, chieuCaoNhan,
                        chieuCaoNhan, chieuCaoNhan
                );

                g2.setColor(mauChu);
                g2.fillOval(x + 10, (getHeight() - 6) / 2, 6, 6);

                int viTriChuY =
                        (getHeight() - fm.getHeight()) / 2
                        + fm.getAscent();

                g2.clipRect(
                        x + 22, y,
                        Math.max(0, chieuRongNhan - 29),
                        chieuCaoNhan
                );

                g2.drawString(trangThai, x + 22, viTriChuY);
                g2.dispose();
            }
        };

        table.getColumnModel().getColumn(5).setCellRenderer(renderer);
    }

    // Các nút thao tác

    private JPanel taoPanelThaoTac() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        bottom.add(lblCount, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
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

        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));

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
        button.setPreferredSize(new Dimension(chieuRong, 38));

        return button;
    }

    // Sự kiện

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

    // Tải dữ liệu

    public void reload() {
        if (busy) {
            return;
        }

        busy = true;
        updateButtons();
        capNhatThongBao();

        new SwingWorker<ArrayList<KhachHang>, Void>() {
            @Override
            protected ArrayList<KhachHang> doInBackground() {
                return dao.getAllKhachHang();
            }

            @Override
            protected void done() {
                try {
                    ArrayList<KhachHang> duLieuMoi = get();

                    if (duLieuMoi == null) {
                        throw new IllegalStateException(
                                "Không nhận được dữ liệu khách hàng."
                        );
                    }

                    danhSach.clear();
                    danhSach.addAll(duLieuMoi);

                    loiTaiDuLieu = false;
                    daTaiDuLieu = true;

                    capNhatThongKe();
                    filter();

                } catch (Exception ex) {
                    loiTaiDuLieu = true;

                    if (!daTaiDuLieu) {
                        datLaiThongKe();
                    }

                    String thongBao =
                            "Không tải được danh sách khách hàng.\n"
                            + "Vui lòng kiểm tra kết nối và nhấn Làm mới.";

                    JOptionPane.showMessageDialog(
                            CustomerManagementPanel.this,
                            thongBao,
                            "Lỗi tải dữ liệu",
                            JOptionPane.ERROR_MESSAGE
                    );

                    ex.printStackTrace();

                } finally {
                    busy = false;
                    capNhatThongBao();
                    updateButtons();
                }
            }
        }.execute();
    }

    private void capNhatThongBao() {
        if (busy) {
            lblCount.setForeground(new Color(100, 116, 139));
            lblCount.setText("Đang tải dữ liệu...");

        } else if (loiTaiDuLieu) {
            lblCount.setForeground(new Color(185, 28, 28));

            if (daTaiDuLieu) {
                lblCount.setText("Dữ liệu cũ - hãy làm mới.");
            } else {
                lblCount.setText("Không tải được dữ liệu.");
            }

        } else if (!daTaiDuLieu) {
            lblCount.setForeground(new Color(100, 116, 139));
            lblCount.setText("Chưa tải dữ liệu");

        } else {
            lblCount.setForeground(new Color(100, 116, 139));

            lblCount.setText(
                    "Hiển thị " + hienThi.size()
                    + " / " + danhSach.size()
                    + " khách hàng"
            );
        }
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

        lblTongKhachHang.setText(String.valueOf(tongKhachHang));
        lblHoatDong.setText(String.valueOf(soHoatDong));
        lblNgungHoatDong.setText(String.valueOf(soNgungHoatDong));
    }

    private String chuanHoaChuoi(String chuoi) {
        if (chuoi == null) {
            return "";
        }

        String ketQua = chuoi.trim().toLowerCase(Locale.ROOT);

        ketQua = Normalizer.normalize(
                ketQua, Normalizer.Form.NFD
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

            String maKH = chuanHoaChuoi(khachHang.getMaKH());
            String hoTen = chuanHoaChuoi(khachHang.getHoTen());

            String soDienThoai = chuanHoaChuoi(
                    khachHang.getSoDienThoai()
            );

            if (maKH.contains(tuKhoa)
                    || hoTen.contains(tuKhoa)
                    || soDienThoai.contains(tuKhoa)) {

                hienThi.add(khachHang);
            }
        }

        Comparator<KhachHang> theoMa =
                Comparator.comparing(KhachHang::getMaKH);

        int kieuSapXep = cbSort.getSelectedIndex();

        if (kieuSapXep == 1) {
            hienThi.sort(theoMa);

        } else if (kieuSapXep == 2) {
            Collator collator = Collator.getInstance(
                    Locale.forLanguageTag("vi-VN")
            );

            hienThi.sort(
                    Comparator.comparing(
                            KhachHang::getHoTen, collator
                    ).thenComparing(theoMa)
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

        capNhatThongBao();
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
        boolean coTheCapNhat =
                !busy && !loiTaiDuLieu && daTaiDuLieu;

        boolean choPhepThaoTac =
                coTheCapNhat && editable(selected());

        btnEdit.setEnabled(choPhepThaoTac);
        btnStatus.setEnabled(choPhepThaoTac);
        btnDelete.setEnabled(choPhepThaoTac);

        btnAdd.setEnabled(coTheCapNhat);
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

    // Form thêm và sửa khách hàng

    private JTextField taoOInput() {
        JTextField textField = new JTextField(25);

        textField.setFont(AppTheme.FONT_PLAIN);
        textField.setPreferredSize(new Dimension(350, 35));

        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        return textField;
    }

    private JPanel taoDongNhap(String tieuDe, JComponent input) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);

        JLabel label = new JLabel(tieuDe);
        label.setFont(AppTheme.FONT_BOLD);
        label.setForeground(AppTheme.SIDEBAR_BG);
        label.setLabelFor(input);

        panel.add(label, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);

        return panel;
    }

    private String layChuoi(String chuoi) {
        if (chuoi == null) {
            return "";
        }

        return chuoi.trim();
    }

    // Kiểm tra dữ liệu trước khi lưu

    private boolean kiemTraDuLieu(
            String hoTen,
            String soDienThoai,
            String gioiTinh,
            String diaChi
    ) {
        if (hoTen.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Họ tên không được để trống.",
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        if (hoTen.length() > 50) {
            JOptionPane.showMessageDialog(
                    this,
                    "Họ tên không được vượt quá 50 ký tự.",
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        if (soDienThoai.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Số điện thoại không được để trống.",
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        if (!soDienThoai.matches("0[35789]\\d{8}")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Số điện thoại phải gồm 10 số và bắt đầu "
                    + "bằng 03, 05, 07, 08 hoặc 09.",
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        if (gioiTinh.length() > 10) {
            JOptionPane.showMessageDialog(
                    this,
                    "Giới tính không được vượt quá 10 ký tự.",
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        if (diaChi.length() > 200) {
            JOptionPane.showMessageDialog(
                    this,
                    "Địa chỉ không được vượt quá 200 ký tự.",
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        return true;
    }

    private boolean coThayDoi(
            KhachHang khachHangCu,
            String hoTen,
            String soDienThoai,
            String gioiTinh,
            String diaChi
    ) {
        if (!layChuoi(khachHangCu.getHoTen())
                .equals(layChuoi(hoTen))) {
            return true;
        }

        if (!layChuoi(khachHangCu.getSoDienThoai())
                .equals(layChuoi(soDienThoai))) {
            return true;
        }

        if (!layChuoi(khachHangCu.getGioiTinh())
                .equals(layChuoi(gioiTinh))) {
            return true;
        }

        if (!layChuoi(khachHangCu.getDiaChi())
                .equals(layChuoi(diaChi))) {
            return true;
        }

        return false;
    }

    private void edit(KhachHang khachHangCu) {
        boolean themMoi = khachHangCu == null;

        JTextField txtMaKH = taoOInput();
        JTextField txtHoTen = taoOInput();
        JTextField txtSoDienThoai = taoOInput();

        JTextArea txtDiaChi = new JTextArea(3, 25);
        txtDiaChi.setFont(AppTheme.FONT_PLAIN);
        txtDiaChi.setLineWrap(true);
        txtDiaChi.setWrapStyleWord(true);

        txtDiaChi.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );

        JScrollPane scrollDiaChi = new JScrollPane(txtDiaChi);
        scrollDiaChi.setPreferredSize(new Dimension(350, 75));

        scrollDiaChi.setBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER)
        );

        JComboBox<String> cbGioiTinh = new JComboBox<>(
                new String[]{"Chọn giới tính", "Nam", "Nữ", "Khác"}
        );

        cbGioiTinh.setFont(AppTheme.FONT_PLAIN);
        cbGioiTinh.setBackground(Color.WHITE);
        cbGioiTinh.setPreferredSize(new Dimension(350, 35));

        txtMaKH.setEditable(false);
        txtMaKH.setBackground(new Color(241, 245, 249));

        String tieuDe;
        String moTa;
        String tenNutLuu;

        if (themMoi) {
            tieuDe = "Thêm khách hàng";
            moTa = "Vui lòng nhập đầy đủ thông tin bắt buộc.";
            tenNutLuu = "Lưu khách hàng";

            txtMaKH.setText("Tự động khi lưu");

        } else {
            tieuDe = "Sửa khách hàng";
            moTa = "Cập nhật thông tin khách hàng.";
            tenNutLuu = "Lưu thay đổi";

            txtMaKH.setText(khachHangCu.getMaKH());
            txtHoTen.setText(khachHangCu.getHoTen());
            txtSoDienThoai.setText(khachHangCu.getSoDienThoai());
            txtDiaChi.setText(khachHangCu.getDiaChi());

            String gioiTinhCu = layChuoi(khachHangCu.getGioiTinh());

            if (!gioiTinhCu.isEmpty()) {
                boolean daCo = false;

                for (int i = 1; i < cbGioiTinh.getItemCount(); i++) {
                    if (gioiTinhCu.equals(cbGioiTinh.getItemAt(i))) {
                        daCo = true;
                        break;
                    }
                }

                if (!daCo) {
                    cbGioiTinh.addItem(gioiTinhCu);
                }

                cbGioiTinh.setSelectedItem(gioiTinhCu);
            }
        }

        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setBackground(Color.WHITE);

        form.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JPanel panelTieuDe = new JPanel(new GridLayout(2, 1, 0, 5));
        panelTieuDe.setOpaque(false);

        JLabel lblTieuDe = new JLabel(tieuDe);

        lblTieuDe.setFont(
                AppTheme.FONT_TITLE.deriveFont(Font.BOLD, 20f)
        );

        lblTieuDe.setForeground(AppTheme.SIDEBAR_BG);

        JLabel lblMoTa = new JLabel(moTa);
        lblMoTa.setFont(AppTheme.FONT_PLAIN);
        lblMoTa.setForeground(new Color(100, 116, 139));

        panelTieuDe.add(lblTieuDe);
        panelTieuDe.add(lblMoTa);

        JPanel panelNhap = new JPanel();
        panelNhap.setLayout(
                new BoxLayout(panelNhap, BoxLayout.Y_AXIS)
        );
        panelNhap.setOpaque(false);

        panelNhap.add(taoDongNhap("Mã khách hàng", txtMaKH));
        panelNhap.add(Box.createVerticalStrut(10));

        panelNhap.add(taoDongNhap("Họ và tên *", txtHoTen));
        panelNhap.add(Box.createVerticalStrut(10));

        panelNhap.add(taoDongNhap(
                "Số điện thoại *", txtSoDienThoai
        ));

        panelNhap.add(Box.createVerticalStrut(10));

        panelNhap.add(taoDongNhap("Giới tính", cbGioiTinh));
        panelNhap.add(Box.createVerticalStrut(10));

        panelNhap.add(taoDongNhap("Địa chỉ", scrollDiaChi));

        JLabel lblGhiChu = new JLabel("(*) Thông tin bắt buộc");
        lblGhiChu.setFont(AppTheme.FONT_PLAIN);
        lblGhiChu.setForeground(new Color(100, 116, 139));

        form.add(panelTieuDe, BorderLayout.NORTH);
        form.add(panelNhap, BorderLayout.CENTER);
        form.add(lblGhiChu, BorderLayout.SOUTH);

        Object[] luaChonNut = {tenNutLuu, "Hủy"};

        while (true) {
            int luaChon = JOptionPane.showOptionDialog(
                    this,
                    form,
                    tieuDe,
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    luaChonNut,
                    luaChonNut[0]
            );

            if (luaChon != 0) {
                return;
            }

            String hoTen = txtHoTen.getText().trim();
            String soDienThoai = txtSoDienThoai.getText().trim();
            String diaChi = txtDiaChi.getText().trim();
            String gioiTinh = "";

            if (cbGioiTinh.getSelectedIndex() > 0) {
                gioiTinh = layChuoi(
                        (String) cbGioiTinh.getSelectedItem()
                );
            }

            if (!kiemTraDuLieu(
                    hoTen, soDienThoai, gioiTinh, diaChi
            )) {
                continue;
            }

            try {
                hoTen = PetData.text(hoTen, 50, true);
                diaChi = PetData.text(diaChi, 200, false);
                gioiTinh = PetData.text(gioiTinh, 10, false);

                if (themMoi) {
                    dao.themKhachHang(
                            hoTen,
                            soDienThoai,
                            gioiTinh,
                            diaChi
                    );

                    JOptionPane.showMessageDialog(
                            this, "Thêm khách hàng thành công."
                    );

                } else {
                    if (!coThayDoi(
                            khachHangCu,
                            hoTen,
                            soDienThoai,
                            gioiTinh,
                            diaChi
                    )) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Thông tin khách hàng chưa có thay đổi.",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        continue;
                    }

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

                    JOptionPane.showMessageDialog(
                            this, "Cập nhật khách hàng thành công."
                    );
                }

                reload();
                return;

            } catch (RuntimeException ex) {
                error(ex);
            }
        }
    }

    // Đổi trạng thái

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

            boolean thanhCong = dao.capNhatKhachHang(khachHangMoi);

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

    // Xóa khách hàng

    private void delete() {
        if (busy || loiTaiDuLieu || !daTaiDuLieu) {
            return;
        }

        KhachHang khachHang = selected();

        if (!editable(khachHang)) {
            return;
        }

        String thongBao =
                "Bạn có chắc chắn muốn xóa khách hàng này?\n\n"
                + "Mã khách hàng: " + khachHang.getMaKH() + "\n"
                + "Họ và tên: " + layChuoi(khachHang.getHoTen()) + "\n"
                + "Số điện thoại: "
                + layChuoi(khachHang.getSoDienThoai()) + "\n\n"
                + "Dữ liệu đã xóa không thể khôi phục bằng chương trình.\n"
                + "Chỉ xóa được khách hàng chưa có dữ liệu liên kết.";

        Object[] luaChonNut = {"Xóa khách hàng", "Hủy"};

        int luaChon = JOptionPane.showOptionDialog(
                this,
                thongBao,
                "Xác nhận xóa khách hàng",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                luaChonNut,
                luaChonNut[1]
        );

        if (luaChon != 0) {
            return;
        }

        try {
            boolean thanhCong = dao.deleteKhachHang(
                    khachHang.getMaKH()
            );

            if (!thanhCong) {
                throw new IllegalStateException(
                        "Không xóa được khách hàng. "
                        + "Vui lòng làm mới và kiểm tra lại dữ liệu."
                );
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Xóa khách hàng thành công.",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );

            reload();

        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void error(Throwable ex) {
        Throwable loi = ex;

        if (ex instanceof ExecutionException
                && ex.getCause() != null) {
            loi = ex.getCause();
        }

        String thongBao = loi.getMessage();

        if (thongBao == null || thongBao.trim().isEmpty()) {
            thongBao = "Có lỗi xảy ra. Vui lòng thử lại.";
        }

        JOptionPane.showMessageDialog(
                this,
                thongBao,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
