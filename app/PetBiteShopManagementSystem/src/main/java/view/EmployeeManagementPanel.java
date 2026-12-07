package view;

import app.UserSession;
import dao.NhanVien_DAO;
import dao.TaiKhoan_DAO;
import entity.NhanVien;
import entity.TaiKhoan;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

/**
 * Màn hình Quản lý nhân viên và Quản lý tài khoản nhân viên.
 * 
 * Các yêu cầu đã hoàn thiện:
 * 1. Tự động nhận diện vai trò từ UserSession khi đăng nhập (không cần menu
 * demo).
 * 2. Chức năng NHẬP để tìm kiếm (real-time): Tìm theo Mã NV, Tên NV hoặc Số
 * điện thoại.
 * 3. Bảng quản lý tài khoản nhân viên:
 * - Không tự hiển thị mặc định (mặc định bị ẩn).
 * - Chỉ khi Chủ cửa hàng bấm thao tác "Chi tiết" ở 1 nhân viên thì mới hiển
 * thị,
 * và chỉ hiển thị duy nhất thông tin tài khoản của nhân viên đó.
 * - TUYỆT ĐỐI KHÔNG hiển thị cho nhân viên thường xem (luôn bị ẩn đối với nhân
 * viên).
 * 4. Nhân viên chỉ xem được thông tin của bản thân (mật khẩu nhân viên khác bị
 * che, thông tin cá nhân bị che).
 * 5. Nhân viên không có cột "Thao tác" và không có nút "+ Thêm nhân viên".
 */
public class EmployeeManagementPanel extends JPanel {

