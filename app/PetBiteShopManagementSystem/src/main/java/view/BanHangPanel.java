package view;

import connectDB.ConnectDB;
import dao.HoaDon_DAO;
import dao.KhachHang_DAO;
import dao.SanPham_DAO;
import entity.HoaDon;
import entity.KhachHang;
import entity.NhanVien;
import entity.SanPham;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.imageio.ImageIO;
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

    // Cấu hình VietQR động
    private static final String VIETQR_BANK_ID = "MB";
    private static final String VIETQR_ACCOUNT_NO = "989298112222";
    private static final String VIETQR_ACCOUNT_NAME = "NGUYEN HUU PHUOC";

    private final DecimalFormat dfTien = new DecimalFormat("#,##0");

    // CardLayout chuyển đổi giữa màn hình Bán hàng POS và màn hình Thanh toán 3 cột
    private CardLayout cardLayout;
    private JPanel mainContainer;

    // Thành phần màn hình POS chính
    private JTextField txtSearchKH, txtSearchSP;
    private JButton btnThemKH, btnThemSP, btnXemDS, btnLamMoiGio, btnMoThanhToan;
    private JTable tableHoaDonTam;
    private DefaultTableModel modelHoaDonTam;
    private JPanel panelGridSP;
    private JLabel lblTienHang, lblTienThue, lblTongTien, lblInfoKH, lblThongKeGio;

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

    private KhachHang_DAO kh_dao;
    private SanPham_DAO sp_dao;
    private HoaDon_DAO hd_dao;
    private KhachHang khachHangHienTai = null;

    public BanHangPanel() {
        try {
            ConnectDB.getInstance().connect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        kh_dao = new KhachHang_DAO();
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

        // Card Khách hàng
        JPanel cardKH = createCardPanel("Khách hàng (Nhập SĐT rồi nhấn Enter)");
        txtSearchKH = new JTextField();
        txtSearchKH.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSearchKH.setPreferredSize(new Dimension(210, 36));
        txtSearchKH.setToolTipText("Nhập số điện thoại khách hàng");

        btnThemKH = createLargeOrangeButton("+ Thêm KH");

        JPanel pKHRow = new JPanel(new BorderLayout(8, 0));
        pKHRow.setOpaque(false);
        pKHRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pKHRow.add(txtSearchKH, BorderLayout.CENTER);
        pKHRow.add(btnThemKH, BorderLayout.EAST);
        cardKH.add(pKHRow);

        lblInfoKH = new JLabel("<html><b>Chưa chọn khách hàng nào</b> <font color='#7A8CA0'>• Nhập SĐT để tìm hoặc thêm mới</font></html>");
        lblInfoKH.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInfoKH.setForeground(MAU_CHU_CHINH);
        lblInfoKH.setBorder(new EmptyBorder(8, 0, 0, 0));
        lblInfoKH.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardKH.add(lblInfoKH);

        blockTopLeft.add(cardKH);
        blockTopLeft.add(Box.createVerticalStrut(10));

        // Card Mặt hàng & Dịch vụ
        JPanel cardTimSP = createCardPanel("Mặt hàng & Dịch vụ");
        txtSearchSP = new JTextField();
        txtSearchSP.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSearchSP.setPreferredSize(new Dimension(180, 36));
        txtSearchSP.setToolTipText("Nhập mã hoặc tên sản phẩm");

        btnThemSP = createLargeOrangeButton("+ Thêm");
        btnXemDS = new JButton("Xem DS");
        btnXemDS.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnXemDS.setBackground(new Color(235, 240, 247));
        btnXemDS.setForeground(MAU_CHU_CHINH);
        btnXemDS.setFocusPainted(false);
        btnXemDS.setPreferredSize(new Dimension(82, 36));

        JPanel pSPRow = new JPanel(new BorderLayout(6, 0));
        pSPRow.setOpaque(false);
        pSPRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pSPBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pSPBtns.setOpaque(false);
        pSPBtns.add(btnThemSP);
        pSPBtns.add(btnXemDS);

        pSPRow.add(txtSearchSP, BorderLayout.CENTER);
        pSPRow.add(pSPBtns, BorderLayout.EAST);
        cardTimSP.add(pSPRow);

        JLabel lblDVGoiY = new JLabel("Dịch vụ phát sinh: Tự động lọc lịch hẹn 'Hoàn thành' chưa thanh toán khi chọn khách hàng.");
        lblDVGoiY.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDVGoiY.setForeground(MAU_CHU_CHINH);
        lblDVGoiY.setBorder(new EmptyBorder(7, 8, 7, 8));
        lblDVGoiY.setOpaque(true);
        lblDVGoiY.setBackground(new Color(238, 245, 255));
        lblDVGoiY.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardTimSP.add(Box.createVerticalStrut(8));
        cardTimSP.add(lblDVGoiY);

        blockTopLeft.add(cardTimSP);
        cotTrai.add(blockTopLeft, BorderLayout.NORTH);

        // Lưới thẻ sản phẩm POS
        JPanel cardLuoiSP = new JPanel(new BorderLayout(0, 8));
        cardLuoiSP.setBackground(MAU_THE_TRANG);
        cardLuoiSP.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MAU_VIEN, 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));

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
            public void insertUpdate(DocumentEvent e) { napLuoiSanPham(txtSearchSP.getText().trim()); }
            @Override
            public void removeUpdate(DocumentEvent e) { napLuoiSanPham(txtSearchSP.getText().trim()); }
            @Override
            public void changedUpdate(DocumentEvent e) { napLuoiSanPham(txtSearchSP.getText().trim()); }
        });

        return cotTrai;
    }

    private JPanel taoCotPhaiPOS() {
        JPanel cardHD = new JPanel(new BorderLayout(0, 10));
        cardHD.setBackground(MAU_THE_TRANG);
        cardHD.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MAU_VIEN, 1, true),
            new EmptyBorder(14, 14, 14, 14)
        ));

        String[] cols = {"Loại", "Mặt hàng đã bán", "Số lượng", "Đơn giá", "Tổng cộng", "Xóa"};
        modelHoaDonTam = new DefaultTableModel(new Object[][]{}, cols) {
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
                if (row < 0) return;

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
            new EmptyBorder(12, 0, 0, 0)
        ));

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
            new EmptyBorder(6, 10, 6, 10)
        ));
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
        btnMoThanhToan.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnMoThanhToan.setBackground(MAU_CAM);
        btnMoThanhToan.setForeground(MAU_CHU_CHINH);
        btnMoThanhToan.setFocusPainted(false);
        btnMoThanhToan.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
            new EmptyBorder(10, 12, 10, 12)
        ));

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

        btnThemKH.addActionListener(this);
        btnThemSP.addActionListener(this);
        btnXemDS.addActionListener(this);
        btnLamMoiGio.addActionListener(this);
        btnMoThanhToan.addActionListener(this);
        txtSearchKH.addActionListener(e -> timKiemKhachHang());
        txtSearchSP.addActionListener(e -> themSanPhamVaoBangTam());

        return cardHD;
    }

    // =========================================================================
    // MÀN HÌNH 2: THANH TOÁN 3 CỘT (DENOMINATION | SALE SUMMARY | PAYMENT)
    // =========================================================================
    private JPanel taoManHinhThanhToan3Cot() {
        JPanel wrapper = new JPanel(new GridLayout(1, 3, 16, 0));
        wrapper.setOpaque(false);

        // ----- CỘT 1: MỆNH GIÁ TIỀN MẶT -----
        JPanel col1 = new JPanel(new BorderLayout(0, 12));
        col1.setOpaque(false);

        JPanel panelMenhGiaCard = new JPanel(new BorderLayout(0, 10));
        panelMenhGiaCard.setBackground(MAU_THE_TRANG);
        panelMenhGiaCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MAU_VIEN, 1, true),
            new EmptyBorder(14, 14, 14, 14)
        ));

        JLabel lblTitleDenom = new JLabel("CHỌN NHANH TIỀN KHÁCH ĐƯA", SwingConstants.CENTER);
        lblTitleDenom.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTitleDenom.setForeground(MAU_CHU_CHINH);
        lblTitleDenom.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MAU_VIEN));
        panelMenhGiaCard.add(lblTitleDenom, BorderLayout.NORTH);

        JPanel gridMenhGia = new JPanel(new GridLayout(0, 3, 8, 8));
        gridMenhGia.setOpaque(false);
        long[] menhGiaVND = {1000, 2000, 5000, 10000, 20000, 50000, 100000, 200000, 500000};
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
            new EmptyBorder(14, 14, 14, 14)
        ));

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

        // ----- CỘT 2: HÓA ĐƠN TẠM THỜI -----
        JPanel col2 = new JPanel(new BorderLayout(0, 10));
        col2.setBackground(MAU_THE_TRANG);
        col2.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MAU_VIEN, 1, true),
            new EmptyBorder(14, 14, 14, 14)
        ));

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

        // ----- CỘT 3: THANH TOÁN & VIETQR ĐỘNG -----
        JPanel col3 = new JPanel(new BorderLayout(0, 12));
        col3.setOpaque(false);

        JPanel cardPayment = new JPanel();
        cardPayment.setLayout(new BoxLayout(cardPayment, BoxLayout.Y_AXIS));
        cardPayment.setBackground(MAU_THE_TRANG);
        cardPayment.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MAU_VIEN, 1, true),
            new EmptyBorder(14, 16, 16, 16)
        ));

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

        // Khung VietQR động khi chọn phương thức Ngân hàng
        panelCongThanhToanWrapper = new JPanel(new BorderLayout(0, 6));
        panelCongThanhToanWrapper.setBackground(new Color(245, 249, 255));
        panelCongThanhToanWrapper.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(191, 219, 254), 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));
        panelCongThanhToanWrapper.setVisible(false);
        panelCongThanhToanWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 235));

        lblQRImage = new JLabel("Đang tạo mã VietQR...", SwingConstants.CENTER);
        lblQRImage.setPreferredSize(new Dimension(165, 165));

        lblTrangThaiQR = new JLabel("Quét mã VietQR để chuyển khoản", SwingConstants.CENTER);
        lblTrangThaiQR.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTrangThaiQR.setForeground(MAU_CHU_CHINH);

        panelCongThanhToanWrapper.add(lblQRImage, BorderLayout.CENTER);
        panelCongThanhToanWrapper.add(lblTrangThaiQR, BorderLayout.SOUTH);
        cardPayment.add(panelCongThanhToanWrapper);

        // Nút Hủy & Lưu ở dưới cột 3
        JPanel pActionPay = new JPanel(new GridLayout(1, 2, 10, 0));
        pActionPay.setOpaque(false);
        pActionPay.setPreferredSize(new Dimension(0, 44));

        btnHuyThanhToan = new JButton("Hủy");
        btnHuyThanhToan.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnHuyThanhToan.setBackground(Color.WHITE);
        btnHuyThanhToan.setForeground(MAU_CHU_PHU);
        btnHuyThanhToan.setBorder(new LineBorder(MAU_VIEN, 1, true));
        btnHuyThanhToan.setFocusPainted(false);
        btnHuyThanhToan.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnLuuHoaDon = new JButton("Lưu");
        btnLuuHoaDon.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLuuHoaDon.setBackground(MAU_CAM);
        btnLuuHoaDon.setForeground(MAU_CHU_CHINH);
        btnLuuHoaDon.setFocusPainted(false);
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
        btnHuyThanhToan.addActionListener(e -> cardLayout.show(mainContainer, "POS_MAIN"));
        btnLuuHoaDon.addActionListener(this);

        txtTienKhachDua.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { tinhTienThuaThoiGianThuc(); }
            @Override
            public void removeUpdate(DocumentEvent e) { tinhTienThuaThoiGianThuc(); }
            @Override
            public void changedUpdate(DocumentEvent e) { tinhTienThuaThoiGianThuc(); }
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

        panelCongThanhToanWrapper.setVisible(!laTienMat);
        if (!laTienMat) {
            taiMaQRThanhToan();
        }
        tinhTienThuaThoiGianThuc();
    }

    private void taiMaQRThanhToan() {
        BigDecimal tongTien = layTongTienTam();
        String soTienStr = tongTien.setScale(0, RoundingMode.HALF_UP).toPlainString();
        String noiDungCK = (maHDTam != null && !maHDTam.isEmpty()) ? maHDTam : "THANHTOAN";

        lblQRImage.setIcon(null);
        lblQRImage.setText("Đang tạo mã VietQR...");
        lblTrangThaiQR.setText("Số tiền: " + dfTien.format(tongTien) + " đ • ND: " + noiDungCK);

        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                String encodedName = URLEncoder.encode(VIETQR_ACCOUNT_NAME, StandardCharsets.UTF_8.toString())
                        .replace("+", "%20");
                String encodedInfo = URLEncoder.encode(noiDungCK, StandardCharsets.UTF_8.toString())
                        .replace("+", "%20");

                String urlStr = String.format(
                    "https://img.vietqr.io/image/%s-%s-compact2.png?amount=%s&addInfo=%s&accountName=%s",
                    VIETQR_BANK_ID, VIETQR_ACCOUNT_NO, soTienStr, encodedInfo, encodedName
                );

                BufferedImage img = ImageIO.read(new URL(urlStr));
                if (img != null) {
                    Image scaled = img.getScaledInstance(165, 165, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaled);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        lblQRImage.setText("");
                        lblQRImage.setIcon(icon);
                    } else {
                        lblQRImage.setText("Không tải được mã QR");
                    }
                } catch (Exception ex) {
                    lblQRImage.setText("Lỗi mạng khi tạo VietQR");
                }
            }
        }.execute();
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

        String tenKH = khachHangHienTai != null ? khachHangHienTai.getHoTen() : "Khách lẻ";
        String sdtKH = khachHangHienTai != null ? khachHangHienTai.getSoDienThoai() : "---";
        String thoiGian = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        StringBuilder sb = new StringBuilder();
        sb.append("<html><div style='width:250px; font-family:SansSerif; color:#123958; padding:8px;'>");
        sb.append("<center><b style='font-size:15px;'>").append(VIETQR_ACCOUNT_NAME).append("</b><br/>");
        sb.append("<span style='font-size:10px; color:#64748B;'>Mã dự kiến: ").append(maHDTam).append("</span><br/>");
        sb.append("<span style='font-size:10px; color:#64748B;'>KH: ").append(tenKH).append(" (").append(sdtKH).append(")</span><br/>");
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
        sb.append("<tr><td>Thuế VAT (10%):</td><td align='right'>").append(dfTien.format(thueVAT)).append(" đ</td></tr>");
        sb.append("<tr><td><b style='font-size:13px;'>TỔNG CỘNG:</b></td><td align='right'><b style='font-size:14px;'>")
          .append(dfTien.format(tongGomVAT)).append(" đ</b></td></tr>");
        sb.append("<tr><td>Tổng số lượng:</td><td align='right'>").append(tongSL).append("</td></tr>");
        sb.append("</table><br/><center><i style='font-size:10px; color:#64748B;'>Cảm ơn quý khách đã mua sắm!</i></center>");
        sb.append("</div></html>");

        lblBillPreview.setText(sb.toString());
        lblTongCanThanhToan.setText(dfTien.format(tongGomVAT) + " đ");
    }

    // =========================================================================
    // CÁC RENDERER CHO CỘT SỐ LƯỢNG [- | SL | +] VÀ CỘT XÓA [THÙNG RÁC]
    // =========================================================================
    private static class StepperSoLuongRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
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
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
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
        JLabel lblFooter = new JLabel("• Quy định: Hóa đơn tự động tính thuế VAT 10% và giảm tồn kho khi thanh toán thành công.");
        lblFooter.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblFooter.setForeground(new Color(165, 115, 25));

        JPanel pFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        pFooter.setBackground(new Color(255, 248, 220));
        pFooter.setBorder(new LineBorder(new Color(245, 222, 179), 1, true));
        pFooter.add(lblFooter);
        return pFooter;
    }

    private void napLuoiSanPham(String filter) {
        panelGridSP.removeAll();
        ArrayList<SanPham> ds = new ArrayList<>();
        try {
            ArrayList<SanPham> all = sp_dao.getAllSanPham();
            if (all != null) {
                for (SanPham sp : all) {
                    if (filter.isEmpty()
                            || sp.getMaSP().toLowerCase().contains(filter.toLowerCase())
                            || sp.getTenSP().toLowerCase().contains(filter.toLowerCase())) {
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
            new EmptyBorder(10, 10, 10, 10)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblTen = new JLabel(sp.getTenSP(), SwingConstants.CENTER);
        lblTen.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTen.setForeground(MAU_CHU_CHINH);

        String chuCai = sp.getTenSP() != null && !sp.getTenSP().isEmpty()
                ? sp.getTenSP().substring(0, 1).toUpperCase() : "P";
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
                    new EmptyBorder(10, 10, 10, 10)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(new Color(250, 251, 253));
                card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(MAU_VIEN, 1, true),
                    new EmptyBorder(10, 10, 10, 10)
                ));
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
        if (lblThongKeGio == null || modelHoaDonTam == null) return;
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
            new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(MAU_CHU_CHINH);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lbl);
        panel.add(Box.createVerticalStrut(6));
        return panel;
    }

    private JButton createLargeOrangeButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(MAU_CAM);
        btn.setForeground(MAU_CHU_CHINH);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(96, 36));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void tangSoLuongDong(int row) {
        String maVaTen = modelHoaDonTam.getValueAt(row, 1).toString();
        String maSP = maVaTen.split(" • ")[0];
        SanPham sp = sp_dao.getSanPhamTheoMa(maSP);
        int slCu = Integer.parseInt(modelHoaDonTam.getValueAt(row, 2).toString());

        if (sp != null && slCu + 1 > sp.getSoLuongTon()) {
            JOptionPane.showMessageDialog(this, "Vượt quá số lượng tồn kho cho phép (" + sp.getSoLuongTon() + ")!");
            return;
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
            int choice = JOptionPane.showConfirmDialog(this, "Số lượng là 1, bạn có muốn xóa sản phẩm này khỏi hóa đơn tạm không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                modelHoaDonTam.removeRow(row);
                tinhToanTienHoaDon();
                capNhatThongKeGio();
            }
        }
    }

    private void timKiemKhachHang() {
        String sdt = txtSearchKH.getText().trim();
        if (sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số điện thoại hoặc mã khách hàng cần tìm!");
            return;
        }

        KhachHang kh = kh_dao.getKhachHangTheoSDT(sdt);
        if (kh != null) {
            khachHangHienTai = kh;
            lblInfoKH.setText("<html><b>Đã chọn: " + kh.getMaKH() + " - " + kh.getHoTen() + "</b> <font color='#7A8CA0'>• SĐT: " + kh.getSoDienThoai() + " • " + kh.getDiaChi() + "</font></html>");
        } else {
            int choice = JOptionPane.showConfirmDialog(this,
                "Không tìm thấy khách hàng với từ khóa: " + sdt + "\nBạn có muốn thêm mới khách hàng này không?",
                "Thông báo", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                moFormThemKhachHang(sdt);
            }
        }
    }

    private void moFormThemKhachHang(String sdtGoiY) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Thêm khách hàng mới", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        dialog.getRootPane().setBorder(new EmptyBorder(15, 15, 15, 15));

        JTextField txtTen = new JTextField();
        txtTen.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JTextField txtSdt = new JTextField(sdtGoiY);
        txtSdt.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        cbGioiTinh.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JTextField txtDiaChi = new JTextField();
        txtDiaChi.setFont(new Font("SansSerif", Font.PLAIN, 13));

        dialog.add(new JLabel("Họ tên khách hàng (*):"));
        dialog.add(txtTen);
        dialog.add(new JLabel("Số điện thoại (*):"));
        dialog.add(txtSdt);
        dialog.add(new JLabel("Giới tính:"));
        dialog.add(cbGioiTinh);
        dialog.add(new JLabel("Địa chỉ:"));
        dialog.add(txtDiaChi);

        JButton btnLuu = createLargeOrangeButton("Lưu");
        JButton btnHuy = new JButton("Hủy");
        btnHuy.setFont(new Font("SansSerif", Font.BOLD, 13));

        dialog.add(btnHuy);
        dialog.add(btnLuu);

        btnHuy.addActionListener(e -> dialog.dispose());

        btnLuu.addActionListener(e -> {
            String hoTen = txtTen.getText().trim();
            String sdt = txtSdt.getText().trim();
            String gioiTinh = (String) cbGioiTinh.getSelectedItem();
            String diaChi = txtDiaChi.getText().trim();

            if (hoTen.isEmpty() || sdt.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Họ tên và số điện thoại không được để trống!");
                return;
            }

            if (!sdt.matches("^0[3|5|7|8|9]\\d{8}$")) {
                JOptionPane.showMessageDialog(dialog, "Số điện thoại không hợp lệ (gồm 10 số, bắt đầu bằng 03, 05, 07, 08, 09)!");
                return;
            }

            String yyMMdd = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
            int stt = kh_dao.demSoLuongKhachHangTrongNgay(yyMMdd) + 1;
            String maKH = "KH" + yyMMdd + String.format("%03d", stt);

            KhachHang khMoi = new KhachHang(maKH, hoTen, sdt, gioiTinh, diaChi, true);
            boolean kq = kh_dao.createKhachHang(khMoi);

            if (kq) {
                JOptionPane.showMessageDialog(dialog, "Thêm khách hàng thành công!");
                khachHangHienTai = khMoi;
                lblInfoKH.setText("<html><b>Đã chọn: " + khMoi.getMaKH() + " - " + khMoi.getHoTen() + "</b> <font color='#7A8CA0'>• SĐT: " + khMoi.getSoDienThoai() + " • " + khMoi.getDiaChi() + "</font></html>");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Thêm khách hàng thất bại! (Trùng số điện thoại hoặc lỗi kết nối)");
            }
        });

        dialog.setVisible(true);
    }

    private void themSanPhamVaoBangTam() {
        String keyword = txtSearchSP.getText().trim();
        if (keyword.isEmpty()) {
            return;
        }

        ArrayList<SanPham> dsSP = sp_dao.timSanPhamTheoMaHoacTen(keyword);

        if (dsSP.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm nào phù hợp với từ khóa: " + keyword);
            return;
        }

        SanPham spChon = null;
        if (dsSP.size() == 1) {
            spChon = dsSP.get(0);
        } else {
            Object[] options = new Object[dsSP.size()];
            for (int i = 0; i < dsSP.size(); i++) {
                options[i] = dsSP.get(i).getMaSP() + " - " + dsSP.get(i).getTenSP() + " (Tồn: " + dsSP.get(i).getSoLuongTon() + ")";
            }
            String selected = (String) JOptionPane.showInputDialog(
                this, "Tìm thấy nhiều sản phẩm, vui lòng chọn một sản phẩm:",
                "Chọn sản phẩm", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

            if (selected != null) {
                String maChon = selected.split(" - ")[0];
                for (SanPham sp : dsSP) {
                    if (sp.getMaSP().equals(maChon)) {
                        spChon = sp;
                        break;
                    }
                }
            }
        }

        if (spChon != null) {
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
                String maTrongBang = (String) modelHoaDonTam.getValueAt(i, 1);
                if (maTrongBang.contains(spChon.getMaSP())) {
                    int slCu = Integer.parseInt(modelHoaDonTam.getValueAt(i, 2).toString());
                    if (slCu + 1 > spChon.getSoLuongTon()) {
                        JOptionPane.showMessageDialog(this, "Vượt quá số lượng tồn kho cho phép (" + spChon.getSoLuongTon() + ")!");
                        return;
                    }
                    modelHoaDonTam.setValueAt(slCu + 1, i, 2);
                    BigDecimal donGia = spChon.getGiaBan();
                    BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(slCu + 1));
                    modelHoaDonTam.setValueAt(thanhTien.toString(), i, 4);
                    daCo = true;
                    break;
                }
            }

            if (!daCo) {
                BigDecimal donGia = spChon.getGiaBan();
                Object[] row = {"SP", spChon.getMaSP() + " • " + spChon.getTenSP(), 1, donGia.toString(), donGia.toString(), "🗑"};
                modelHoaDonTam.addRow(row);
            }

            txtSearchSP.setText("");
            tinhToanTienHoaDon();
            capNhatThongKeGio();
        }
    }

    private void hienThiBangChonTatCaSanPham() {
        ArrayList<SanPham> dsSP = sp_dao.getAllSanPham();
        if (dsSP.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có sản phẩm nào trong kho!");
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Danh sách sản phẩm tồn kho", true);
        dialog.setSize(650, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getRootPane().setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] cols = {"Mã SP", "Tên sản phẩm", "ĐVT", "Giá bán", "Tồn kho"};
        Object[][] data = new Object[dsSP.size()][5];
        for (int i = 0; i < dsSP.size(); i++) {
            SanPham sp = dsSP.get(i);
            data[i][0] = sp.getMaSP();
            data[i][1] = sp.getTenSP();
            data[i][2] = sp.getDonViTinh();
            data[i][3] = sp.getGiaBan();
            data[i][4] = sp.getSoLuongTon();
        }

        DefaultTableModel model = new DefaultTableModel(data, cols);
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane, BorderLayout.CENTER);

        JPanel pBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnChon = createLargeOrangeButton("Chọn");
        pBottom.add(btnChon);
        dialog.add(pBottom, BorderLayout.SOUTH);

        btnChon.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String maSP = table.getValueAt(row, 0).toString();
                txtSearchSP.setText(maSP);
                dialog.dispose();
                themSanPhamVaoBangTam();
            } else {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn một sản phẩm trong danh sách!");
            }
        });

        dialog.setVisible(true);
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
        if (txtTienKhachDua == null || lblTienThua == null) return;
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

        if (o.equals(btnThemKH)) {
            moFormThemKhachHang(txtSearchKH.getText().trim());
        } else if (o.equals(btnThemSP)) {
            themSanPhamVaoBangTam();
        } else if (o.equals(btnXemDS)) {
            hienThiBangChonTatCaSanPham();
        } else if (o.equals(btnLamMoiGio)) {
            if (modelHoaDonTam.getRowCount() > 0) {
                int c = JOptionPane.showConfirmDialog(this, "Xóa toàn bộ mặt hàng trong hóa đơn tạm?", "Xác nhận", JOptionPane.YES_NO_OPTION);
                if (c == JOptionPane.YES_OPTION) {
                    modelHoaDonTam.setRowCount(0);
                    tinhToanTienHoaDon();
                    capNhatThongKeGio();
                }
            }
        } else if (o.equals(btnMoThanhToan)) {
            if (khachHangHienTai == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng trước khi chuyển sang thanh toán!");
                txtSearchKH.requestFocus();
                return;
            }
            if (modelHoaDonTam.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Hóa đơn tạm chưa có sản phẩm hoặc dịch vụ nào!");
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
            if (HoaDon.TIEN_MAT.equals(phuongThucDangChon)) {
                String sTienDua = txtTienKhachDua.getText().trim().replace(",", "");
                if (sTienDua.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập hoặc chọn số tiền khách đưa!");
                    txtTienKhachDua.requestFocus();
                    return;
                }
                try {
                    BigDecimal tienDua = new BigDecimal(sTienDua);
                    BigDecimal tongTien = layTongTienTam();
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

            try {
                String yyMMdd = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
                String maHD = (maHDTam != null && !maHDTam.isEmpty())
                        ? maHDTam
                        : "HD" + yyMMdd + String.format("%03d", hd_dao.demSoLuongHoaDonTrongNgay(yyMMdd) + 1);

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
                    hd.setTienThua(tienDua.subtract(layTongTienTam()));
                }

                hd.setTongTien(layTongTienTam());

                ArrayList<Object[]> dsChiTietSP = new ArrayList<>();
                ArrayList<Object[]> dsChiTietDV = new ArrayList<>();

                for (int i = 0; i < modelHoaDonTam.getRowCount(); i++) {
                    String loai = modelHoaDonTam.getValueAt(i, 0).toString();
                    String maVaTen = modelHoaDonTam.getValueAt(i, 1).toString();
                    String maSP = maVaTen.split(" • ")[0];
                    int soLuong = Integer.parseInt(modelHoaDonTam.getValueAt(i, 2).toString());
                    BigDecimal donGia = new BigDecimal(modelHoaDonTam.getValueAt(i, 3).toString());

                    if (loai.equals("SP")) {
                        Object[] ctsp = {maSP, soLuong, donGia};
                        dsChiTietSP.add(ctsp);
                    }
                }

                boolean kq = hd_dao.themHoaDon(hd, dsChiTietSP, dsChiTietDV);

                if (kq) {
                    JOptionPane.showMessageDialog(this, "Thanh toán thành công!\nMã hóa đơn: " + maHD);

                    modelHoaDonTam.setRowCount(0);
                    khachHangHienTai = null;
                    maHDTam = "";
                    txtSearchKH.setText("");
                    txtSearchSP.setText("");
                    txtTienKhachDua.setText("");
                    lblInfoKH.setText("<html><b>Chưa chọn khách hàng nào</b> <font color='#7A8CA0'>• Nhập SĐT để tìm hoặc thêm mới</font></html>");
                    tinhToanTienHoaDon();
                    capNhatThongKeGio();
                    cardLayout.show(mainContainer, "POS_MAIN");
                } else {
                    JOptionPane.showMessageDialog(this, "Thanh toán thất bại! Lỗi lưu cơ sở dữ liệu.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Đã xảy ra lỗi trong quá trình thanh toán: " + ex.getMessage());
            }
        }
    }
}