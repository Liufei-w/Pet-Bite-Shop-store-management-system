package view;

import app.UserSession;
import dao.KhachHang_DAO;
import dao.PetData;
import entity.KhachHang;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class CustomerManagementPanel extends JPanel {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final String MA_KHACH_VANG_LAI = "KH000000000";
    private static final Color MAU_XANH = new Color(21, 128, 61);
    private static final Color MAU_XAM = new Color(100, 116, 139);
    private static final Color MAU_DO = new Color(185, 28, 28);
    private final KhachHang_DAO dao = new KhachHang_DAO();
    private final ArrayList<KhachHang> danhSach = new ArrayList<>();
    private final ArrayList<KhachHang> hienThi = new ArrayList<>();

    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[]{"Tất cả trạng thái", "Hoạt động", "Ngừng hoạt động"});
    private final JComboBox<String> cbSort = new JComboBox<>(
            new String[]{"Mới nhất", "Cũ nhất", "Tên A-Z"});
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã KH", "Họ và tên", "Giới tính", "SĐT", "Địa chỉ", "Trạng thái"}, 0) {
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
    private final JButton btnAdd = taoNut("+ Thêm khách hàng", AppTheme.PRIMARY, AppTheme.SIDEBAR_BG);
    private final JButton btnClear = taoNut("Bỏ lọc", Color.WHITE, AppTheme.SIDEBAR_BG);
    private final JButton btnRefresh = taoNut("Làm mới", Color.WHITE, AppTheme.SIDEBAR_BG);
    private final JButton btnEdit = taoNut("Sửa", new Color(219, 234, 254), new Color(29, 78, 216));
    private final JButton btnStatus = taoNut("Đổi trạng thái", new Color(255, 237, 213), new Color(180, 83, 9));
    private final JButton btnDelete = taoNut("Xóa", new Color(254, 226, 226), MAU_DO);
    private boolean busy, loiTaiDuLieu, daTaiDuLieu;

    public CustomerManagementPanel() {
        setBackground(AppTheme.MAIN_BG);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(taoPanelThongKe(), BorderLayout.NORTH);
        add(taoPanelDanhSach(), BorderLayout.CENTER);
        dangKySuKien();
        apDungPhanQuyen();
        updateButtons();
    }

    private boolean laChuCuaHang() {
        return UserSession.getInstance().laChuCuaHang();
    }

    private void apDungPhanQuyen() {
        boolean chiXem = laChuCuaHang();
        btnAdd.setVisible(!chiXem);
        btnEdit.setVisible(!chiXem);
        btnStatus.setVisible(!chiXem);
        btnDelete.setVisible(!chiXem);
    }

    private JPanel taoPanelThongKe() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 14, 0));
        panel.setOpaque(false);
        panel.add(taoThe("Tổng khách hàng", lblTongKhachHang, AppTheme.SIDEBAR_BG));
        panel.add(taoThe("Đang hoạt động", lblHoatDong, MAU_XANH));
        panel.add(taoThe("Ngừng hoạt động", lblNgungHoatDong, new Color(180, 83, 9)));
        return panel;
    }

    private JPanel taoThe(String tieuDe, JLabel soLuong, Color mau) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)));
        JLabel label = new JLabel(tieuDe);
        label.setFont(AppTheme.FONT_PLAIN);
        label.setForeground(MAU_XAM);
        soLuong.setFont(AppTheme.FONT_TITLE.deriveFont(30f));
        soLuong.setForeground(mau);
        panel.add(label);
        panel.add(soLuong);
        return panel;
    }

    private JPanel taoPanelDanhSach() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        JPanel tren = new JPanel(new BorderLayout(0, 10));
        tren.setOpaque(false);
        JLabel title = new JLabel("Danh sách khách hàng");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.SIDEBAR_BG);
        tren.add(title, BorderLayout.NORTH);
        tren.add(taoThanhCongCu(), BorderLayout.CENTER);
        panel.add(tren, BorderLayout.NORTH);
        panel.add(taoBang(), BorderLayout.CENTER);
        panel.add(taoPanelThaoTac(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel taoThanhCongCu() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);
        JPanel timKiem = new JPanel(new BorderLayout(8, 0));
        timKiem.setOpaque(false);
        JLabel label = new JLabel("Tìm kiếm:");
        label.setLabelFor(txtSearch);
        label.setFont(AppTheme.FONT_PLAIN);
        txtSearch.setFont(AppTheme.FONT_PLAIN);
        txtSearch.setToolTipText("Tìm theo mã, họ tên hoặc số điện thoại");
        txtSearch.setPreferredSize(new Dimension(200, 36));
        timKiem.add(label, BorderLayout.WEST);
        timKiem.add(txtSearch, BorderLayout.CENTER);
        JPanel boLoc = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boLoc.setOpaque(false);
        cbStatus.setFont(AppTheme.FONT_PLAIN);
        cbSort.setFont(AppTheme.FONT_PLAIN);
        cbStatus.setPreferredSize(new Dimension(165, 36));
        cbSort.setPreferredSize(new Dimension(115, 36));
        boLoc.add(cbStatus);
        boLoc.add(cbSort);
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nut.setOpaque(false);
        nut.add(btnClear);
        nut.add(btnRefresh);
        nut.add(btnAdd);
        panel.add(timKiem, BorderLayout.CENTER);
        panel.add(boLoc, BorderLayout.EAST);
        panel.add(nut, BorderLayout.SOUTH);
        return panel;
    }

    private JScrollPane taoBang() {
        table.setFont(AppTheme.FONT_PLAIN);
        table.setRowHeight(38);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(225, 237, 249));
        table.setSelectionForeground(AppTheme.SIDEBAR_BG);
        table.setShowVerticalLines(false);
        table.setGridColor(AppTheme.BORDER);
        table.getTableHeader().setFont(AppTheme.FONT_BOLD);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(237, 242, 247));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        int[] doRong = {120, 180, 80, 120, 240, 150};
        for (int i = 0; i < doRong.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
        }
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable bang, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(bang, value, selected, focus, row, column);
                setFont(AppTheme.FONT_PLAIN);
                setHorizontalAlignment(column == 1 || column == 4 ? LEFT : CENTER);
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    setForeground(AppTheme.SIDEBAR_BG);
                }
                if (column == 5) {
                    setFont(AppTheme.FONT_BOLD);
                    setForeground("Hoạt động".equals(value) ? MAU_XANH : MAU_XAM);
                }
                setToolTipText(value == null ? null : value.toString());
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private JPanel taoPanelThaoTac() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nut.setOpaque(false);
        nut.add(btnEdit);
        nut.add(btnStatus);
        nut.add(btnDelete);
        lblCount.setFont(AppTheme.FONT_PLAIN);
        panel.add(lblCount, BorderLayout.WEST);
        panel.add(nut, BorderLayout.EAST);
        return panel;
    }

    private JButton taoNut(String ten, Color nen, Color chu) {
        JButton nut = new JButton(ten);
        nut.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        nut.setFont(AppTheme.FONT_BOLD);
        nut.setBackground(nen);
        nut.setForeground(chu);
        nut.setOpaque(true);
        nut.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        nut.setPreferredSize(new Dimension(nut.getPreferredSize().width, 36));
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return nut;
    }

    private void dangKySuKien() {
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        cbStatus.addActionListener(e -> filter());
        cbSort.addActionListener(e -> filter());
        btnClear.addActionListener(e -> boLoc());
        btnRefresh.addActionListener(e -> reload());
        btnAdd.addActionListener(e -> edit(null));
        btnEdit.addActionListener(e -> {
            KhachHang kh = selected();
            if (editable(kh)) edit(kh);
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)
                        && table.rowAtPoint(e.getPoint()) >= 0) {
                    if (!laChuCuaHang() && btnEdit.isEnabled()) {
                        btnEdit.doClick();
                    }
                }
            }
        });
        btnStatus.addActionListener(e -> changeStatus());
        btnDelete.addActionListener(e -> delete());
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) { reload(); }
        });
    }

    private void boLoc() {
        txtSearch.setText("");
        cbStatus.setSelectedIndex(0);
        cbSort.setSelectedIndex(0);
        txtSearch.requestFocusInWindow();
    }

    // Tải dữ liệu
    public void reload() {
        if (busy) return;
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
                    ArrayList<KhachHang> moi = get();
                    if (moi == null) throw new IllegalStateException("Không nhận được dữ liệu.");
                    danhSach.clear();
                    danhSach.addAll(moi);
                    daTaiDuLieu = true;
                    loiTaiDuLieu = false;
                    capNhatThongKe();
                    filter();
                } catch (Exception ex) {
                    loiTaiDuLieu = true;
                    baoLoi("Không tải được danh sách khách hàng. Vui lòng nhấn Làm mới.");
                    ex.printStackTrace();
                } finally {
                    busy = false;
                    capNhatThongBao();
                    updateButtons();
                }
            }
        }.execute();
    }

    private void capNhatThongKe() {
        int hoatDong = 0;
        for (KhachHang kh : danhSach) {
            if (kh.isTrangThai()) hoatDong++;
        }
        lblTongKhachHang.setText(String.valueOf(danhSach.size()));
        lblHoatDong.setText(String.valueOf(hoatDong));
        lblNgungHoatDong.setText(String.valueOf(danhSach.size() - hoatDong));
    }

    private void capNhatThongBao() {
        lblCount.setForeground(loiTaiDuLieu && !busy ? MAU_DO : MAU_XAM);
        if (busy) lblCount.setText("Đang tải dữ liệu...");
        else if (loiTaiDuLieu) lblCount.setText(daTaiDuLieu ? "Dữ liệu cũ - hãy làm mới." : "Không tải được dữ liệu.");
        else if (!daTaiDuLieu) lblCount.setText("Chưa tải dữ liệu");
        else if (danhSach.isEmpty()) lblCount.setText("Chưa có khách hàng.");
        else if (hienThi.isEmpty()) lblCount.setText("Không tìm thấy khách hàng.");
        else lblCount.setText("Hiển thị " + hienThi.size() + " / " + danhSach.size() + " khách hàng");
    }

    private String layChuoi(String chuoi) {
        return chuoi == null ? "" : chuoi.trim();
    }

    private String chuanHoaChuoi(String chuoi) {
        String s = layChuoi(chuoi).toLowerCase(Locale.ROOT);
        s = Normalizer.normalize(s, Normalizer.Form.NFD);
        return s.replaceAll("\\p{M}+", "").replace('đ', 'd');
    }

    private void filter() {
        String tuKhoa = chuanHoaChuoi(txtSearch.getText());
        int trangThai = cbStatus.getSelectedIndex();
        hienThi.clear();
        for (KhachHang kh : danhSach) {
            if (trangThai == 1 && !kh.isTrangThai()) continue;
            if (trangThai == 2 && kh.isTrangThai()) continue;
            if (chuanHoaChuoi(kh.getMaKH()).contains(tuKhoa)
                    || chuanHoaChuoi(kh.getHoTen()).contains(tuKhoa)
                    || chuanHoaChuoi(kh.getSoDienThoai()).contains(tuKhoa)) {
                hienThi.add(kh);
            }
        }
        Comparator<KhachHang> theoMa = Comparator.comparing(KhachHang::getMaKH);
        if (cbSort.getSelectedIndex() == 1) {
            hienThi.sort(theoMa);
        } else if (cbSort.getSelectedIndex() == 2) {
            Collator collator = Collator.getInstance(Locale.forLanguageTag("vi-VN"));
            hienThi.sort(Comparator.comparing((KhachHang kh) -> layChuoi(kh.getHoTen()), collator).thenComparing(theoMa));
        } else {
            hienThi.sort(theoMa.reversed());
        }
        table.clearSelection();
        model.setRowCount(0);
        for (KhachHang kh : hienThi) {
            model.addRow(new Object[]{kh.getMaKH(), kh.getHoTen(), kh.getGioiTinh(),
                    kh.getSoDienThoai(), kh.getDiaChi(), kh.isTrangThai() ? "Hoạt động" : "Ngừng hoạt động"});
        }
        capNhatThongBao();
        updateButtons();
    }

    private KhachHang selected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        row = table.convertRowIndexToModel(row);
        if (row >= hienThi.size()) return null;
        return hienThi.get(row);
    }

    private boolean editable(KhachHang kh) {
        return kh != null && !MA_KHACH_VANG_LAI.equals(kh.getMaKH());
    }

    private boolean coTheCapNhat() {
        return !busy && !loiTaiDuLieu && daTaiDuLieu;
    }

    private void updateButtons() {
        boolean choPhep = !laChuCuaHang() && coTheCapNhat() && editable(selected());
        btnAdd.setEnabled(!laChuCuaHang() && coTheCapNhat());
        btnRefresh.setEnabled(!busy);
        btnClear.setEnabled(!busy);
        btnEdit.setEnabled(choPhep);
        btnStatus.setEnabled(choPhep);
        btnDelete.setEnabled(choPhep);
    }

    // Thêm và sửa khách hàng
    private void edit(KhachHang cu) {
        if (laChuCuaHang() || !coTheCapNhat() || (cu != null && !editable(cu))) return;
        boolean themMoi = cu == null;
        JTextField ma = new JTextField(themMoi ? "Tự động khi lưu" : cu.getMaKH());
        ma.setEditable(false);
        JTextField ten = new JTextField(themMoi ? "" : layChuoi(cu.getHoTen()));
        JTextField sdt = new JTextField(themMoi ? "" : layChuoi(cu.getSoDienThoai()));
        JTextArea diaChi = new JTextArea(themMoi ? "" : layChuoi(cu.getDiaChi()), 3, 25);
        diaChi.setLineWrap(true);
        diaChi.setWrapStyleWord(true);
        JComboBox<String> gioiTinh = new JComboBox<>(new String[]{"", "Nam", "Nữ", "Khác"});
        if (!themMoi) {
            String gt = layChuoi(cu.getGioiTinh());
            boolean daCo = false;
            for (int i = 0; i < gioiTinh.getItemCount(); i++) {
                if (gt.equals(gioiTinh.getItemAt(i))) daCo = true;
            }
            if (!daCo) gioiTinh.addItem(gt);
            gioiTinh.setSelectedItem(gt);
        }
        JPanel form = new JPanel(new BorderLayout(0, 8));
        JPanel nhap = new JPanel(new GridLayout(0, 1, 0, 5));
        nhap.setPreferredSize(new Dimension(360, 250));
        nhap.add(new JLabel("Mã khách hàng"));
        nhap.add(ma);
        nhap.add(new JLabel("Họ và tên *"));
        nhap.add(ten);
        nhap.add(new JLabel("Số điện thoại *"));
        nhap.add(sdt);
        nhap.add(new JLabel("Giới tính"));
        nhap.add(gioiTinh);
        nhap.add(new JLabel("Địa chỉ"));
        form.add(nhap, BorderLayout.NORTH);
        form.add(new JScrollPane(diaChi), BorderLayout.CENTER);
        form.add(new JLabel("(*) Thông tin bắt buộc"), BorderLayout.SOUTH);
        String tieuDe = themMoi ? "Thêm khách hàng" : "Sửa khách hàng";
        Object[] nut = {themMoi ? "Lưu khách hàng" : "Lưu thay đổi", "Hủy"};
        while (true) {
            int chon = JOptionPane.showOptionDialog(this, form, tieuDe, JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, nut, nut[0]);
            if (chon != 0 || !coTheCapNhat()) return;
            String hoTen = layChuoi(ten.getText());
            String soDT = layChuoi(sdt.getText());
            String gt = layChuoi((String) gioiTinh.getSelectedItem());
            String dc = layChuoi(diaChi.getText());
            if (!kiemTraDuLieu(hoTen, soDT, gt, dc)) continue;
            try {
                hoTen = PetData.text(hoTen, 50, true);
                gt = PetData.text(gt, 10, false);
                dc = PetData.text(dc, 200, false);
                KhachHang khTrung = dao.getKhachHangTheoSDT(soDT);
                if (khTrung != null && (themMoi || !khTrung.getMaKH().equals(cu.getMaKH()))) {
                    JOptionPane.showMessageDialog(this, "Số điện thoại đã được sử dụng.",
                            "Thông báo", JOptionPane.WARNING_MESSAGE);
                    continue;
                }
                if (themMoi) {
                    dao.themKhachHang(hoTen, soDT, gt, dc);
                } else {
                    if (!coThayDoi(cu, hoTen, soDT, gt, dc)) {
                        JOptionPane.showMessageDialog(this, "Thông tin khách hàng chưa có thay đổi.");
                        continue;
                    }
                    KhachHang moi = new KhachHang(cu.getMaKH(), hoTen, soDT, gt, dc, cu.isTrangThai());
                    if (!dao.capNhatKhachHang(moi)) throw new IllegalStateException("Không tìm thấy khách hàng.");
                }
                JOptionPane.showMessageDialog(this, themMoi ? "Thêm khách hàng thành công." : "Cập nhật khách hàng thành công.");
                reload();
                return;
            } catch (RuntimeException ex) {
                error(ex);
            }
        }
    }

    private boolean kiemTraDuLieu(String ten, String sdt, String gt, String dc) {
        String loi = null;
        if (ten.isEmpty()) loi = "Họ tên không được để trống.";
        else if (ten.length() > 50) loi = "Họ tên không được vượt quá 50 ký tự.";
        else if (sdt.isEmpty()) loi = "Số điện thoại không được để trống.";
        else if (!sdt.matches("0[35789]\\d{8}")) loi = "Số điện thoại phải gồm 10 số, bắt đầu 03, 05, 07, 08 hoặc 09.";
        else if (gt.length() > 10) loi = "Giới tính không được vượt quá 10 ký tự.";
        else if (dc.length() > 200) loi = "Địa chỉ không được vượt quá 200 ký tự.";
        if (loi != null) {
            JOptionPane.showMessageDialog(this, loi, "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean coThayDoi(KhachHang cu, String ten, String sdt, String gt, String dc) {
        return !layChuoi(cu.getHoTen()).equals(layChuoi(ten))
                || !layChuoi(cu.getSoDienThoai()).equals(layChuoi(sdt))
                || !layChuoi(cu.getGioiTinh()).equals(layChuoi(gt))
                || !layChuoi(cu.getDiaChi()).equals(layChuoi(dc));
    }

    private void changeStatus() {
        if (laChuCuaHang()) return;
        KhachHang kh = selected();
        if (!coTheCapNhat() || !editable(kh)) return;
        boolean trangThaiMoi = !kh.isTrangThai();
        String hanhDong = trangThaiMoi ? "Kích hoạt lại" : "Ngừng hoạt động";
        String thongBao = hanhDong + " khách hàng " + kh.getHoTen() + " (" + kh.getMaKH() + ")?";
        Object[] nut = {hanhDong, "Hủy"};
        int chon = JOptionPane.showOptionDialog(this, thongBao, "Xác nhận đổi trạng thái",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, nut, nut[1]);
        if (chon != 0) return;
        if (!coTheCapNhat()) return;
        try {
            KhachHang moi = new KhachHang(kh);
            moi.setTrangThai(trangThaiMoi);
            if (!dao.capNhatKhachHang(moi)) throw new IllegalStateException("Không tìm thấy khách hàng.");
            JOptionPane.showMessageDialog(this, hanhDong + " khách hàng thành công.");
            reload();
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void delete() {
        if (laChuCuaHang()) return;
        KhachHang kh = selected();
        if (!coTheCapNhat() || !editable(kh)) return;
        String thongBao = "Bạn có chắc chắn muốn xóa khách hàng này?\n\n"
                + "Mã khách hàng: " + kh.getMaKH() + "\n"
                + "Họ và tên: " + layChuoi(kh.getHoTen()) + "\n"
                + "Số điện thoại: " + layChuoi(kh.getSoDienThoai()) + "\n\n"
                + "Dữ liệu đã xóa không thể khôi phục bằng chương trình.\n"
                + "Chỉ xóa được khách hàng chưa có dữ liệu liên kết.";
        Object[] nut = {"Xóa khách hàng", "Hủy"};
        int chon = JOptionPane.showOptionDialog(this, thongBao, "Xác nhận xóa khách hàng",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, nut, nut[1]);
        if (chon != 0 || !coTheCapNhat()) return;
        try {
            if (!dao.deleteKhachHang(kh.getMaKH())) throw new IllegalStateException("Không xóa được khách hàng. Vui lòng kiểm tra lại dữ liệu.");
            JOptionPane.showMessageDialog(this, "Xóa khách hàng thành công.");
            reload();
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void baoLoi(String thongBao) {
        JOptionPane.showMessageDialog(this, thongBao, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private void error(Throwable ex) {
        String thongBao = layChuoi(ex.getMessage());
        baoLoi(thongBao.isEmpty() ? "Có lỗi xảy ra. Vui lòng thử lại." : thongBao);
    }
}