    private static final Preferences EMAIL_PREFS = Preferences.userNodeForPackage(EmployeeManagementPanel.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Bảng màu chuẩn giao diện Pet Bite Shop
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

    // Font chữ
    private final Font fontTieuDe = new Font("Segoe UI", Font.BOLD, 18);
    private final Font fontPhu = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontDam = new Font("Segoe UI", Font.BOLD, 13);
    private final Font fontBadge = new Font("Segoe UI", Font.BOLD, 12);

    // Danh sách dữ liệu trong bộ nhớ (dùng entity NhanVien và TaiKhoan)
    private final List<NhanVien> danhSachNV = new ArrayList<>();
    private final List<TaiKhoan> danhSachTK = new ArrayList<>();
    private final Map<String, String> emailByMaNV = new HashMap<>();
    private final NhanVien_DAO nhanVienDAO = new NhanVien_DAO();
    private final TaiKhoan_DAO taiKhoanDAO = new TaiKhoan_DAO();

    // Các thành phần giao diện
    private JTextField txtTimKiem;
    private JComboBox<String> cbChucVu;
    private JComboBox<String> cbTrangThai;
    private JButton btnThemNhanVien;

    // Bảng Nhân viên
    private JTable tableNhanVien;
    private DefaultTableModel modelNhanVien;
    private JScrollPane scrollNhanVien;

    // Bảng Tài khoản nhân viên (Mặc định ẩn, chỉ Chủ cửa hàng bấm "Chi tiết" mới
    // hiện)
    private JPanel panelTaiKhoanWrapper;
    private JLabel lblTenNhanVienDangXemTK;
    private JTable tableTaiKhoan;
    private DefaultTableModel modelTaiKhoan;
    private JScrollPane scrollTaiKhoan;

    // Thống kê số lượng
    private JLabel lblThongKeNV;

    // Trạng thái quyền lấy từ phiên đăng nhập
    private boolean isChuCuaHang = false;
    private String currentMaNV = "";

    public EmployeeManagementPanel() {
        // 1. Nạp dữ liệu mẫu ban đầu
        khoiTaoDuLieu();

        // 2. Xác định vai trò từ UserSession
        capNhatQuyenTuSession();

        // 3. Xây dựng giao diện
        khoiTaoGiaoDien();

        // 4. Nạp dữ liệu lên bảng nhân viên
        napDuLieuBangNhanVien();
    }

    /**
     * Khởi tạo dữ liệu mẫu khớp với hình ảnh và kịch bản hệ thống.
     */
    private void khoiTaoDuLieu() {

        danhSachNV.clear();
        danhSachTK.clear();
        emailByMaNV.clear();

        // 1. Lấy dữ liệu từ Database SQL Server nếu có kết nối
        try {
            List<NhanVien> listNvDB = nhanVienDAO.getAllNhanVien();
            List<TaiKhoan> listTkDB = taiKhoanDAO.getAllTaiKhoan();

            if (listNvDB != null && !listNvDB.isEmpty()) {
                for (NhanVien nv : listNvDB) {
                    danhSachNV.add(nv);
                    String emailDefault = boDauTiengViet(nv.getHoTen()).replaceAll("\\s+", "") + "@gmail.com";
                    emailByMaNV.put(nv.getMaNV(), EMAIL_PREFS.get("email_" + nv.getMaNV(), emailDefault));
                }

                if (listTkDB != null) {
                    danhSachTK.addAll(listTkDB);
                }
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Dữ liệu dự phòng khi chưa kết nối được DB
        System.out.println(
                "[EmployeeManagementPanel] Đang dùng dữ liệu dự phòng (Fallback) vì không lấy được dữ liệu từ DB.");

        NhanVien nv1 = new NhanVien("NV241018001", "Trần Minh Phúc", "0903456789", "Nam", LocalDate.of(1999, 5, 10),
                "TP. Hồ Chí Minh", "Chăm sóc", true);
        NhanVien nv2 = new NhanVien("NV241018002", "Lê Thu Trang", "0903987654", "Nữ", LocalDate.of(2000, 9, 12),
                "TP. Hồ Chí Minh", "Chăm sóc", true);
        NhanVien nv3 = new NhanVien("NV241018003", "Nguyễn Mai Hân", "0851234567", "Nữ", LocalDate.of(1998, 1, 7),
                "TP. Hồ Chí Minh", "Thu ngân", true);
        NhanVien nv4 = new NhanVien("NV241018004", "Phạm Hữu Long", "0791234567", "Nam", LocalDate.of(1997, 3, 21),
                "TP. Hồ Chí Minh", "Thu ngân", false);

        danhSachNV.add(nv1);
        emailByMaNV.put(nv1.getMaNV(), "tranphuc@gmail.com");
        danhSachNV.add(nv2);
        emailByMaNV.put(nv2.getMaNV(), "thutrang@gmail.com");
        danhSachNV.add(nv3);
        emailByMaNV.put(nv3.getMaNV(), "maihan@gmail.com");
        danhSachNV.add(nv4);
        emailByMaNV.put(nv4.getMaNV(), "huulong@gmail.com");

        danhSachTK.add(new TaiKhoan("tranphuc", "tranphuc@123", true, "TK241018001", nv1));
        danhSachTK.add(new TaiKhoan("thutrang", "thutrang@123", true, "TK241018002", nv2));
        danhSachTK.add(new TaiKhoan("maihan", "maihan@123", true, "TK241018003", nv3));
        danhSachTK.add(new TaiKhoan("huulong", "huulong@123", false, "TK241018004", nv4));
    }

    /**
     * Tự động lấy quyền từ UserSession mà không cần menu demo.
     */
    private void capNhatQuyenTuSession() {
        UserSession session = UserSession.getInstance();
        if (session != null && session.isLoggedIn()) {
            String vaiTro = session.getVaiTro();
            isChuCuaHang = "Chủ cửa hàng".equalsIgnoreCase(vaiTro);

            if (session.getNhanVien() != null && session.getNhanVien().getMaNV() != null) {
                currentMaNV = session.getNhanVien().getMaNV();
            } else if (session.getTaiKhoan() != null) {
                String uName = session.getTaiKhoan().getTenDangNhap();
                for (TaiKhoan tk : danhSachTK) {
                    if (tk.getTenDangNhap() != null && tk.getTenDangNhap().equalsIgnoreCase(uName)
                            && tk.getNhanVien() != null) {
                        currentMaNV = tk.getNhanVien().getMaNV();
                        break;
                    }
                }
            }
        } else {
            // Mặc định nếu chạy trực tiếp không qua login: đặt quyền Chủ cửa hàng để kiểm
            // tra
            isChuCuaHang = true;
            currentMaNV = "NV241018001";
        }
    }

    /**
     * Khởi tạo bố cục giao diện.
     */
    private void khoiTaoGiaoDien() {
        setBackground(mauNenChinh);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(16, 20, 20, 20));

        // Container chính thẻ trắng
        JPanel theTrangChinh = new JPanel(new BorderLayout());
        theTrangChinh.setBackground(Color.WHITE);
        theTrangChinh.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(mauVien, 1, true),
                new EmptyBorder(16, 20, 16, 20)));

        // ===== 1. KHỐI TRÊN: TIÊU ĐỀ & BỘ LỌC TÌM KIẾM =====
        JPanel panelTren = new JPanel();
        panelTren.setLayout(new BoxLayout(panelTren, BoxLayout.Y_AXIS));
        panelTren.setOpaque(false);

        // Tiêu đề
        JPanel panelTieuDe = new JPanel(new BorderLayout());
        panelTieuDe.setOpaque(false);

        JPanel panelTextTieuDe = new JPanel(new GridLayout(2, 1, 0, 3));
        panelTextTieuDe.setOpaque(false);
        JLabel lblTitle = new JLabel("Danh sách nhân viên");
        lblTitle.setFont(fontTieuDe);
        lblTitle.setForeground(mauChuTieuDe);

        panelTextTieuDe.add(lblTitle);
        panelTieuDe.add(panelTextTieuDe, BorderLayout.WEST);

        panelTren.add(panelTieuDe);
        panelTren.add(Box.createVerticalStrut(14));

        // Thanh công cụ: Ô nhập tìm kiếm, Lọc chức vụ, Lọc trạng thái, Nút Thêm NV
        JPanel panelToolbar = new JPanel(new BorderLayout());
        panelToolbar.setOpaque(false);

        JPanel panelBoLocTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelBoLocTrai.setOpaque(false);

        // Ô NHẬP TÌM KIẾM (Có placeholder vẽ chìm, không bị kẹt chuỗi)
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
                    Insets insets = getInsets();
                    g2.drawString("Tìm theo mã, tên hoặc SĐT", insets.left + 5, getHeight() / 2 + 5);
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

        // LẮNG NGHE SỰ KIỆN GÕ PHÍM ĐỂ TÌM KIẾM NGAY LẬP TỨC (REAL-TIME SEARCH)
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

        // Dropdown Chức vụ
        cbChucVu = new JComboBox<>(new String[] { "Chức vụ: Tất cả", "Chăm sóc", "Thu ngân" });
        cbChucVu.setPreferredSize(new Dimension(140, 38));
        cbChucVu.setFont(fontPhu);
        cbChucVu.setBackground(new Color(248, 251, 253));
        cbChucVu.setFocusable(false);
        cbChucVu.addActionListener(e -> napDuLieuBangNhanVien());

        // Dropdown Trạng thái
        cbTrangThai = new JComboBox<>(new String[] { "Trạng thái: Tất cả", "Hoạt động", "Bị khóa" });
        cbTrangThai.setPreferredSize(new Dimension(140, 38));
        cbTrangThai.setFont(fontPhu);
        cbTrangThai.setBackground(new Color(248, 251, 253));
        cbTrangThai.setFocusable(false);
        cbTrangThai.addActionListener(e -> napDuLieuBangNhanVien());

        panelBoLocTrai.add(txtTimKiem);
        panelBoLocTrai.add(cbChucVu);
        panelBoLocTrai.add(cbTrangThai);

        // Nút Thêm nhân viên (CHỈ HIỂN THỊ KHI LÀ CHỦ CỬA HÀNG)
        btnThemNhanVien = new JButton("+ Thêm nhân viên");
        btnThemNhanVien.setPreferredSize(new Dimension(160, 38));
        btnThemNhanVien.setFont(fontDam);
        btnThemNhanVien.setBackground(mauCamChinh);
        btnThemNhanVien.setForeground(Color.WHITE);
        btnThemNhanVien.setFocusPainted(false);
        btnThemNhanVien.setBorderPainted(false);
        btnThemNhanVien.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThemNhanVien.setVisible(isChuCuaHang);
        btnThemNhanVien.addActionListener(e -> moHopThoaiThemNhanVien());

        panelToolbar.add(panelBoLocTrai, BorderLayout.WEST);
        panelToolbar.add(btnThemNhanVien, BorderLayout.EAST);

        panelTren.add(panelToolbar);
        panelTren.add(Box.createVerticalStrut(12));

        theTrangChinh.add(panelTren, BorderLayout.NORTH);

        // ===== 2. KHỐI GIỮA: BẢNG NHÂN VIÊN & BẢNG TÀI KHOẢN =====
        JPanel panelChuaHaiBang = new JPanel();
        panelChuaHaiBang.setLayout(new BoxLayout(panelChuaHaiBang, BoxLayout.Y_AXIS));
        panelChuaHaiBang.setOpaque(false);

        // --- BẢNG 1: DANH SÁCH NHÂN VIÊN ---
        modelNhanVien = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tableNhanVien = new JTable(modelNhanVien);
        cauHinhTable(tableNhanVien);

        // BẮT SỰ KIỆN CLICK VÀO CỘT THAO TÁC CỦA CHỦ CỬA HÀNG
        tableNhanVien.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isChuCuaHang)
                    return; // Nhân viên không có cột thao tác

