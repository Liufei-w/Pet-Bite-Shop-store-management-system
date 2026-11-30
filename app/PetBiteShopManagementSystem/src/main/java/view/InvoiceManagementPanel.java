package view;

import connectDB.ConnectDB;
import dao.HoaDon_DAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class InvoiceManagementPanel extends JPanel implements ActionListener {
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

    public InvoiceManagementPanel() {
        try {
            ConnectDB.getInstance().connect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        hd_dao = new HoaDon_DAO();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(244, 246, 249));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // TIÊU ĐỀ
        JPanel panelTop = new JPanel();
        panelTop.setLayout(new BoxLayout(panelTop, BoxLayout.Y_AXIS));
        panelTop.setOpaque(false);

        JLabel lblTitle = new JLabel("Danh sách hóa đơn");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(new Color(18, 57, 88));

        JLabel lblSub = new JLabel("Tra cứu danh sách và xem chi tiết hóa đơn từ cơ sở dữ liệu.");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(new Color(122, 140, 160));

        panelTop.add(lblTitle);
        panelTop.add(Box.createVerticalStrut(5));
        panelTop.add(lblSub);
        add(panelTop, BorderLayout.NORTH);

        // KHU VỰC GIỮA (BỘ LỌC + BẢNG)
        JPanel panelCenter = new JPanel(new BorderLayout(0, 10));
        panelCenter.setOpaque(false);

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        panelFilter.setBackground(Color.WHITE);
        panelFilter.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 238)));

        txtSearch = new JTextField(14);
        txtSearch.setPreferredSize(new Dimension(170, 30));
        txtSearch.setToolTipText("Nhập mã hóa đơn hoặc tên khách hàng...");

        cbThoiGian = new JComboBox<>(new String[]{
            "20 gần đây nhất",
            "Hôm nay",
            "7 ngày qua",
            "30 ngày qua",
            "Tùy chọn ngày"
        });
        cbThoiGian.setPreferredSize(new Dimension(145, 30));
        cbThoiGian.setBackground(Color.WHITE);

        txtTuNgay = taoOChonNgay("Từ ngày (yyyy-MM-dd)");
        btnChonTuNgay = taoNutLich();

        txtDenNgay = taoOChonNgay("Đến ngày (yyyy-MM-dd)");
        btnChonDenNgay = taoNutLich();

        btnSearch = new JButton("Tìm kiếm");
        btnSearch.setBackground(new Color(255, 177, 75));
        btnSearch.setFocusPainted(false);

        btnRefresh = new JButton("Làm mới");
        btnRefresh.setBackground(new Color(220, 225, 230));
        btnRefresh.setFocusPainted(false);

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

        panelFilter.add(new JLabel("Tìm kiếm:"));
        panelFilter.add(txtSearch);
        panelFilter.add(new JLabel("Mốc thời gian:"));
        panelFilter.add(cbThoiGian);
        panelFilter.add(new JLabel("Từ ngày:"));
        panelFilter.add(txtTuNgay);
        panelFilter.add(btnChonTuNgay);
        panelFilter.add(new JLabel("Đến ngày:"));
        panelFilter.add(txtDenNgay);
        panelFilter.add(btnChonDenNgay);
        panelFilter.add(btnSearch);
        panelFilter.add(btnRefresh);

        panelCenter.add(panelFilter, BorderLayout.NORTH);

        // JTABLE
        String[] colHeader = {"Mã HD", "Ngày lập", "Khách hàng", "NV lập", "PT thanh toán", "Tổng tiền", "Trạng thái", "Thao tác"};
        modelHD = new DefaultTableModel(colHeader, 0);
        tableHDBody = new JTable(modelHD);
        tableHDBody.setRowHeight(35);
        tableHDBody.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tableHDBody.getTableHeader().setBackground(new Color(230, 235, 245));

        tableHDBody.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int row = tableHDBody.rowAtPoint(evt.getPoint());
                int col = tableHDBody.columnAtPoint(evt.getPoint());
                if (col == 7 && row >= 0) {
                    String maHD = tableHDBody.getValueAt(row, 0).toString();
                    String khachHang = tableHDBody.getValueAt(row, 2).toString();
                    JOptionPane.showMessageDialog(
                        null,
                        "Xem chi tiết hóa đơn:\n- Mã HD: " + maHD + "\n- Khách hàng: " + khachHang,
                        "Chi tiết hóa đơn",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });

        panelCenter.add(new JScrollPane(tableHDBody), BorderLayout.CENTER);

        // DÒNG THỐNG KÊ Ở DƯỚI CÙNG BẢNG
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        panelFooter.setOpaque(false);
        lblThongKe = new JLabel("Hiển thị 0 / 0 hóa đơn");
        lblThongKe.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblThongKe.setForeground(new Color(45, 62, 80));
        panelFooter.add(lblThongKe);

        panelCenter.add(panelFooter, BorderLayout.SOUTH);
        add(panelCenter, BorderLayout.CENTER);

        capNhatTrangThaiONgay();
        DocDuLieuDatabaseVaoTable();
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
        JTextField tf = new JTextField(10);
        tf.setPreferredSize(new Dimension(105, 30));
        tf.setToolTipText(tooltip);
        tf.setEditable(false);
        tf.setBackground(Color.WHITE);
        tf.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return tf;
    }

    private JButton taoNutLich() {
        JButton btn = new JButton("📅");
        btn.setPreferredSize(new Dimension(34, 30));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setBackground(new Color(240, 244, 248));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
                    btnDay.setBackground(new Color(255, 177, 75));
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
}