package view;

import dao.NhanVien_DAO;
import dao.TaiKhoan_DAO;
import entity.NhanVien;
import entity.TaiKhoan;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.prefs.Preferences;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import org.jdatepicker.impl.JDatePickerImpl;

/**
 * Màn hình Quản lý nhân viên và Quản lý tài khoản nhân viên.
 */
public class EmployeeManagementPanel extends JPanel {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final Preferences EMAIL_PREFS = Preferences.userNodeForPackage(EmployeeManagementPanel.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Color mauNenChinh = new Color(244, 246, 249);
    private final Color mauCamChinh = new Color(244, 163, 44);
    private final Color mauChuTieuDe = new Color(28, 56, 76);
    private final Color mauChuPhu = new Color(127, 144, 158);
    private final Color mauVien = new Color(227, 232, 238);
    private final Color mauNenHeaderBang = new Color(247, 250, 253);
    private final Color mauXanhText = new Color(46, 175, 100);
    private final Color mauXanhBg = new Color(234, 247, 238);
    private final Color mauDoText = new Color(229, 107, 111);
    private final Color mauDoBg = new Color(253, 235, 236);
    private final Color mauNutSuaBg = new Color(255, 244, 223);
    private final Color mauNutSuaText = new Color(167, 100, 0);

    private final Font fontTieuDe = new Font("Segoe UI", Font.BOLD, 18);
    private final Font fontPhu = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontDam = new Font("Segoe UI", Font.BOLD, 13);
    private final Font fontBadge = new Font("Segoe UI", Font.BOLD, 12);

    private final List<NhanVien> danhSachNV = new ArrayList<>();
    private final List<TaiKhoan> danhSachTK = new ArrayList<>();
    private final Map<String, String> emailByMaNV = new HashMap<>();
    private final NhanVien_DAO nhanVienDAO = new NhanVien_DAO();
    private final TaiKhoan_DAO taiKhoanDAO = new TaiKhoan_DAO();

    private JTextField txtTimKiem;
    private JComboBox<String> cbChucVu;
    private JComboBox<String> cbTrangThai;
    private JButton btnThemNhanVien;

    private JTable tableNhanVien;
    private DefaultTableModel modelNhanVien;

    private JLabel lblThongKeNV;

    public EmployeeManagementPanel() {
        khoiTaoDuLieu();
        khoiTaoGiaoDien();
        napDuLieuBangNhanVien();
    }

    private void khoiTaoDuLieu() {
        danhSachNV.clear();
        danhSachTK.clear();
        emailByMaNV.clear();

        List<NhanVien> listNvDB = nhanVienDAO.getAllNhanVien();
        List<TaiKhoan> listTkDB = taiKhoanDAO.getAllTaiKhoan();

        if (listNvDB != null) {
            for (NhanVien nv : listNvDB) {
                danhSachNV.add(nv);
                String emailDefault = boDauTiengViet(nv.getHoTen()).replaceAll("\\s+", "") + "@gmail.com";
                emailByMaNV.put(nv.getMaNV(), EMAIL_PREFS.get("email_" + nv.getMaNV(), emailDefault));
            }
        }
        if (listTkDB != null) {
            danhSachTK.addAll(listTkDB);
        }
    }

    private void khoiTaoGiaoDien() {
        setBackground(mauNenChinh);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(16, 20, 20, 20));

        JPanel theTrangChinh = new JPanel(new BorderLayout());
        theTrangChinh.setBackground(Color.WHITE);
        theTrangChinh.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(mauVien, 1, true),
                new EmptyBorder(16, 20, 16, 20)));

        // ===== 1. KHỐI TRÊN: TIÊU ĐỀ & BỘ LỌC =====
        JPanel panelTren = new JPanel();
        panelTren.setLayout(new BoxLayout(panelTren, BoxLayout.Y_AXIS));
        panelTren.setOpaque(false);

        JPanel panelTieuDe = new JPanel(new BorderLayout());
        panelTieuDe.setOpaque(false);
        JLabel lblTitle = new JLabel("Danh sách nhân viên");
        lblTitle.setFont(fontTieuDe);
        lblTitle.setForeground(mauChuTieuDe);
        panelTieuDe.add(lblTitle, BorderLayout.WEST);

        panelTren.add(panelTieuDe);
        panelTren.add(Box.createVerticalStrut(14));

        JPanel panelToolbar = new JPanel(new BorderLayout());
        panelToolbar.setOpaque(false);

        JPanel panelBoLocTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelBoLocTrai.setOpaque(false);

        txtTimKiem = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()
                        && !(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner() == this)) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(156, 163, 175));
                    g2.setFont(fontPhu);
                    g2.drawString("Tìm theo mã, tên hoặc SĐT", getInsets().left + 5, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        txtTimKiem.setPreferredSize(new Dimension(280, 38));
        txtTimKiem.setFont(fontPhu);
        txtTimKiem.setForeground(mauChuTieuDe);
        txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(mauVien, 1, true),
                new EmptyBorder(0, 10, 0, 10)));

        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                napDuLieuBangNhanVien();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                napDuLieuBangNhanVien();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                napDuLieuBangNhanVien();
            }
        });

        ActionListener filterAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                napDuLieuBangNhanVien();
            }
        };

        cbChucVu = taoComboLoc(new String[] { "Chức vụ: Tất cả", "Chăm sóc", "Thu ngân" }, filterAction);
        cbTrangThai = taoComboLoc(new String[] { "Trạng thái: Tất cả", "Hoạt động", "Bị khóa" }, filterAction);

        panelBoLocTrai.add(txtTimKiem);
        panelBoLocTrai.add(cbChucVu);
        panelBoLocTrai.add(cbTrangThai);

        btnThemNhanVien = new JButton("+ Thêm nhân viên");
        btnThemNhanVien.setPreferredSize(new Dimension(160, 38));
        btnThemNhanVien.setFont(fontDam);
        btnThemNhanVien.setBackground(mauCamChinh);
        btnThemNhanVien.setForeground(Color.WHITE);
        btnThemNhanVien.setFocusPainted(false);
        btnThemNhanVien.setBorderPainted(false);
        btnThemNhanVien.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThemNhanVien.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moHopThoaiThemNhanVien();
            }
        });

        panelToolbar.add(panelBoLocTrai, BorderLayout.WEST);
        panelToolbar.add(btnThemNhanVien, BorderLayout.EAST);

        panelTren.add(panelToolbar);
        panelTren.add(Box.createVerticalStrut(12));
        theTrangChinh.add(panelTren, BorderLayout.NORTH);

        // ===== 2. KHỐI GIỮA: BẢNG NHÂN VIÊN =====
        modelNhanVien = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tableNhanVien = new JTable(modelNhanVien);
        cauHinhTable(tableNhanVien);

        tableNhanVien.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tableNhanVien.rowAtPoint(e.getPoint());
                int col = tableNhanVien.columnAtPoint(e.getPoint());
                if (row >= 0 && col == tableNhanVien.getColumnCount() - 1) {
                    String maNV = (String) tableNhanVien.getValueAt(row, 0);
                    NhanVien nv = timNhanVien(maNV);
                    if (nv != null) {
                        Rectangle cellRect = tableNhanVien.getCellRect(row, col, false);
                        if (e.getX() - cellRect.x < cellRect.width / 2) {
                            moTaiKhoanNhanVien(nv);
                        } else {
                            moHopThoaiSuaNhanVien(nv);
                        }
                    }
                }
            }
        });

        JScrollPane scrollNhanVien = new JScrollPane(tableNhanVien);
        scrollNhanVien.getViewport().setBackground(Color.WHITE);
        scrollNhanVien.setBorder(new LineBorder(mauVien, 1));
        theTrangChinh.add(scrollNhanVien, BorderLayout.CENTER);

        // ===== 3. KHỐI ĐÁY: THỐNG KÊ =====
        JPanel panelDay = new JPanel(new BorderLayout());
        panelDay.setOpaque(false);
        panelDay.setBorder(new EmptyBorder(10, 0, 0, 0));
        lblThongKeNV = new JLabel();
        lblThongKeNV.setFont(fontPhu);
        lblThongKeNV.setForeground(mauChuPhu);
        panelDay.add(lblThongKeNV, BorderLayout.WEST);
        theTrangChinh.add(panelDay, BorderLayout.SOUTH);

        add(theTrangChinh, BorderLayout.CENTER);
    }

    private JComboBox<String> taoComboLoc(String[] items, ActionListener listener) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setPreferredSize(new Dimension(140, 38));
        cb.setFont(fontPhu);
        cb.setBackground(new Color(248, 251, 253));
        cb.setFocusable(false);
        cb.addActionListener(listener);
        return cb;
    }

    private void cauHinhTable(JTable table) {
        table.setRowHeight(46);
        table.setFont(fontPhu);
        table.setShowGrid(true);
        table.setGridColor(new Color(238, 242, 246));
        table.setSelectionBackground(new Color(242, 247, 252));
        table.setSelectionForeground(mauChuTieuDe);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 40));
        header.setFont(fontDam);
        header.setBackground(mauNenHeaderBang);
        header.setForeground(new Color(76, 100, 116));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, mauVien));
    }

    private void napDuLieuBangNhanVien() {
        String rawKey = txtTimKiem != null ? txtTimKiem.getText().trim() : "";
        String keyword = boDauTiengViet(rawKey);
        String locChucVu = cbChucVu != null ? (String) cbChucVu.getSelectedItem() : "Chức vụ: Tất cả";
        String locTrangThai = cbTrangThai != null ? (String) cbTrangThai.getSelectedItem() : "Trạng thái: Tất cả";

        String[] cotNV = new String[] { "Mã NV", "Họ và tên", "Giới tính", "Ngày sinh", "SĐT", "Email", "Chức vụ",
                "Tên đăng nhập", "Trạng thái", "Thao tác" };
        modelNhanVien.setDataVector(null, cotNV);

        int count = 0;
        for (NhanVien nv : danhSachNV) {
            String maNV = nv.getMaNV();
            String hoTen = nv.getHoTen();
            String ngaySinhStr = nv.getNgaySinh() != null ? nv.getNgaySinh().format(DATE_FMT) : "01/01/2000";
            String sdtRaw = nv.getSoDienThoai();
            String emailRaw = emailByMaNV.getOrDefault(maNV, "");
            String chucVu = nv.getVaiTro();
            TaiKhoan tk = timTaiKhoanTheoMaNV(maNV);
            String tenDangNhap = (tk != null && tk.getTenDangNhap() != null) ? tk.getTenDangNhap() : "";
            String trangThaiStr = nv.isTrangThai() ? "Hoạt động" : "Bị khóa";

            if (!keyword.isEmpty()) {
                String sdt = sdtRaw != null ? sdtRaw : "";
                boolean match = boDauTiengViet(maNV).contains(keyword)
                        || boDauTiengViet(hoTen).contains(keyword)
                        || boDauTiengViet(tenDangNhap).contains(keyword)
                        || sdt.contains(keyword);
                if (!match) {
                    continue;
                }
            }

            if (locChucVu != null && !locChucVu.equals("Chức vụ: Tất cả") && !chucVu.equalsIgnoreCase(locChucVu)) {
                continue;
            }
            if (locTrangThai != null && !locTrangThai.equals("Trạng thái: Tất cả")
                    && !trangThaiStr.equalsIgnoreCase(locTrangThai)) {
                continue;
            }

            modelNhanVien.addRow(new Object[] {
                    maNV, hoTen, nv.getGioiTinh(), ngaySinhStr, sdtRaw, emailRaw,
                    chucVu, tenDangNhap, trangThaiStr, "Tài khoản   Hồ sơ"
            });
            count++;
        }

        if (lblThongKeNV != null) {
            lblThongKeNV.setText(count == 0 ? "Hiển thị 0 nhân viên" : "Hiển thị 1–" + count);
        }
        datRendererBangNhanVien();
    }

    private void moTaiKhoanNhanVien(NhanVien nv) {
        List<TaiKhoan> listTkDB = taiKhoanDAO.getAllTaiKhoan();
        if (listTkDB != null && !listTkDB.isEmpty()) {
            danhSachTK.clear();
            danhSachTK.addAll(listTkDB);
        }
        TaiKhoan tk = timTaiKhoanTheoMaNV(nv.getMaNV());
        if (tk == null) {
            JOptionPane.showMessageDialog(this, "Nhân viên này hiện chưa có tài khoản hệ thống!", "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        moHopThoaiSuaTaiKhoan(tk);
    }

    private void datRendererBangNhanVien() {
        DefaultTableCellRenderer canTrai = new DefaultTableCellRenderer();
        canTrai.setBorder(new EmptyBorder(0, 10, 0, 10));

        DefaultTableCellRenderer canGiua = new DefaultTableCellRenderer();
        canGiua.setHorizontalAlignment(SwingConstants.CENTER);

        int colCount = tableNhanVien.getColumnCount();
        for (int i = 0; i < colCount; i++) {
            tableNhanVien.getColumnModel().getColumn(i)
                    .setCellRenderer((i == 2 || i == 3 || i == 6) ? canGiua : canTrai);
        }

        // Giảm chiều ngang Giới tính, Ngày sinh, SĐT để có thêm không gian cho Tên đăng
        // nhập
        tableNhanVien.getColumnModel().getColumn(2).setPreferredWidth(68);
        tableNhanVien.getColumnModel().getColumn(3).setPreferredWidth(88);
        tableNhanVien.getColumnModel().getColumn(4).setPreferredWidth(96);
        tableNhanVien.getColumnModel().getColumn(7).setPreferredWidth(110);

        tableNhanVien.getColumnModel().getColumn(8).setCellRenderer(new BadgeTrangThaiRenderer());
        tableNhanVien.getColumnModel().getColumn(9).setCellRenderer(new ThaoTacNhanVienRenderer());
        tableNhanVien.getColumnModel().getColumn(9).setPreferredWidth(145);
    }

    public static String boDauTiengViet(String str) {
        if (str == null) {
            return "";
        }
        String nfd = Normalizer.normalize(str, Normalizer.Form.NFD);
        return Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(nfd).replaceAll("")
                .replace('đ', 'd').replace('Đ', 'D').toLowerCase();
    }

    static LocalDate validateThongTinNhanVien(Component parent, JTextField txtHoTen, JTextField txtEmail,
            JDatePickerImpl datePicker, String sdt, String gioiTinh, String chucVu) {
        String hoTen = txtHoTen.getText().trim();
        String email = txtEmail.getText().trim();
        String ngaySinh = datePicker.getJFormattedTextField().getText().trim();
        if ("DD/MM/YYYY".equalsIgnoreCase(ngaySinh)) {
            ngaySinh = "";
        }
        if (ngaySinh.isEmpty() && datePicker.getModel().getValue() instanceof Date) {
            ngaySinh = new SimpleDateFormat("dd/MM/yyyy").format((Date) datePicker.getModel().getValue());
        }

        if (hoTen.isEmpty() || sdt.isEmpty() || email.isEmpty() || ngaySinh.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "Vui lòng nhập đầy đủ thông tin: Họ tên, Ngày sinh, Số điện thoại và Email!", "Lỗi nhập liệu",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!hoTen.matches("^[\\p{L}]{2,}(\\s+[\\p{L}]{2,})*$")) {
            JOptionPane.showMessageDialog(parent,
                    "Họ và tên không hợp lệ! Phải có ít nhất 1 từ, mỗi từ từ 2 chữ cái trở lên.", "Lỗi họ và tên",
                    JOptionPane.ERROR_MESSAGE);
            txtHoTen.requestFocusInWindow();
            return null;
        }
        if (!email.matches("^[A-Za-z0-9]+([._+-][A-Za-z0-9]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(parent, "Địa chỉ email không đúng định dạng (ví dụ: ten@gmail.com)!",
                    "Lỗi email", JOptionPane.ERROR_MESSAGE);
            txtEmail.requestFocusInWindow();
            return null;
        }
        if (gioiTinh == null || gioiTinh.equals("Chọn giới tính")) {
            JOptionPane.showMessageDialog(parent, "Vui lòng chọn giới tính!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (chucVu == null || chucVu.equals("Chọn chức vụ")) {
            JOptionPane.showMessageDialog(parent, "Vui lòng chọn chức vụ cho nhân viên!", "Lỗi nhập liệu",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }

        LocalDate dob = parseNgaySinh(ngaySinh);
        if (dob == null) {
            JOptionPane.showMessageDialog(parent,
                    "Định dạng ngày sinh không hợp lệ! Vui lòng nhập theo định dạng dd/mm/yyyy (ví dụ: 15/05/2000).",
                    "Lỗi ngày sinh", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (dob.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(parent, "Ngày sinh không được lớn hơn ngày hiện tại!", "Lỗi ngày sinh",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        int tuoi = Period.between(dob, LocalDate.now()).getYears();
        if (tuoi < 18) {
            JOptionPane.showMessageDialog(parent, "Nhân viên phải từ đủ 18 tuổi trở lên (Hiện tại: " + tuoi + " tuổi)!",
                    "Quy định tuổi", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!sdt.matches("^0[35789][0-9]{8}$")) {
            JOptionPane.showMessageDialog(parent, "Số điện thoại gồm 10 chữ số, bắt đầu bằng 03, 05, 07, 08 hoặc 09!",
                    "Lỗi số điện thoại", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return dob;
    }

    private static LocalDate parseNgaySinh(String dobStr) {
        if (!dobStr.matches("^\\d{1,2}[/-]\\d{1,2}[/-]\\d{4}$")) {
            return null;
        }
        String[] parts = dobStr.split("[/-]");
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);
        if (year < 1900 || month < 1 || month > 12) {
            return null;
        }
        int maxDay = YearMonth.of(year, month).lengthOfMonth();
        if (day < 1 || day > maxDay) {
            return null;
        }
        return LocalDate.of(year, month, day);
    }

    private JDialog taoDialog(String title, int width, int height) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setSize(width, height);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        return dialog;
    }

    private Runnable dongDialog(final JDialog dialog) {
        return new Runnable() {
            @Override
            public void run() {
                dialog.dispose();
            }
        };
    }

    private void moHopThoaiThemNhanVien() {
        final JDialog dialog = taoDialog("Thêm nhân viên", 860, 680);
        EmployeeAddPanel addPanel = new EmployeeAddPanel(
                new EmployeeAddPanel.OnSaveListener() {
                    @Override
                    public void onSaveSuccess(NhanVien nvMoi, TaiKhoan tkMoi, String email) {
                        if (email != null && !email.trim().isEmpty()) {
                            EMAIL_PREFS.put("email_" + nvMoi.getMaNV(), email.trim());
                            emailByMaNV.put(nvMoi.getMaNV(), email.trim());
                        }
                        boolean okNV = nhanVienDAO.themNhanVien(nvMoi);
                        tkMoi.setMaTaiKhoan(taiKhoanDAO.generateNextMaTK());
                        taiKhoanDAO.themTaiKhoan(tkMoi);

                        if (!okNV) {
                            JOptionPane.showMessageDialog(dialog,
                                    "CẢNH BÁO: Không thể ghi dữ liệu vào SQL Server!\n"
                                            + "Vui lòng kiểm tra kết nối Database hoặc số điện thoại bị trùng!",
                                    "Lỗi Database", JOptionPane.WARNING_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Thêm nhân viên thành công!\nTài khoản: "
                                    + tkMoi.getTenDangNhap());
                        }

                        danhSachNV.add(nvMoi);
                        danhSachTK.add(tkMoi);
                        dialog.dispose();
                        napDuLieuBangNhanVien();
                    }
                },
                dongDialog(dialog));

        addPanel.setMaNhanVienTuDong(nhanVienDAO.generateNextMaNV());
        dialog.add(addPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void moHopThoaiSuaNhanVien(NhanVien nv) {
        final JDialog dialog = taoDialog("Cập nhật nhân viên", 860, 640);
        EmployeeUpdatePanel panel = new EmployeeUpdatePanel(
                nv,
                emailByMaNV.getOrDefault(nv.getMaNV(), ""),
                new EmployeeUpdatePanel.OnUpdateListener() {
                    @Override
                    public void onUpdateSuccess(NhanVien updatedNv, String email) {
                        if (email != null && !email.trim().isEmpty()) {
                            EMAIL_PREFS.put("email_" + updatedNv.getMaNV(), email.trim());
                            emailByMaNV.put(updatedNv.getMaNV(), email.trim());
                        }
                        nhanVienDAO.capNhatNhanVien(updatedNv);

                        for (TaiKhoan tk : danhSachTK) {
                            if (tk.getNhanVien() != null
                                    && tk.getNhanVien().getMaNV().equalsIgnoreCase(updatedNv.getMaNV())) {
                                tk.setNhanVien(updatedNv);
                                break;
                            }
                        }

                        JOptionPane.showMessageDialog(dialog, "Cập nhật nhân viên thành công!");
                        dialog.dispose();
                        napDuLieuBangNhanVien();
                    }
                },
                dongDialog(dialog));

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void moHopThoaiSuaTaiKhoan(TaiKhoan tk) {
        final JDialog dialog = taoDialog("Cập nhật tài khoản", 860, 560);
        final String maNVTaiKhoan = tk.getNhanVien() != null ? tk.getNhanVien().getMaNV() : "";
        AccountUpdatePanel panel = new AccountUpdatePanel(
                tk,
                new AccountUpdatePanel.OnUpdateListener() {
                    @Override
                    public void onUpdateSuccess(TaiKhoan updatedTk) {
                        String maNV = updatedTk.getNhanVien() != null ? updatedTk.getNhanVien().getMaNV() : "";
                        boolean tt = updatedTk.isTrangThai();
                        boolean ok = taiKhoanDAO.capNhatTaiKhoan(maNV, updatedTk.getTenDangNhap(),
                                updatedTk.getMatKhau(), tt);
                        if (ok) {
                            nhanVienDAO.capNhatTrangThai(maNV, tt);
                            JOptionPane.showMessageDialog(dialog, "Cập nhật tài khoản thành công!");
                        } else {
                            JOptionPane.showMessageDialog(dialog,
                                    "CẢNH BÁO: Không thể cập nhật vào SQL Server!\nVui lòng kiểm tra lại kết nối Database!",
                                    "Cảnh báo Database", JOptionPane.WARNING_MESSAGE);
                        }

                        for (NhanVien nv : danhSachNV) {
                            if (nv.getMaNV().equalsIgnoreCase(maNV)) {
                                nv.setTrangThai(tt);
                                break;
                            }
                        }
                        dialog.dispose();
                        napDuLieuBangNhanVien();
                    }
                },
                dongDialog(dialog),
                new Predicate<String>() {
                    @Override
                    public boolean test(String tenMoi) {
                        for (TaiKhoan item : danhSachTK) {
                            String itemMaNV = item.getNhanVien() != null ? item.getNhanVien().getMaNV() : "";
                            if (!itemMaNV.equalsIgnoreCase(maNVTaiKhoan)
                                    && item.getTenDangNhap() != null
                                    && item.getTenDangNhap().equalsIgnoreCase(tenMoi)) {
                                return true;
                            }
                        }
                        return false;
                    }
                });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private NhanVien timNhanVien(String maNV) {
        for (NhanVien nv : danhSachNV) {
            if (nv.getMaNV().equalsIgnoreCase(maNV)) {
                return nv;
            }
        }
        return null;
    }

    private TaiKhoan timTaiKhoanTheoMaNV(String maNV) {
        for (TaiKhoan tk : danhSachTK) {
            if (tk.getNhanVien() != null && tk.getNhanVien().getMaNV().equalsIgnoreCase(maNV)) {
                return tk;
            }
        }
        return null;
    }

    private class BadgeTrangThaiRenderer extends DefaultTableCellRenderer {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		@Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            final String text = value != null ? value.toString() : "";
            JPanel p = new JPanel(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor("Hoạt động".equalsIgnoreCase(text) ? mauXanhBg : mauDoBg);
                    g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 16, 12, 12);
                    g2.dispose();
                }
            };
            p.setOpaque(false);

            JLabel lbl = new JLabel(text);
            lbl.setFont(fontBadge);
            lbl.setForeground("Hoạt động".equalsIgnoreCase(text) ? mauXanhText : mauDoText);
            p.add(lbl);
            return p;
        }
    }

    private class ThaoTacNhanVienRenderer extends DefaultTableCellRenderer {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		@Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8));
            p.setOpaque(false);
            p.add(taoBadgeNut("Tài khoản", new Color(240, 243, 246), mauChuTieuDe, 68));
            p.add(taoBadgeNut("Hồ sơ", mauNutSuaBg, mauNutSuaText, 54));
            return p;
        }
    }

    private JLabel taoBadgeNut(String text, final Color bg, Color fg, int width) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(fontBadge);
        lbl.setForeground(fg);
        lbl.setPreferredSize(new Dimension(width, 26));
        lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return lbl;
    }
}