                int row = tableNhanVien.rowAtPoint(e.getPoint());
                int col = tableNhanVien.columnAtPoint(e.getPoint());
                if (row >= 0 && col == tableNhanVien.getColumnCount() - 1) { // Cột Thao tác
                    String maNV = (String) tableNhanVien.getValueAt(row, 0);
                    NhanVien nv = timNhanVien(maNV);
                    if (nv != null) {
                        Rectangle cellRect = tableNhanVien.getCellRect(row, col, false);
                        int clickX = e.getX() - cellRect.x;

                        // Click vào "Chi tiết" (nửa trái của ô)
                        if (clickX < cellRect.width / 2) {
                            hienThiBangTaiKhoanMotNhanVien(nv);
                        } else {
                            // Click vào "Sửa" (nửa phải của ô)
                            moHopThoaiSuaNhanVien(nv);
                        }
                    }
                }
            }
        });

        scrollNhanVien = new JScrollPane(tableNhanVien);
        scrollNhanVien.getViewport().setBackground(Color.WHITE);
        scrollNhanVien.setBorder(new LineBorder(mauVien, 1));
        scrollNhanVien.setPreferredSize(new Dimension(800, 230));
        panelChuaHaiBang.add(scrollNhanVien);

        panelChuaHaiBang.add(Box.createVerticalStrut(14));

        // --- BẢNG 2: QUẢN LÝ TÀI KHOẢN NHÂN VIÊN ---
        panelTaiKhoanWrapper = new JPanel(new BorderLayout());
        panelTaiKhoanWrapper.setOpaque(false);
        panelTaiKhoanWrapper.setVisible(false); // MẶC ĐỊNH BỊ ẨN

        // Tiêu đề bảng tài khoản kèm mũi tên đỏ + nút đóng
        JPanel panelHeaderTK = new JPanel(new BorderLayout());
        panelHeaderTK.setOpaque(false);
        panelHeaderTK.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel panelTieuDeTK = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTieuDeTK.setOpaque(false);

        lblTenNhanVienDangXemTK = new JLabel("Thông tin tài khoản");
        lblTenNhanVienDangXemTK.setFont(fontDam);
        lblTenNhanVienDangXemTK.setForeground(mauChuTieuDe);

        panelTieuDeTK.add(lblTenNhanVienDangXemTK);
        panelHeaderTK.add(panelTieuDeTK, BorderLayout.WEST);

        // Nút thu gọn / đóng bảng tài khoản
        JButton btnDongTK = new JButton("Đóng");
        btnDongTK.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnDongTK.setForeground(mauChuPhu);
        btnDongTK.setBackground(Color.WHITE);
        btnDongTK.setBorder(new LineBorder(mauVien, 1, true));
        btnDongTK.setFocusPainted(false);
        btnDongTK.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDongTK.addActionListener(e -> {
            panelTaiKhoanWrapper.setVisible(false);
            revalidate();
            repaint();
        });
        panelHeaderTK.add(btnDongTK, BorderLayout.EAST);

        panelTaiKhoanWrapper.add(panelHeaderTK, BorderLayout.NORTH);

        modelTaiKhoan = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tableTaiKhoan = new JTable(modelTaiKhoan);
        cauHinhTable(tableTaiKhoan);

        // Click sửa tài khoản (Chỉ chủ cửa hàng)
        tableTaiKhoan.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isChuCuaHang)
                    return;
                int row = tableTaiKhoan.rowAtPoint(e.getPoint());
                int col = tableTaiKhoan.columnAtPoint(e.getPoint());
                if (row >= 0 && col == tableTaiKhoan.getColumnCount() - 1) {
                    String tenDangNhap = (String) tableTaiKhoan.getValueAt(row, 1);
                    TaiKhoan tk = timTaiKhoan(tenDangNhap);
                    if (tk != null) {
                        moHopThoaiSuaTaiKhoan(tk);
                    }
                }
            }
        });

        scrollTaiKhoan = new JScrollPane(tableTaiKhoan);
        scrollTaiKhoan.getViewport().setBackground(Color.WHITE);
        scrollTaiKhoan.setBorder(new LineBorder(mauVien, 1));
        scrollTaiKhoan.setPreferredSize(new Dimension(800, 85));
        panelTaiKhoanWrapper.add(scrollTaiKhoan, BorderLayout.CENTER);

        panelChuaHaiBang.add(panelTaiKhoanWrapper);

        theTrangChinh.add(panelChuaHaiBang, BorderLayout.CENTER);

        // ===== 3. KHỐI ĐÁY: THỐNG KÊ DÒNG =====
        JPanel panelDay = new JPanel(new BorderLayout());
        panelDay.setOpaque(false);
        panelDay.setBorder(new EmptyBorder(10, 0, 0, 0));

        lblThongKeNV = new JLabel("Hiển thị 1–4");
        lblThongKeNV.setFont(fontPhu);
        lblThongKeNV.setForeground(mauChuPhu);

        panelDay.add(lblThongKeNV, BorderLayout.WEST);
        theTrangChinh.add(panelDay, BorderLayout.SOUTH);

        add(theTrangChinh, BorderLayout.CENTER);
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

    // =========================================================================
    // XỬ LÝ LỌC & NẠP DỮ LIỆU BẢNG NHÂN VIÊN
    // =========================================================================
    private void napDuLieuBangNhanVien() {
        String rawKey = txtTimKiem != null ? txtTimKiem.getText().trim() : "";
        String keyword = boDauTiengViet(rawKey);

        String locChucVu = cbChucVu != null ? (String) cbChucVu.getSelectedItem() : "Chức vụ: Tất cả";
        String locTrangThai = cbTrangThai != null ? (String) cbTrangThai.getSelectedItem() : "Trạng thái: Tất cả";

        String[] cotNV;
        if (isChuCuaHang) {
            cotNV = new String[] { "Mã NV", "Họ và tên", "Giới tính", "Ngày sinh", "SĐT", "Email", "Chức vụ",
                    "Trạng thái", "Thao tác" };
        } else {
            cotNV = new String[] { "Mã NV", "Họ và tên", "Giới tính", "Ngày sinh", "SĐT", "Email", "Chức vụ",
                    "Trạng thái" };
        }
        modelNhanVien.setDataVector(null, cotNV);

        int count = 0;
        for (NhanVien nv : danhSachNV) {
            String maNV = nv.getMaNV();
            String hoTen = nv.getHoTen();
            String gioiTinh = nv.getGioiTinh();
            String ngaySinhStr = nv.getNgaySinh() != null ? nv.getNgaySinh().format(DATE_FMT) : "01/01/2000";
            String sdtRaw = nv.getSoDienThoai();
            String emailRaw = emailByMaNV.getOrDefault(maNV, "");
            String chucVu = nv.getVaiTro();
            String trangThaiStr = nv.isTrangThai() ? "Hoạt động" : "Bị khóa";

            // TÌM THEO: MÃ NHÂN VIÊN, HỌ TÊN HOẶC SỐ ĐIỆN THOẠI (hỗ trợ cả có dấu và không
            // dấu)
            if (!keyword.isEmpty()) {
                String maNVNoSign = boDauTiengViet(maNV);
                String hoTenNoSign = boDauTiengViet(hoTen);
                String sdt = sdtRaw != null ? sdtRaw : "";

                boolean match = maNVNoSign.contains(keyword) || hoTenNoSign.contains(keyword) || sdt.contains(keyword);
                if (!match)
                    continue;
            }

            // Lọc chức vụ
            if (locChucVu != null && !locChucVu.equals("Chức vụ: Tất cả") && !chucVu.equalsIgnoreCase(locChucVu)) {
                continue;
            }

            // Lọc trạng thái
            if (locTrangThai != null && !locTrangThai.equals("Trạng thái: Tất cả")
                    && !trangThaiStr.equalsIgnoreCase(locTrangThai)) {
                continue;
            }

            // Nhân viên chỉ xem đầy đủ thông tin của bản thân; nhân viên khác bị che ngày
            // sinh, SĐT, email
            boolean laChinhMinh = maNV.equalsIgnoreCase(currentMaNV);

            String ngaySinhHienThi;
            String sdtHienThi;
            String emailHienThi;

            if (isChuCuaHang || laChinhMinh) {
                ngaySinhHienThi = ngaySinhStr;
                sdtHienThi = sdtRaw;
                emailHienThi = emailRaw;
            } else {
                ngaySinhHienThi = cheNgaySinh(ngaySinhStr);
                sdtHienThi = cheSoDienThoai(sdtRaw);
                emailHienThi = cheEmail(emailRaw);
            }

            if (isChuCuaHang) {
                modelNhanVien.addRow(new Object[] {
                        maNV, hoTen, gioiTinh, ngaySinhHienThi, sdtHienThi, emailHienThi,
                        chucVu, trangThaiStr, "Chi tiết   Sửa"
                });
            } else {
                modelNhanVien.addRow(new Object[] {
                        maNV, hoTen, gioiTinh, ngaySinhHienThi, sdtHienThi, emailHienThi,
                        chucVu, trangThaiStr
                });
            }
            count++;
        }

        if (lblThongKeNV != null) {
            lblThongKeNV.setText("Hiển thị 1–" + count);
        }

        datRendererBangNhanVien();
    }

    /**
     * HIỂN THỊ THÔNG TIN TÀI KHOẢN CỦA 1 NHÂN VIÊN KHI CHỦ CỬA HÀNG BẤM "CHI TIẾT"
     */
    private void hienThiBangTaiKhoanMotNhanVien(NhanVien nv) {
        if (!isChuCuaHang) {
            panelTaiKhoanWrapper.setVisible(false);
            return;
        }

        TaiKhoan tk = timTaiKhoanTheoMaNV(nv.getMaNV());
        if (tk == null) {
            JOptionPane.showMessageDialog(this, "Nhân viên này hiện chưa có tài khoản hệ thống!", "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        lblTenNhanVienDangXemTK.setText("Tài khoản của nhân viên: " + nv.getHoTen() + " (" + nv.getMaNV() + ")");

        String[] cotTK = new String[] { "Nhân viên", "Tên đăng nhập", "Mật khẩu", "Trạng thái", "Thao tác" };
        modelTaiKhoan.setDataVector(null, cotTK);

        String hoTenTK = tk.getNhanVien() != null ? tk.getNhanVien().getHoTen() : nv.getHoTen();
        String ttTK = tk.isTrangThai() ? "Hoạt động" : "Bị khóa";
        modelTaiKhoan.addRow(new Object[] {
                hoTenTK, tk.getTenDangNhap(), tk.getMatKhau(), ttTK, "Sửa"
        });

        datRendererBangTaiKhoan();

        panelTaiKhoanWrapper.setVisible(true);
        panelTaiKhoanWrapper.revalidate();
        panelTaiKhoanWrapper.repaint();
        revalidate();
        repaint();
    }

    private void datRendererBangNhanVien() {
        DefaultTableCellRenderer canTrai = new DefaultTableCellRenderer();
        canTrai.setBorder(new EmptyBorder(0, 10, 0, 10));

        DefaultTableCellRenderer canGiua = new DefaultTableCellRenderer();
        canGiua.setHorizontalAlignment(SwingConstants.CENTER);

        int colCount = tableNhanVien.getColumnCount();
        for (int i = 0; i < colCount; i++) {
            if (i == 2 || i == 3 || i == 6) {
                tableNhanVien.getColumnModel().getColumn(i).setCellRenderer(canGiua);
            } else {
                tableNhanVien.getColumnModel().getColumn(i).setCellRenderer(canTrai);
            }
        }

        tableNhanVien.getColumnModel().getColumn(7).setCellRenderer(new BadgeTrangThaiRenderer());

        if (isChuCuaHang && colCount > 8) {
            tableNhanVien.getColumnModel().getColumn(8).setCellRenderer(new ThaoTacNhanVienRenderer());
            tableNhanVien.getColumnModel().getColumn(8).setPreferredWidth(125);
        }
    }

    private void datRendererBangTaiKhoan() {
        DefaultTableCellRenderer canTrai = new DefaultTableCellRenderer();
        canTrai.setBorder(new EmptyBorder(0, 10, 0, 10));

        for (int i = 0; i < tableTaiKhoan.getColumnCount(); i++) {
            tableTaiKhoan.getColumnModel().getColumn(i).setCellRenderer(canTrai);
        }

        // Hiển thị mật khẩu dưới dạng văn bản thô (giải mã SHA-256 seed data nếu là
        // chuỗi băm 64 ký tự)
        tableTaiKhoan.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                String pass = value != null ? value.toString() : "";
                if (pass.equalsIgnoreCase("f8d8a1f8392201070c68af1314ab8c76a3d450545a7e553dacf6d8a06f01b8cc")) {
                    setText("PetBite@123");
                } else {
                    setText(pass);
                }
                return c;
            }
        });

        tableTaiKhoan.getColumnModel().getColumn(3).setCellRenderer(new BadgeTrangThaiRenderer());

        if (tableTaiKhoan.getColumnCount() > 4) {
            tableTaiKhoan.getColumnModel().getColumn(4).setCellRenderer(new ThaoTacTaiKhoanRenderer());
            tableTaiKhoan.getColumnModel().getColumn(4).setPreferredWidth(80);
        }
    }

    // =========================================================================
    // CÁC HÀM CHE DỮ LIỆU
    // =========================================================================
    private String cheSoDienThoai(String sdt) {
        if (sdt == null || sdt.length() < 7)
            return sdt;
        return sdt.substring(0, 4) + "***" + sdt.substring(sdt.length() - 3);
    }

    private String cheEmail(String email) {
        if (email == null || !email.contains("@"))
            return email;
        int atIndex = email.indexOf("@");
        String name = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        if (name.length() <= 2) {
            return name.charAt(0) + "***" + domain;
        }
        return name.substring(0, 3) + "***" + domain;
    }

    private String cheNgaySinh(String dob) {
        if (dob == null || dob.length() < 6)
            return dob;
        if (dob.contains("/")) {
            String[] p = dob.split("/");
            if (p.length == 3) {
                return p[0] + "/" + p[1] + "/****";
            }
        }
        return dob.substring(0, 5) + "/****";
    }

    public static String boDauTiengViet(String str) {
        if (str == null)
            return "";
        String nfd = Normalizer.normalize(str, Normalizer.Form.NFD);
        return Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(nfd).replaceAll("").replace('đ', 'd')
                .replace('Đ', 'D').toLowerCase();
    }

    // =========================================================================
    // CÁC HỘP THOẠI (DIALOG)
    // =========================================================================
    private void moHopThoaiThemNhanVien() {
        if (!isChuCuaHang)
            return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Thêm nhân viên", true);
        dialog.setSize(860, 680);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        EmployeeAddPanel addPanel = new EmployeeAddPanel(
                (nvMoi, tkMoi, email) -> {
                    // 1. Lưu Nhân Viên vào Database
                    boolean okNV = false;
                    String errDetail = "";
                    try {
                        if (email != null && !email.trim().isEmpty()) {
                            EMAIL_PREFS.put("email_" + nvMoi.getMaNV(), email.trim());
                            emailByMaNV.put(nvMoi.getMaNV(), email.trim());
                        }
                        okNV = nhanVienDAO.themNhanVien(nvMoi);

                        // 2. Lưu Tài Khoản vào Database
                        String maTK = taiKhoanDAO.generateNextMaTK();
                        tkMoi.setMaTaiKhoan(maTK);
                        taiKhoanDAO.themTaiKhoan(tkMoi);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        errDetail = ex.getMessage();
                    }

                    if (!okNV) {
                        JOptionPane.showMessageDialog(dialog,
                                "CẢNH BÁO: Không thể ghi dữ liệu vào SQL Server!\n" +
                                        (errDetail.isEmpty()
                                                ? "Vui lòng kiểm tra kết nối Database hoặc số điện thoại bị trùng!"
                                                : errDetail)
                                        +
                                        "\n(Dữ liệu chỉ hiển thị tạm trong phiên làm việc hiện tại)",
                                "Lỗi Database", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Thêm nhân viên thành công!\nTài khoản: "
                                + tkMoi.getTenDangNhap() + " | Mật khẩu: " + tkMoi.getMatKhau());
                    }

                    danhSachNV.add(nvMoi);
                    danhSachTK.add(tkMoi);
                    dialog.dispose();
                    napDuLieuBangNhanVien();
                },
                () -> dialog.dispose());

        String maTuDong = nhanVienDAO.generateNextMaNV();
        addPanel.setMaNhanVienTuDong(maTuDong);

        dialog.add(addPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void moHopThoaiSuaNhanVien(NhanVien nv) {

        if (!isChuCuaHang)
            return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Cập nhật nhân viên", true);
        dialog.setSize(860, 640);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        EmployeeUpdatePanel panel = new EmployeeUpdatePanel(
                nv,
                emailByMaNV.getOrDefault(nv.getMaNV(), ""),
                (updatedNv, email) -> {
                    // Lưu cập nhật Nhân Viên vào Database
                    try {
                        if (email != null && !email.trim().isEmpty()) {
                            EMAIL_PREFS.put("email_" + updatedNv.getMaNV(), email.trim());
                            emailByMaNV.put(updatedNv.getMaNV(), email.trim());
                        }
                        nhanVienDAO.capNhatNhanVien(updatedNv);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                    for (TaiKhoan tk : danhSachTK) {
                        if (tk.getNhanVien() != null && tk.getNhanVien().getMaNV().equalsIgnoreCase(updatedNv.getMaNV())) {
                            tk.setNhanVien(updatedNv);
                            break;
                        }
                    }

                    JOptionPane.showMessageDialog(dialog, "Cập nhật nhân viên thành công!");
                    dialog.dispose();
                    napDuLieuBangNhanVien();

                    if (panelTaiKhoanWrapper.isVisible()
                            && lblTenNhanVienDangXemTK.getText().contains(updatedNv.getMaNV())) {
                        hienThiBangTaiKhoanMotNhanVien(updatedNv);
                    }
                },
                () -> dialog.dispose());

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void moHopThoaiSuaTaiKhoan(TaiKhoan tk) {
        if (!isChuCuaHang)
            return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Cập nhật tài khoản", true);
        dialog.setSize(860, 560);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        String maNVTaiKhoan = tk.getNhanVien() != null ? tk.getNhanVien().getMaNV() : "";
        AccountUpdatePanel panel = new AccountUpdatePanel(
                tk,
                updatedTk -> {
                    String maNV = updatedTk.getNhanVien() != null ? updatedTk.getNhanVien().getMaNV() : "";
                    boolean tt = updatedTk.isTrangThai();
                    // Lưu cập nhật Tài Khoản vào Database
                    boolean ok = false;
                    String errDetail = "";
                    try {
                        ok = taiKhoanDAO.capNhatTaiKhoan(maNV, updatedTk.getTenDangNhap(), updatedTk.getMatKhau(), tt);
                        if (ok) {
                            nhanVienDAO.capNhatTrangThai(maNV, tt);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        errDetail = ex.getMessage();
                    }

                    if (!ok) {
                        JOptionPane.showMessageDialog(dialog,
                                "CẢNH BÁO: Không thể cập nhật vào SQL Server!\n" +
                                        (errDetail.isEmpty() ? "Vui lòng kiểm tra lại kết nối Database!" : errDetail) +
                                        "\n(Thay đổi chỉ lưu tạm trong phiên hiện tại)",
                                "Cảnh báo Database", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Cập nhật tài khoản thành công!");
                    }

                    for (NhanVien nv : danhSachNV) {
                        if (nv.getMaNV().equalsIgnoreCase(maNV)) {
                            nv.setTrangThai(tt);
                            break;
                        }
                    }
                    dialog.dispose();

                    NhanVien nv = timNhanVien(maNV);
                    if (nv != null) {
                        hienThiBangTaiKhoanMotNhanVien(nv);
                    }
                    napDuLieuBangNhanVien();
                },
                () -> dialog.dispose(),
                tenMoi -> {
                    for (TaiKhoan item : danhSachTK) {
                        String itemMaNV = item.getNhanVien() != null ? item.getNhanVien().getMaNV() : "";
                        if (!itemMaNV.equalsIgnoreCase(maNVTaiKhoan)
                                && item.getTenDangNhap() != null
                                && item.getTenDangNhap().equalsIgnoreCase(tenMoi)) {
                            return true;
                        }
                    }
                    return false;
                });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private NhanVien timNhanVien(String maNV) {
        for (NhanVien nv : danhSachNV) {
            if (nv.getMaNV().equalsIgnoreCase(maNV))
                return nv;
        }
        return null;
    }

    private TaiKhoan timTaiKhoan(String tenDangNhap) {
        for (TaiKhoan tk : danhSachTK) {
            if (tk.getTenDangNhap() != null && tk.getTenDangNhap().equalsIgnoreCase(tenDangNhap))
                return tk;
        }
        return null;
    }

    private TaiKhoan timTaiKhoanTheoMaNV(String maNV) {
        for (TaiKhoan tk : danhSachTK) {
            if (tk.getNhanVien() != null && tk.getNhanVien().getMaNV().equalsIgnoreCase(maNV))
                return tk;
        }
        return null;
    }

    private String taoUsername(String hoTen) {
        if (hoTen == null || hoTen.trim().isEmpty())
            return "user";
        String[] parts = hoTen.trim().toLowerCase().split("\\s+");
        String ten = parts[parts.length - 1];
        String hoDem = "";
        for (int i = 0; i < parts.length - 1; i++) {
            hoDem += parts[i].charAt(0);
        }
        return boDauTiengViet(ten + hoDem);
    }

    // =========================================================================
    // CELL RENDERERS
    // =========================================================================
    private class BadgeTrangThaiRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            String text = value != null ? value.toString() : "";
            JPanel p = new JPanel(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    boolean isHoatDong = "Hoạt động".equalsIgnoreCase(text);
                    Color bg = isHoatDong ? mauXanhBg : mauDoBg;
                    g2.setColor(bg);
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
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8));
            p.setOpaque(false);

            JLabel btnChiTiet = taoBadgeNut("Chi tiết", new Color(240, 243, 246), mauChuTieuDe);
            JLabel btnSua = taoBadgeNut("Sửa", mauNutSuaBg, mauNutSuaText);

            p.add(btnChiTiet);
            p.add(btnSua);
            return p;
        }
    }

    private class ThaoTacTaiKhoanRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8));
            p.setOpaque(false);

            JLabel btnSua = taoBadgeNut("Sửa", mauNutSuaBg, mauNutSuaText);
            p.add(btnSua);
            return p;
        }
    }

    private JLabel taoBadgeNut(String text, Color bg, Color fg) {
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
        lbl.setPreferredSize(new Dimension(54, 26));
        lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return lbl;
    }
}
