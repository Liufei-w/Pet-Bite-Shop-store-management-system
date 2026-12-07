package view;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import connectDB.ConnectDB;
import dao.HoaDon_DAO;
import dao.LoaiSanPham_DAO;
import dao.SanPham_DAO;
import entity.HoaDon;
import entity.KhachHang;
import entity.LoaiSanPham;
import entity.NhanVien;
import entity.SanPham;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class BanHangPanel extends JPanel implements ActionListener {
    private static final Color MAU_NEN_CHINH = new Color(244, 246, 249);
    private static final Color MAU_THE_TRANG = Color.WHITE;
    private static final Color MAU_CHU_CHINH = new Color(18, 57, 88);
    private static final Color MAU_CHU_PHU = new Color(122, 140, 160);
    private static final Color MAU_VIEN = new Color(225, 230, 238);
    private static final Color MAU_CAM = new Color(255, 177, 75);
    private static final Color MAU_HEADER_BANG = new Color(247, 250, 253);
    private static final Color MAU_XANH_LA = new Color(34, 160, 95);
    private static final Color MAU_XANH_LA_NHAT = new Color(232, 248, 239);
    private static final Color MAU_XANH_DUONG = new Color(29, 108, 219);

    // Thông tin cửa hàng & cấu hình PayOS (lấy trên my.payos.vn).
    private static final String TEN_CUA_HANG = "PET BITE SHOP";
    private static final String PAYOS_CLIENT_ID = System.getenv().getOrDefault("PAYOS_CLIENT_ID",
            "152f07fd-2ba6-4cbe-844f-635f361fc04a");
    private static final String PAYOS_API_KEY = System.getenv().getOrDefault("PAYOS_API_KEY",
            "c6c041c9-095c-4111-a1f9-c0fdb2256139");
    private static final String PAYOS_CHECKSUM_KEY = System.getenv().getOrDefault("PAYOS_CHECKSUM_KEY",
            "f1d8bee29b2ca3dbab6e95c3013d82ea0b68075772892929c5469db29f6b3a63");
    private static final String PAYOS_CANCEL_URL = System.getenv().getOrDefault("PAYOS_CANCEL_URL",
            "https://example.com/cancel");
    private static final String PAYOS_RETURN_URL = System.getenv().getOrDefault("PAYOS_RETURN_URL",
            "https://example.com/success");

    private final DecimalFormat dfTien = new DecimalFormat("#,##0");
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // CardLayout chuyển đổi giữa màn hình Bán hàng POS và màn hình Thanh toán 3 cột
    private CardLayout cardLayout;
    private JPanel mainContainer;

    // Thành phần màn hình POS chính
    private JTextField txtSearchKH, txtSearchDV, txtSearchSP;
    private JComboBox<String> cboLoaiSP;
    private final java.util.List<String> dsMaLoaiSP = new java.util.ArrayList<>();
    private JPopupMenu popupKhachHang, popupDichVu;
    private JButton btnLamMoiGio, btnMoThanhToan;
    private JTable tableHoaDonTam;
    private DefaultTableModel modelHoaDonTam;
    private JPanel panelGridSP;
    private JLabel lblTienHang, lblTienThue, lblTongTien, lblInfoKH, lblThongKeGio;

    // Cờ kiểm soát popup & cập nhật text
    private long thoiGianMoPopupKH = 0L;
    private long thoiGianMoPopupDV = 0L;
    private boolean dangCapNhatTextKH = false;
    private boolean dangCapNhatTextDV = false;

    // Thành phần màn hình Thanh toán 3 cột
    private JTextField txtTienKhachDua;
    private JLabel lblTongCanThanhToan, lblTienKhachDuaHienThi, lblTienThua, lblBillPreview;
    private JLabel lblQRImage, lblTrangThaiQR;
    private JButton btnPhuongThucTienMat, btnPhuongThucNganHang;
    private JButton btnHuyThanhToan, btnLuuHoaDon, btnTienDu, btnXoaTienDua;
    private JPanel panelCongThanhToanWrapper;
    private ArrayList<JButton> dsNutMenhGia = new ArrayList<>();
    private String phuongThucDangChon = HoaDon.TIEN_MAT;
    private String maHDTam = "";

    // Trạng thái tự động kiểm tra thanh toán PayOS
    private Timer timerKiemTraThanhToan;
    private long orderCodeHienTai = -1L;
    private boolean dangTuDongLuu = false;
    private boolean dangLuuHoaDon = false;

    private SanPham_DAO sp_dao;
    private HoaDon_DAO hd_dao;
    private KhachHang khachHangHienTai = null;
    private boolean daChonKhachVangLai = false;

    private static class DichVuItem {
        final String maDV;
        final String tenDV;
        final BigDecimal donGia;

        DichVuItem(String maDV, String tenDV, BigDecimal donGia) {
            this.maDV = maDV;
            this.tenDV = tenDV;
            this.donGia = donGia;
        }
    }

    public BanHangPanel() {
        try {
            ConnectDB.getInstance().connect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        sp_dao = new SanPham_DAO();
        hd_dao = new HoaDon_DAO();

        setLayout(new BorderLayout(12, 12));
        setBackground(MAU_NEN_CHINH);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        add(taoPanelHeader(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setOpaque(false);

        mainContainer.add(taoManHinhBanHangChinh(), "POS_MAIN");
        mainContainer.add(taoManHinhThanhToan3Cot(), "POS_PAYMENT");

        add(mainContainer, BorderLayout.CENTER);
        add(taoPanelFooter(), BorderLayout.SOUTH);

        napLuoiSanPham("");
        capNhatThongKeGio();
    }

    private JPanel taoPanelHeader() {
        JPanel panelTop = new JPanel();
        panelTop.setLayout(new BoxLayout(panelTop, BoxLayout.Y_AXIS));
        panelTop.setOpaque(false);

        JLabel lblTitle = new JLabel("Bán hàng & Thanh toán");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(MAU_CHU_CHINH);

        JLabel lblSub = new JLabel("Lập hóa đơn tạm, tự động tính toán thuế VAT 10% và xử lý thanh toán chính xác.");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(MAU_CHU_PHU);

        panelTop.add(lblTitle);
        panelTop.add(Box.createVerticalStrut(3));
        panelTop.add(lblSub);
        return panelTop;
    }

    // =========================================================================
    // MÀN HÌNH 1: BÁN HÀNG POS (2 CỘT)
    // =========================================================================
    private JComponent taoManHinhBanHangChinh() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, taoCotTraiPOS(), taoCotPhaiPOS());
        splitPane.setResizeWeight(0.52);
        splitPane.setDividerSize(12);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        return splitPane;
    }

    private JPanel taoCotTraiPOS() {
        JPanel cotTrai = new JPanel(new BorderLayout(0, 10));
        cotTrai.setOpaque(false);

        JPanel blockTopLeft = new JPanel();
        blockTopLeft.setLayout(new BoxLayout(blockTopLeft, BoxLayout.Y_AXIS));
        blockTopLeft.setOpaque(false);

        // ----- KHỐI CHỌN KHÁCH HÀNG (POPUP KHÁCH VÃNG LAI + 10 NGƯỜI ĐẦU / LỌC SĐT)
        // -----
        JPanel cardKH = createCardPanel("Khách hàng (Bấm vào ô để chọn hoặc nhập SĐT để lọc)");
        txtSearchKH = new JTextField();
        apDungStyleInput(txtSearchKH);
        txtSearchKH.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSearchKH.setPreferredSize(new Dimension(210, 36));
        txtSearchKH.setToolTipText("Bấm vào ô để chọn Khách vãng lai / 10 KH đầu hoặc nhập SĐT");

        popupKhachHang = new JPopupMenu();
        popupKhachHang.setBackground(Color.WHITE);
        popupKhachHang.setBorder(new LineBorder(MAU_VIEN, 1, true));
        popupKhachHang.setFocusable(false);

        txtSearchKH.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                thoiGianMoPopupKH = System.currentTimeMillis();
                String kw = "Khách vãng lai".equalsIgnoreCase(txtSearchKH.getText().trim())
                        ? ""
                        : txtSearchKH.getText().trim();
                hienThiPopupKhachHang(kw);
            }
        });
        txtSearchKH.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (System.currentTimeMillis() - thoiGianMoPopupKH < 250) {
                    return;
                }
                String kw = "Khách vãng lai".equalsIgnoreCase(txtSearchKH.getText().trim())
                        ? ""
                        : txtSearchKH.getText().trim();
                hienThiPopupKhachHang(kw);
            }
        });
        txtSearchKH.getDocument().addDocumentListener(new DocumentListener() {
            private void loc() {
                if (dangCapNhatTextKH)
                    return;
                String kw = txtSearchKH.getText().trim();
                if ("Khách vãng lai".equalsIgnoreCase(kw)) {
                    kw = "";
                }
                hienThiPopupKhachHang(kw);
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                loc();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                loc();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                loc();
            }
        });

        cardKH.add(txtSearchKH);

        lblInfoKH = new JLabel(
                "<html><b>Chưa chọn khách hàng nào</b> <font color='#7A8CA0'>• Bấm vào ô trên để chọn</font></html>");
        lblInfoKH.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInfoKH.setForeground(MAU_CHU_CHINH);
        lblInfoKH.setBorder(new EmptyBorder(8, 0, 0, 0));
        lblInfoKH.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardKH.add(lblInfoKH);

        blockTopLeft.add(cardKH);
        blockTopLeft.add(Box.createVerticalStrut(10));

        // ----- KHỐI DỊCH VỤ & SẢN PHẨM -----
        JPanel cardTimSP = createCardPanel("Dịch vụ & Sản phẩm");

        txtSearchDV = new JTextField();
        apDungStyleInput(txtSearchDV);
        txtSearchDV.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSearchDV.setPreferredSize(new Dimension(210, 36));
        txtSearchDV.setToolTipText("Bấm vào ô để xem dịch vụ hoặc nhập tên/mã dịch vụ để lọc");

        popupDichVu = new JPopupMenu();
        popupDichVu.setBackground(Color.WHITE);
        popupDichVu.setBorder(new LineBorder(MAU_VIEN, 1, true));
        popupDichVu.setFocusable(false);

        txtSearchDV.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                thoiGianMoPopupDV = System.currentTimeMillis();
                hienThiPopupDichVu(txtSearchDV.getText().trim());
            }
        });
        txtSearchDV.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (System.currentTimeMillis() - thoiGianMoPopupDV < 250) {
                    return;
                }
                hienThiPopupDichVu(txtSearchDV.getText().trim());
            }
        });
        txtSearchDV.getDocument().addDocumentListener(new DocumentListener() {
            private void loc() {
                if (dangCapNhatTextDV)
                    return;
                hienThiPopupDichVu(txtSearchDV.getText().trim());
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                loc();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                loc();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                loc();
            }
        });

        JLabel lblDVTitle = new JLabel("Dịch vụ (Bấm vào ô để xem 10 dịch vụ đầu hoặc nhập để tìm):");
        lblDVTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblDVTitle.setForeground(MAU_CHU_CHINH);
        lblDVTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardTimSP.add(lblDVTitle);
        cardTimSP.add(Box.createVerticalStrut(4));
        cardTimSP.add(txtSearchDV);
        cardTimSP.add(Box.createVerticalStrut(10));

        JLabel lblSPTitle = new JLabel("Lọc nhanh sản phẩm (Nhập mã/tên hoặc bấm thẻ bên dưới):");
        lblSPTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblSPTitle.setForeground(MAU_CHU_CHINH);
        lblSPTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardTimSP.add(lblSPTitle);
        cardTimSP.add(Box.createVerticalStrut(4));

        JLabel lblLoaiSP = new JLabel("Danh mục sản phẩm:");
        lblLoaiSP.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblLoaiSP.setForeground(MAU_CHU_CHINH);
        lblLoaiSP.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardTimSP.add(lblLoaiSP);
        cardTimSP.add(Box.createVerticalStrut(4));

        cboLoaiSP = new JComboBox<>();
        cboLoaiSP.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cboLoaiSP.setPreferredSize(new Dimension(210, 36));
        cboLoaiSP.setMaximumSize(new Dimension(210, 36));
        cboLoaiSP.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboLoaiSP.setToolTipText("Chọn danh mục để lọc sản phẩm bên dưới");
        cardTimSP.add(cboLoaiSP);
        cardTimSP.add(Box.createVerticalStrut(8));

        txtSearchSP = new JTextField();
        apDungStyleInput(txtSearchSP);
        txtSearchSP.setForeground(new Color(122, 140, 160));
        txtSearchSP.setText("Tìm sản phẩm...");
        txtSearchSP.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("Tìm sản phẩm...".equals(txtSearchSP.getText())) {
                    txtSearchSP.setText("");
                    txtSearchSP.setForeground(MAU_CHU_CHINH);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtSearchSP.getText().trim().isEmpty()) {
                    txtSearchSP.setForeground(new Color(122, 140, 160));
                    txtSearchSP.setText("Tìm sản phẩm...");
                }
            }
        });
        txtSearchSP.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSearchSP.setPreferredSize(new Dimension(210, 36));
        txtSearchSP.setToolTipText("Nhập mã hoặc tên sản phẩm để lọc thẻ bên dưới");
        txtSearchSP.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardTimSP.add(txtSearchSP);

        blockTopLeft.add(cardTimSP);
        cotTrai.add(blockTopLeft, BorderLayout.NORTH);

        JPanel cardLuoiSP = new JPanel(new BorderLayout(0, 8));
        cardLuoiSP.setBackground(MAU_THE_TRANG);
        cardLuoiSP.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel lblGridTitle = new JLabel("Danh sách sản phẩm nhanh (Bấm thẻ để thêm vào hóa đơn tạm)");
        lblGridTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblGridTitle.setForeground(MAU_CHU_CHINH);
        cardLuoiSP.add(lblGridTitle, BorderLayout.NORTH);

        panelGridSP = new JPanel(new GridLayout(0, 3, 10, 10));
        panelGridSP.setBackground(MAU_THE_TRANG);

        JScrollPane scrollGridSP = new JScrollPane(panelGridSP);
        scrollGridSP.setBorder(new LineBorder(new Color(235, 239, 245), 1, true));
        scrollGridSP.getVerticalScrollBar().setUnitIncrement(16);
        scrollGridSP.getViewport().setBackground(MAU_THE_TRANG);
        cardLuoiSP.add(scrollGridSP, BorderLayout.CENTER);

        cotTrai.add(cardLuoiSP, BorderLayout.CENTER);

        txtSearchSP.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if ("Tìm sản phẩm...".equals(txtSearchSP.getText()))
                    return;
                napLuoiSanPham(txtSearchSP.getText().trim());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if ("Tìm sản phẩm...".equals(txtSearchSP.getText()))
                    return;
                napLuoiSanPham(txtSearchSP.getText().trim());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if ("Tìm sản phẩm...".equals(txtSearchSP.getText()))
                    return;
                napLuoiSanPham(txtSearchSP.getText().trim());
            }
        });

        cboLoaiSP.addActionListener(e -> napLuoiSanPham(txtSearchSP.getText().trim()));

        napDanhMucSanPham();

        return cotTrai;
    }

    // =========================================================================
    // POPUP 10 KHÁCH HÀNG (+ KHÁCH VÃNG LAI) & POPUP 10 DỊCH VỤ
    // =========================================================================
    private JPanel taoDongPopup(String textHtml, Runnable onSelect) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setBorder(new EmptyBorder(7, 10, 7, 10));
        row.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lbl = new JLabel(textHtml);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        row.add(lbl, BorderLayout.CENTER);

        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                row.setBackground(new Color(240, 246, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                row.setBackground(Color.WHITE);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    onSelect.run();
                }
            }
        });
        return row;
    }

    private void chonKhachHang(KhachHang kh) {
        this.daChonKhachVangLai = (kh == null);
        if (kh != null) {
            this.khachHangHienTai = kh;
        } else {
            // Khách vãng lai: tạo thực thể hợp lệ, không vi phạm ràng buộc mã/SĐT của
            // KhachHang.
            // Mã khách vãng lai sẽ được sinh ở tầng DAO (HoaDon_DAO) khi lưu hóa đơn.
            KhachHang khachVangLai = new KhachHang();
            khachVangLai.setHoTen("Khách vãng lai");
            this.khachHangHienTai = khachVangLai;
        }

        dangCapNhatTextKH = true;
        try {
            if (kh != null) {
                String sdt = kh.getSoDienThoai() != null ? kh.getSoDienThoai() : "";
                txtSearchKH.setText(sdt.isEmpty() ? kh.getHoTen() : sdt);
                lblInfoKH.setText("<html><b>Đã chọn: " + kh.getMaKH() + " - " + kh.getHoTen()
                        + "</b> <font color='#7A8CA0'>• SĐT: " + sdt + "</font></html>");
            } else {
                txtSearchKH.setText("Khách vãng lai");
                lblInfoKH.setText(
                        "<html><b>Đã chọn: Khách vãng lai</b> <font color='#7A8CA0'>• Khách lẻ (KH000000000)</font></html>");
            }
        } finally {
            dangCapNhatTextKH = false;
        }
        popupKhachHang.setVisible(false);
    }

    private List<KhachHang> truyVanTop10KhachHang(String keyword) {
        List<KhachHang> result = new ArrayList<>();
        Connection con = ConnectDB.getConnection();
        if (con == null)
            return result;

        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        String sql = hasKeyword
                ? "SELECT TOP 10 maKH, hoTen, soDienThoai, gioiTinh, diaChi, trangThai FROM KhachHang "
                        + "WHERE (soDienThoai LIKE ? OR hoTen LIKE ? OR maKH LIKE ?) AND maKH <> 'KH000000000' ORDER BY maKH ASC"
                : "SELECT TOP 10 maKH, hoTen, soDienThoai, gioiTinh, diaChi, trangThai FROM KhachHang "
                        + "WHERE maKH <> 'KH000000000' ORDER BY maKH ASC";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + keyword + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    KhachHang kh = new KhachHang(
                            rs.getString("maKH"),
                            rs.getString("hoTen"),
                            rs.getString("soDienThoai"),
                            rs.getString("gioiTinh"),
                            rs.getString("diaChi"),
                            rs.getBoolean("trangThai"));
                    result.add(kh);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    private void hienThiPopupKhachHang(String keyword) {
        if (!txtSearchKH.isShowing())
            return;
        popupKhachHang.removeAll();

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);

        listPanel.add(taoDongPopup(
                "<html><b>Khách vãng lai</b> <font color='#1D6CDB'>• Khách lẻ</font></html>",
                () -> chonKhachHang(null)));

        String cleanKeyword = "Khách vãng lai".equalsIgnoreCase(keyword) ? "" : keyword;
        List<KhachHang> dsKH = truyVanTop10KhachHang(cleanKeyword);

        if (dsKH.isEmpty()) {
            JLabel emptyLbl = new JLabel("  Không tìm thấy khách hàng phù hợp");
            emptyLbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
            emptyLbl.setForeground(MAU_CHU_PHU);
            emptyLbl.setBorder(new EmptyBorder(6, 10, 6, 10));
            listPanel.add(emptyLbl);
        } else {
            for (KhachHang kh : dsKH) {
                String sdt = kh.getSoDienThoai() != null ? kh.getSoDienThoai() : "";
                listPanel.add(taoDongPopup(
                        "<html><b>" + kh.getHoTen() + "</b> <font color='#7A8CA0'>" + sdt + "</font></html>",
                        () -> chonKhachHang(kh)));
            }
        }

        popupKhachHang.add(listPanel);
        int totalRows = 1 + Math.max(1, dsKH.size());
        int width = Math.max(txtSearchKH.getWidth(), 280);
        popupKhachHang.setPopupSize(new Dimension(width, Math.min(totalRows * 34 + 8, 360)));
        popupKhachHang.show(txtSearchKH, 0, txtSearchKH.getHeight());
        txtSearchKH.requestFocusInWindow();
    }

    private List<DichVuItem> truyVanTop10DichVu(String keyword) {
        List<DichVuItem> result = new ArrayList<>();
        Connection con = ConnectDB.getConnection();
        if (con == null)
            return result;

        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        String sql = hasKeyword
                ? "SELECT TOP 10 maDV, tenDV, giaDichVu FROM DichVu WHERE tenDV LIKE ? OR maDV LIKE ? ORDER BY maDV ASC"
                : "SELECT TOP 10 maDV, tenDV, giaDichVu FROM DichVu ORDER BY maDV ASC";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + keyword + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BigDecimal gia = rs.getBigDecimal("giaDichVu");
                    result.add(new DichVuItem(
                            rs.getString("maDV"),
                            rs.getString("tenDV"),
                            gia != null ? gia : BigDecimal.ZERO));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    private void hienThiPopupDichVu(String keyword) {
        if (!txtSearchDV.isShowing())
            return;
        popupDichVu.removeAll();

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);

        List<DichVuItem> dsDV = truyVanTop10DichVu(keyword);
        if (dsDV.isEmpty()) {
            JLabel emptyLbl = new JLabel("  Không có dịch vụ (kiểm tra bảng/cột DichVu trong SQL Server)");
            emptyLbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
            emptyLbl.setForeground(MAU_CHU_PHU);
            emptyLbl.setBorder(new EmptyBorder(6, 10, 6, 10));
            listPanel.add(emptyLbl);
        } else {
            for (DichVuItem dv : dsDV) {
                listPanel.add(taoDongPopup(
                        "<html><b>" + dv.tenDV + "</b> <font color='#1D6CDB'>• "
                                + dfTien.format(dv.donGia) + " đ</font></html>",
                        () -> {
                            themDichVuVaoBangTam(dv);
                            dangCapNhatTextDV = true;
                            try {
                                txtSearchDV.setText("");
                            } finally {
                                dangCapNhatTextDV = false;
                            }
                            popupDichVu.setVisible(false);
                        }));
            }
        }

        popupDichVu.add(listPanel);
        int width = Math.max(txtSearchDV.getWidth(), 280);
        popupDichVu.setPopupSize(new Dimension(width, Math.min(Math.max(1, dsDV.size()) * 34 + 8, 350)));
        popupDichVu.show(txtSearchDV, 0, txtSearchDV.getHeight());
        txtSearchDV.requestFocusInWindow();
    }

    private void themDichVuVaoBangTam(DichVuItem dv) {
        boolean daCo = false;
        for (int i = 0; i < modelHoaDonTam.getRowCount(); i++) {
            String loai = modelHoaDonTam.getValueAt(i, 0).toString();
            String maVaTen = modelHoaDonTam.getValueAt(i, 1).toString();
            if ("DV".equals(loai) && maVaTen.startsWith(dv.maDV + " • ")) {
                int slMoi = Integer.parseInt(modelHoaDonTam.getValueAt(i, 2).toString()) + 1;
                modelHoaDonTam.setValueAt(slMoi, i, 2);
                modelHoaDonTam.setValueAt(dv.donGia.multiply(BigDecimal.valueOf(slMoi)).toString(), i, 4);
                daCo = true;
                break;
            }
        }
        if (!daCo) {
            Object[] row = { "DV", dv.maDV + " • " + dv.tenDV, 1, dv.donGia.toString(), dv.donGia.toString(), "🗑" };
            modelHoaDonTam.addRow(row);
        }
        tinhToanTienHoaDon();
        capNhatThongKeGio();
    }

    private JPanel taoCotPhaiPOS() {
        JPanel cardHD = new JPanel(new BorderLayout(0, 10));
        cardHD.setBackground(MAU_THE_TRANG);
        cardHD.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        String[] cols = { "Loại", "Mặt hàng / Dịch vụ", "Số lượng", "Đơn giá", "Tổng cộng", "Xóa" };
        modelHoaDonTam = new DefaultTableModel(new Object[][] {}, cols) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tableHoaDonTam = new JTable(modelHoaDonTam);
        tableHoaDonTam.setRowHeight(40);
        tableHoaDonTam.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tableHoaDonTam.setShowGrid(false);
        tableHoaDonTam.setIntercellSpacing(new Dimension(0, 1));
        tableHoaDonTam.setSelectionBackground(new Color(246, 249, 253));
        tableHoaDonTam.setSelectionForeground(MAU_CHU_CHINH);

        JTableHeader header = tableHoaDonTam.getTableHeader();
        header.setPreferredSize(new Dimension(0, 38));
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(MAU_HEADER_BANG);
        header.setForeground(MAU_CHU_CHINH);
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer centerAlign = new DefaultTableCellRenderer();
        centerAlign.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);

        tableHoaDonTam.getColumnModel().getColumn(0).setCellRenderer(centerAlign);
        tableHoaDonTam.getColumnModel().getColumn(0).setPreferredWidth(45);
        tableHoaDonTam.getColumnModel().getColumn(1).setPreferredWidth(185);
        tableHoaDonTam.getColumnModel().getColumn(2).setCellRenderer(new StepperSoLuongRenderer());
        tableHoaDonTam.getColumnModel().getColumn(2).setPreferredWidth(115);
        tableHoaDonTam.getColumnModel().getColumn(3).setCellRenderer(rightAlign);
        tableHoaDonTam.getColumnModel().getColumn(3).setPreferredWidth(85);
        tableHoaDonTam.getColumnModel().getColumn(4).setCellRenderer(rightAlign);
        tableHoaDonTam.getColumnModel().getColumn(4).setPreferredWidth(95);
        tableHoaDonTam.getColumnModel().getColumn(5).setCellRenderer(new TrashActionRenderer());
        tableHoaDonTam.getColumnModel().getColumn(5).setPreferredWidth(48);

        tableHoaDonTam.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tableHoaDonTam.rowAtPoint(e.getPoint());
                int col = tableHoaDonTam.columnAtPoint(e.getPoint());
                if (row < 0)
                    return;

                if (col == 2) {
                    Rectangle cellRect = tableHoaDonTam.getCellRect(row, col, false);
                    int clickX = e.getX() - cellRect.x;
                    int third = cellRect.width / 3;

                    if (clickX < third) {
                        giamSoLuongDong(row);
                    } else if (clickX > third * 2) {
                        tangSoLuongDong(row);
                    }
                } else if (col == 5) {
                    modelHoaDonTam.removeRow(row);
                    tinhToanTienHoaDon();
                    capNhatThongKeGio();
                }
            }
        });

        JScrollPane spTable = new JScrollPane(tableHoaDonTam);
        spTable.getViewport().setBackground(MAU_THE_TRANG);
        spTable.setBorder(new LineBorder(MAU_VIEN, 1, true));
        cardHD.add(spTable, BorderLayout.CENTER);

        JPanel pBottomPosnic = new JPanel(new GridLayout(1, 2, 14, 0));
        pBottomPosnic.setOpaque(false);
        pBottomPosnic.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, MAU_VIEN),
                new EmptyBorder(12, 0, 0, 0)));

        JPanel pLeftSummary = new JPanel();
        pLeftSummary.setLayout(new BoxLayout(pLeftSummary, BoxLayout.Y_AXIS));
        pLeftSummary.setOpaque(false);

        lblThongKeGio = new JLabel("  Mặt hàng: 0  ·  Dòng: 0  ");
        lblThongKeGio.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblThongKeGio.setForeground(MAU_CHU_CHINH);
        lblThongKeGio.setOpaque(true);
        lblThongKeGio.setBackground(new Color(244, 247, 251));
        lblThongKeGio.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        lblThongKeGio.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pNutPosnic = new JPanel(new BorderLayout(8, 0));
        pNutPosnic.setOpaque(false);
        pNutPosnic.setAlignmentX(Component.LEFT_ALIGNMENT);
        pNutPosnic.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        btnLamMoiGio = new JButton("↻");
        btnLamMoiGio.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnLamMoiGio.setPreferredSize(new Dimension(54, 44));
        btnLamMoiGio.setBackground(new Color(242, 245, 249));
        btnLamMoiGio.setForeground(MAU_CHU_PHU);
        btnLamMoiGio.setFocusPainted(false);
        btnLamMoiGio.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLamMoiGio.setToolTipText("Xóa giỏ hàng tạm");

        btnMoThanhToan = new JButton("TRẢ TIỀN");
        apDungStyleNut(btnMoThanhToan, MAU_CAM, MAU_CHU_CHINH);
        btnMoThanhToan.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnMoThanhToan.setPreferredSize(new Dimension(160, 44));

        pNutPosnic.add(btnLamMoiGio, BorderLayout.WEST);
        pNutPosnic.add(btnMoThanhToan, BorderLayout.CENTER);

        pLeftSummary.add(lblThongKeGio);
        pLeftSummary.add(Box.createVerticalGlue());
        pLeftSummary.add(Box.createVerticalStrut(12));
        pLeftSummary.add(pNutPosnic);

        JPanel pRightSummary = new JPanel(new GridLayout(3, 2, 6, 8));
        pRightSummary.setBackground(new Color(250, 252, 255));
        pRightSummary.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(10, 12, 10, 12)));

        JLabel lblTextTongPhu = new JLabel("Tổng phụ (chưa VAT):");
        lblTextTongPhu.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTextTongPhu.setForeground(MAU_CHU_CHINH);

        lblTienHang = new JLabel("0 đ", SwingConstants.RIGHT);
        lblTienHang.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTienHang.setForeground(MAU_XANH_DUONG);

        JLabel lblTextThue = new JLabel("Thuế VAT (10%):");
        lblTextThue.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTextThue.setForeground(MAU_CHU_PHU);

        lblTienThue = new JLabel("+ 0 đ", SwingConstants.RIGHT);
        lblTienThue.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTienThue.setForeground(MAU_CHU_CHINH);

        JLabel lblTextTongTT = new JLabel("Tổng thanh toán:");
        lblTextTongTT.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTextTongTT.setForeground(MAU_CHU_CHINH);

        lblTongTien = new JLabel("0 đ", SwingConstants.RIGHT);
        lblTongTien.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTongTien.setForeground(MAU_XANH_DUONG);

        pRightSummary.add(lblTextTongPhu);
        pRightSummary.add(lblTienHang);
        pRightSummary.add(lblTextThue);
        pRightSummary.add(lblTienThue);
        pRightSummary.add(lblTextTongTT);
        pRightSummary.add(lblTongTien);

        pBottomPosnic.add(pLeftSummary);
        pBottomPosnic.add(pRightSummary);

        cardHD.add(pBottomPosnic, BorderLayout.SOUTH);

        btnLamMoiGio.addActionListener(this);
        btnMoThanhToan.addActionListener(this);
        txtSearchSP.addActionListener(e -> themSanPhamVaoBangTam());

        return cardHD;
    }

    // =========================================================================
    // MÀN HÌNH 2: THANH TOÁN 3 CỘT (DENOMINATION | SALE SUMMARY | PAYMENT)
    // =========================================================================
    private JPanel taoManHinhThanhToan3Cot() {
        JPanel wrapper = new JPanel(new GridLayout(1, 3, 16, 0));
        wrapper.setOpaque(false);

        JPanel col1 = new JPanel(new BorderLayout(0, 12));
        col1.setOpaque(false);

        JPanel panelMenhGiaCard = new JPanel(new BorderLayout(0, 10));
        panelMenhGiaCard.setBackground(MAU_THE_TRANG);
        panelMenhGiaCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        JLabel lblTitleDenom = new JLabel("CHỌN NHANH TIỀN KHÁCH ĐƯA", SwingConstants.CENTER);
        lblTitleDenom.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTitleDenom.setForeground(MAU_CHU_CHINH);
        lblTitleDenom.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MAU_VIEN));
        panelMenhGiaCard.add(lblTitleDenom, BorderLayout.NORTH);

        JPanel gridMenhGia = new JPanel(new GridLayout(0, 3, 8, 8));
        gridMenhGia.setOpaque(false);
        long[] menhGiaVND = { 1000, 2000, 5000, 10000, 20000, 50000, 100000, 200000, 500000 };
        dsNutMenhGia.clear();

        for (long mg : menhGiaVND) {
            JButton btnMG = new JButton(dfTien.format(mg) + " đ");
            btnMG.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnMG.setForeground(MAU_XANH_DUONG);
            btnMG.setBackground(Color.WHITE);
            btnMG.setBorder(new LineBorder(new Color(147, 197, 253), 1, true));
            btnMG.setFocusPainted(false);
            btnMG.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnMG.setPreferredSize(new Dimension(95, 38));
            btnMG.addActionListener(e -> congThemTienKhachDua(BigDecimal.valueOf(mg)));
            dsNutMenhGia.add(btnMG);
            gridMenhGia.add(btnMG);
        }
        panelMenhGiaCard.add(gridMenhGia, BorderLayout.CENTER);

        JPanel cardTienThua = new JPanel();
        cardTienThua.setLayout(new BoxLayout(cardTienThua, BoxLayout.Y_AXIS));
        cardTienThua.setBackground(MAU_THE_TRANG);
        cardTienThua.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        JPanel pInputRow = new JPanel(new BorderLayout(6, 0));
        pInputRow.setOpaque(false);
        txtTienKhachDua = new JTextField();
        txtTienKhachDua.setFont(new Font("SansSerif", Font.BOLD, 15));
        txtTienKhachDua.setHorizontalAlignment(SwingConstants.RIGHT);
        txtTienKhachDua.setPreferredSize(new Dimension(140, 38));

        btnTienDu = new JButton("Tiền đủ");
        btnTienDu.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTienDu.setBackground(new Color(238, 243, 249));
        btnTienDu.setForeground(MAU_CHU_CHINH);
        btnTienDu.setFocusPainted(false);
        btnTienDu.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnXoaTienDua = new JButton("Xóa");
        btnXoaTienDua.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnXoaTienDua.setBackground(new Color(253, 237, 237));
        btnXoaTienDua.setForeground(new Color(200, 45, 50));
        btnXoaTienDua.setFocusPainted(false);
        btnXoaTienDua.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel pBtnInput = new JPanel(new GridLayout(1, 2, 4, 0));
        pBtnInput.setOpaque(false);
        pBtnInput.add(btnTienDu);
        pBtnInput.add(btnXoaTienDua);

        pInputRow.add(txtTienKhachDua, BorderLayout.CENTER);
        pInputRow.add(pBtnInput, BorderLayout.EAST);

        JPanel pRowCash = new JPanel(new BorderLayout());
        pRowCash.setOpaque(false);
        pRowCash.setBorder(new EmptyBorder(14, 0, 8, 0));
        pRowCash.add(new JLabel("Tiền mặt khách đưa:"), BorderLayout.WEST);
        lblTienKhachDuaHienThi = new JLabel("0 đ", SwingConstants.RIGHT);
        lblTienKhachDuaHienThi.setFont(new Font("SansSerif", Font.BOLD, 14));
        pRowCash.add(lblTienKhachDuaHienThi, BorderLayout.EAST);

        JPanel pRowChange = new JPanel(new BorderLayout());
        pRowChange.setOpaque(false);
        pRowChange.add(new JLabel("Tiền thừa trả khách:"), BorderLayout.WEST);
        lblTienThua = new JLabel("0 đ", SwingConstants.RIGHT);
        lblTienThua.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTienThua.setOpaque(true);
        lblTienThua.setBackground(new Color(241, 245, 249));
        lblTienThua.setBorder(new EmptyBorder(4, 10, 4, 10));
        pRowChange.add(lblTienThua, BorderLayout.EAST);

        cardTienThua.add(pInputRow);
        cardTienThua.add(pRowCash);
        cardTienThua.add(pRowChange);

        col1.add(panelMenhGiaCard, BorderLayout.NORTH);
        col1.add(cardTienThua, BorderLayout.CENTER);

        JPanel col2 = new JPanel(new BorderLayout(0, 10));
        col2.setBackground(MAU_THE_TRANG);
        col2.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        JLabel lblTitleBill = new JLabel("HÓA ĐƠN TẠM THỜI", SwingConstants.CENTER);
        lblTitleBill.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTitleBill.setForeground(MAU_CHU_CHINH);
        lblTitleBill.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MAU_VIEN));
        col2.add(lblTitleBill, BorderLayout.NORTH);

        lblBillPreview = new JLabel("", SwingConstants.CENTER);
        lblBillPreview.setVerticalAlignment(SwingConstants.TOP);

        JScrollPane scrollBill = new JScrollPane(lblBillPreview);
        scrollBill.setBorder(new LineBorder(new Color(238, 242, 246), 1, true));
        scrollBill.getViewport().setBackground(Color.WHITE);
        col2.add(scrollBill, BorderLayout.CENTER);

        JPanel col3 = new JPanel(new BorderLayout(0, 12));
        col3.setOpaque(false);

        JPanel cardPayment = new JPanel();
        cardPayment.setLayout(new BoxLayout(cardPayment, BoxLayout.Y_AXIS));
        cardPayment.setBackground(MAU_THE_TRANG);
        cardPayment.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(14, 16, 16, 16)));

        JPanel pHeaderPay = new JPanel(new BorderLayout());
        pHeaderPay.setOpaque(false);
        pHeaderPay.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel lblTitlePay = new JLabel("THANH TOÁN");
        lblTitlePay.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTitlePay.setForeground(MAU_CHU_CHINH);
        JLabel lblBadgePaid = new JLabel("Chờ xác nhận");
        lblBadgePaid.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblBadgePaid.setForeground(MAU_XANH_LA);
        pHeaderPay.add(lblTitlePay, BorderLayout.WEST);
        pHeaderPay.add(lblBadgePaid, BorderLayout.EAST);

        cardPayment.add(pHeaderPay);
        cardPayment.add(Box.createVerticalStrut(12));

        lblTongCanThanhToan = new JLabel("0 đ", SwingConstants.CENTER);
        lblTongCanThanhToan.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTongCanThanhToan.setForeground(MAU_XANH_LA);
        lblTongCanThanhToan.setOpaque(true);
        lblTongCanThanhToan.setBackground(MAU_XANH_LA_NHAT);
        lblTongCanThanhToan.setBorder(new EmptyBorder(10, 16, 10, 16));
        lblTongCanThanhToan.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTongCanThanhToan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        cardPayment.add(lblTongCanThanhToan);

        cardPayment.add(Box.createVerticalStrut(12));

        JLabel lblChonPT = new JLabel("Phương thức thanh toán:");
        lblChonPT.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblChonPT.setForeground(MAU_CHU_CHINH);
        lblChonPT.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPayment.add(lblChonPT);
        cardPayment.add(Box.createVerticalStrut(8));

        JPanel pNutPT = new JPanel(new GridLayout(1, 2, 10, 0));
        pNutPT.setOpaque(false);
        pNutPT.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        btnPhuongThucTienMat = new JButton("Tiền mặt");
        btnPhuongThucNganHang = new JButton("Ngân hàng");
        btnPhuongThucTienMat.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnPhuongThucNganHang.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnPhuongThucTienMat.setFocusPainted(false);
        btnPhuongThucNganHang.setFocusPainted(false);
        btnPhuongThucTienMat.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPhuongThucNganHang.setCursor(new Cursor(Cursor.HAND_CURSOR));

        pNutPT.add(btnPhuongThucTienMat);
        pNutPT.add(btnPhuongThucNganHang);
        cardPayment.add(pNutPT);

        cardPayment.add(Box.createVerticalStrut(12));

        panelCongThanhToanWrapper = new JPanel(new BorderLayout(0, 6));
        panelCongThanhToanWrapper.setBackground(new Color(245, 249, 255));
        panelCongThanhToanWrapper.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(191, 219, 254), 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        panelCongThanhToanWrapper.setVisible(false);
        panelCongThanhToanWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 235));

        lblQRImage = new JLabel("Đang tạo mã QR PayOS...", SwingConstants.CENTER);
        lblQRImage.setPreferredSize(new Dimension(165, 165));

        lblTrangThaiQR = new JLabel("Quét mã QR để thanh toán", SwingConstants.CENTER);
        lblTrangThaiQR.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTrangThaiQR.setForeground(MAU_CHU_CHINH);

        panelCongThanhToanWrapper.add(lblQRImage, BorderLayout.CENTER);
        panelCongThanhToanWrapper.add(lblTrangThaiQR, BorderLayout.SOUTH);
        cardPayment.add(panelCongThanhToanWrapper);

        JPanel pActionPay = new JPanel(new GridLayout(1, 2, 10, 0));
        pActionPay.setOpaque(false);
        pActionPay.setPreferredSize(new Dimension(0, 44));

        btnHuyThanhToan = new JButton("Hủy");
        apDungStyleNut(btnHuyThanhToan, Color.WHITE, MAU_CHU_PHU);
        btnHuyThanhToan.setFont(new Font("SansSerif", Font.BOLD, 14));

        btnLuuHoaDon = new JButton("Lưu");
        apDungStyleNut(btnLuuHoaDon, MAU_CAM, MAU_CHU_CHINH);
        btnLuuHoaDon.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLuuHoaDon.setCursor(new Cursor(Cursor.HAND_CURSOR));

        pActionPay.add(btnHuyThanhToan);
        pActionPay.add(btnLuuHoaDon);

        col3.add(cardPayment, BorderLayout.CENTER);
        col3.add(pActionPay, BorderLayout.SOUTH);

        wrapper.add(col1);
        wrapper.add(col2);
        wrapper.add(col3);

        btnPhuongThucTienMat.addActionListener(e -> chonPhuongThucThanhToan(HoaDon.TIEN_MAT));
        btnPhuongThucNganHang.addActionListener(e -> chonPhuongThucThanhToan(HoaDon.CHUYEN_KHOAN));
        btnTienDu.addActionListener(e -> {
            BigDecimal tong = layTongTienTam();
            txtTienKhachDua.setText(tong.setScale(0, RoundingMode.HALF_UP).toPlainString());
        });
        btnXoaTienDua.addActionListener(e -> txtTienKhachDua.setText(""));
        btnHuyThanhToan.addActionListener(e -> {
            dungTimerThanhToan();
            cardLayout.show(mainContainer, "POS_MAIN");
        });
        btnLuuHoaDon.addActionListener(this);

        txtTienKhachDua.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                tinhTienThuaThoiGianThuc();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                tinhTienThuaThoiGianThuc();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                tinhTienThuaThoiGianThuc();
            }
        });

        chonPhuongThucThanhToan(HoaDon.TIEN_MAT);
        return wrapper;
    }

    private void chonPhuongThucThanhToan(String phuongThuc) {
        this.phuongThucDangChon = phuongThuc;
        boolean laTienMat = HoaDon.TIEN_MAT.equals(phuongThuc);

        if (laTienMat) {
            btnPhuongThucTienMat.setBackground(MAU_XANH_DUONG);
            btnPhuongThucTienMat.setForeground(Color.WHITE);
            btnPhuongThucTienMat.setBorder(null);

            btnPhuongThucNganHang.setBackground(Color.WHITE);
            btnPhuongThucNganHang.setForeground(MAU_CHU_CHINH);
            btnPhuongThucNganHang.setBorder(new LineBorder(MAU_VIEN, 1, true));
        } else {
            btnPhuongThucNganHang.setBackground(MAU_XANH_DUONG);
            btnPhuongThucNganHang.setForeground(Color.WHITE);
            btnPhuongThucNganHang.setBorder(null);

            btnPhuongThucTienMat.setBackground(Color.WHITE);
            btnPhuongThucTienMat.setForeground(MAU_CHU_CHINH);
            btnPhuongThucTienMat.setBorder(new LineBorder(MAU_VIEN, 1, true));
        }

        txtTienKhachDua.setEnabled(laTienMat);
        btnTienDu.setEnabled(laTienMat);
        btnXoaTienDua.setEnabled(laTienMat);
        for (JButton b : dsNutMenhGia) {
            b.setEnabled(laTienMat);
        }
        // Chỉ cho phép bấm "Lưu" khi thanh toán tiền mặt. Với QR, hóa đơn chỉ
        // được lưu tự động sau khi PayOS xác nhận đã nhận tiền.
        btnLuuHoaDon.setEnabled(laTienMat);

        panelCongThanhToanWrapper.setVisible(!laTienMat);
        if (!laTienMat) {
            khoiTaoThanhToanPayOS();
        } else {
            dungTimerThanhToan();
        }
        tinhTienThuaThoiGianThuc();
    }

    // =========================================================================
    // ZXING + PAYOS (TẠO MÃ QR & TỰ ĐỘNG KIỂM TRA TRẠNG THÁI PAID)
    // =========================================================================
    private BufferedImage taoAnhQRTuChuoi(String noiDungQR, int size) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(noiDungQR, BarcodeFormat.QR_CODE, size, size, hints);

            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, size, size);

            g.setColor(Color.BLACK);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    if (bitMatrix.get(x, y)) {
                        g.fillRect(x, y, 1, 1);
                    }
                }
            }
            g.dispose();
            return image;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String hmacSha256Hex(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : rawHmac) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private String extractJsonString(String json, String field) {
        Matcher m = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private void dungTimerThanhToan() {
        if (timerKiemTraThanhToan != null) {
            timerKiemTraThanhToan.stop();
            timerKiemTraThanhToan = null;
        }
    }

    private void khoiTaoThanhToanPayOS() {
        dungTimerThanhToan();
        orderCodeHienTai = -1L;

        if (laRong(PAYOS_CLIENT_ID) || laRong(PAYOS_API_KEY) || laRong(PAYOS_CHECKSUM_KEY)) {
            lblQRImage.setIcon(null);
            lblQRImage.setText("Chưa cấu hình PayOS");
            lblTrangThaiQR.setForeground(new Color(200, 45, 50));
            lblTrangThaiQR.setText("Thiếu biến môi trường PAYOS_CLIENT_ID / PAYOS_API_KEY / PAYOS_CHECKSUM_KEY.");
            JOptionPane.showMessageDialog(this,
                    "Chưa cấu hình PayOS. Vui lòng đặt các biến môi trường:\n"
                            + "PAYOS_CLIENT_ID, PAYOS_API_KEY, PAYOS_CHECKSUM_KEY.",
                    "Thiếu cấu hình PayOS", JOptionPane.ERROR_MESSAGE);
            return;
        }

        BigDecimal tongTien = layTongTienTamLamTron();
        long amount = tongTien.longValue();
        long orderCode = Long.parseLong(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"))
                        + String.format("%02d", (int) (Math.random() * 90) + 10));
        String rawDesc = (maHDTam != null && !maHDTam.isEmpty()) ? maHDTam : ("ORD" + orderCode);
        String description = rawDesc.length() > 25 ? rawDesc.substring(0, 25) : rawDesc;

        lblQRImage.setIcon(null);
        lblQRImage.setText("Đang tạo mã QR PayOS...");
        lblTrangThaiQR.setForeground(MAU_CHU_CHINH);
        lblTrangThaiQR.setText("Số tiền: " + dfTien.format(tongTien) + " đ • Đang chờ...");

        new SwingWorker<String, Void>() {
            private String loiPayOS = "";

            @Override
            protected String doInBackground() {
                try {
                    String cancelUrl = PAYOS_CANCEL_URL;
                    String returnUrl = PAYOS_RETURN_URL;

                    String rawSign = "amount=" + amount
                            + "&cancelUrl=" + cancelUrl
                            + "&description=" + description
                            + "&orderCode=" + orderCode
                            + "&returnUrl=" + returnUrl;
                    String signature = hmacSha256Hex(rawSign, PAYOS_CHECKSUM_KEY);

                    String jsonBody = String.format(Locale.US,
                            "{\"orderCode\":%d,\"amount\":%d,\"description\":\"%s\",\"cancelUrl\":\"%s\",\"returnUrl\":\"%s\",\"signature\":\"%s\"}",
                            orderCode, amount, description, cancelUrl, returnUrl, signature);

                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create("https://api-merchant.payos.vn/v2/payment-requests"))
                            .header("Content-Type", "application/json")
                            .header("x-client-id", PAYOS_CLIENT_ID)
                            .header("x-api-key", PAYOS_API_KEY)
                            .timeout(Duration.ofSeconds(12))
                            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();

                    HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                    if (res.statusCode() != 200) {
                        loiPayOS = "HTTP " + res.statusCode();
                        return null;
                    }

                    String body = res.body();
                    String code = extractJsonString(body, "code");
                    if (!"00".equals(code)) {
                        String desc = extractJsonString(body, "desc");
                        loiPayOS = desc != null ? desc : "Lỗi PayOS";
                        return null;
                    }

                    String qrData = extractJsonString(body, "qrCode");
                    if (qrData == null || qrData.isEmpty()) {
                        qrData = extractJsonString(body, "checkoutUrl");
                    }
                    return qrData;
                } catch (Exception ex) {
                    ex.printStackTrace();
                    loiPayOS = ex.getClass().getSimpleName();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    String qrData = get();
                    if (qrData != null && !qrData.isEmpty()) {
                        BufferedImage qrImg = taoAnhQRTuChuoi(qrData, 165);
                        if (qrImg != null) {
                            lblQRImage.setText("");
                            lblQRImage.setIcon(new ImageIcon(qrImg));
                            orderCodeHienTai = orderCode;
                            lblTrangThaiQR.setText("Quét mã & chờ xác nhận tự động...");
                            batDauPollingTrangThaiPayOS(orderCode);
                            return;
                        }
                    }
                    lblQRImage.setText("Không tạo được QR (" + loiPayOS + ")");
                    lblTrangThaiQR.setText("Kiểm tra Client ID / API Key / Checksum");
                } catch (Exception ex) {
                    lblQRImage.setText("Lỗi tạo QR");
                }
            }
        }.execute();
    }

    private void batDauPollingTrangThaiPayOS(long orderCode) {
        dungTimerThanhToan();
        final int[] lanQuet = { 0 };
        final int[] loiLienTiep = { 0 };
        final int TOI_DA_LAN = 300; // ~15 phút với chu kỳ 3 giây
        final int TOI_DA_LOI = 5; // số lần lỗi mạng liên tiếp trước khi dừng
        timerKiemTraThanhToan = new Timer(3000, evt -> {
            if (orderCode != orderCodeHienTai || !HoaDon.CHUYEN_KHOAN.equals(phuongThucDangChon)) {
                dungTimerThanhToan();
                return;
            }
            lanQuet[0]++;
            if (lanQuet[0] > TOI_DA_LAN) {
                dungTimerThanhToan();
                lblTrangThaiQR.setForeground(new Color(200, 45, 50));
                lblTrangThaiQR.setText("Hết thời gian chờ thanh toán. Vui lòng thử lại.");
                return;
            }
            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {
                    try {
                        HttpRequest req = HttpRequest.newBuilder()
                                .uri(URI.create("https://api-merchant.payos.vn/v2/payment-requests/" + orderCode))
                                .header("x-client-id", PAYOS_CLIENT_ID)
                                .header("x-api-key", PAYOS_API_KEY)
                                .timeout(Duration.ofSeconds(8))
                                .GET()
                                .build();
                        HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                        if (res.statusCode() == 200) {
                            return extractJsonString(res.body(), "status");
                        }
                    } catch (Exception ignored) {
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        String status = get();
                        if (status == null) {
                            loiLienTiep[0]++;
                            if (loiLienTiep[0] >= TOI_DA_LOI) {
                                dungTimerThanhToan();
                                lblTrangThaiQR.setForeground(new Color(200, 45, 50));
                                lblTrangThaiQR.setText("Mất kết nối tới PayOS. Kiểm tra mạng/thông tin cấu hình.");
                            }
                            return;
                        }
                        loiLienTiep[0] = 0;
                        if ("PAID".equalsIgnoreCase(status) && !dangTuDongLuu && !dangLuuHoaDon) {
                            dungTimerThanhToan();
                            dangTuDongLuu = true;
                            lblTrangThaiQR.setForeground(MAU_XANH_LA);
                            lblTrangThaiQR.setText("Đã nhận tiền! Đang lưu hóa đơn...");
                            try {
                                xuLyLuuHoaDon(true);
                            } finally {
                                dangTuDongLuu = false;
                            }
                        } else if ("CANCELLED".equalsIgnoreCase(status) || "EXPIRED".equalsIgnoreCase(status)) {
                            dungTimerThanhToan();
                            lblTrangThaiQR.setForeground(new Color(200, 45, 50));
                            lblTrangThaiQR.setText("Giao dịch đã hủy hoặc hết hạn.");
                        }
                    } catch (Exception ignored) {
                    }
                }
            }.execute();
        });
        timerKiemTraThanhToan.start();
    }

    private void congThemTienKhachDua(BigDecimal soTienCong) {
        BigDecimal hienTai = BigDecimal.ZERO;
        try {
            String raw = txtTienKhachDua.getText().trim().replace(",", "");
            if (!raw.isEmpty()) {
                hienTai = new BigDecimal(raw);
            }
        } catch (Exception ignored) {
        }
        BigDecimal moi = hienTai.add(soTienCong);
        txtTienKhachDua.setText(moi.setScale(0, RoundingMode.HALF_UP).toPlainString());
    }

    private void capNhatHoaDonTamThoiPreview() {
        BigDecimal tongGomVAT = layTongTienTam();
        BigDecimal tienHang = tongGomVAT.divide(new BigDecimal("1.1"), 2, RoundingMode.HALF_UP);
        BigDecimal thueVAT = tongGomVAT.subtract(tienHang);

        String tenKH = khachHangHienTai != null ? khachHangHienTai.getHoTen() : "Khách vãng lai";
        String sdtKH = (khachHangHienTai != null && khachHangHienTai.getSoDienThoai() != null
                && !khachHangHienTai.getSoDienThoai().isEmpty())
                        ? khachHangHienTai.getSoDienThoai()
                        : "---";
        String thoiGian = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        StringBuilder sb = new StringBuilder();
        sb.append("<html><div style='width:250px; font-family:SansSerif; color:#123958; padding:8px;'>");
        sb.append("<center><b style='font-size:15px;'>").append(TEN_CUA_HANG).append("</b><br/>");
        sb.append("<span style='font-size:10px; color:#64748B;'>Mã dự kiến: ").append(maHDTam).append("</span><br/>");
        sb.append("<span style='font-size:10px; color:#64748B;'>KH: ").append(tenKH).append(" (").append(sdtKH)
                .append(")</span><br/>");
        sb.append("<hr/><b>PHIẾU TẠM TÍNH</b><br/>");
        sb.append("<span style='font-size:10px;'>").append(thoiGian).append("</span></center><hr/>");

        sb.append("<table width='100%' style='font-size:11px;'>");
        sb.append("<tr><th align='left'>Mặt hàng</th><th align='center'>SL</th><th align='right'>Thành tiền</th></tr>");

        int tongSL = 0;
        for (int i = 0; i < modelHoaDonTam.getRowCount(); i++) {
            String ten = modelHoaDonTam.getValueAt(i, 1).toString();
            int sl = Integer.parseInt(modelHoaDonTam.getValueAt(i, 2).toString());
            BigDecimal tt = new BigDecimal(modelHoaDonTam.getValueAt(i, 4).toString());
            tongSL += sl;

            sb.append("<tr>")
                    .append("<td>").append(ten).append("</td>")
                    .append("<td align='center'>").append(sl).append("</td>")
                    .append("<td align='right'>").append(dfTien.format(tt)).append(" đ</td>")
                    .append("</tr>");
        }
        sb.append("</table><hr/>");

        sb.append("<table width='100%' style='font-size:11px;'>");
        sb.append("<tr><td>Tạm tính:</td><td align='right'>").append(dfTien.format(tienHang)).append(" đ</td></tr>");
        sb.append("<tr><td>Thuế VAT (10%):</td><td align='right'>").append(dfTien.format(thueVAT))
                .append(" đ</td></tr>");
        sb.append("<tr><td><b style='font-size:13px;'>TỔNG CỘNG:</b></td><td align='right'><b style='font-size:14px;'>")
                .append(dfTien.format(tongGomVAT)).append(" đ</b></td></tr>");
        sb.append("<tr><td>Tổng số lượng:</td><td align='right'>").append(tongSL).append("</td></tr>");
        sb.append(
                "</table><br/><center><i style='font-size:10px; color:#64748B;'>Cảm ơn quý khách đã mua sắm!</i></center>");
        sb.append("</div></html>");

        lblBillPreview.setText(sb.toString());
        lblTongCanThanhToan.setText(dfTien.format(tongGomVAT) + " đ");
    }

    private static class StepperSoLuongRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            JPanel panel = new JPanel(new GridLayout(1, 3, 2, 0));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            panel.setBorder(new EmptyBorder(5, 8, 5, 8));

            JLabel lblMinus = new JLabel("−", SwingConstants.CENTER);
            lblMinus.setOpaque(true);
            lblMinus.setBackground(new Color(241, 245, 249));
            lblMinus.setForeground(new Color(71, 85, 105));
            lblMinus.setFont(new Font("SansSerif", Font.BOLD, 13));

            JLabel lblQty = new JLabel(value != null ? value.toString() : "1", SwingConstants.CENTER);
            lblQty.setOpaque(true);
            lblQty.setBackground(Color.WHITE);
            lblQty.setBorder(new LineBorder(new Color(203, 213, 225), 1));
            lblQty.setFont(new Font("SansSerif", Font.BOLD, 12));

            JLabel lblPlus = new JLabel("+", SwingConstants.CENTER);
            lblPlus.setOpaque(true);
            lblPlus.setBackground(new Color(232, 248, 239));
            lblPlus.setForeground(new Color(34, 160, 95));
            lblPlus.setFont(new Font("SansSerif", Font.BOLD, 13));

            panel.add(lblMinus);
            panel.add(lblQty);
            panel.add(lblPlus);
            return panel;
        }
    }

    private static class TrashActionRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            JLabel lbl = new JLabel("🗑", SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            lbl.setForeground(new Color(220, 38, 38));
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
            lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return lbl;
        }
    }

    private JPanel taoPanelFooter() {
        JLabel lblFooter = new JLabel(
                "• Quy định: Hóa đơn tự động tính thuế VAT 10% và giảm tồn kho khi thanh toán thành công.");
        lblFooter.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblFooter.setForeground(new Color(165, 115, 25));

        JPanel pFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        pFooter.setBackground(new Color(255, 248, 220));
        pFooter.setBorder(new LineBorder(new Color(245, 222, 179), 1, true));
        pFooter.add(lblFooter);
        return pFooter;
    }

    /** Nạp danh sách danh mục sản phẩm đang hoạt động vào combobox lọc. */
    private void napDanhMucSanPham() {
        dsMaLoaiSP.clear();
        cboLoaiSP.removeAllItems();
        cboLoaiSP.addItem("Tất cả danh mục");
        dsMaLoaiSP.add(null);
        try {
            LoaiSanPham_DAO loaiDao = new LoaiSanPham_DAO();
            ArrayList<LoaiSanPham> dsLoai = loaiDao.getLoaiSanPhamDangHoatDong();
            if (dsLoai != null) {
                for (LoaiSanPham lsp : dsLoai) {
                    cboLoaiSP.addItem(lsp.getTenLoai());
                    dsMaLoaiSP.add(lsp.getMaLoaiSanPham());
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void napLuoiSanPham(String filter) {
        panelGridSP.removeAll();
        ArrayList<SanPham> ds = new ArrayList<>();
        String maLoai = (cboLoaiSP != null && cboLoaiSP.getSelectedIndex() > 0
                && cboLoaiSP.getSelectedIndex() < dsMaLoaiSP.size())
                        ? dsMaLoaiSP.get(cboLoaiSP.getSelectedIndex())
                        : null;
        try {
            ArrayList<SanPham> all = sp_dao.getAllSanPham();
            if (all != null) {
                for (SanPham sp : all) {
                    boolean khopLoai = (maLoai == null)
                            || (sp.getLoaiSanPham() != null
                                    && maLoai.equals(sp.getLoaiSanPham().getMaLoaiSanPham()));
                    boolean khopTuKhoa = filter.isEmpty()
                            || sp.getMaSP().toLowerCase().contains(filter.toLowerCase())
                            || sp.getTenSP().toLowerCase().contains(filter.toLowerCase());
                    if (khopLoai && khopTuKhoa) {
                        ds.add(sp);
                    }
                }
            }
        } catch (Exception ignored) {
        }

        if (ds.isEmpty()) {
            JLabel lblEmpty = new JLabel("Không có sản phẩm để hiển thị nhanh.", SwingConstants.CENTER);
            lblEmpty.setForeground(MAU_CHU_PHU);
            panelGridSP.setLayout(new BorderLayout());
            panelGridSP.add(lblEmpty, BorderLayout.CENTER);
        } else {
            panelGridSP.setLayout(new GridLayout(0, 3, 10, 10));
            Color[] badgeColors = {
                    new Color(59, 130, 246),
                    new Color(16, 185, 129),
                    new Color(245, 158, 11),
                    new Color(99, 102, 241),
                    new Color(236, 72, 153)
            };

            for (int i = 0; i < ds.size(); i++) {
                SanPham sp = ds.get(i);
                Color avatarBg = badgeColors[i % badgeColors.length];
                panelGridSP.add(taoTheSanPhamPOS(sp, avatarBg));
            }
        }

        panelGridSP.revalidate();
        panelGridSP.repaint();
    }

    private JPanel taoTheSanPhamPOS(SanPham sp, Color avatarBg) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(new Color(250, 251, 253));
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblTen = new JLabel(sp.getTenSP(), SwingConstants.CENTER);
        lblTen.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTen.setForeground(MAU_CHU_CHINH);

        String chuCai = sp.getTenSP() != null && !sp.getTenSP().isEmpty()
                ? sp.getTenSP().substring(0, 1).toUpperCase()
                : "P";
        JLabel lblAvatar = new JLabel(chuCai, SwingConstants.CENTER);
        lblAvatar.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblAvatar.setForeground(Color.WHITE);
        lblAvatar.setOpaque(true);
        lblAvatar.setBackground(avatarBg);
        lblAvatar.setPreferredSize(new Dimension(42, 42));

        JPanel pCenter = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        pCenter.setOpaque(false);
        pCenter.add(lblAvatar);

        JPanel pBottom = new JPanel(new GridLayout(2, 1, 0, 2));
        pBottom.setOpaque(false);

        JLabel lblGia = new JLabel(dfTien.format(sp.getGiaBan()) + " đ", SwingConstants.CENTER);
        lblGia.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblGia.setForeground(MAU_XANH_DUONG);

        JLabel lblTon = new JLabel(sp.getSoLuongTon() + " tồn kho", SwingConstants.CENTER);
        lblTon.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTon.setForeground(MAU_CHU_PHU);

        pBottom.add(lblGia);
        pBottom.add(lblTon);

        card.add(lblTen, BorderLayout.NORTH);
        card.add(pCenter, BorderLayout.CENTER);
        card.add(pBottom, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(255, 250, 240));
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(MAU_CAM, 1, true),
                        new EmptyBorder(10, 10, 10, 10)));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(new Color(250, 251, 253));
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(MAU_VIEN, 1, true),
                        new EmptyBorder(10, 10, 10, 10)));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                txtSearchSP.setText(sp.getMaSP());
                themSanPhamVaoBangTam();
            }
        });

        return card;
    }

    private void capNhatThongKeGio() {
        if (lblThongKeGio == null || modelHoaDonTam == null)
            return;
        int soDong = modelHoaDonTam.getRowCount();
        int tongMatHang = 0;
        for (int i = 0; i < soDong; i++) {
            tongMatHang += Integer.parseInt(modelHoaDonTam.getValueAt(i, 2).toString());
        }
        lblThongKeGio.setText("  Mặt hàng: " + tongMatHang + "  ·  Dòng: " + soDong + "  ");
    }

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(MAU_THE_TRANG);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(10, 12, 10, 12)));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(MAU_CHU_CHINH);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lbl);
        panel.add(Box.createVerticalStrut(6));
        return panel;
    }

    private void tangSoLuongDong(int row) {
        String loai = modelHoaDonTam.getValueAt(row, 0).toString();
        String maVaTen = modelHoaDonTam.getValueAt(row, 1).toString();
        String maItem = maVaTen.split(" • ")[0];
        int slCu = Integer.parseInt(modelHoaDonTam.getValueAt(row, 2).toString());

        if ("SP".equals(loai)) {
            SanPham sp = sp_dao.getSanPhamTheoMa(maItem);
            if (sp != null && slCu + 1 > sp.getSoLuongTon()) {
                JOptionPane.showMessageDialog(this, "Vượt quá số lượng tồn kho cho phép (" + sp.getSoLuongTon() + ")!");
                return;
            }
        }

        int slMoi = slCu + 1;
        modelHoaDonTam.setValueAt(slMoi, row, 2);
        BigDecimal donGia = new BigDecimal(modelHoaDonTam.getValueAt(row, 3).toString());
        modelHoaDonTam.setValueAt(donGia.multiply(BigDecimal.valueOf(slMoi)).toString(), row, 4);
        tinhToanTienHoaDon();
        capNhatThongKeGio();
    }

    private void giamSoLuongDong(int row) {
        int slCu = Integer.parseInt(modelHoaDonTam.getValueAt(row, 2).toString());
        if (slCu > 1) {
            int slMoi = slCu - 1;
            modelHoaDonTam.setValueAt(slMoi, row, 2);
            BigDecimal donGia = new BigDecimal(modelHoaDonTam.getValueAt(row, 3).toString());
            modelHoaDonTam.setValueAt(donGia.multiply(BigDecimal.valueOf(slMoi)).toString(), row, 4);
            tinhToanTienHoaDon();
            capNhatThongKeGio();
        } else {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Số lượng là 1, bạn có muốn xóa mục này khỏi hóa đơn tạm không?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                modelHoaDonTam.removeRow(row);
                tinhToanTienHoaDon();
                capNhatThongKeGio();
            }
        }
    }

    private void themSanPhamVaoBangTam() {
        String keyword = txtSearchSP.getText().trim();
        if (keyword.isEmpty()) {
            return;
        }

        ArrayList<SanPham> dsSP = sp_dao.timSanPhamTheoMaHoacTen(keyword);
        if (dsSP.isEmpty()) {
            return;
        }

        SanPham spChon = dsSP.get(0);
        if (!spChon.isTrangThai()) {
            JOptionPane.showMessageDialog(this, "Sản phẩm này đang ở trạng thái ngừng kinh doanh!");
            return;
        }
        if (spChon.getSoLuongTon() <= 0) {
            JOptionPane.showMessageDialog(this, "Sản phẩm đã hết hàng trong kho!");
            return;
        }

        boolean daCo = false;
        for (int i = 0; i < modelHoaDonTam.getRowCount(); i++) {
            String loai = modelHoaDonTam.getValueAt(i, 0).toString();
            String maTrongBang = modelHoaDonTam.getValueAt(i, 1).toString();
            if ("SP".equals(loai) && maTrongBang.startsWith(spChon.getMaSP() + " • ")) {
                int slCu = Integer.parseInt(modelHoaDonTam.getValueAt(i, 2).toString());
                if (slCu + 1 > spChon.getSoLuongTon()) {
                    JOptionPane.showMessageDialog(this,
                            "Vượt quá số lượng tồn kho cho phép (" + spChon.getSoLuongTon() + ")!");
                    return;
                }
                modelHoaDonTam.setValueAt(slCu + 1, i, 2);
                BigDecimal donGia = spChon.getGiaBan();
                modelHoaDonTam.setValueAt(donGia.multiply(BigDecimal.valueOf(slCu + 1)).toString(), i, 4);
                daCo = true;
                break;
            }
        }

        if (!daCo) {
            BigDecimal donGia = spChon.getGiaBan();
            Object[] row = { "SP", spChon.getMaSP() + " • " + spChon.getTenSP(), 1, donGia.toString(),
                    donGia.toString(), "🗑" };
            modelHoaDonTam.addRow(row);
        }

        txtSearchSP.setText("");
        tinhToanTienHoaDon();
        capNhatThongKeGio();
    }

    private void tinhToanTienHoaDon() {
        BigDecimal tongThanhToanGomVAT = BigDecimal.ZERO;
        for (int i = 0; i < modelHoaDonTam.getRowCount(); i++) {
            BigDecimal thanhTienRow = new BigDecimal(modelHoaDonTam.getValueAt(i, 4).toString());
            tongThanhToanGomVAT = tongThanhToanGomVAT.add(thanhTienRow);
        }

        BigDecimal tienHangChuaVAT = tongThanhToanGomVAT.divide(new BigDecimal("1.1"), 2, RoundingMode.HALF_UP);
        BigDecimal tienThueVAT = tongThanhToanGomVAT.subtract(tienHangChuaVAT);

        lblTienHang.setText(dfTien.format(tienHangChuaVAT) + " đ");
        lblTienThue.setText("+ " + dfTien.format(tienThueVAT) + " đ");
        lblTongTien.setText(dfTien.format(tongThanhToanGomVAT) + " đ");

        tinhTienThuaThoiGianThuc();
    }

    private void tinhTienThuaThoiGianThuc() {
        if (txtTienKhachDua == null || lblTienThua == null)
            return;
        try {
            BigDecimal tongTien = layTongTienTam();
            String sTienDua = txtTienKhachDua.getText().trim().replace(",", "");
            if (sTienDua.isEmpty() || tongTien.compareTo(BigDecimal.ZERO) == 0) {
                lblTienKhachDuaHienThi.setText("0 đ");
                lblTienThua.setText("0 đ");
                lblTienThua.setForeground(MAU_CHU_PHU);
                return;
            }
            BigDecimal tienDua = new BigDecimal(sTienDua);
            lblTienKhachDuaHienThi.setText(dfTien.format(tienDua) + " đ");
            BigDecimal tienThua = tienDua.subtract(tongTien);
            if (tienThua.compareTo(BigDecimal.ZERO) >= 0) {
                lblTienThua.setText(dfTien.format(tienThua) + " đ");
                lblTienThua.setForeground(MAU_XANH_LA);
            } else {
                lblTienThua.setText("Chưa đủ tiền");
                lblTienThua.setForeground(new Color(200, 45, 50));
            }
        } catch (Exception e) {
            lblTienThua.setText("0 đ");
        }
    }

    private BigDecimal layTongTienTam() {
        BigDecimal tong = BigDecimal.ZERO;
        for (int i = 0; i < modelHoaDonTam.getRowCount(); i++) {
            BigDecimal thanhTien = new BigDecimal(modelHoaDonTam.getValueAt(i, 4).toString());
            tong = tong.add(thanhTien);
        }
        return tong;
    }

    /** Tổng tiền đã làm tròn đến đồng (dùng chung cho QR PayOS và hóa đơn). */
    private BigDecimal layTongTienTamLamTron() {
        return layTongTienTam().setScale(0, RoundingMode.HALF_UP);
    }

    /** Áp dụng style hiện đại cho ô nhập/combobox: bo góc, padding. */
    private void apDungStyleInput(JComponent c) {
        c.setFont(new Font("SansSerif", Font.PLAIN, 13));
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MAU_VIEN, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
    }

    /** Áp dụng style hiện đại + hover cho nút hành động. */
    private void apDungStyleNut(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1, true),
                new EmptyBorder(8, 16, 8, 16)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
    }

    private static boolean laRong(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String layMaNhanVienMacDinh() {
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        String maNV = null;
        try {
            String sql = "SELECT TOP 1 maNV FROM NhanVien";
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                maNV = rs.getString("maNV");
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return (maNV != null) ? maNV : "NV001";
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();

        if (o.equals(btnLamMoiGio)) {
            if (modelHoaDonTam.getRowCount() > 0) {
                int c = JOptionPane.showConfirmDialog(this, "Xóa toàn bộ mặt hàng trong hóa đơn tạm?", "Xác nhận",
                        JOptionPane.YES_NO_OPTION);
                if (c == JOptionPane.YES_OPTION) {
                    modelHoaDonTam.setRowCount(0);
                    tinhToanTienHoaDon();
                    capNhatThongKeGio();
                }
            }
        } else if (o.equals(btnMoThanhToan)) {
            if (khachHangHienTai == null && !daChonKhachVangLai) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn khách hàng hoặc 'Khách vãng lai' trước khi thanh toán!");
                txtSearchKH.requestFocus();
                return;
            }
            if (modelHoaDonTam.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Hóa đơn tạm chưa có sản phẩm hoặc dịch vụ nào!");
                return;
            }
            if (layTongTienTam().compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Tổng tiền phải lớn hơn 0 mới có thể thanh toán!");
                return;
            }

            String yyMMdd = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
            int stt = hd_dao.demSoLuongHoaDonTrongNgay(yyMMdd) + 1;
            maHDTam = "HD" + yyMMdd + String.format("%03d", stt);

            txtTienKhachDua.setText("");
            chonPhuongThucThanhToan(HoaDon.TIEN_MAT);
            capNhatHoaDonTamThoiPreview();
            cardLayout.show(mainContainer, "POS_PAYMENT");

        } else if (o.equals(btnLuuHoaDon)) {
            xuLyLuuHoaDon(false);
        }
    }

    private void xuLyLuuHoaDon(boolean tuDongSauQR) {
        if (dangLuuHoaDon) {
            return;
        }
        dangLuuHoaDon = true;
        btnLuuHoaDon.setEnabled(false);
        try {
            // Chặn lưu thủ công khi đang chọn thanh toán QR: hóa đơn chỉ lưu sau khi
            // PayOS xác nhận đã nhận tiền (luồng tự động, tuDongSauQR = true).
            if (!tuDongSauQR && HoaDon.CHUYEN_KHOAN.equals(phuongThucDangChon)) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng quét mã QR để thanh toán.\nHóa đơn sẽ tự động lưu khi PayOS xác nhận đã nhận tiền.",
                        "Chưa thanh toán", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (khachHangHienTai == null && !daChonKhachVangLai) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn khách hàng hoặc 'Khách vãng lai' trước khi thanh toán!");
                return;
            }

            if (HoaDon.TIEN_MAT.equals(phuongThucDangChon)) {
                String sTienDua = txtTienKhachDua.getText().trim().replace(",", "");
                if (sTienDua.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập hoặc chọn số tiền khách đưa!");
                    txtTienKhachDua.requestFocus();
                    return;
                }
                try {
                    BigDecimal tienDua = new BigDecimal(sTienDua);
                    BigDecimal tongTien = layTongTienTamLamTron();
                    if (tienDua.compareTo(tongTien) < 0) {
                        JOptionPane.showMessageDialog(this, "Số tiền khách đưa không đủ để thanh toán!");
                        txtTienKhachDua.requestFocus();
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Số tiền khách đưa không hợp lệ!");
                    txtTienKhachDua.requestFocus();
                    return;
                }
            }

            String yyMMdd = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
            String maHD = (maHDTam != null && !maHDTam.isEmpty())
                    ? maHDTam
                    : "HD" + yyMMdd + String.format("%03d", hd_dao.demSoLuongHoaDonTrongNgay(yyMMdd) + 1);

            try {
                dungTimerThanhToan();

                LocalDateTime ngayLap = LocalDateTime.now();
                NhanVien nv = new NhanVien();
                nv.setMaNV(layMaNhanVienMacDinh());
                HoaDon hd = new HoaDon();
                hd.setMaHD(maHD);
                hd.setNgayLap(ngayLap);
                hd.setTrangThai("Đã thanh toán");
                hd.setPhuongThucTT(phuongThucDangChon);
                hd.setKhachHang(khachHangHienTai);
                hd.setNhanVien(nv);

                if (HoaDon.TIEN_MAT.equals(phuongThucDangChon)) {
                    BigDecimal tienDua = new BigDecimal(txtTienKhachDua.getText().trim().replace(",", ""));
                    hd.setTienKhachDua(tienDua);
                    hd.setTienThua(tienDua.subtract(layTongTienTamLamTron()));
                }

                hd.setTongTien(layTongTienTamLamTron());

                ArrayList<Object[]> dsChiTietSP = new ArrayList<>();
                ArrayList<Object[]> dsChiTietDV = new ArrayList<>();

                for (int i = 0; i < modelHoaDonTam.getRowCount(); i++) {
                    String loai = modelHoaDonTam.getValueAt(i, 0).toString();
                    String maVaTen = modelHoaDonTam.getValueAt(i, 1).toString();
                    String maItem = maVaTen.split(" • ")[0];
                    int soLuong = Integer.parseInt(modelHoaDonTam.getValueAt(i, 2).toString());
                    BigDecimal donGia = new BigDecimal(modelHoaDonTam.getValueAt(i, 3).toString());

                    if ("SP".equals(loai)) {
                        dsChiTietSP.add(new Object[] { maItem, soLuong, donGia });
                    } else if ("DV".equals(loai)) {
                        dsChiTietDV.add(new Object[] { maItem, soLuong, donGia });
                    }
                }

                boolean kq = hd_dao.themHoaDon(hd, dsChiTietSP, dsChiTietDV);

                if (kq) {
                    resetSauKhiThanhToan();
                    hienThiPopupThanhCong(maHD);
                } else {
                    String canhBaoPayOS = tuDongSauQR
                            ? "\n(Lưu ý: PayOS đã nhận tiền cho mã đơn " + orderCodeHienTai
                                    + " - Hãy kiểm tra DB và bấm 'Lưu' lại!)"
                            : "";
                    JOptionPane.showMessageDialog(this,
                            "Lưu hóa đơn " + maHD + " thất bại! Lỗi cơ sở dữ liệu." + canhBaoPayOS,
                            "Lỗi lưu hóa đơn", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                String canhBaoPayOS = tuDongSauQR
                        ? "\n(Lưu ý: PayOS đã nhận tiền cho mã đơn " + orderCodeHienTai
                                + " - Không quét lại QR, hãy bấm 'Lưu' sau khi sửa lỗi!)"
                        : "";
                JOptionPane.showMessageDialog(this,
                        "Đã xảy ra lỗi trong quá trình thanh toán: " + ex.getMessage() + canhBaoPayOS,
                        "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
            }
        } finally {
            dangLuuHoaDon = false;
            btnLuuHoaDon.setEnabled(HoaDon.TIEN_MAT.equals(phuongThucDangChon));
        }
    }

    /** Popup báo thanh toán thành công, tự tắt sau 5 giây hoặc khi bấm "Đóng". */
    private void hienThiPopupThanhCong(String maHD) {
        final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Thanh toán thành công",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(232, 248, 239));
        panel.setBorder(new LineBorder(MAU_XANH_LA, 2, true));

        JLabel lblIcon = new JLabel("✓");
        lblIcon.setFont(new Font("SansSerif", Font.BOLD, 42));
        lblIcon.setForeground(MAU_XANH_LA);
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel("Thanh toán thành công");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(MAU_XANH_LA);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblHD = new JLabel("Mã hóa đơn: " + maHD);
        lblHD.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblHD.setForeground(MAU_CHU_CHINH);
        lblHD.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnDong = new JButton("Đóng");
        btnDong.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnDong.setBackground(MAU_XANH_LA);
        btnDong.setForeground(Color.WHITE);
        btnDong.setFocusPainted(false);
        btnDong.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDong.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalStrut(10));
        panel.add(lblIcon);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblTitle);
        panel.add(Box.createVerticalStrut(8));
        panel.add(lblHD);
        panel.add(Box.createVerticalStrut(14));
        panel.add(btnDong);

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        final javax.swing.Timer timerTat = new javax.swing.Timer(5000, e -> dialog.dispose());
        timerTat.setRepeats(false);
        timerTat.start();

        btnDong.addActionListener(e -> {
            timerTat.stop();
            dialog.dispose();
        });
        dialog.setVisible(true);
    }

    private void resetSauKhiThanhToan() {
        modelHoaDonTam.setRowCount(0);
        khachHangHienTai = null;
        daChonKhachVangLai = false;
        maHDTam = "";
        orderCodeHienTai = -1L;

        dangCapNhatTextKH = true;
        dangCapNhatTextDV = true;
        try {
            txtSearchKH.setText("");
            txtSearchDV.setText("");
        } finally {
            dangCapNhatTextKH = false;
            dangCapNhatTextDV = false;
        }

        txtSearchSP.setText("");
        txtTienKhachDua.setText("");
        if (lblTrangThaiQR != null) {
            lblTrangThaiQR.setForeground(MAU_CHU_CHINH);
        }
        lblInfoKH.setText(
                "<html><b>Chưa chọn khách hàng nào</b> <font color='#7A8CA0'>• Bấm vào ô trên để chọn từ CSDL</font></html>");
        tinhToanTienHoaDon();
        capNhatThongKeGio();
        napLuoiSanPham(txtSearchSP.getText().trim());
        cardLayout.show(mainContainer, "POS_MAIN");
    }
}