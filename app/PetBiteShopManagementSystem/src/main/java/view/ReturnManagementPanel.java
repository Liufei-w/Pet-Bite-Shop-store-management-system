package view;

import app.UserSession;
import connectDB.ConnectDB;
import dao.PhieuTraHang_DAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

/**
 * Quản lý trả hàng & hoàn tiền.
 * Thu ngân: lập phiếu, thực hiện hoàn tiền.
 * Chủ cửa hàng: duyệt / từ chối phiếu.
 */
public class ReturnManagementPanel extends JPanel implements ActionListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private final PhieuTraHang_DAO dao = new PhieuTraHang_DAO();

    private final Color MAU_NEN = new Color(244, 246, 249);
    private final Color MAU_CHU_DAM = new Color(18, 57, 88);
    private final Color MAU_CHU_THUONG = new Color(45, 62, 80);
    private final Color MAU_CHU_NHAT = new Color(122, 140, 160);
    private final Color MAU_VIEN = new Color(225, 230, 238);
    private final Color MAU_O_NHAP = new Color(246, 248, 251);
    private final Color MAU_CAM = new Color(255, 177, 75);

    private final DecimalFormat dfDong = new DecimalFormat("#,##0");
    private final DecimalFormat dfNet = new DecimalFormat("#,##0.00");

    private JTextField txtSearch;
    private JComboBox<String> cbTrangThai;
    private JButton btnSearch;
    private JButton btnRefresh;
    private JButton btnTaoPhieu;

    private JTable table;
    private DefaultTableModel model;
    private JLabel lblThongKe;

    private JButton btnChiTiet;
    private JButton btnDuyet;
    private JButton btnTuChoi;
    private JButton btnHoanTien;

    private boolean laChuCuaHang;

    public ReturnManagementPanel() {
        try {
            ConnectDB.getInstance().connect();
        } catch (Exception e) {
            e.printStackTrace();
        }
        laChuCuaHang = UserSession.getInstance().laChuCuaHang();

        setLayout(new BorderLayout(10, 10));
        setBackground(MAU_NEN);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ----- Tiêu đề -----
        JPanel panelTop = new JPanel();
        panelTop.setLayout(new BoxLayout(panelTop, BoxLayout.Y_AXIS));
        panelTop.setOpaque(false);

        JLabel lblTitle = new JLabel("Quản lý trả hàng & hoàn tiền");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(MAU_CHU_DAM);

        JLabel lblSub = new JLabel("Tiếp nhận yêu cầu trả, phê duyệt và hoàn tiền theo quy định 168 giờ.");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(MAU_CHU_NHAT);

        panelTop.add(lblTitle);
        panelTop.add(Box.createVerticalStrut(5));
        panelTop.add(lblSub);
        panelTop.add(Box.createVerticalStrut(10));
        add(panelTop, BorderLayout.NORTH);

        JPanel panelCenter = new JPanel(new BorderLayout(0, 14));
        panelCenter.setOpaque(false);

        // ----- Bộ lọc -----
        RoundPanel panelFilter = new RoundPanel(18, Color.WHITE);
        panelFilter.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 14));
        panelFilter.setBorder(new EmptyBorder(4, 10, 4, 10));

        txtSearch = new RoundTextField(16, "Tìm mã phiếu / hóa đơn / khách hàng", true);
        txtSearch.setPreferredSize(new Dimension(300, 36));

        cbTrangThai = new JComboBox<>(new String[]{
                "Tất cả",
                PhieuTraHang_DAO.CHUO_XAC_NHAN,
                PhieuTraHang_DAO.DA_DUYET,
                PhieuTraHang_DAO.DA_TU_CHOI,
                PhieuTraHang_DAO.DA_HOAN_TAT
        });
        cbTrangThai.setPreferredSize(new Dimension(150, 36));
        cbTrangThai.setBackground(MAU_O_NHAP);
        cbTrangThai.setForeground(MAU_CHU_THUONG);
        cbTrangThai.setFont(new Font("SansSerif", Font.PLAIN, 13));

        btnSearch = new RoundButton("Tìm kiếm", MAU_CAM, new Color(60, 40, 0));
        btnSearch.setPreferredSize(new Dimension(95, 36));

        btnRefresh = new RoundButton("Làm mới", new Color(228, 232, 238), MAU_CHU_THUONG);
        btnRefresh.setPreferredSize(new Dimension(90, 36));

        btnTaoPhieu = new RoundButton("+ Lập phiếu trả hàng", new Color(29, 108, 219), Color.WHITE);
        btnTaoPhieu.setPreferredSize(new Dimension(180, 36));

        btnSearch.addActionListener(this);
        btnRefresh.addActionListener(this);
        btnTaoPhieu.addActionListener(this);
        txtSearch.addActionListener(this);
        cbTrangThai.addActionListener(this);

        panelFilter.add(txtSearch);
        panelFilter.add(taoNhan("Trạng thái:"));
        panelFilter.add(cbTrangThai);
        panelFilter.add(btnSearch);
        panelFilter.add(btnRefresh);
        panelFilter.add(btnTaoPhieu);

        panelCenter.add(panelFilter, BorderLayout.NORTH);

        // ----- Bảng -----
        String[] cols = {"Mã phiếu", "Ngày lập", "Hóa đơn", "Khách hàng",
                "Tiền dự kiến (gồm VAT)", "Tiền duyệt (gồm VAT)", "Tiền thực trả (gồm VAT)", "Trạng thái"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        taoKieuBang(table, cols.length);

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                capNhatTrangThaiNut();
            }
        });

        RoundPanel cardTable = new RoundPanel(18, Color.WHITE);
        cardTable.setLayout(new BorderLayout(0, 8));
        cardTable.setBorder(new EmptyBorder(16, 18, 12, 18));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        cardTable.add(scroll, BorderLayout.CENTER);

        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        panelFooter.setOpaque(false);
        lblThongKe = new JLabel("Hiển thị 0 / 0 phiếu");
        lblThongKe.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblThongKe.setForeground(MAU_CHU_NHAT);
        panelFooter.add(lblThongKe);
        cardTable.add(panelFooter, BorderLayout.SOUTH);

        panelCenter.add(cardTable, BorderLayout.CENTER);

        // ----- Thanh hành động -----
        JPanel panelAction = new RoundPanel(18, Color.WHITE);
        panelAction.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 12));
        panelAction.setBorder(new EmptyBorder(6, 10, 6, 10));

        btnChiTiet = new RoundButton("Xem chi tiết", new Color(228, 232, 238), MAU_CHU_THUONG);
        btnChiTiet.setPreferredSize(new Dimension(120, 36));
        btnDuyet = new RoundButton("Duyệt", new Color(34, 160, 95), Color.WHITE);
        btnDuyet.setPreferredSize(new Dimension(90, 36));
        btnTuChoi = new RoundButton("Từ chối", new Color(220, 53, 69), Color.WHITE);
        btnTuChoi.setPreferredSize(new Dimension(90, 36));
        btnHoanTien = new RoundButton("Hoàn tiền", new Color(29, 108, 219), Color.WHITE);
        btnHoanTien.setPreferredSize(new Dimension(110, 36));

        btnChiTiet.addActionListener(this);
        btnDuyet.addActionListener(this);
        btnTuChoi.addActionListener(this);
        btnHoanTien.addActionListener(this);

        panelAction.add(btnChiTiet);
        panelAction.add(btnDuyet);
        panelAction.add(btnTuChoi);
        panelAction.add(btnHoanTien);

        if (!laChuCuaHang) {
            btnDuyet.setVisible(false);
            btnTuChoi.setVisible(false);
        }

        panelCenter.add(panelAction, BorderLayout.SOUTH);
        add(panelCenter, BorderLayout.CENTER);

        capNhatTrangThaiNut();
        reload();
    }

    // =====================================================
    // DỮ LIỆU
    // =====================================================
    public void reload() {
        String keyword = txtSearch.getText().trim();
        String trangThai = "Tất cả".equals(cbTrangThai.getSelectedItem())
                ? null : (String) cbTrangThai.getSelectedItem();

        model.setRowCount(0);
        ArrayList<Object[]> list = dao.getAllPhieuTraHang(keyword, trangThai);
        for (Object[] r : list) {
            BigDecimal thueSuat = (BigDecimal) r[4];
            BigDecimal duKien = (BigDecimal) r[5];
            BigDecimal duocDuyet = (BigDecimal) r[6];
            BigDecimal thucTra = (BigDecimal) r[7];
            model.addRow(new Object[]{
                    r[0],
                    formatNgay((String) r[1]),
                    r[2],
                    r[3],
                    formatGop(duKien, thueSuat),
                    duocDuyet == null ? "---" : formatGop(duocDuyet, thueSuat),
                    thucTra == null ? "---" : formatGop(thucTra, thueSuat),
                    r[8]
            });
        }
        lblThongKe.setText("Hiển thị " + list.size() + " phiếu");
        capNhatTrangThaiNut();
    }

    private String formatNgay(String s) {
        if (s == null) {
            return "";
        }
        try {
            return s.substring(0, Math.min(16, s.length())).replace('T', ' ');
        } catch (Exception e) {
            return s;
        }
    }

    /** Tiền gộp (gồm VAT), làm tròn đến đồng. */
    private String formatGop(BigDecimal net, BigDecimal thueSuat) {
        if (net == null) {
            return "---";
        }
        BigDecimal vat = thueSuat == null ? new BigDecimal("0.10") : thueSuat;
        BigDecimal gop = net.multiply(BigDecimal.ONE.add(vat)).setScale(0, RoundingMode.HALF_UP);
        return dfDong.format(gop);
    }

    // =====================================================
    // SỰ KIỆN
    // =====================================================
    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o.equals(btnSearch) || o.equals(txtSearch) || o.equals(cbTrangThai)) {
            reload();
        } else if (o.equals(btnRefresh)) {
            txtSearch.setText("");
            cbTrangThai.setSelectedIndex(0);
            reload();
        } else if (o.equals(btnTaoPhieu)) {
            moDialogLapPhieu();
        } else if (o.equals(btnChiTiet)) {
            xemChiTiet();
        } else if (o.equals(btnDuyet)) {
            duyetPhieu();
        } else if (o.equals(btnTuChoi)) {
            tuChoiPhieu();
        } else if (o.equals(btnHoanTien)) {
            hoanTien();
        }
    }

    private void capNhatTrangThaiNut() {
        boolean coChon = table.getSelectedRow() >= 0;
        btnChiTiet.setEnabled(coChon);
        btnDuyet.setEnabled(false);
        btnTuChoi.setEnabled(false);
        btnHoanTien.setEnabled(false);
        if (!coChon) {
            return;
        }
        String trangThai = (String) model.getValueAt(table.getSelectedRow(), 7);
        boolean cho = PhieuTraHang_DAO.CHUO_XAC_NHAN.equals(trangThai);
        boolean duyet = PhieuTraHang_DAO.DA_DUYET.equals(trangThai);
        if (laChuCuaHang && cho) {
            btnDuyet.setEnabled(true);
            btnTuChoi.setEnabled(true);
        }
        if (duyet) {
            btnHoanTien.setEnabled(true);
        }
    }

    private String maPhieuDangChon() {
        int row = table.getSelectedRow();
        return row < 0 ? null : (String) model.getValueAt(row, 0);
    }

    // =====================================================
    // XEM CHI TIẾT
    // =====================================================
    private void xemChiTiet() {
        String maPhieu = maPhieuDangChon();
        if (maPhieu == null) {
            return;
        }
        Object[] info = dao.layPhieu(maPhieu);
        if (info == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        BigDecimal thueSuat = (BigDecimal) info[4];

        StringBuilder sb = new StringBuilder();
        sb.append("Mã phiếu: ").append(info[0]).append("\n")
                .append("Ngày lập: ").append(formatNgay((String) info[1])).append("\n")
                .append("Hóa đơn: ").append(info[2]).append("\n")
                .append("Khách hàng: ").append(info[3]).append("\n")
                .append("Trạng thái: ").append(info[8]).append("\n")
                .append("Tiền dự kiến (net): ").append(dfNet.format(info[5])).append("\n")
                .append("Tiền dự kiến (gồm VAT): ").append(formatGop((BigDecimal) info[5], thueSuat)).append("\n");
        if (info[6] != null) {
            sb.append("Tiền duyệt (gồm VAT): ").append(formatGop((BigDecimal) info[6], thueSuat)).append("\n");
        }
        if (info[7] != null) {
            sb.append("Tiền thực trả (gồm VAT): ").append(formatGop((BigDecimal) info[7], thueSuat)).append("\n");
        }

        ArrayList<Object[]> ds = dao.getChiTietPhieuTra(maPhieu);
        sb.append("\nChi tiết sản phẩm:\n");
        for (Object[] ct : ds) {
            BigDecimal thanhTien = ((BigDecimal) ct[4]).multiply(BigDecimal.valueOf((int) ct[3]));
            sb.append("- ").append(ct[1]).append(" (").append(ct[0]).append(") | ")
                    .append(ct[2]).append(" | SL: ").append(ct[3]).append(" | ĐG: ")
                    .append(dfNet.format(ct[4])).append(" | Thành tiền: ").append(dfNet.format(thanhTien))
                    .append(" | Lý do: ").append(ct[5]).append("\n");
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(560, 360));
        JOptionPane.showMessageDialog(this, sp, "Chi tiết phiếu " + maPhieu, JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================
    // DUYỆT / TỪ CHỐI / HOÀN TIỀN
    // =====================================================
    private void duyetPhieu() {
        String maPhieu = maPhieuDangChon();
        if (maPhieu == null) {
            return;
        }
        Object[] info = dao.layPhieu(maPhieu);
        if (info == null) {
            return;
        }
        BigDecimal thueSuat = (BigDecimal) info[4];
        BigDecimal tongDuKienNet = (BigDecimal) info[5];

        String sGop = JOptionPane.showInputDialog(this,
                "Nhập số tiền DUYỆT (gồm VAT, làm tròn đến đồng).\n"
                        + "Tiền dự kiến (gồm VAT): " + formatGop(tongDuKienNet, thueSuat) + "\n"
                        + "(Để trống = duyệt đúng dự kiến)",
                "Duyệt phiếu " + maPhieu, JOptionPane.QUESTION_MESSAGE);

        BigDecimal netDuyet;
        if (sGop == null || sGop.trim().isEmpty()) {
            netDuyet = tongDuKienNet;
        } else {
            try {
                BigDecimal gop = new BigDecimal(sGop.trim().replace(",", ""));
                netDuyet = gop.divide(BigDecimal.ONE.add(thueSuat), 2, RoundingMode.HALF_UP);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        String lyDoGiam = null;
        if (netDuyet.compareTo(tongDuKienNet) < 0) {
            lyDoGiam = JOptionPane.showInputDialog(this,
                    "Số tiền duyệt thấp hơn dự kiến. Vui lòng ghi rõ lý do giảm:",
                    "Lý do giảm tiền hoàn", JOptionPane.QUESTION_MESSAGE);
            if (lyDoGiam == null || lyDoGiam.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Phải ghi rõ lý do giảm tiền hoàn.", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String nguoiDuyet = layMaNhanVien();
        String loi = dao.duyetPhieuTraHang(maPhieu, netDuyet, lyDoGiam, nguoiDuyet);
        if (loi == null) {
            JOptionPane.showMessageDialog(this, "Đã duyệt phiếu " + maPhieu + ".");
            reload();
        } else {
            JOptionPane.showMessageDialog(this, loi, "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tuChoiPhieu() {
        String maPhieu = maPhieuDangChon();
        if (maPhieu == null) {
            return;
        }
        String lyDo = JOptionPane.showInputDialog(this,
                "Ghi rõ lý do từ chối phiếu " + maPhieu + ":",
                "Từ chối phiếu", JOptionPane.QUESTION_MESSAGE);
        if (lyDo == null || lyDo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phải ghi rõ lý do từ chối.", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nguoiDuyet = layMaNhanVien();
        String loi = dao.tuChoiPhieuTraHang(maPhieu, lyDo, nguoiDuyet);
        if (loi == null) {
            JOptionPane.showMessageDialog(this, "Đã từ chối phiếu " + maPhieu + ".");
            reload();
        } else {
            JOptionPane.showMessageDialog(this, loi, "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hoanTien() {
        String maPhieu = maPhieuDangChon();
        if (maPhieu == null) {
            return;
        }
        Object[] info = dao.layPhieu(maPhieu);
        if (info == null) {
            return;
        }
        BigDecimal thueSuat = (BigDecimal) info[4];
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận đã hoàn tiền " + formatGop((BigDecimal) info[6], thueSuat)
                        + " cho phiếu " + maPhieu + "?\nHàng nguyên vẹn sẽ được cộng vào tồn kho.",
                "Hoàn tiền", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        String loi = dao.hoanTienPhieuTraHang(maPhieu);
        if (loi == null) {
            JOptionPane.showMessageDialog(this, "Đã hoàn tất phiếu " + maPhieu + ".");
            reload();
        } else {
            JOptionPane.showMessageDialog(this, loi, "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String layMaNhanVien() {
        if (UserSession.getInstance().getNhanVien() != null) {
            return UserSession.getInstance().getNhanVien().getMaNV();
        }
        return "NV000000000";
    }

    // =====================================================
    // DIALOG LẬP PHIẾU
    // =====================================================
    private void moDialogLapPhieu() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Lập phiếu trả hàng", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(820, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        // Khối nhập hóa đơn
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.add(taoNhan("Mã hóa đơn gốc:"));
        JTextField txtHD = new JTextField(18);
        txtHD.setFont(new Font("SansSerif", Font.PLAIN, 13));
        top.add(txtHD);
        JButton btnTraCuu = new RoundButton("Tra cứu", MAU_CAM, new Color(60, 40, 0));
        btnTraCuu.setPreferredSize(new Dimension(90, 32));
        top.add(btnTraCuu);
        dialog.add(top, BorderLayout.NORTH);

        // Bảng sản phẩm có thể trả
        String[] cols = {"Sản phẩm", "Đã mua", "Còn trả", "Đơn giá (net)", "Số lượng trả", "Tình trạng", "Lý do trả"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 4; // chỉ sửa số lượng, tình trạng, lý do
            }
        };
        JTable t = new JTable(m);
        t.setRowHeight(30);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        // Combo tình trạng
        JComboBox<String> cbTinhTrang = new JComboBox<>(new String[]{PhieuTraHang_DAO.NGUYEN_VEN, PhieuTraHang_DAO.LOI});
        t.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(cbTinhTrang));
        t.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(new Font("SansSerif", Font.PLAIN, 12));
                return this;
            }
        });
        int[] w = {200, 70, 70, 110, 90, 100, 180};
        for (int i = 0; i < w.length; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }

        JScrollPane sp = new JScrollPane(t);
        dialog.add(sp, BorderLayout.CENTER);

        // Tổng tiền
        JLabel lblTong = new JLabel("Tạm tính (net): 0  |  VAT: 0  |  Tổng (gồm VAT): 0");
        lblTong.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTong.setForeground(MAU_CHU_DAM);
        lblTong.setBorder(new EmptyBorder(6, 4, 6, 4));

        JButton btnLap = new RoundButton("Lập phiếu", new Color(34, 160, 95), Color.WHITE);
        btnLap.setPreferredSize(new Dimension(120, 36));
        JButton btnHuy = new RoundButton("Hủy", new Color(228, 232, 238), MAU_CHU_THUONG);
        btnHuy.setPreferredSize(new Dimension(90, 36));

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.add(lblTong, BorderLayout.CENTER);
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        nut.add(btnLap);
        nut.add(btnHuy);
        bottom.add(nut, BorderLayout.EAST);
        dialog.add(bottom, BorderLayout.SOUTH);

        // final để dùng trong listener
        final BigDecimal[] thueSuatHolder = {new BigDecimal("0.10")};

        Runnable tinhLai = () -> {
            BigDecimal net = BigDecimal.ZERO;
            for (int i = 0; i < m.getRowCount(); i++) {
                Object slObj = m.getValueAt(i, 4);
                int sl = 0;
                try {
                    sl = Integer.parseInt(String.valueOf(slObj).trim());
                } catch (Exception ignored) {
                }
                BigDecimal donGia = (BigDecimal) m.getValueAt(i, 3);
                net = net.add(donGia.multiply(BigDecimal.valueOf(sl)));
            }
            net = net.setScale(2, RoundingMode.HALF_UP);
            BigDecimal vat = net.multiply(thueSuatHolder[0]).setScale(2, RoundingMode.HALF_UP);
            BigDecimal gop = net.add(vat).setScale(0, RoundingMode.HALF_UP);
            lblTong.setText("Tạm tính (net): " + dfNet.format(net)
                    + "  |  VAT: " + dfNet.format(vat)
                    + "  |  Tổng (gồm VAT): " + dfDong.format(gop));
        };
        m.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                tinhLai.run();
            }
        });

        btnTraCuu.addActionListener(ev -> {
            String maHD = txtHD.getText().trim();
            if (maHD.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nhập mã hóa đơn.", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!dao.conHanTra(maHD)) {
                JOptionPane.showMessageDialog(dialog,
                        "Hóa đơn không tồn tại hoặc đã quá hạn 168 giờ.",
                        "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            thueSuatHolder[0] = dao.getThueSuat(maHD);
            m.setRowCount(0);
            ArrayList<Object[]> ds = dao.getSanPhamCoTheTra(maHD);
            boolean coHang = false;
            for (Object[] prod : ds) {
                int conTra = (int) prod[4];
                if (conTra > 0) {
                    coHang = true;
                    m.addRow(new Object[]{
                            prod[1] + " (" + prod[0] + ")",
                            prod[2],
                            conTra,
                            prod[3],
                            0,
                            PhieuTraHang_DAO.NGUYEN_VEN,
                            ""
                    });
                }
            }
            if (!coHang) {
                JOptionPane.showMessageDialog(dialog,
                        "Không có sản phẩm nào còn được phép trả trong hóa đơn này.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            }
            tinhLai.run();
        });

        btnHuy.addActionListener(ev -> dialog.dispose());

        btnLap.addActionListener(ev -> {
            String maHD = txtHD.getText().trim();
            if (maHD.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nhập mã hóa đơn.", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ArrayList<Object[]> dsChiTiet = new ArrayList<>();
            for (int i = 0; i < m.getRowCount(); i++) {
                Object slObj = m.getValueAt(i, 4);
                int sl = 0;
                try {
                    sl = Integer.parseInt(String.valueOf(slObj).trim());
                } catch (Exception ignored) {
                }
                if (sl <= 0) {
                    continue;
                }
                String tenSP = String.valueOf(m.getValueAt(i, 0));
                String maSP = tenSP.substring(tenSP.lastIndexOf('(') + 1, tenSP.lastIndexOf(')'));
                String tinhTrang = String.valueOf(m.getValueAt(i, 5));
                String lyDo = String.valueOf(m.getValueAt(i, 6)).trim();
                if (lyDo.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Vui lòng nhập lý do trả cho sản phẩm: " + tenSP,
                            "Thiếu lý do", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                BigDecimal donGia = (BigDecimal) m.getValueAt(i, 3);
                dsChiTiet.add(new Object[]{maSP, tinhTrang, sl, lyDo, donGia});
            }
            if (dsChiTiet.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Chưa nhập số lượng trả cho sản phẩm nào.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String maPhieu = dao.sinhMaPhieuTra();
            if (maPhieu == null) {
                JOptionPane.showMessageDialog(dialog, "Không sinh được mã phiếu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String nguoiLap = layMaNhanVien();
            String loi = dao.themPhieuTraHang(maPhieu, maHD, nguoiLap, dsChiTiet);
            if (loi == null) {
                JOptionPane.showMessageDialog(dialog, "Đã lập phiếu " + maPhieu + " (Chờ xác nhận).");
                dialog.dispose();
                reload();
            } else {
                JOptionPane.showMessageDialog(dialog, loi, "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    // =====================================================
    // GIAO DIỆN
    // =====================================================
    private JLabel taoNhan(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(MAU_CHU_NHAT);
        return lbl;
    }

    private void taoKieuBang(JTable t, int soCot) {
        t.setRowHeight(40);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(new Color(240, 246, 252));
        t.setSelectionForeground(MAU_CHU_THUONG);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(100, 42));
        t.getTableHeader().setDefaultRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setOpaque(true);
                lbl.setBackground(new Color(240, 244, 250));
                lbl.setForeground(MAU_CHU_THUONG);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });
        int[] width = {120, 140, 110, 150, 150, 150, 150, 130};
        for (int i = 0; i < width.length && i < soCot; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(width[i]);
        }
        DefaultTableCellRenderer tr = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setFont(new Font("SansSerif", Font.PLAIN, 13));
                setForeground(MAU_CHU_THUONG);
                setBackground(isSelected ? new Color(240, 246, 252) : Color.WHITE);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
        for (int i = 0; i < soCot - 1; i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(tr);
        }
        t.getColumnModel().getColumn(soCot - 1).setCellRenderer(new PillRenderer());
    }

    private class RoundPanel extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private final int radius;
        private final Color bg;

        RoundPanel(int radius, Color bg) {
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

    private class RoundTextField extends JTextField {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private final String hint;
        private final boolean coIcon;

        RoundTextField(int columns, String hint, boolean coIcon) {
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
            g2.setColor(MAU_O_NHAP);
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
                g2.setColor(new Color(160, 172, 186));
                g2.drawString(hint, getInsets().left, y);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class RoundButton extends JButton {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private final Color bg;

        RoundButton(String text, Color bg, Color fg) {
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
            if (!isEnabled()) {
                c = new Color(220, 224, 230);
            } else if (getModel().isPressed()) {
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

    private class PillRenderer extends DefaultTableCellRenderer {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		@Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            String text = value == null ? "" : value.toString();
            setFont(new Font("SansSerif", Font.BOLD, 12));
            if (PhieuTraHang_DAO.DA_HOAN_TAT.equals(text)) {
                setBackground(new Color(224, 247, 232));
                setForeground(new Color(30, 140, 75));
            } else if (PhieuTraHang_DAO.DA_DUYET.equals(text)) {
                setBackground(new Color(227, 240, 255));
                setForeground(new Color(29, 108, 219));
            } else if (PhieuTraHang_DAO.DA_TU_CHOI.equals(text)) {
                setBackground(new Color(253, 228, 232));
                setForeground(new Color(200, 40, 55));
            } else {
                setBackground(new Color(255, 240, 214));
                setForeground(new Color(190, 105, 0));
            }
            setBorder(new EmptyBorder(0, 10, 0, 10));
            return this;
        }
    }
}