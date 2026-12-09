package view;

import app.NavigationController;
import app.UserSession;
import dao.Dashboard_DAO;
import dao.PhieuTraHang_DAO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Màn hình Dashboard tổng quan theo mô hình Command Center 3 tầng, tự động thích ứng
 * và phân quyền hiển thị/điều hướng theo 3 vai trò trong UserSession:
 * Chủ cửa hàng, Thu ngân, Chăm sóc.
 *
 * Cấu trúc tổ chức code theo mô hình 2 lớp (View <-> Dashboard_DAO):
 * - Phần 1: Khai báo & Khởi tạo.
 * - Phần 2: Phân quyền & Điều hướng theo vai trò.
 * - Phần 3: Dựng khung giao diện 3 tầng.
 * - Phần 4: Điều phối, tính toán & đổ dữ liệu từ Dashboard_DAO.
 * - Phần 5: Hàm tính toán & định dạng dùng chung.
 * - Phần 6: Thành phần giao diện tùy biến (Cards, Charts, Renderers).
 */
public class DashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int NGUONG_TON_THAP = 10;
    private static final DateTimeFormatter FMT_NGAY_NGAN = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter FMT_NGAY_DAY_DU = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private enum VaiTroDashboard {
        CHU_CUA_HANG("Chủ cửa hàng"),
        THU_NGAN("Thu ngân"),
        CHAM_SOC("Chăm sóc");

        final String tenHienThi;

        VaiTroDashboard(String tenHienThi) {
            this.tenHienThi = tenHienThi;
        }
    }

    private final Dashboard_DAO dashboardDAO = new Dashboard_DAO();
    private final DecimalFormat dfTien = new DecimalFormat("#,##0");

    private NavigationController navController;
    private VaiTroDashboard vaiTroHienTai;
    private String mocThoiGianHienTai = "7 ngày gần nhất";
    private String tabCanXuLyHienTai = "";

    // ===== Điều khiển đầu trang =====
    private JLabel lblLoiChao;
    private JLabel lblRoleBadge;
    private JLabel lblThongTinCa;
    private JComboBox<String> cboMocThoiGian;
    private JButton btnLamMoi;
    private JPanel pnlQuickActions;

    // ===== Tầng 1: 4 thẻ KPI =====
    private final List<KpiCard> kpiCards = new ArrayList<>();

    // ===== Tầng 2: Biểu đồ (65%) + Cơ cấu & Top (35%) =====
    private JLabel lblChartTitle;
    private JLabel lblChartSubtitle;
    private JPanel pnlChartLegend;
    private StackedBarChart chartPanel;

    private JLabel lblBreakdownTitle;
    private JLabel lblBreakdownSubtitle;
    private JPanel pnlBreakdownBody;

    // ===== Tầng 3: Bảng chính (55%) + Cần xử lý ngay (45%) =====
    private JLabel lblTableTitle;
    private JLabel lblTableSubtitle;
    private JLabel lblXemTatCa;
    private String manHinhXemTatCa = "APPOINTMENTS";
    private DefaultTableModel modelBangChinh;
    private JTable tblBangChinh;

    private JLabel lblAlertTitle;
    private JLabel lblAlertSubtitle;
    private JPanel pnlAlertTabs;
    private JPanel pnlAlertList;
    private final Map<String, JButton> alertTabButtons = new LinkedHashMap<>();

    // =========================================================================
    // PHẦN 1: KHỞI TẠO PANEL
    // =========================================================================

    /** Khởi tạo toàn bộ bố cục Dashboard, xác định vai trò từ phiên đăng nhập và nạp dữ liệu lần đầu. */
    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.MAIN_BG);

        this.vaiTroHienTai = xacDinhVaiTroHienTai();

        JPanel noiDungChinh = new JPanel();
        noiDungChinh.setLayout(new BoxLayout(noiDungChinh, BoxLayout.Y_AXIS));
        noiDungChinh.setBackground(AppTheme.MAIN_BG);
        noiDungChinh.setBorder(new EmptyBorder(20, 24, 24, 24));

        noiDungChinh.add(taoThanhDieuKhienTren());
        noiDungChinh.add(Box.createVerticalStrut(16));
        noiDungChinh.add(taoHangKpiCards());
        noiDungChinh.add(Box.createVerticalStrut(16));
        noiDungChinh.add(taoHangPhanTichTrucQuan());
        noiDungChinh.add(Box.createVerticalStrut(16));
        noiDungChinh.add(taoHangTacNghiepTrucTiep());

        JScrollPane scrollPane = new JScrollPane(noiDungChinh);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AppTheme.MAIN_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        apDungPhanQuyenTheoVaiTro();
        taiDuLieuDashboard();
    }

    /** Gắn bộ điều hướng dùng cho các nút tác vụ nhanh và thẻ KPI. */
    public void setNavigationController(NavigationController navController) {
        this.navController = navController;
    }

    // =========================================================================
    // PHẦN 2: PHÂN QUYỀN & ĐIỀU HƯỚNG THEO VAI TRÒ
    // =========================================================================

    /** Đọc vai trò hiện tại từ UserSession (mặc định Chủ cửa hàng nếu chạy xem trước không qua LoginFrame). */
    private VaiTroDashboard xacDinhVaiTroHienTai() {
        UserSession session = UserSession.getInstance();
        if (!session.isLoggedIn()) {
            return VaiTroDashboard.CHU_CUA_HANG;
        }
        if (session.laChuCuaHang()) {
            return VaiTroDashboard.CHU_CUA_HANG;
        }
        if (session.laThuNgan()) {
            return VaiTroDashboard.THU_NGAN;
        }
        if (session.laChamSoc()) {
            return VaiTroDashboard.CHAM_SOC;
        }
        return VaiTroDashboard.THU_NGAN;
    }

    /** Đồng bộ lại vai trò từ UserSession và tải lại toàn bộ Dashboard. */
    public void capNhatTheoPhienDangNhap() {
        this.vaiTroHienTai = xacDinhVaiTroHienTai();
        apDungPhanQuyenTheoVaiTro();
        taiDuLieuDashboard();
    }

    /**
     * Cấu hình tiêu đề, nút tác vụ nhanh, tiêu đề biểu đồ/bảng và các tab cảnh báo phù hợp từng vai trò.
     */
    private void apDungPhanQuyenTheoVaiTro() {
        String tenNguoiDung = UserSession.getInstance().isLoggedIn()
                ? UserSession.getInstance().getTenNguoiDung()
                : "Quản trị viên (Xem trước)";
        String ngayHomNay = LocalDate.now().format(FMT_NGAY_DAY_DU);

        lblLoiChao.setText("Xin chào, " + tenNguoiDung);
        lblRoleBadge.setText(vaiTroHienTai.tenHienThi);

        pnlQuickActions.removeAll();
        pnlAlertTabs.removeAll();
        alertTabButtons.clear();

        if (vaiTroHienTai == VaiTroDashboard.CHU_CUA_HANG) {
            lblRoleBadge.setBackground(AppTheme.SIDEBAR_BG);
            lblRoleBadge.setForeground(Color.WHITE);
            lblThongTinCa.setText("Hôm nay " + ngayHomNay + " • Điều hành doanh thu, sản phẩm, nhân sự & kho hàng");

            pnlQuickActions.add(taoNutTacVuNhanh("+ Lập hóa đơn (POS)", AppTheme.SIDEBAR_BG, Color.WHITE, "BANHANG"));
            pnlQuickActions.add(taoNutTacVuNhanh("+ Đặt lịch hẹn", Color.WHITE, AppTheme.SIDEBAR_BG, "APPOINTMENTS"));
            pnlQuickActions.add(taoNutTacVuNhanh("Duyệt trả hàng", AppTheme.STATUS_WARNING_BG, AppTheme.STATUS_WARNING, "RETURNS"));

            lblChartTitle.setText("Doanh thu thuần (Sản phẩm vs Dịch vụ)");
            lblChartSubtitle.setText("Đã trừ phiếu trả hàng hoàn tất • Đơn vị: triệu VNĐ");
            lblBreakdownTitle.setText("Cơ cấu & Top nổi bật");
            lblBreakdownSubtitle.setText("Tỷ trọng nguồn thu và mặt hàng/dịch vụ dẫn đầu");

            lblTableTitle.setText("Lịch hẹn trong kỳ");
            lblTableSubtitle.setText("Theo dõi tiến độ chăm sóc & chuyển thanh toán POS");
            manHinhXemTatCa = "APPOINTMENTS";
            lblXemTatCa.setVisible(true);

            lblAlertTitle.setText("Cần xử lý ngay");
            lblAlertSubtitle.setText("Cảnh báo tồn kho, phiếu trả chờ xác nhận & hóa đơn mới");
            themTabCanXuLy("STOCK", "Sắp hết hàng");
            themTabCanXuLy("RETURNS", "Trả hàng chờ duyệt");
            themTabCanXuLy("INVOICES", "Hóa đơn mới");
            tabCanXuLyHienTai = "STOCK";

        } else if (vaiTroHienTai == VaiTroDashboard.THU_NGAN) {
            lblRoleBadge.setBackground(AppTheme.STATUS_INFO_BG);
            lblRoleBadge.setForeground(AppTheme.STATUS_INFO);
            lblThongTinCa.setText("Hôm nay " + ngayHomNay + " • Nghiệp vụ quầy thu ngân POS & đối soát ca");

            pnlQuickActions.add(taoNutTacVuNhanh("+ Lập hóa đơn mới", AppTheme.SIDEBAR_BG, Color.WHITE, "BANHANG"));
            pnlQuickActions.add(taoNutTacVuNhanh("+ Tạo phiếu trả hàng", Color.WHITE, AppTheme.SIDEBAR_BG, "RETURNS"));
            pnlQuickActions.add(taoNutTacVuNhanh("Tra cứu hóa đơn", Color.WHITE, AppTheme.SIDEBAR_BG, "INVOICES"));

            lblChartTitle.setText("Lưu lượng giao dịch theo mốc");
            lblChartSubtitle.setText("Doanh thu quầy thu ngân (Sản phẩm vs Dịch vụ) • Đơn vị: triệu VNĐ");
            lblBreakdownTitle.setText("Phương thức thanh toán & Đơn gần nhất");
            lblBreakdownSubtitle.setText("Đối soát Tiền mặt vs Chuyển khoản PayOS QR");

            lblTableTitle.setText("Lịch hẹn hoàn thành & Thu tiền dịch vụ");
            lblTableSubtitle.setText("Ưu tiên các lịch đã chăm sóc xong nhưng chưa thanh toán");
            manHinhXemTatCa = "BANHANG";
            lblXemTatCa.setVisible(true);

            lblAlertTitle.setText("Hoạt động quầy thu ngân");
            lblAlertSubtitle.setText("Hóa đơn mới lập và phiếu trả hàng cần theo dõi");
            themTabCanXuLy("INVOICES", "Hóa đơn mới");
            themTabCanXuLy("RETURNS_CASHIER", "Phiếu trả của quầy");
            tabCanXuLyHienTai = "INVOICES";

        } else {
            lblRoleBadge.setBackground(AppTheme.STATUS_SUCCESS_BG);
            lblRoleBadge.setForeground(AppTheme.STATUS_SUCCESS);
            lblThongTinCa.setText("Hôm nay " + ngayHomNay + " • Lịch hẹn chăm sóc thú cưng (ẩn dữ liệu tài chính)");

            pnlQuickActions.add(taoNutTacVuNhanh("+ Tiếp nhận lịch hẹn", AppTheme.SIDEBAR_BG, Color.WHITE, "APPOINTMENTS"));
            pnlQuickActions.add(taoNutTacVuNhanh("Ghi lịch sử chăm sóc", Color.WHITE, AppTheme.SIDEBAR_BG, "HISTORY"));
            pnlQuickActions.add(taoNutTacVuNhanh("Danh sách thú cưng", Color.WHITE, AppTheme.SIDEBAR_BG, "PETS"));

            lblChartTitle.setText("Số ca chăm sóc theo ngày");
            lblChartSubtitle.setText("Khối lượng lượt thú cưng phục vụ trong kỳ • Đơn vị: lượt");
            lblBreakdownTitle.setText("Phân loại thú cưng & Dịch vụ nổi bật");
            lblBreakdownSubtitle.setText("Tỷ lệ Chó / Mèo và dịch vụ thực hiện nhiều nhất");

            lblTableTitle.setText("Lịch hẹn được phân công");
            lblTableSubtitle.setText("Theo dõi giờ hẹn, lưu ý thú cưng và cập nhật trạng thái");
            manHinhXemTatCa = "APPOINTMENTS";
            lblXemTatCa.setVisible(true);

            lblAlertTitle.setText("Nhắc việc chăm sóc");
            lblAlertSubtitle.setText("Hồ sơ chưa ghi LichSuChamSoc & lịch sắp tới giờ");
            themTabCanXuLy("CARE_MISSING", "Chưa ghi hồ sơ");
            themTabCanXuLy("CARE_UPCOMING", "Lịch sắp tới");
            tabCanXuLyHienTai = "CARE_MISSING";
        }

        pnlQuickActions.revalidate();
        pnlQuickActions.repaint();
        pnlAlertTabs.revalidate();
        pnlAlertTabs.repaint();
    }

    /** Kiểm tra quyền truy cập trước khi điều hướng sang màn hình đích qua NavigationController. */
    private void dieuHuongCoQuyen(String screenCode) {
        if ("STAT_INVENTORY".equals(screenCode) && vaiTroHienTai != VaiTroDashboard.CHU_CUA_HANG) {
            JOptionPane.showMessageDialog(this,
                    "Chỉ Chủ cửa hàng được xem báo cáo tồn kho chi tiết từ Dashboard.",
                    "Không có quyền truy cập", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (("BANHANG".equals(screenCode) || "INVOICES".equals(screenCode) || "RETURNS".equals(screenCode))
                && vaiTroHienTai == VaiTroDashboard.CHAM_SOC) {
            JOptionPane.showMessageDialog(this,
                    "Vai trò Chăm sóc không có quyền truy cập nghiệp vụ bán hàng / hóa đơn / trả hàng.",
                    "Không có quyền truy cập", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (navController != null) {
            navController.switchScreen(screenCode);
        }
    }

    // =========================================================================
    // PHẦN 3: DỰNG KHUNG GIAO DIỆN 3 TẦNG
    // =========================================================================

    /** Tạo thanh đầu trang gồm lời chào, badge vai trò, bộ lọc kỳ dữ liệu và các nút Quick Actions. */
    private JPanel taoThanhDieuKhienTren() {
        RoundedCard card = new RoundedCard(16, Color.WHITE, AppTheme.BORDER);
        card.setLayout(new BorderLayout(16, 12));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel leftBox = new JPanel();
        leftBox.setOpaque(false);
        leftBox.setLayout(new BoxLayout(leftBox, BoxLayout.Y_AXIS));

        JPanel rowTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowTitle.setOpaque(false);
        rowTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblLoiChao = new JLabel("Xin chào");
        lblLoiChao.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblLoiChao.setForeground(AppTheme.TEXT_DARK);

        lblRoleBadge = new JLabel("Vai trò");
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblRoleBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

        rowTitle.add(lblLoiChao);
        rowTitle.add(lblRoleBadge);

        lblThongTinCa = new JLabel("Tổng quan cửa hàng PET BITE SHOP");
        lblThongTinCa.setFont(AppTheme.FONT_PLAIN);
        lblThongTinCa.setForeground(AppTheme.TEXT_MUTED);
        lblThongTinCa.setBorder(new EmptyBorder(4, 0, 0, 0));
        lblThongTinCa.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftBox.add(rowTitle);
        leftBox.add(lblThongTinCa);

        JPanel rightBox = new JPanel();
        rightBox.setOpaque(false);
        rightBox.setLayout(new BoxLayout(rightBox, BoxLayout.Y_AXIS));

        JPanel rowFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rowFilter.setOpaque(false);

        JLabel lblLoc = new JLabel("Kỳ dữ liệu:");
        lblLoc.setFont(AppTheme.FONT_BOLD);
        lblLoc.setForeground(AppTheme.TEXT_MUTED);

        cboMocThoiGian = new JComboBox<>(new String[]{"Hôm nay", "7 ngày gần nhất", "Tháng này"});
        cboMocThoiGian.setSelectedItem(mocThoiGianHienTai);
        cboMocThoiGian.setFont(AppTheme.FONT_PLAIN);
        cboMocThoiGian.setBackground(Color.WHITE);
        cboMocThoiGian.addActionListener(e -> {
            mocThoiGianHienTai = (String) cboMocThoiGian.getSelectedItem();
            taiDuLieuDashboard();
        });

        btnLamMoi = taoNutTacVuNhanh("Làm mới", AppTheme.SOFT_BG, AppTheme.SIDEBAR_BG, null);
        btnLamMoi.addActionListener(e -> taiDuLieuDashboard());

        rowFilter.add(lblLoc);
        rowFilter.add(cboMocThoiGian);
        rowFilter.add(btnLamMoi);

        pnlQuickActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlQuickActions.setOpaque(false);
        pnlQuickActions.setBorder(new EmptyBorder(8, 0, 0, 0));

        rightBox.add(rowFilter);
        rightBox.add(pnlQuickActions);

        card.add(leftBox, BorderLayout.WEST);
        card.add(rightBox, BorderLayout.EAST);
        return card;
    }

    /** Tạo hàng Tầng 1 gồm 4 thẻ KPI nằm ngang. */
    private JPanel taoHangKpiCards() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 122));
        grid.setPreferredSize(new Dimension(0, 122));

        kpiCards.clear();
        for (int i = 0; i < 4; i++) {
            KpiCard card = new KpiCard();
            kpiCards.add(card);
            grid.add(card);
        }
        return grid;
    }

    /** Tạo hàng Tầng 2 gồm biểu đồ cột xếp chồng (65%) và khối cơ cấu/top (35%). */
    private JPanel taoHangPhanTichTrucQuan() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 315));
        row.setPreferredSize(new Dimension(0, 315));

        RoundedCard chartCard = new RoundedCard(16, Color.WHITE, AppTheme.BORDER);
        chartCard.setLayout(new BorderLayout(0, 10));
        chartCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel chartHeader = new JPanel(new BorderLayout(8, 0));
        chartHeader.setOpaque(false);

        JPanel chartTitles = new JPanel();
        chartTitles.setOpaque(false);
        chartTitles.setLayout(new BoxLayout(chartTitles, BoxLayout.Y_AXIS));

        lblChartTitle = new JLabel("Biểu đồ tổng quan");
        lblChartTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblChartTitle.setForeground(AppTheme.TEXT_DARK);

        lblChartSubtitle = new JLabel("Mô tả biểu đồ");
        lblChartSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblChartSubtitle.setForeground(AppTheme.TEXT_MUTED);

        chartTitles.add(lblChartTitle);
        chartTitles.add(Box.createVerticalStrut(2));
        chartTitles.add(lblChartSubtitle);

        pnlChartLegend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnlChartLegend.setOpaque(false);

        chartHeader.add(chartTitles, BorderLayout.WEST);
        chartHeader.add(pnlChartLegend, BorderLayout.EAST);

        chartPanel = new StackedBarChart();
        chartCard.add(chartHeader, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);

        RoundedCard breakdownCard = new RoundedCard(16, Color.WHITE, AppTheme.BORDER);
        breakdownCard.setLayout(new BorderLayout(0, 12));
        breakdownCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel bdHeader = new JPanel();
        bdHeader.setOpaque(false);
        bdHeader.setLayout(new BoxLayout(bdHeader, BoxLayout.Y_AXIS));

        lblBreakdownTitle = new JLabel("Cơ cấu & Top nổi bật");
        lblBreakdownTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblBreakdownTitle.setForeground(AppTheme.TEXT_DARK);

        lblBreakdownSubtitle = new JLabel("Tỷ trọng nguồn thu");
        lblBreakdownSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblBreakdownSubtitle.setForeground(AppTheme.TEXT_MUTED);

        bdHeader.add(lblBreakdownTitle);
        bdHeader.add(Box.createVerticalStrut(2));
        bdHeader.add(lblBreakdownSubtitle);

        pnlBreakdownBody = new JPanel();
        pnlBreakdownBody.setOpaque(false);
        pnlBreakdownBody.setLayout(new BoxLayout(pnlBreakdownBody, BoxLayout.Y_AXIS));

        breakdownCard.add(bdHeader, BorderLayout.NORTH);
        breakdownCard.add(pnlBreakdownBody, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(0, 0, 0, 14);
        row.add(chartCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(0, 0, 0, 0);
        row.add(breakdownCard, gbc);

        return row;
    }

    /** Tạo hàng Tầng 3 gồm bảng tác nghiệp (56%) và danh sách nhắc việc/cảnh báo (44%). */
    private JPanel taoHangTacNghiepTrucTiep() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        row.setPreferredSize(new Dimension(0, 330));

        RoundedCard tableCard = new RoundedCard(16, Color.WHITE, AppTheme.BORDER);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel tblHeader = new JPanel(new BorderLayout());
        tblHeader.setOpaque(false);

        JPanel tblTitles = new JPanel();
        tblTitles.setOpaque(false);
        tblTitles.setLayout(new BoxLayout(tblTitles, BoxLayout.Y_AXIS));

        lblTableTitle = new JLabel("Lịch hẹn hôm nay");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTableTitle.setForeground(AppTheme.TEXT_DARK);

        lblTableSubtitle = new JLabel("Danh sách tác nghiệp trong ngày");
        lblTableSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTableSubtitle.setForeground(AppTheme.TEXT_MUTED);

        tblTitles.add(lblTableTitle);
        tblTitles.add(Box.createVerticalStrut(2));
        tblTitles.add(lblTableSubtitle);

        lblXemTatCa = new JLabel("Xem tất cả ->");
        lblXemTatCa.setFont(AppTheme.FONT_BOLD);
        lblXemTatCa.setForeground(AppTheme.SIDEBAR_BG);
        lblXemTatCa.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblXemTatCa.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dieuHuongCoQuyen(manHinhXemTatCa);
            }
        });

        tblHeader.add(tblTitles, BorderLayout.WEST);
        tblHeader.add(lblXemTatCa, BorderLayout.EAST);

        modelBangChinh = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int rowIdx, int colIdx) {
                return false;
            }
        };
        tblBangChinh = new JTable(modelBangChinh);
        tblBangChinh.setRowHeight(36);
        tblBangChinh.setFont(AppTheme.FONT_PLAIN);
        tblBangChinh.setForeground(AppTheme.TEXT_DARK);
        tblBangChinh.setGridColor(AppTheme.BORDER);
        tblBangChinh.setShowVerticalLines(false);
        tblBangChinh.setSelectionBackground(new Color(0xF1, 0xF5, 0xF9));
        tblBangChinh.setSelectionForeground(AppTheme.TEXT_DARK);

        JTableHeader header = tblBangChinh.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(AppTheme.SOFT_BG);
        header.setForeground(AppTheme.TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        JScrollPane tblScroll = new JScrollPane(tblBangChinh);
        tblScroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        tblScroll.getViewport().setBackground(Color.WHITE);

        tableCard.add(tblHeader, BorderLayout.NORTH);
        tableCard.add(tblScroll, BorderLayout.CENTER);

        RoundedCard alertCard = new RoundedCard(16, Color.WHITE, AppTheme.BORDER);
        alertCard.setLayout(new BorderLayout(0, 10));
        alertCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel alertTop = new JPanel(new BorderLayout(0, 8));
        alertTop.setOpaque(false);

        JPanel alertTitles = new JPanel();
        alertTitles.setOpaque(false);
        alertTitles.setLayout(new BoxLayout(alertTitles, BoxLayout.Y_AXIS));

        lblAlertTitle = new JLabel("Cần xử lý ngay");
        lblAlertTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblAlertTitle.setForeground(AppTheme.TEXT_DARK);

        lblAlertSubtitle = new JLabel("Danh sách cảnh báo và nhắc việc");
        lblAlertSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblAlertSubtitle.setForeground(AppTheme.TEXT_MUTED);

        alertTitles.add(lblAlertTitle);
        alertTitles.add(Box.createVerticalStrut(2));
        alertTitles.add(lblAlertSubtitle);

        pnlAlertTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlAlertTabs.setOpaque(false);

        alertTop.add(alertTitles, BorderLayout.NORTH);
        alertTop.add(pnlAlertTabs, BorderLayout.SOUTH);

        pnlAlertList = new JPanel();
        pnlAlertList.setOpaque(false);
        pnlAlertList.setLayout(new BoxLayout(pnlAlertList, BoxLayout.Y_AXIS));

        JScrollPane alertScroll = new JScrollPane(pnlAlertList);
        alertScroll.setBorder(null);
        alertScroll.getViewport().setBackground(Color.WHITE);
        alertScroll.getVerticalScrollBar().setUnitIncrement(14);

        alertCard.add(alertTop, BorderLayout.NORTH);
        alertCard.add(alertScroll, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.56;
        gbc.insets = new Insets(0, 0, 0, 14);
        row.add(tableCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.44;
        gbc.insets = new Insets(0, 0, 0, 0);
        row.add(alertCard, gbc);

        return row;
    }

    // =========================================================================
    // PHẦN 4: ĐIỀU PHỐI, TÍNH TOÁN & ĐỔ DỮ LIỆU (MÔ HÌNH 2 LỚP)
    // =========================================================================

    /**
     * Hàm điều phối trung tâm: quy đổi kỳ lọc thành khoảng ngày và nạp lại toàn bộ 3 tầng Dashboard.
     */
    public void taiDuLieuDashboard() {
        LocalDate denNgay = LocalDate.now();
        LocalDate tuNgay;
        if ("Hôm nay".equals(mocThoiGianHienTai)) {
            tuNgay = denNgay;
        } else if ("Tháng này".equals(mocThoiGianHienTai)) {
            tuNgay = denNgay.withDayOfMonth(1);
        } else {
            tuNgay = denNgay.minusDays(6);
        }

        tinhVaDoDuLieuKPI(tuNgay, denNgay);
        tinhVaDoDuLieuBieuDo(tuNgay, denNgay);
        tinhVaDoDuLieuCoCauVaTop(tuNgay, denNgay);
        doDuLieuBangLichHenChinh(tuNgay, denNgay);
        doDuLieuCanXuLyNgay();
    }

    // --- 4.1. Tầng 1: KPI Cards (tách riêng từng vai trò cho gọn) ---

    /** Rẽ nhánh nạp 4 thẻ KPI đúng theo vai trò đang đăng nhập. */
    private void tinhVaDoDuLieuKPI(LocalDate tuNgay, LocalDate denNgay) {
        LocalDate[] kyTruocRange = tinhKhoangNgayKyTruoc(tuNgay, denNgay);
        String maNV = layMaNhanVienHienTai();

        if (vaiTroHienTai == VaiTroDashboard.CHU_CUA_HANG) {
            doKpiChuCuaHang(tuNgay, denNgay, kyTruocRange);
        } else if (vaiTroHienTai == VaiTroDashboard.THU_NGAN) {
            doKpiThuNgan(tuNgay, denNgay, kyTruocRange, maNV);
        } else {
            doKpiChamSoc(tuNgay, denNgay, maNV);
        }
    }

    /** Nạp 4 KPI cho Chủ cửa hàng: Doanh thu thuần, Lịch hẹn, Cảnh báo tồn kho, Trả hàng chờ xác nhận. */
    private void doKpiChuCuaHang(LocalDate tuNgay, LocalDate denNgay, LocalDate[] kyTruocRange) {
        // Card 1: Doanh thu thuần toàn shop + % so với kỳ trước
        BigDecimal doanhThuKyNay = dashboardDAO.getDoanhThuThuan(tuNgay, denNgay, null);
        BigDecimal doanhThuKyTruoc = dashboardDAO.getDoanhThuThuan(kyTruocRange[0], kyTruocRange[1], null);
        String tieuDeCard1 = "Hôm nay".equals(mocThoiGianHienTai)
                ? "Doanh thu thuần hôm nay"
                : ("Doanh thu thuần (" + ("Tháng này".equals(mocThoiGianHienTai) ? "tháng này" : "7 ngày") + ")");

        kpiCards.get(0).capNhat(
                tieuDeCard1,
                formatTien(doanhThuKyNay),
                taoChuoiTangTruong(doanhThuKyNay, doanhThuKyTruoc),
                doanhThuKyNay.compareTo(doanhThuKyTruoc) >= 0,
                tuNgay.format(FMT_NGAY_NGAN) + " -> " + denNgay.format(FMT_NGAY_NGAN),
                AppTheme.SIDEBAR_BG,
                "STAT_REVENUE"
        );

        // Card 2: Thống kê lịch hẹn theo trạng thái
        Map<String, Integer> mapLH = dashboardDAO.getThongKeLichHenTheoTrangThai(tuNgay, denNgay, null);
        int cho = mapLH.get("Đã đặt");
        int dangLam = mapLH.get("Đang thực hiện");
        int xong = mapLH.get("Hoàn thành");
        int huy = mapLH.get("Đã hủy");
        int tongLH = cho + dangLam + xong + huy;

        if ("Hôm nay".equals(mocThoiGianHienTai)) {
            kpiCards.get(1).capNhat(
                    "Lịch hẹn hôm nay",
                    tongLH + " lịch",
                    "Chờ: " + cho + " | Làm: " + dangLam + " | Xong: " + xong,
                    true,
                    "Đã hủy: " + huy + " lịch",
                    AppTheme.STATUS_INFO,
                    "APPOINTMENTS"
            );
        } else {
            String nhanKy = "Tháng này".equals(mocThoiGianHienTai) ? "tháng này" : "7 ngày";
            kpiCards.get(1).capNhat(
                    "Lượt lịch hẹn (" + nhanKy + ")",
                    tongLH + " lịch",
                    "Tỷ lệ hoàn thành: " + tinhChuoiTyLeHoanThanh(cho, dangLam, xong),
                    true,
                    "Xong: " + xong + " | Hủy: " + huy,
                    AppTheme.STATUS_INFO,
                    "APPOINTMENTS"
            );
        }

        // Card 3: Cảnh báo sản phẩm sắp hết hàng (<= 10)
        int soSPTonThap = dashboardDAO.demSanPhamTonThap(NGUONG_TON_THAP);
        kpiCards.get(2).capNhat(
                "Cảnh báo tồn kho",
                soSPTonThap + " sản phẩm",
                soSPTonThap > 0 ? "Cần kiểm tra nhập hàng" : "Tồn kho ổn định",
                soSPTonThap == 0,
                "Ngưỡng tồn <= " + NGUONG_TON_THAP,
                AppTheme.STATUS_DANGER,
                "STAT_INVENTORY"
        );

        // Card 4: Phiếu trả hàng đang ở trạng thái "Chờ xác nhận"
        Object[] traChoDuyet = dashboardDAO.getTongQuanPhieuTra(PhieuTraHang_DAO.CHUO_XAC_NHAN, null, null, null);
        int soPhieuCho = (int) traChoDuyet[0];
        BigDecimal tongTienDuKien = (BigDecimal) traChoDuyet[1];
        kpiCards.get(3).capNhat(
                "Trả hàng chờ duyệt",
                soPhieuCho + " phiếu",
                "Ước hoàn: " + formatTien(tongTienDuKien),
                soPhieuCho == 0,
                "Click mở Phiếu trả hàng",
                AppTheme.PRIMARY,
                "RETURNS"
        );
    }

    /** Nạp 4 KPI cho Thu ngân: Hóa đơn đã lập, Dịch vụ chờ thu tiền, Doanh thu ca, Phiếu trả đã lập. */
    private void doKpiThuNgan(LocalDate tuNgay, LocalDate denNgay, LocalDate[] kyTruocRange, String maNV) {
        // Card 1: Số lượng hóa đơn trong kỳ (lọc theo maNV)
        Object[] tkHD = (maNV != null)
                ? dashboardDAO.getThongKeHoaDonThuNgan(tuNgay, denNgay, maNV)
                : new Object[]{0, 0, 0, BigDecimal.ZERO};
        int tongHD = (int) tkHD[0];
        int soTienMat = (int) tkHD[1];
        int soCK = (int) tkHD[2];

        kpiCards.get(0).capNhat(
                "Hóa đơn đã lập (" + mocThoiGianHienTai + ")",
                tongHD + " hóa đơn",
                "Tiền mặt: " + soTienMat + " | PayOS: " + soCK,
                true,
                maNV != null ? "NV: " + maNV : "Chưa xác định NV",
                AppTheme.SIDEBAR_BG,
                "INVOICES"
        );

        // Card 2: Dịch vụ đã chăm sóc xong nhưng chưa thanh toán tại quầy
        Object[] choThu = dashboardDAO.getDichVuChoThanhToan();
        int soLHChoThu = (int) choThu[0];
        BigDecimal tongChoThu = (BigDecimal) choThu[1];
        kpiCards.get(1).capNhat(
                "Dịch vụ chờ thanh toán",
                soLHChoThu + " lịch hẹn",
                "Tổng chờ thu: " + formatTien(tongChoThu),
                soLHChoThu == 0,
                "Click để mở quầy POS",
                AppTheme.PRIMARY,
                "BANHANG"
        );

        // Card 3: Doanh thu thuần cá nhân trong kỳ
        BigDecimal doanhThuCa = BigDecimal.ZERO;
        BigDecimal doanhThuCaTruoc = BigDecimal.ZERO;
        if (maNV != null) {
            doanhThuCa = dashboardDAO.getDoanhThuThuan(tuNgay, denNgay, maNV);
            doanhThuCaTruoc = dashboardDAO.getDoanhThuThuan(kyTruocRange[0], kyTruocRange[1], maNV);
        }
        kpiCards.get(2).capNhat(
                "Doanh thu ca của tôi",
                formatTien(doanhThuCa),
                taoChuoiTangTruong(doanhThuCa, doanhThuCaTruoc),
                doanhThuCa.compareTo(doanhThuCaTruoc) >= 0,
                maNV != null ? "NV: " + maNV : "Chưa xác định NV",
                AppTheme.STATUS_SUCCESS,
                "INVOICES"
        );

        // Card 4: Phiếu trả hàng do thu ngân lập trong kỳ
        Object[] tkTra = (maNV != null)
                ? dashboardDAO.getTongQuanPhieuTra(null, tuNgay, denNgay, maNV)
                : new Object[]{0, BigDecimal.ZERO};
        int soPhieuTra = (int) tkTra[0];
        BigDecimal tienTraDuKien = (BigDecimal) tkTra[1];
        kpiCards.get(3).capNhat(
                "Phiếu trả hàng đã lập",
                soPhieuTra + " phiếu",
                "Giá trị dự kiến: " + formatTien(tienTraDuKien),
                true,
                "Theo dõi hoàn tiền",
                AppTheme.STATUS_INFO,
                "RETURNS"
        );
    }

    /** Nạp 4 KPI cho nhân viên Chăm sóc (ẩn hoàn toàn dữ liệu tiền tệ/tài chính). */
    private void doKpiChamSoc(LocalDate tuNgay, LocalDate denNgay, String maNV) {
        Map<String, Integer> mapLH = (maNV != null)
                ? dashboardDAO.getThongKeLichHenTheoTrangThai(tuNgay, denNgay, maNV)
                : Map.of("Đã đặt", 0, "Đang thực hiện", 0, "Hoàn thành", 0, "Đã hủy", 0);

        int cho = mapLH.get("Đã đặt");
        int dangLam = mapLH.get("Đang thực hiện");
        int xong = mapLH.get("Hoàn thành");
        int huy = mapLH.get("Đã hủy");
        int tongGiao = cho + dangLam + xong + huy;
        int tongKhacHuy = cho + dangLam + xong;
        String metaNV = (maNV != null) ? "NV: " + maNV : "Chưa xác định NV";

        // Card 1: Tổng lịch được phân công
        kpiCards.get(0).capNhat(
                "Lịch được giao (" + mocThoiGianHienTai + ")",
                tongGiao + " lịch",
                "Xong: " + xong + " | Làm: " + dangLam + " | Chờ: " + cho,
                true,
                metaNV,
                AppTheme.SIDEBAR_BG,
                "APPOINTMENTS"
        );

        // Card 2: Lịch hẹn kế tiếp sắp tới giờ
        String[] sapToi = (maNV != null) ? dashboardDAO.getLichSapToiGanNhat(maNV) : null;
        if (sapToi != null) {
            kpiCards.get(1).capNhat(
                    "Lịch sắp tới giờ",
                    sapToi[0] + " • " + sapToi[1],
                    "Khách: " + sapToi[2],
                    true,
                    "Chuẩn bị bàn chăm sóc",
                    AppTheme.PRIMARY,
                    "APPOINTMENTS"
            );
        } else {
            kpiCards.get(1).capNhat(
                    "Lịch sắp tới giờ",
                    "Không có lịch chờ",
                    "Hiện tại không có ca sắp tới",
                    true,
                    "Xem lịch hẹn",
                    AppTheme.PRIMARY,
                    "APPOINTMENTS"
            );
        }

        // Card 3: Hồ sơ hoàn thành nhưng chưa ghi vào LichSuChamSoc
        int soThieuHoSo = (maNV != null) ? dashboardDAO.demHoSoChuaGhiChamSoc(maNV) : 0;
        kpiCards.get(2).capNhat(
                "Chưa ghi Lịch sử chăm sóc",
                soThieuHoSo + " hồ sơ",
                soThieuHoSo > 0 ? "Cần bổ sung cân nặng & ghi chú" : "Đã cập nhật đầy đủ",
                soThieuHoSo == 0,
                "Click mở Lịch sử chăm sóc",
                AppTheme.STATUS_DANGER,
                "HISTORY"
        );

        // Card 4: Tỷ lệ hoàn thành
        kpiCards.get(3).capNhat(
                "Tỷ lệ hoàn thành",
                tinhChuoiTyLeHoanThanh(cho, dangLam, xong),
                "Hoàn thành: " + xong + "/" + tongKhacHuy + " (Hủy: " + huy + ")",
                true,
                "Hiệu suất chăm sóc",
                AppTheme.STATUS_SUCCESS,
                "APPOINTMENTS"
        );
    }

    // --- 4.2. Tầng 2: Biểu đồ & Cơ cấu / Top nổi bật ---

    /** Lấy dữ liệu chuỗi thời gian từ DAO, quy đổi đơn vị và vẽ lên biểu đồ cột xếp chồng. */
    private void tinhVaDoDuLieuBieuDo(LocalDate tuNgay, LocalDate denNgay) {
        pnlChartLegend.removeAll();
        String maNV = layMaNhanVienHienTai();

        if (vaiTroHienTai == VaiTroDashboard.CHAM_SOC) {
            pnlChartLegend.add(taoChuThichBieuDo("Lượt chăm sóc", AppTheme.SIDEBAR_BG));
            Map<LocalDate, Integer> caMap = (maNV != null)
                    ? dashboardDAO.getSoCaChamSocTheoNgay(tuNgay, denNgay, maNV)
                    : new LinkedHashMap<>();

            List<String> labels = new ArrayList<>();
            List<Double> s1 = new ArrayList<>();
            List<Double> s2 = new ArrayList<>();
            boolean coDuLieu = false;

            for (LocalDate d = tuNgay; !d.isAfter(denNgay); d = d.plusDays(1)) {
                int sl = caMap.getOrDefault(d, 0);
                if (sl > 0) {
                    coDuLieu = true;
                }
                labels.add(d.format(FMT_NGAY_NGAN));
                s1.add((double) sl);
                s2.add(0.0);
            }
            if (!coDuLieu) {
                labels.clear();
            }
            chartPanel.setData(labels, s1, s2, true);
        } else {
            pnlChartLegend.add(taoChuThichBieuDo("Sản phẩm", AppTheme.SIDEBAR_BG));
            pnlChartLegend.add(taoChuThichBieuDo("Dịch vụ", AppTheme.PRIMARY));

            String maNVLoc = (vaiTroHienTai == VaiTroDashboard.THU_NGAN) ? maNV : null;
            if (vaiTroHienTai == VaiTroDashboard.THU_NGAN && maNVLoc == null) {
                chartPanel.setData(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), false);
            } else {
                boolean theoGio = "Hôm nay".equals(mocThoiGianHienTai);
                Map<Long, double[]> duLieu = dashboardDAO.getDoanhThuTachSPVaDV(tuNgay, denNgay, theoGio, maNVLoc);

                List<String> labels = new ArrayList<>();
                List<Double> s1 = new ArrayList<>();
                List<Double> s2 = new ArrayList<>();
                boolean coDuLieu = false;

                if (theoGio) {
                    // Gom theo 6 khung giờ cửa hàng (08-10h đến 18-20h, các giờ ngoài khung dồn vào đầu/cuối)
                    String[] khung = {"08-10h", "10-12h", "12-14h", "14-16h", "16-18h", "18-22h"};
                    double[] spKhung = new double[6];
                    double[] dvKhung = new double[6];
                    for (Map.Entry<Long, double[]> entry : duLieu.entrySet()) {
                        int gio = entry.getKey().intValue();
                        int idx = xacDinhChiSoKhungGio(gio);
                        spKhung[idx] += entry.getValue()[0];
                        dvKhung[idx] += entry.getValue()[1];
                    }
                    for (int i = 0; i < khung.length; i++) {
                        double spTrieu = Math.max(0.0, spKhung[i]) / 1_000_000.0;
                        double dvTrieu = Math.max(0.0, dvKhung[i]) / 1_000_000.0;
                        if (spTrieu > 0 || dvTrieu > 0) {
                            coDuLieu = true;
                        }
                        labels.add(khung[i]);
                        s1.add(spTrieu);
                        s2.add(dvTrieu);
                    }
                } else {
                    for (LocalDate d = tuNgay; !d.isAfter(denNgay); d = d.plusDays(1)) {
                        double[] arr = duLieu.getOrDefault(d.toEpochDay(), new double[]{0.0, 0.0});
                        double spTrieu = Math.max(0.0, arr[0]) / 1_000_000.0;
                        double dvTrieu = Math.max(0.0, arr[1]) / 1_000_000.0;
                        if (spTrieu > 0 || dvTrieu > 0) {
                            coDuLieu = true;
                        }
                        labels.add(d.format(FMT_NGAY_NGAN));
                        s1.add(spTrieu);
                        s2.add(dvTrieu);
                    }
                }

                if (!coDuLieu) {
                    labels.clear();
                }
                chartPanel.setData(labels, s1, s2, false);
            }
        }

        pnlChartLegend.revalidate();
        pnlChartLegend.repaint();
    }

    /** Tính tỷ trọng 2 phần và đổ danh sách Top 3 nổi bật vào khối bên phải Tầng 2. */
    private void tinhVaDoDuLieuCoCauVaTop(LocalDate tuNgay, LocalDate denNgay) {
        pnlBreakdownBody.removeAll();
        String maNV = layMaNhanVienHienTai();

        if (vaiTroHienTai == VaiTroDashboard.CHU_CUA_HANG) {
            Map<Long, double[]> mapDT = dashboardDAO.getDoanhThuTachSPVaDV(tuNgay, denNgay, false, null);
            double tongSP = 0;
            double tongDV = 0;
            for (double[] arr : mapDT.values()) {
                tongSP += arr[0];
                tongDV += arr[1];
            }
            tongSP = Math.max(0, tongSP);
            tongDV = Math.max(0, tongDV);

            int[] pct = tinhPhanTramHaiPhan(tongSP, tongDV);
            pnlBreakdownBody.add(new RatioBarBox("Tỷ trọng Sản phẩm / Dịch vụ", "Sản phẩm", pct[0], "Dịch vụ", pct[1]));
            pnlBreakdownBody.add(Box.createVerticalStrut(12));

            List<Object[]> topList = dashboardDAO.getTopSanPhamVaDichVu(tuNgay, denNgay, 3);
            if (topList.isEmpty()) {
                pnlBreakdownBody.add(taoTrangThaiTrong("Chưa có dữ liệu top sản phẩm & dịch vụ"));
            } else {
                double maxVal = ((BigDecimal) topList.get(0)[2]).doubleValue();
                for (int i = 0; i < topList.size(); i++) {
                    Object[] item = topList.get(i);
                    BigDecimal val = (BigDecimal) item[2];
                    int barPct = maxVal > 0 ? (int) Math.round(val.doubleValue() * 100.0 / maxVal) : 0;
                    pnlBreakdownBody.add(new ProgressTopItem(
                            (i + 1) + ". " + item[0],
                            String.valueOf(item[1]),
                            formatTien(val),
                            barPct
                    ));
                    if (i < topList.size() - 1) {
                        pnlBreakdownBody.add(Box.createVerticalStrut(10));
                    }
                }
            }

        } else if (vaiTroHienTai == VaiTroDashboard.THU_NGAN) {
            Object[] tkHD = (maNV != null)
                    ? dashboardDAO.getThongKeHoaDonThuNgan(tuNgay, denNgay, maNV)
                    : new Object[]{0, 0, 0, BigDecimal.ZERO};
            int soTM = (int) tkHD[1];
            int soCK = (int) tkHD[2];
            int[] pct = tinhPhanTramHaiPhan(soTM, soCK);

            pnlBreakdownBody.add(new RatioBarBox("Phương thức thanh toán", "Tiền mặt", pct[0], "PayOS QR", pct[1]));
            pnlBreakdownBody.add(Box.createVerticalStrut(12));

            List<Object[]> hoaDonMoi = (maNV != null)
                    ? dashboardDAO.getDanhSachHoaDonGanNhat(maNV, 3)
                    : new ArrayList<>();
            if (hoaDonMoi.isEmpty()) {
                pnlBreakdownBody.add(taoTrangThaiTrong("Chưa có hóa đơn nào gần đây"));
            } else {
                double maxVal = 0;
                for (Object[] hd : hoaDonMoi) {
                    maxVal = Math.max(maxVal, ((BigDecimal) hd[3]).doubleValue());
                }
                for (int i = 0; i < hoaDonMoi.size(); i++) {
                    Object[] hd = hoaDonMoi.get(i);
                    BigDecimal tien = (BigDecimal) hd[3];
                    int barPct = maxVal > 0 ? (int) Math.round(tien.doubleValue() * 100.0 / maxVal) : 0;
                    pnlBreakdownBody.add(new ProgressTopItem(
                            hd[0] + " • " + hd[1],
                            hd[2] + " • " + hd[4],
                            formatTien(tien),
                            barPct
                    ));
                    if (i < hoaDonMoi.size() - 1) {
                        pnlBreakdownBody.add(Box.createVerticalStrut(10));
                    }
                }
            }

        } else {
            int[] loaiTC = (maNV != null)
                    ? dashboardDAO.getTyLeLoaiThuCung(tuNgay, denNgay, maNV)
                    : new int[]{0, 0};
            int[] pct = tinhPhanTramHaiPhan(loaiTC[0], loaiTC[1]);

            pnlBreakdownBody.add(new RatioBarBox("Phân loại thú cưng phục vụ", "Chó", pct[0], "Mèo", pct[1]));
            pnlBreakdownBody.add(Box.createVerticalStrut(12));

            List<Object[]> topDV = (maNV != null)
                    ? dashboardDAO.getTopDichVuChamSoc(tuNgay, denNgay, maNV, 3)
                    : new ArrayList<>();
            if (topDV.isEmpty()) {
                pnlBreakdownBody.add(taoTrangThaiTrong("Chưa có dữ liệu dịch vụ nổi bật"));
            } else {
                int maxLuot = (int) topDV.get(0)[2];
                for (int i = 0; i < topDV.size(); i++) {
                    Object[] dv = topDV.get(i);
                    int soLuot = (int) dv[2];
                    int barPct = maxLuot > 0 ? (int) Math.round(soLuot * 100.0 / maxLuot) : 0;
                    pnlBreakdownBody.add(new ProgressTopItem(
                            (i + 1) + ". " + dv[0],
                            "Thời lượng TB: " + dv[1] + " phút",
                            soLuot + " lượt",
                            barPct
                    ));
                    if (i < topDV.size() - 1) {
                        pnlBreakdownBody.add(Box.createVerticalStrut(10));
                    }
                }
            }
        }

        pnlBreakdownBody.revalidate();
        pnlBreakdownBody.repaint();
    }

    // --- 4.3. Tầng 3: Bảng tác nghiệp & Cần xử lý ngay ---

    /** Đổ dữ liệu bảng tác nghiệp chính bên trái Tầng 3 theo từng vai trò. */
    private void doDuLieuBangLichHenChinh(LocalDate tuNgay, LocalDate denNgay) {
        modelBangChinh.setRowCount(0);
        String maNV = layMaNhanVienHienTai();

        if (vaiTroHienTai == VaiTroDashboard.CHU_CUA_HANG) {
            modelBangChinh.setColumnIdentifiers(new String[]{"Thời gian", "Khách hàng / Thú cưng", "Dịch vụ", "Nhân viên", "Trạng thái"});
            List<Object[]> rows = dashboardDAO.getLichHenBangChinh(tuNgay, denNgay, null, false, 15);
            for (Object[] r : rows) {
                modelBangChinh.addRow(r);
            }
        } else if (vaiTroHienTai == VaiTroDashboard.THU_NGAN) {
            modelBangChinh.setColumnIdentifiers(new String[]{"Mã LH", "Khách hàng / Thú cưng", "Dịch vụ đã xong", "Số tiền", "Thanh toán"});
            List<Object[]> rows = dashboardDAO.getLichHenChoThuTien(tuNgay, denNgay, 15);
            for (Object[] r : rows) {
                BigDecimal tien = (BigDecimal) r[3];
                modelBangChinh.addRow(new Object[]{r[0], r[1], r[2], formatTien(tien), r[4]});
            }
        } else {
            modelBangChinh.setColumnIdentifiers(new String[]{"Thời gian", "Thú cưng & Chủ", "Dịch vụ", "Ghi chú chăm sóc", "Trạng thái"});
            if (maNV != null) {
                List<Object[]> rows = dashboardDAO.getLichHenBangChinh(tuNgay, denNgay, maNV, true, 15);
                for (Object[] r : rows) {
                    modelBangChinh.addRow(r);
                }
            }
        }
        caiDatRendererTrangThaiCotCuoi(4);
    }

    /** Đổ danh sách cảnh báo / nhắc việc bên phải Tầng 3 theo tab đang chọn. */
    private void doDuLieuCanXuLyNgay() {
        capNhatTrangThaiNutTab();
        pnlAlertList.removeAll();
        String maNV = layMaNhanVienHienTai();

        switch (tabCanXuLyHienTai) {
            case "STOCK": {
                List<Object[]> ds = dashboardDAO.getDanhSachSanPhamTonThap(NGUONG_TON_THAP, 8);
                if (ds.isEmpty()) {
                    pnlAlertList.add(taoTrangThaiTrong("Không có sản phẩm sắp hết hàng (tồn <= " + NGUONG_TON_THAP + ")"));
                } else {
                    for (int i = 0; i < ds.size(); i++) {
                        Object[] sp = ds.get(i);
                        int ton = (int) sp[3];
                        boolean nguyCap = ton <= 3;
                        pnlAlertList.add(taoItemCanXuLy(
                                String.valueOf(sp[1]),
                                sp[0] + " • Loại: " + sp[2],
                                "Còn " + ton,
                                nguyCap ? AppTheme.STATUS_DANGER_BG : AppTheme.STATUS_WARNING_BG,
                                nguyCap ? AppTheme.STATUS_DANGER : AppTheme.STATUS_WARNING,
                                "PRODUCTS"
                        ));
                        if (i < ds.size() - 1) {
                            pnlAlertList.add(Box.createVerticalStrut(8));
                        }
                    }
                }
                break;
            }
            case "RETURNS":
            case "RETURNS_CASHIER": {
                boolean laThuNgan = (vaiTroHienTai == VaiTroDashboard.THU_NGAN);
                List<Object[]> ds = (laThuNgan && maNV == null)
                        ? new ArrayList<>()
                        : dashboardDAO.getDanhSachPhieuTraCanXuLy(laThuNgan ? maNV : null, laThuNgan, 8);
                if (ds.isEmpty()) {
                    pnlAlertList.add(taoTrangThaiTrong("Không có phiếu trả hàng cần xử lý"));
                } else {
                    for (int i = 0; i < ds.size(); i++) {
                        Object[] pt = ds.get(i);
                        BigDecimal tien = (BigDecimal) pt[3];
                        String trangThai = String.valueOf(pt[4]);
                        boolean daDuyet = PhieuTraHang_DAO.DA_DUYET.equals(trangThai);
                        pnlAlertList.add(taoItemCanXuLy(
                                pt[0] + " • HĐ " + pt[1],
                                "Khách: " + pt[2] + " • Dự kiến: " + formatTien(tien),
                                trangThai,
                                daDuyet ? AppTheme.STATUS_INFO_BG : AppTheme.STATUS_WARNING_BG,
                                daDuyet ? AppTheme.STATUS_INFO : AppTheme.STATUS_WARNING,
                                "RETURNS"
                        ));
                        if (i < ds.size() - 1) {
                            pnlAlertList.add(Box.createVerticalStrut(8));
                        }
                    }
                }
                break;
            }
            case "INVOICES": {
                String maNVLoc = (vaiTroHienTai == VaiTroDashboard.THU_NGAN) ? maNV : null;
                List<Object[]> ds = (vaiTroHienTai == VaiTroDashboard.THU_NGAN && maNVLoc == null)
                        ? new ArrayList<>()
                        : dashboardDAO.getDanhSachHoaDonGanNhat(maNVLoc, 6);
                if (ds.isEmpty()) {
                    pnlAlertList.add(taoTrangThaiTrong("Chưa có hóa đơn nào"));
                } else {
                    for (int i = 0; i < ds.size(); i++) {
                        Object[] hd = ds.get(i);
                        BigDecimal tien = (BigDecimal) hd[3];
                        pnlAlertList.add(taoItemCanXuLy(
                                hd[0] + " • " + hd[1],
                                hd[2] + " • " + hd[4],
                                formatTien(tien),
                                AppTheme.STATUS_SUCCESS_BG,
                                AppTheme.STATUS_SUCCESS,
                                "INVOICES"
                        ));
                        if (i < ds.size() - 1) {
                            pnlAlertList.add(Box.createVerticalStrut(8));
                        }
                    }
                }
                break;
            }
            case "CARE_MISSING": {
                List<Object[]> ds = (maNV != null)
                        ? dashboardDAO.getDanhSachLichHenChuaGhiHoSo(maNV, 8)
                        : new ArrayList<>();
                if (ds.isEmpty()) {
                    pnlAlertList.add(taoTrangThaiTrong("Không có hồ sơ chăm sóc còn thiếu"));
                } else {
                    for (int i = 0; i < ds.size(); i++) {
                        Object[] lh = ds.get(i);
                        pnlAlertList.add(taoItemCanXuLy(
                                lh[2] + " • Khách: " + lh[3],
                                lh[0] + " • Hoàn thành lúc " + lh[1],
                                "Chưa ghi hồ sơ",
                                AppTheme.STATUS_DANGER_BG,
                                AppTheme.STATUS_DANGER,
                                "HISTORY"
                        ));
                        if (i < ds.size() - 1) {
                            pnlAlertList.add(Box.createVerticalStrut(8));
                        }
                    }
                }
                break;
            }
            case "CARE_UPCOMING":
            default: {
                List<Object[]> ds = (maNV != null)
                        ? dashboardDAO.getDanhSachLichSapToi(maNV, 8)
                        : new ArrayList<>();
                if (ds.isEmpty()) {
                    pnlAlertList.add(taoTrangThaiTrong("Không có lịch hẹn sắp tới"));
                } else {
                    for (int i = 0; i < ds.size(); i++) {
                        Object[] lh = ds.get(i);
                        pnlAlertList.add(taoItemCanXuLy(
                                lh[2] + " • Khách: " + lh[3],
                                lh[0] + " • " + (lh[4] != null ? lh[4] : "Dịch vụ chăm sóc"),
                                String.valueOf(lh[1]),
                                AppTheme.STATUS_INFO_BG,
                                AppTheme.STATUS_INFO,
                                "APPOINTMENTS"
                        ));
                        if (i < ds.size() - 1) {
                            pnlAlertList.add(Box.createVerticalStrut(8));
                        }
                    }
                }
                break;
            }
        }

        pnlAlertList.revalidate();
        pnlAlertList.repaint();
    }

    // =========================================================================
    // PHẦN 5: HÀM TÍNH TOÁN & ĐỊNH DẠNG DÙNG CHUNG
    // =========================================================================

    /** Lấy mã nhân viên hiện tại từ UserSession (trả về null nếu chưa đăng nhập). */
    private String layMaNhanVienHienTai() {
        return (UserSession.getInstance().getNhanVien() != null)
                ? UserSession.getInstance().getNhanVien().getMaNV()
                : null;
    }

    /** Tính khoảng ngày của kỳ trước để so sánh tăng trưởng với kỳ hiện tại. */
    private LocalDate[] tinhKhoangNgayKyTruoc(LocalDate tuNgay, LocalDate denNgay) {
        if ("Hôm nay".equals(mocThoiGianHienTai)) {
            LocalDate homQua = denNgay.minusDays(1);
            return new LocalDate[]{homQua, homQua};
        }
        if ("Tháng này".equals(mocThoiGianHienTai)) {
            return new LocalDate[]{tuNgay.minusMonths(1), denNgay.minusMonths(1)};
        }
        return new LocalDate[]{tuNgay.minusDays(7), tuNgay.minusDays(1)};
    }

    /** Tính chuỗi % tăng/giảm an toàn bằng BigDecimal (tránh lỗi chia cho 0 và chia vô hạn). */
    private String taoChuoiTangTruong(BigDecimal kyNay, BigDecimal kyTruoc) {
        if (kyTruoc.compareTo(BigDecimal.ZERO) <= 0) {
            return kyNay.compareTo(BigDecimal.ZERO) > 0
                    ? "Mới phát sinh kỳ này"
                    : "0% so với kỳ trước";
        }
        BigDecimal phanTram = kyNay.subtract(kyTruoc)
                .multiply(BigDecimal.valueOf(100))
                .divide(kyTruoc, 1, RoundingMode.HALF_UP);
        String dau = phanTram.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "";
        return dau + phanTram.toPlainString() + "% so với kỳ trước";
    }

    /** Tính tỷ lệ hoàn thành (%) trên tổng số lịch khác "Đã hủy". */
    private String tinhChuoiTyLeHoanThanh(int cho, int dangLam, int xong) {
        int tongKhacHuy = cho + dangLam + xong;
        if (tongKhacHuy == 0) {
            return "-- %";
        }
        double tyLe = (xong * 100.0) / tongKhacHuy;
        return String.format("%.1f%%", tyLe);
    }

    /** Quy đổi 2 giá trị thành cặp phần trăm nguyên có tổng bằng 100% (trả [0, 0] nếu cả hai bằng 0). */
    private int[] tinhPhanTramHaiPhan(double phan1, double phan2) {
        double tong = phan1 + phan2;
        if (tong <= 0) {
            return new int[]{0, 0};
        }
        int p1 = (int) Math.round(phan1 * 100.0 / tong);
        return new int[]{p1, 100 - p1};
    }

    /** Quy đổi giờ trong ngày (0..23) về chỉ số 6 khung giờ hiển thị biểu đồ ngày. */
    private int xacDinhChiSoKhungGio(int gio) {
        if (gio < 10) return 0;
        if (gio < 12) return 1;
        if (gio < 14) return 2;
        if (gio < 16) return 3;
        if (gio < 18) return 4;
        return 5;
    }

    /** Định dạng BigDecimal sang chuỗi tiền VNĐ (ví dụ "1.250.000 đ"). */
    private String formatTien(BigDecimal tien) {
        return dfTien.format(tien != null ? tien : BigDecimal.ZERO) + " đ";
    }

    // =========================================================================
    // PHẦN 6: TIỆN ÍCH UI & CUSTOM COMPONENTS
    // =========================================================================

    private JButton taoNutTacVuNhanh(String text, Color bg, Color fg, String targetScreen) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.equals(Color.WHITE) ? AppTheme.BORDER : bg, 1, true),
                new EmptyBorder(7, 13, 7, 13)
        ));
        if (targetScreen != null) {
            btn.addActionListener(e -> dieuHuongCoQuyen(targetScreen));
        }
        return btn;
    }

    private void themTabCanXuLy(String code, String title) {
        JButton btn = new JButton(title);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.addActionListener(e -> {
            tabCanXuLyHienTai = code;
            doDuLieuCanXuLyNgay();
        });
        alertTabButtons.put(code, btn);
        pnlAlertTabs.add(btn);
    }

    private void capNhatTrangThaiNutTab() {
        for (Map.Entry<String, JButton> entry : alertTabButtons.entrySet()) {
            boolean active = entry.getKey().equals(tabCanXuLyHienTai);
            JButton btn = entry.getValue();
            btn.setBackground(active ? AppTheme.SIDEBAR_BG : AppTheme.SOFT_BG);
            btn.setForeground(active ? Color.WHITE : AppTheme.TEXT_MUTED);
        }
    }

    private JPanel taoTrangThaiTrong(String message) {
        RoundedCard empty = new RoundedCard(10, AppTheme.SOFT_BG, AppTheme.BORDER);
        empty.setLayout(new GridBagLayout());
        empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        empty.setPreferredSize(new Dimension(0, 96));

        JLabel lbl = new JLabel(message);
        lbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lbl.setForeground(AppTheme.TEXT_MUTED);
        empty.add(lbl);
        return empty;
    }

    private JPanel taoItemCanXuLy(String title, String subtitle, String badgeText, Color badgeBg, Color badgeFg, String screenCode) {
        RoundedCard item = new RoundedCard(10, AppTheme.SOFT_BG, AppTheme.BORDER);
        item.setLayout(new BorderLayout(10, 0));
        item.setBorder(new EmptyBorder(10, 12, 10, 12));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel lblT = new JLabel(title);
        lblT.setFont(AppTheme.FONT_BOLD);
        lblT.setForeground(AppTheme.TEXT_DARK);

        JLabel lblS = new JLabel(subtitle);
        lblS.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblS.setForeground(AppTheme.TEXT_MUTED);

        textCol.add(lblT);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(lblS);

        JLabel badge = new JLabel(badgeText);
        badge.setOpaque(true);
        badge.setBackground(badgeBg);
        badge.setForeground(badgeFg);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setBorder(new EmptyBorder(4, 9, 4, 9));

        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(badge);

        item.add(textCol, BorderLayout.CENTER);
        item.add(rightWrap, BorderLayout.EAST);

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dieuHuongCoQuyen(screenCode);
            }
        });
        return item;
    }

    private JPanel taoChuThichBieuDo(String label, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);

        JPanel box = new JPanel();
        box.setBackground(color);
        box.setPreferredSize(new Dimension(10, 10));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(AppTheme.TEXT_MUTED);

        p.add(box);
        p.add(lbl);
        return p;
    }

    private void caiDatRendererTrangThaiCotCuoi(int colIndex) {
        tblBangChinh.getColumnModel().getColumn(colIndex).setCellRenderer(new StatusBadgeRenderer());
    }

    /** Card bo góc viền mảnh đồng bộ với phong cách HeaderPanel. */
    private static class RoundedCard extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        RoundedCard(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, radius, radius);
            g2.setColor(bgColor);
            g2.fill(shape);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Thẻ KPI có vạch nhấn bên trái, tiêu đề, giá trị lớn, trend và dòng meta. */
    private class KpiCard extends RoundedCard {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private Color accentColor = AppTheme.SIDEBAR_BG;
        private String targetScreen;
        private final JLabel lblTitle = new JLabel();
        private final JLabel lblValue = new JLabel();
        private final JLabel lblTrend = new JLabel();
        private final JLabel lblMeta = new JLabel();

        KpiCard() {
            super(14, Color.WHITE, AppTheme.BORDER);
            setLayout(new BorderLayout(0, 6));
            setBorder(new EmptyBorder(12, 16, 12, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            lblTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblTitle.setForeground(AppTheme.TEXT_MUTED);

            lblValue.setFont(new Font("SansSerif", Font.BOLD, 19));
            lblValue.setForeground(AppTheme.TEXT_DARK);

            JPanel bottom = new JPanel(new BorderLayout(6, 0));
            bottom.setOpaque(false);
            bottom.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER),
                    new EmptyBorder(6, 0, 0, 0)
            ));

            lblTrend.setFont(new Font("SansSerif", Font.BOLD, 11));
            lblMeta.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lblMeta.setForeground(AppTheme.TEXT_MUTED);
            lblMeta.setHorizontalAlignment(SwingConstants.RIGHT);

            bottom.add(lblTrend, BorderLayout.WEST);
            bottom.add(lblMeta, BorderLayout.CENTER);

            add(lblTitle, BorderLayout.NORTH);
            add(lblValue, BorderLayout.CENTER);
            add(bottom, BorderLayout.SOUTH);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (targetScreen != null) {
                        dieuHuongCoQuyen(targetScreen);
                    }
                }
            });
        }

        void capNhat(String title, String value, String trend, boolean positive, String meta, Color accent, String screenCode) {
            this.accentColor = accent;
            this.targetScreen = screenCode;
            setCursor(new Cursor(screenCode != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            lblTitle.setText(title);
            lblValue.setText(value);
            lblTrend.setText(trend);
            lblTrend.setForeground(positive ? AppTheme.STATUS_SUCCESS : AppTheme.STATUS_DANGER);
            lblMeta.setText(meta);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(accentColor);
            g2.fill(new RoundRectangle2D.Float(0, 10, 4, getHeight() - 20f, 4, 4));
            g2.dispose();
        }
    }

    /** Thanh tỷ trọng 2 phần (Sản phẩm / Dịch vụ, Tiền mặt / PayOS, Chó / Mèo). */
    private static class RatioBarBox extends RoundedCard {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		RatioBarBox(String title, String leftLabel, int leftPct, String rightLabel, int rightPct) {
            super(10, AppTheme.SOFT_BG, AppTheme.BORDER);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(10, 12, 10, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

            JLabel lbl = new JLabel(title);
            lbl.setFont(AppTheme.FONT_BOLD);
            lbl.setForeground(AppTheme.TEXT_DARK);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel bar = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = getWidth(), h = getHeight();
                    if (leftPct <= 0 && rightPct <= 0) {
                        g2.setColor(AppTheme.BORDER);
                        g2.fillRoundRect(0, 0, w, h, 6, 6);
                        g2.dispose();
                        return;
                    }
                    int w1 = Math.round(w * (leftPct / 100f));
                    if (w1 > 0) {
                        g2.setColor(AppTheme.SIDEBAR_BG);
                        g2.fillRoundRect(0, 0, w1, h, 6, 6);
                    }
                    if (w - w1 > 0) {
                        g2.setColor(AppTheme.PRIMARY);
                        g2.fillRoundRect(w1, 0, w - w1, h, 6, 6);
                    }
                    g2.dispose();
                }
            };
            bar.setOpaque(false);
            bar.setPreferredSize(new Dimension(0, 10));
            bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
            bar.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel labels = new JPanel(new BorderLayout());
            labels.setOpaque(false);
            labels.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblL = new JLabel(leftPct + "% " + leftLabel);
            lblL.setFont(new Font("SansSerif", Font.BOLD, 11));
            lblL.setForeground(AppTheme.SIDEBAR_BG);

            JLabel lblR = new JLabel(rightPct + "% " + rightLabel);
            lblR.setFont(new Font("SansSerif", Font.BOLD, 11));
            lblR.setForeground(AppTheme.STATUS_WARNING);

            labels.add(lblL, BorderLayout.WEST);
            labels.add(lblR, BorderLayout.EAST);

            add(lbl);
            add(Box.createVerticalStrut(6));
            add(bar);
            add(Box.createVerticalStrut(6));
            add(labels);
        }
    }

    /** Dòng tiến độ Top mặt hàng / dịch vụ nổi bật. */
    private static class ProgressTopItem extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		ProgressTopItem(String title, String sub, String rightVal, int pct) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

            JPanel top = new JPanel(new BorderLayout(8, 0));
            top.setOpaque(false);
            top.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblT = new JLabel(title);
            lblT.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblT.setForeground(AppTheme.TEXT_DARK);

            JLabel lblV = new JLabel(rightVal);
            lblV.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblV.setForeground(AppTheme.SIDEBAR_BG);

            top.add(lblT, BorderLayout.WEST);
            top.add(lblV, BorderLayout.EAST);

            JLabel lblSub = new JLabel(sub);
            lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lblSub.setForeground(AppTheme.TEXT_MUTED);
            lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel bar = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(AppTheme.SOFT_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                    g2.setColor(AppTheme.SIDEBAR_BG);
                    g2.fillRoundRect(0, 0, Math.round(getWidth() * (pct / 100f)), getHeight(), 6, 6);
                    g2.dispose();
                }
            };
            bar.setOpaque(false);
            bar.setPreferredSize(new Dimension(0, 6));
            bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
            bar.setAlignmentX(Component.LEFT_ALIGNMENT);

            add(top);
            add(lblSub);
            add(Box.createVerticalStrut(4));
            add(bar);
        }
    }

    /** Biểu đồ cột xếp chồng bằng Graphics2D (chuỗi 1: Navy #123958, chuỗi 2: Cam #FFB14B). */
    private static class StackedBarChart extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private List<String> labels = new ArrayList<>();
        private List<Double> s1 = new ArrayList<>();
        private List<Double> s2 = new ArrayList<>();
        private boolean integerAxis = false;

        StackedBarChart() {
            setBackground(Color.WHITE);
            setOpaque(false);
        }

        void setData(List<String> labels, List<Double> s1, List<Double> s2, boolean integerAxis) {
            this.labels = labels;
            this.s1 = s1;
            this.s2 = s2;
            this.integerAxis = integerAxis;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            if (w < 80 || h < 80) {
                g2.dispose();
                return;
            }
            if (labels == null || labels.isEmpty()) {
                g2.setColor(AppTheme.SOFT_BG);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
                g2.setColor(AppTheme.BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
                g2.setFont(new Font("SansSerif", Font.ITALIC, 12));
                g2.setColor(AppTheme.TEXT_MUTED);
                String msg = "Chưa có dữ liệu biểu đồ trong kỳ này";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2 + 4);
                g2.dispose();
                return;
            }

            int padL = 42, padR = 12, padT = 12, padB = 28;
            int plotW = w - padL - padR;
            int plotH = h - padT - padB;

            double max = 1.0;
            for (int i = 0; i < labels.size(); i++) {
                double total = s1.get(i) + (i < s2.size() ? s2.get(i) : 0);
                if (total > max) max = total;
            }
            max *= 1.18;

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            for (int t = 0; t <= 4; t++) {
                int y = padT + plotH - (int) (plotH * t / 4.0);
                g2.setColor(AppTheme.BORDER);
                g2.drawLine(padL, y, padL + plotW, y);

                double val = max * t / 4.0;
                String tick = integerAxis ? String.format("%.0f", val) : String.format("%.1f", val);
                g2.setColor(AppTheme.TEXT_MUTED);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(tick, padL - fm.stringWidth(tick) - 8, y + 4);
            }

            int n = labels.size();
            double slotW = (double) plotW / n;
            int barW = (int) Math.min(36, Math.max(6, slotW * 0.52));
            int stepLabel = n > 14 ? (int) Math.ceil(n / 10.0) : 1;

            for (int i = 0; i < n; i++) {
                double v1 = s1.get(i);
                double v2 = i < s2.size() ? s2.get(i) : 0;
                int h1 = (int) ((v1 / max) * plotH);
                int h2 = (int) ((v2 / max) * plotH);

                int cx = (int) (padL + i * slotW + slotW / 2.0);
                int x = cx - barW / 2;

                if (h1 > 0) {
                    g2.setColor(AppTheme.SIDEBAR_BG);
                    g2.fillRoundRect(x, padT + plotH - h1, barW, h1, 4, 4);
                }
                if (h2 > 0) {
                    g2.setColor(AppTheme.PRIMARY);
                    g2.fillRoundRect(x, padT + plotH - h1 - h2, barW, h2, 4, 4);
                }

                if (i % stepLabel == 0 || i == n - 1) {
                    g2.setColor(AppTheme.TEXT_MUTED);
                    FontMetrics fm = g2.getFontMetrics();
                    String lbl = labels.get(i);
                    g2.drawString(lbl, cx - fm.stringWidth(lbl) / 2, padT + plotH + 18);
                }
            }

            g2.dispose();
        }
    }

    /** Renderer hiển thị cột trạng thái dạng badge màu semantic. */
    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		@Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);

            String text = value == null ? "" : value.toString();
            JLabel badge = new JLabel(text);
            badge.setOpaque(true);
            badge.setFont(new Font("SansSerif", Font.BOLD, 11));
            badge.setBorder(new EmptyBorder(3, 9, 3, 9));

            if ("Hoàn thành".equalsIgnoreCase(text) || "Đã thanh toán".equalsIgnoreCase(text)) {
                badge.setBackground(AppTheme.STATUS_SUCCESS_BG);
                badge.setForeground(AppTheme.STATUS_SUCCESS);
            } else if ("Đang thực hiện".equalsIgnoreCase(text) || "Chưa thanh toán".equalsIgnoreCase(text)) {
                badge.setBackground(AppTheme.STATUS_WARNING_BG);
                badge.setForeground(AppTheme.STATUS_WARNING);
            } else if ("Đã đặt".equalsIgnoreCase(text)) {
                badge.setBackground(AppTheme.STATUS_INFO_BG);
                badge.setForeground(AppTheme.STATUS_INFO);
            } else {
                badge.setBackground(AppTheme.STATUS_DANGER_BG);
                badge.setForeground(AppTheme.STATUS_DANGER);
            }

            wrapper.add(badge);
            return wrapper;
        }
    }
}
