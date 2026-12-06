package view;

import app.NavigationController;
import app.UserSession;
import dao.Dashboard_DAO;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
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
 * Màn hình Dashboard tổng quan theo mô hình Command Center 3 tầng, tự động thích ứng và phân quyền
 * theo 3 vai trò nhân sự trong UserSession: Chủ cửa hàng, Thu ngân, Chăm sóc.
 *
 * Lưu ý kiến trúc 2 lớp (View <-> DAO):
 * - Hiện tại chỉ dựng giao diện, phân quyền hiển thị/điều hướng (chưa kết nối DAO/CSDL và không dùng dữ liệu mẫu).
 * - Các vị trí tính toán nghiệp vụ và đổ dữ liệu từ DAO được đánh dấu rõ bằng:
 *   "// TODO [2-LỚP / CSDL]" tại các hàm taiDuLieuDashboard(), tinhVaDoDuLieuKPI(),
 *   tinhVaDoDuLieuBieuDo(), tinhVaDoDuLieuCoCauVaTop(), doDuLieuBangLichHenChinh(), doDuLieuCanXuLyNgay().
 */
public class DashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    
    private final Dashboard_DAO dashboardDAO = new Dashboard_DAO();
    private final DecimalFormat dfTien = new DecimalFormat("#,##0");

	private enum VaiTroDashboard {
        CHU_CUA_HANG("Chủ cửa hàng"),
        THU_NGAN("Thu ngân"),
        CHAM_SOC("Chăm sóc");

        final String tenHienThi;

        VaiTroDashboard(String tenHienThi) {
            this.tenHienThi = tenHienThi;
        }
    }

    private NavigationController navController;
    private VaiTroDashboard vaiTroHienTai;
    private String mocThoiGianHienTai = "Hôm nay";
    private String tabCanXuLyHienTai = "";

    // ===== Thành phần điều khiển đầu trang =====
    private JLabel lblLoiChao;
    private JLabel lblRoleBadge;
    private JLabel lblThongTinCa;
    private JComboBox<String> cboMocThoiGian;
    private JButton btnLamMoi;
    private JPanel pnlQuickActions;

    // ===== Tầng 1: 4 thẻ KPI =====
    private final List<KpiCard> kpiCards = new ArrayList<>();

    // ===== Tầng 2: Biểu đồ (Trái 65%) + Cơ cấu & Top (Phải 35%) =====
    private JLabel lblChartTitle;
    private JLabel lblChartSubtitle;
    private JPanel pnlChartLegend;
    private StackedBarChart chartPanel;

    private JLabel lblBreakdownTitle;
    private JLabel lblBreakdownSubtitle;
    private JPanel pnlBreakdownBody;

    // ===== Tầng 3: Bảng tác nghiệp (Trái 55%) + Cần xử lý ngay (Phải 45%) =====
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

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.MAIN_BG);

        // Xác định vai trò từ phiên đăng nhập (UserSession) trước khi dựng giao diện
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

        // Áp dụng phân quyền UI và đổ dữ liệu giao diện mẫu ban đầu
        apDungPhanQuyenTheoVaiTro();
        taiDuLieuDashboard();
    }

    public void setNavigationController(NavigationController navController) {
        this.navController = navController;
    }

    // =========================================================================
    // 1. PHÂN QUYỀN THEO VAI TRÒ (UserSession)
    // =========================================================================

    private VaiTroDashboard xacDinhVaiTroHienTai() {
        UserSession session = UserSession.getInstance();
        if (!session.isLoggedIn()) {
            // Mặc định xem trước dạng Chủ cửa hàng nếu chạy trực tiếp panel không qua LoginFrame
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

    /**
     * Đồng bộ lại vai trò & làm mới giao diện (gọi khi cần cập nhật lại theo UserSession).
     */
    public void capNhatTheoPhienDangNhap() {
        this.vaiTroHienTai = xacDinhVaiTroHienTai();
        apDungPhanQuyenTheoVaiTro();
        taiDuLieuDashboard();
    }

    /**
     * Phân quyền hiển thị các thành phần trên Dashboard theo từng vai trò:
     * - Chủ cửa hàng: Toàn quyền doanh thu thuần, lịch hẹn, tồn kho, duyệt trả hàng.
     * - Thu ngân: Tập trung POS, lịch hẹn chờ thu tiền, hóa đơn trong ca; ẩn cảnh báo kho quản trị & nút duyệt trả.
     * - Chăm sóc: Tập trung lịch hẹn được phân công & hồ sơ chăm sóc; ẩn hoàn toàn số liệu doanh thu/tài chính.
     */
    private void apDungPhanQuyenTheoVaiTro() {
        String tenNguoiDung = UserSession.getInstance().isLoggedIn()
                ? UserSession.getInstance().getTenNguoiDung()
                : "Quản trị viên (Xem trước)";
        String ngayHomNay = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        lblLoiChao.setText("Xin chào, " + tenNguoiDung);
        lblRoleBadge.setText(vaiTroHienTai.tenHienThi);

        // Màu badge vai trò + cấu hình Quick Actions & Tab theo quyền
        pnlQuickActions.removeAll();
        pnlAlertTabs.removeAll();
        alertTabButtons.clear();

        if (vaiTroHienTai == VaiTroDashboard.CHU_CUA_HANG) {
            lblRoleBadge.setBackground(AppTheme.SIDEBAR_BG);
            lblRoleBadge.setForeground(Color.WHITE);
            lblThongTinCa.setText("Hôm nay " + ngayHomNay + " • Toàn quyền điều hành doanh thu, lịch hẹn & kho hàng");

            pnlQuickActions.add(taoNutTacVuNhanh("+ Lập hóa đơn (POS)", AppTheme.SIDEBAR_BG, Color.WHITE, "BANHANG"));
            pnlQuickActions.add(taoNutTacVuNhanh("+ Đặt lịch hẹn", Color.WHITE, AppTheme.SIDEBAR_BG, "APPOINTMENTS"));
            pnlQuickActions.add(taoNutTacVuNhanh("Duyệt trả hàng", AppTheme.STATUS_WARNING_BG, AppTheme.STATUS_WARNING, "RETURNS"));

            lblChartTitle.setText("Doanh thu thuần (Sản phẩm vs Dịch vụ)");
            lblChartSubtitle.setText("Đã trừ phiếu trả hàng hoàn tất • Đơn vị: triệu VNĐ");
            lblBreakdownTitle.setText("Cơ cấu & Top nổi bật");
            lblBreakdownSubtitle.setText("Tỷ trọng nguồn thu và mặt hàng/dịch vụ dẫn đầu");

            lblTableTitle.setText("Lịch hẹn hôm nay");
            lblTableSubtitle.setText("Theo dõi tiến độ chăm sóc & chuyển thanh toán POS");
            manHinhXemTatCa = "APPOINTMENTS";

            lblAlertTitle.setText("Cần xử lý ngay");
            lblAlertSubtitle.setText("Cảnh báo tồn kho, phiếu trả chờ duyệt & hóa đơn mới");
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

            lblChartTitle.setText("Lưu lượng giao dịch theo khung giờ");
            lblChartSubtitle.setText("Doanh thu quầy thu ngân (Sản phẩm vs Dịch vụ) • Đơn vị: triệu VNĐ");
            lblBreakdownTitle.setText("Phương thức thanh toán & Đơn gần nhất");
            lblBreakdownSubtitle.setText("Đối soát Tiền mặt vs Chuyển khoản PayOS QR");

            lblTableTitle.setText("Lịch hẹn đã xong chờ thu tiền");
            lblTableSubtitle.setText("Bấm \"Xem tất cả\" hoặc mở POS để thanh toán dịch vụ");
            manHinhXemTatCa = "BANHANG";

            lblAlertTitle.setText("Hoạt động quầy thu ngân");
            lblAlertSubtitle.setText("Hóa đơn mới lập và phiếu trả hàng cần theo dõi");
            themTabCanXuLy("INVOICES", "Hóa đơn mới");
            themTabCanXuLy("RETURNS_CASHIER", "Phiếu trả của quầy");
            tabCanXuLyHienTai = "INVOICES";

        } else { // CHAM_SOC
            lblRoleBadge.setBackground(AppTheme.STATUS_SUCCESS_BG);
            lblRoleBadge.setForeground(AppTheme.STATUS_SUCCESS);
            lblThongTinCa.setText("Hôm nay " + ngayHomNay + " • Lịch hẹn chăm sóc thú cưng (ẩn dữ liệu tài chính)");

            pnlQuickActions.add(taoNutTacVuNhanh("+ Tiếp nhận lịch hẹn", AppTheme.SIDEBAR_BG, Color.WHITE, "APPOINTMENTS"));
            pnlQuickActions.add(taoNutTacVuNhanh("Ghi lịch sử chăm sóc", Color.WHITE, AppTheme.SIDEBAR_BG, "HISTORY"));
            pnlQuickActions.add(taoNutTacVuNhanh("Danh sách thú cưng", Color.WHITE, AppTheme.SIDEBAR_BG, "PETS"));

            lblChartTitle.setText("Số ca chăm sóc theo ngày");
            lblChartSubtitle.setText("Khối lượng lượt thú cưng đã phục vụ • Đơn vị: lượt");
            lblBreakdownTitle.setText("Phân loại thú cưng & Dịch vụ nổi bật");
            lblBreakdownSubtitle.setText("Tỷ lệ Chó / Mèo và dịch vụ thực hiện nhiều nhất");

            lblTableTitle.setText("Lịch hẹn được phân công hôm nay");
            lblTableSubtitle.setText("Theo dõi giờ hẹn, lưu ý thú cưng và cập nhật trạng thái");
            manHinhXemTatCa = "APPOINTMENTS";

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

    /**
     * Kiểm tra quyền điều hướng nhanh ngay tại tầng giao diện trước khi gọi NavigationController.
     */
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
        } else {
            JOptionPane.showMessageDialog(this,
                    "Chuyển tới màn hình: " + screenCode + " (chưa gắn NavigationController).",
                    "Thông báo điều hướng", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // =========================================================================
    // 2. XÂY DỰNG KHUNG GIAO DIỆN (CHỈ UI — KHÔNG GỌI CSDL)
    // =========================================================================

    private JPanel taoThanhDieuKhienTren() {
        RoundedCard card = new RoundedCard(16, Color.WHITE, AppTheme.BORDER);
        card.setLayout(new BorderLayout(16, 12));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Bên trái: Lời chào + Badge vai trò + Mô tả ca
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

        // Bên phải: Bộ lọc mốc thời gian + Làm mới + Quick Actions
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

    private JPanel taoHangPhanTichTrucQuan() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 315));
        row.setPreferredSize(new Dimension(0, 315));

        // Trái 65%: Biểu đồ cột xếp chồng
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

        // Phải 35%: Cơ cấu & Top nổi bật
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

    private JPanel taoHangTacNghiepTrucTiep() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 325));
        row.setPreferredSize(new Dimension(0, 325));

        // Trái 55%: Bảng lịch hẹn / tác nghiệp chính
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

        // Phải 45%: Khối Cần xử lý ngay (chứa các tab theo vai trò)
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
    // 3. CÁC HÀM TÍNH TOÁN & ĐỔ DỮ LIỆU (MÔ HÌNH 2 LỚP — XỬ LÝ TẠI VIEW)
    // =========================================================================

    /**
     * Hàm điều phối trung tâm khi mở Dashboard, đổi bộ lọc thời gian hoặc bấm "Làm mới".
     *
     * TODO [2-LỚP / CSDL]:
     * 1. Quy đổi `mocThoiGianHienTai` ("Hôm nay" | "7 ngày gần nhất" | "Tháng này") thành `tuNgay`, `denNgay`
     *    và kỳ trước tương ứng (`tuNgayKyTruoc`, `denNgayKyTruoc`) để tính % tăng trưởng.
     * 2. Gọi tuần tự 5 hàm con bên dưới để truy vấn DAO, tính toán chỉ số và cập nhật UI.
     * 3. Nếu cần tránh đơ giao diện khi query SQL Server, cân nhắc bọc phần gọi DAO trong SwingWorker.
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

    /**
     * Tính toán và đổ dữ liệu vào 4 thẻ KPI theo vai trò.
     *
     * TODO [2-LỚP / CSDL]:
     * - Với CHỦ CỬA HÀNG:
     *   + Card 1 (Doanh thu thuần): dùng ThongKe_DAO.getThongKeDoanhThu(tuNgay, denNgay)
     *     tổng hợp `thanhTien` (đã trừ PhieuTraHang trạng thái "Đã hoàn tất"), so sánh với kỳ trước -> tính % tăng/giảm.
     *   + Card 2 (Lịch hẹn hôm nay): dùng LichHen_DAO.getAllLichHen() lọc ngày hôm nay, đếm theo trạng thái
     *     ("Đã đặt", "Đang thực hiện", "Hoàn thành") để hiển thị sub-status.
     *   + Card 3 (Cảnh báo tồn kho): dùng ThongKe_DAO.getBaoCaoTonKho() đếm sản phẩm có `soLuongTon <= 10`.
     *   + Card 4 (Trả hàng chờ duyệt): dùng PhieuTraHang_DAO đếm phiếu `trangThai = "Chờ duyệt"` và tổng tiền ước hoàn.
     * - Với THU NGÂN:
     *   + Card 1: HoaDon_DAO.locHoaDon(...) đếm tổng hóa đơn kỳ này + tách Tiền mặt / Chuyển khoản PayOS.
     *   + Card 2: LichHen_DAO + ChiTietLichHen đếm lịch `Hoàn thành` nhưng `trangThaiThanhToan = false`.
     *   + Card 3: Tổng `HoaDon.tongTien` lọc theo `maNV` của `UserSession.getInstance().getNhanVien()`.
     *   + Card 4: Số phiếu trả hàng đã lập trong ngày của quầy.
     * - Với CHĂM SÓC (ẨN TOÀN BỘ TÀI CHÍNH):
     *   + Card 1: LichHen_DAO lọc `ngayGioHen` hôm nay và `maNV` hiện tại, tách xong / đang làm / chờ.
     *   + Card 2: Lịch hẹn sắp tới giờ gần nhất trong ngày.
     *   + Card 3: Đếm lịch hẹn `Hoàn thành` nhưng chưa có bản ghi tương ứng trong bảng `LichSuChamSoc`.
     *   + Card 4: Tỷ lệ hoàn thành = (Số lịch Hoàn thành / Tổng lịch khác Đã hủy) * 100%.
     */
    private void tinhVaDoDuLieuKPI(LocalDate tuNgay, LocalDate denNgay) {
    	//Quản lý
    	LocalDate[] kyTruocRange = tinhKhoangNgayKyTruoc(tuNgay, denNgay);
    	BigDecimal doanhThuKyNay = BigDecimal.ZERO;
    	BigDecimal doanhThuKyTruoc = BigDecimal.ZERO;
    	String ghiChuMeta = tuNgay + " -> " + denNgay;
    	doanhThuKyNay = dashboardDAO.getDoanhThuThuan(tuNgay, denNgay, null);
		doanhThuKyTruoc = dashboardDAO.getDoanhThuThuan(kyTruocRange[0], kyTruocRange[1], null);
		String giaTriHienThi = dfTien.format(doanhThuKyNay)+" đ";
		String trendTxt = taoChuoiTangTruong(doanhThuKyNay, doanhThuKyTruoc);
		boolean tangTruong = doanhThuKyNay.compareTo(doanhThuKyTruoc)>=0;
		String tieuDeCard1 = "Hôm nay".equals(mocThoiGianHienTai) ? "Doanh thu thuần hôm nay":("Doanh thu thuần (" +("Tháng này".equals(mocThoiGianHienTai) ? "tháng này":"7 ngày")+")");
    	
		//Thu ngân
		String maNV = (UserSession.getInstance().getNhanVien() != null) ? UserSession.getInstance().getNhanVien().getMaNV() : null;
		BigDecimal doanhThuCa = BigDecimal.ZERO;
		BigDecimal doanhThuCaTruoc = BigDecimal.ZERO;
		String metaCa = (maNV != null) ? "Nhân viên: "+maNV : "Chưa xác định!";
		if(maNV!=null) {
			doanhThuCa = dashboardDAO.getDoanhThuThuan(tuNgay, denNgay, maNV);
			doanhThuCaTruoc = dashboardDAO.getDoanhThuThuan(kyTruocRange[0], kyTruocRange[1], maNV);
		}
		
		//NV chăm sóc
		
        if (vaiTroHienTai == VaiTroDashboard.CHU_CUA_HANG) {
        	 kpiCards.get(0).capNhat(tieuDeCard1, giaTriHienThi, trendTxt, tangTruong, ghiChuMeta, AppTheme.SIDEBAR_BG, "STAT_REVENUE");
            if ("Hôm nay".equals(mocThoiGianHienTai)) {
               
                kpiCards.get(1).capNhat("Lịch hẹn hôm nay", "0 lịch", "Chờ: 0 | Làm: 0 | Xong: 0", true, "Lịch trong ngày", AppTheme.STATUS_INFO, "APPOINTMENTS");
                kpiCards.get(2).capNhat("Cảnh báo tồn kho", "0 SP", "Ngưỡng cảnh báo: tồn <= 10", true, "Báo cáo tồn kho", AppTheme.STATUS_DANGER, "STAT_INVENTORY");
                kpiCards.get(3).capNhat("Trả hàng chờ duyệt", "0 phiếu", "Tổng ước hoàn: 0 đ", true, "Phiếu trả hàng", AppTheme.PRIMARY, "RETURNS");
            } else {
                String nhanKy = "Tháng này".equals(mocThoiGianHienTai) ? "tháng này" : "7 ngày";	
                kpiCards.get(1).capNhat("Lượt lịch hẹn (" + nhanKy + ")", "0 lịch", "Tỷ lệ hoàn thành: --%", true, "Tổng lịch hẹn", AppTheme.STATUS_INFO, "APPOINTMENTS");
                kpiCards.get(2).capNhat("Cảnh báo tồn kho", "0 SP", "Sản phẩm có tồn <= 10", true, "Báo cáo tồn kho", AppTheme.STATUS_DANGER, "STAT_INVENTORY");
                kpiCards.get(3).capNhat("Phiếu trả chờ duyệt", "0 phiếu", "Tỷ lệ trả hàng: --%", true, "Phiếu trả hàng", AppTheme.PRIMARY, "RETURNS");
            }
        } else if (vaiTroHienTai == VaiTroDashboard.THU_NGAN) {
            kpiCards.get(0).capNhat("Hóa đơn đã lập (" + mocThoiGianHienTai + ")", "0 hóa đơn", "Tiền mặt: 0 | PayOS: 0", true, "Tra cứu hóa đơn", AppTheme.SIDEBAR_BG, "INVOICES");
            kpiCards.get(1).capNhat("Dịch vụ chờ thanh toán", "0 lịch hẹn", "Tổng chờ thu: 0 đ", true, "Mở quầy POS", AppTheme.PRIMARY, "BANHANG");
            kpiCards.get(2).capNhat("Doanh thu ca của tôi", dfTien.format(doanhThuCa)+ " đ", taoChuoiTangTruong(doanhThuCa, doanhThuCaTruoc), doanhThuCa.compareTo(doanhThuCaTruoc)>=0, metaCa, AppTheme.STATUS_SUCCESS, "INVOICES");
            kpiCards.get(3).capNhat("Phiếu trả hàng đã lập", "0 phiếu", "Chờ duyệt / hoàn tiền", true, "Phiếu trả hàng", AppTheme.STATUS_INFO, "RETURNS");
        } else {
            kpiCards.get(0).capNhat("Lịch được giao (" + mocThoiGianHienTai + ")", "0 lịch", "Xong: 0 | Làm: 0 | Chờ: 0", true, "Theo nhân viên trực", AppTheme.SIDEBAR_BG, "APPOINTMENTS");
            kpiCards.get(1).capNhat("Lịch sắp tới giờ", "Chưa có lịch", "Lịch hẹn kế tiếp", true, "Xem lịch hẹn", AppTheme.PRIMARY, "APPOINTMENTS");
            kpiCards.get(2).capNhat("Chưa ghi Lịch sử chăm sóc", "0 hồ sơ", "Lịch hoàn thành cần ghi", true, "Lịch sử chăm sóc", AppTheme.STATUS_DANGER, "HISTORY");
            kpiCards.get(3).capNhat("Tỷ lệ hoàn thành", "-- %", "Không tính lịch đã hủy", true, "Hiệu suất chăm sóc", AppTheme.STATUS_SUCCESS, "APPOINTMENTS");
        }
    }
    
    private LocalDate[] tinhKhoangNgayKyTruoc(LocalDate tuNgay, LocalDate denNgay) {
    	if("Hôm nay".equals(mocThoiGianHienTai)) {
    		LocalDate homQua = denNgay.minusDays(1);
    		return new LocalDate[] {homQua, homQua};
    	}else if("Tháng này".equals(mocThoiGianHienTai)) {
    		return new LocalDate[] {tuNgay.minusMonths(1), denNgay.minusMonths(1)};
    	}else {
    		return new LocalDate[] {tuNgay.minusDays(7), denNgay.minusDays(1)};
    	}
    }
    
    private String taoChuoiTangTruong(BigDecimal kyNay, BigDecimal kyTruoc) {
    	if(kyTruoc.compareTo(BigDecimal.ZERO)<=0) {
    		return kyNay.compareTo(BigDecimal.ZERO)>0 ? "Mới phát sinh kỳ này":"0% so với kỳ trước";
    	}
    	BigDecimal phanTram = kyNay.subtract(kyTruoc).multiply(BigDecimal.valueOf(100)).divide(kyTruoc, 1, RoundingMode.HALF_UP);
    	String dau = phanTram.compareTo(BigDecimal.ZERO) >= 0 ? "+":"";
    	return dau + phanTram.toPlainString()+ "% so với kỳ trước";
    }

    /**
     * Tính toán và vẽ dữ liệu lên biểu đồ cột xếp chồng ở tầng 2.
     *
     * TODO [2-LỚP / CSDL]:
     * - CHỦ CỬA HÀNG: Gom nhóm theo ngày (7 ngày gần nhất / các ngày trong tháng / các khung giờ nếu "Hôm nay"):
     *   + Chuỗi 1 (`giaTriSanPham`): Tổng `ChiTietHoaDon_SanPham.thanhTien` - tiền trả sản phẩm hoàn tất.
     *   + Chuỗi 2 (`giaTriDichVu`): Tổng `ChiTietHoaDon_DichVu.donGia`.
     * - THU NGÂN: Gom nhóm giao dịch trong ca theo khung giờ (8-10h, 10-12h, ..., 20-21h) lọc theo `maNV`.
     * - CHĂM SÓC: Chỉ truyền chuỗi 1 (`soCaChamSoc`) từ `LichHen_DAO` theo ngày trong tuần/tháng, để chuỗi 2 = 0.
     */
    private void tinhVaDoDuLieuBieuDo(LocalDate tuNgay, LocalDate denNgay) {
        pnlChartLegend.removeAll();
        if (vaiTroHienTai == VaiTroDashboard.CHAM_SOC) {
            pnlChartLegend.add(taoChuThichBieuDo("Lượt chăm sóc", AppTheme.SIDEBAR_BG));
            chartPanel.setData(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), true);
        } else {
            pnlChartLegend.add(taoChuThichBieuDo("Sản phẩm", AppTheme.SIDEBAR_BG));
            pnlChartLegend.add(taoChuThichBieuDo("Dịch vụ", AppTheme.PRIMARY));
            chartPanel.setData(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), false);
        }
        pnlChartLegend.revalidate();
        pnlChartLegend.repaint();
    }

    /**
     * Tính tỷ trọng cơ cấu và danh sách Top 3-4 mặt hàng/dịch vụ nổi bật ở cột phải tầng 2.
     *
     * TODO [2-LỚP / CSDL]:
     * - CHỦ CỬA HÀNG:
     *   + Tính % Sản phẩm vs % Dịch vụ trên tổng doanh thu từ `ThongKe_DAO.getThongKeSanPham` & `getThongKeDichVu`.
     *   + Sắp xếp giảm dần để lấy Top 3 sản phẩm/dịch vụ mang lại doanh thu cao nhất.
     * - THU NGÂN:
     *   + Tính % số hóa đơn/giá trị theo `HoaDon.phuongThucTT` ("Tiền mặt" vs "Chuyển khoản").
     *   + Hiển thị 3 hóa đơn mới nhất từ `HoaDon_DAO.getTop20HoaDonGanNhat()`.
     * - CHĂM SÓC:
     *   + Tính % loài thú cưng (`ThuCung.loai`: Chó vs Mèo) trong các lịch hẹn được giao.
     *   + Đếm Top 3 `DichVu` thực hiện nhiều nhất trong kỳ.
     */
    private void tinhVaDoDuLieuCoCauVaTop(LocalDate tuNgay, LocalDate denNgay) {
        pnlBreakdownBody.removeAll();

        if (vaiTroHienTai == VaiTroDashboard.CHU_CUA_HANG) {
            pnlBreakdownBody.add(new RatioBarBox("Tỷ trọng Sản phẩm / Dịch vụ", "Sản phẩm", 0, "Dịch vụ", 0));
            pnlBreakdownBody.add(Box.createVerticalStrut(16));
            pnlBreakdownBody.add(taoTrangThaiTrong("Chưa có dữ liệu top sản phẩm & dịch vụ"));
        } else if (vaiTroHienTai == VaiTroDashboard.THU_NGAN) {
            pnlBreakdownBody.add(new RatioBarBox("Phương thức thanh toán", "Tiền mặt", 0, "PayOS QR", 0));
            pnlBreakdownBody.add(Box.createVerticalStrut(16));
            pnlBreakdownBody.add(taoTrangThaiTrong("Chưa có dữ liệu hóa đơn gần nhất"));
        } else {
            pnlBreakdownBody.add(new RatioBarBox("Phân loại thú cưng phục vụ", "Chó", 0, "Mèo", 0));
            pnlBreakdownBody.add(Box.createVerticalStrut(16));
            pnlBreakdownBody.add(taoTrangThaiTrong("Chưa có dữ liệu dịch vụ nổi bật"));
        }

        pnlBreakdownBody.revalidate();
        pnlBreakdownBody.repaint();
    }

    /**
     * Đổ dữ liệu bảng tác nghiệp chính bên trái tầng 3.
     *
     * TODO [2-LỚP / CSDL]:
     * - CHỦ CỬA HÀNG: Gọi `LichHen_DAO.getAllLichHen()`, lọc các lịch hẹn ngày hôm nay, sắp xếp tăng dần theo `ngayGioHen`.
     * - THU NGÂN: Truy vấn các `LichHen` có `trangThai = "Hoàn thành"` và có `ChiTietLichHen.trangThaiThanhToan = 0`
     *   để thu ngân bấm chuyển sang `BanHangPanel` thu tiền.
     * - CHĂM SÓC: Gọi `LichHen_DAO.getAllLichHen()`, lọc theo `maNV` của `UserSession.getInstance().getNhanVien()`
     *   và ngày hôm nay; cột cuối hiển thị trạng thái ("Đã đặt", "Đang thực hiện", "Hoàn thành").
     */
    private void doDuLieuBangLichHenChinh(LocalDate tuNgay, LocalDate denNgay) {
        modelBangChinh.setRowCount(0);

        if (vaiTroHienTai == VaiTroDashboard.CHU_CUA_HANG) {
            modelBangChinh.setColumnIdentifiers(new String[]{"Giờ", "Khách hàng / Thú cưng", "Dịch vụ", "Nhân viên", "Trạng thái"});
        } else if (vaiTroHienTai == VaiTroDashboard.THU_NGAN) {
            modelBangChinh.setColumnIdentifiers(new String[]{"Mã LH", "Khách hàng / Thú cưng", "Dịch vụ đã xong", "Số tiền", "Thanh toán"});
        } else {
            modelBangChinh.setColumnIdentifiers(new String[]{"Giờ hẹn", "Thú cưng & Chủ", "Dịch vụ", "Ghi chú chăm sóc", "Trạng thái"});
        }
        caiDatRendererTrangThaiCotCuoi(4);
    }

    /**
     * Đổ danh sách nhắc việc / cảnh báo vào khối bên phải tầng 3 theo tab đang chọn (`tabCanXuLyHienTai`).
     *
     * TODO [2-LỚP / CSDL]:
     * - Tab "STOCK" (Chỉ Chủ cửa hàng): Gọi `ThongKe_DAO.getBaoCaoTonKho()` lọc `soLuongTon <= 10`, sắp xếp tăng dần.
     * - Tab "RETURNS" / "RETURNS_CASHIER": Gọi `PhieuTraHang_DAO` lọc phiếu "Chờ duyệt" hoặc "Đã duyệt" chờ hoàn tiền.
     * - Tab "INVOICES": Gọi `HoaDon_DAO.getTop20HoaDonGanNhat()` lấy 4-5 hóa đơn mới nhất.
     * - Tab "CARE_MISSING": Đối chiếu `LichHen` ("Hoàn thành") chưa có `LichSuChamSoc`.
     * - Tab "CARE_UPCOMING": Lọc `LichHen` ("Đã đặt") sắp tới giờ của nhân viên đang đăng nhập.
     */
    private void doDuLieuCanXuLyNgay() {
        capNhatTrangThaiNutTab();
        pnlAlertList.removeAll();

        switch (tabCanXuLyHienTai) {
            case "STOCK":
                pnlAlertList.add(taoTrangThaiTrong("Không có sản phẩm sắp hết hàng"));
                break;
            case "RETURNS":
            case "RETURNS_CASHIER":
                pnlAlertList.add(taoTrangThaiTrong("Không có phiếu trả hàng cần xử lý"));
                break;
            case "INVOICES":
                pnlAlertList.add(taoTrangThaiTrong("Chưa có hóa đơn nào trong kỳ"));
                break;
            case "CARE_MISSING":
                pnlAlertList.add(taoTrangThaiTrong("Không có hồ sơ chăm sóc còn thiếu"));
                break;
            case "CARE_UPCOMING":
            default:
                pnlAlertList.add(taoTrangThaiTrong("Không có lịch hẹn sắp tới"));
                break;
        }

        pnlAlertList.revalidate();
        pnlAlertList.repaint();
    }

    // =========================================================================
    // 4. TIỆN ÍCH UI & CUSTOM COMPONENTS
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
                    g2.setColor(AppTheme.SIDEBAR_BG);
                    g2.fillRoundRect(0, 0, Math.max(4, w1), h, 6, 6);
                    g2.setColor(AppTheme.PRIMARY);
                    g2.fillRoundRect(w1, 0, w - w1, h, 6, 6);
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
                String msg = "Chưa có dữ liệu biểu đồ";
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
            int barW = (int) Math.min(36, Math.max(14, slotW * 0.48));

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

                g2.setColor(AppTheme.TEXT_MUTED);
                FontMetrics fm = g2.getFontMetrics();
                String lbl = labels.get(i);
                g2.drawString(lbl, cx - fm.stringWidth(lbl) / 2, padT + plotH + 18);
            }

            g2.dispose();
        }
    }

    /** Renderer hiển thị cột trạng thái dạng badge màu semantic. */
    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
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
