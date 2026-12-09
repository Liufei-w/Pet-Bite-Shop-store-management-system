package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Image;
import java.awt.Taskbar;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;

import app.NavigationController;

public class MainFrame extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private CardLayout cardLayout;
    private JPanel contentPanel;
    private SidebarPanel sidebarPanel;
    private HeaderPanel headerPanel;
    private NavigationController navController;

    public MainFrame() {
        setTitle("PET BITE SHOP - Quản lý cửa hàng thú cưng");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Icon ứng dụng trên thanh tiêu đề & thanh taskbar
        try {
            URL iconUrl = getClass().getResource("/logo_cua_hang.png");
            if (iconUrl != null) {
                Image iconImg = new ImageIcon(iconUrl).getImage();
                setIconImage(iconImg);
                if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    Taskbar.getTaskbar().setIconImage(iconImg);
                }
            }
        } catch (Exception ignored) {
        }

        setLayout(new BorderLayout());

        sidebarPanel = new SidebarPanel();
        headerPanel = new HeaderPanel();

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppTheme.MAIN_BG);
        
        
        // Đăng ký các màn hình vào CardLayout
        DashboardPanel dashboardPanel = new DashboardPanel();
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(new CustomerManagementPanel(), "CUSTOMERS");
        contentPanel.add(new PetManagementPanel(), "PETS");
        contentPanel.add(new ProductTypeManagementPanel(), "PRODUCT_TYPES");
        contentPanel.add(new ProductManagementPanel(), "PRODUCTS");
        contentPanel.add(new ServiceManagementPanel(), "SERVICES");
        contentPanel.add(new AppointmentManagementPanel(), "APPOINTMENTS");
        contentPanel.add(new CareHistoryManagementPanel(), "HISTORY");
        contentPanel.add(new BanHangPanel(), "BANHANG");
        contentPanel.add(new InvoiceManagementPanel(), "INVOICES");
        contentPanel.add(new ReturnManagementPanel(), "RETURNS");
        contentPanel.add(new EmployeeManagementPanel(), "EMPLOYEES");

        contentPanel.add(new ThongKePanel("STAT_REVENUE"), "STAT_REVENUE");
        contentPanel.add(new ThongKePanel("STAT_PRODUCTS"), "STAT_PRODUCTS");
        contentPanel.add(new ThongKePanel("STAT_SERVICES"), "STAT_SERVICES");
        contentPanel.add(new ThongKePanel("STAT_INVENTORY"), "STAT_INVENTORY");

        // Khởi tạo NavigationController
        navController = new NavigationController(cardLayout, contentPanel, sidebarPanel, headerPanel);
        sidebarPanel.setNavigationController(navController);
        dashboardPanel.setNavigationController(navController);
        navController.setDashboardPanel(dashboardPanel);

        // Bố trí cục bộ MainFrame
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(AppTheme.MAIN_BG);
        rightPanel.add(headerPanel, BorderLayout.NORTH);
        rightPanel.add(contentPanel, BorderLayout.CENTER);

        add(sidebarPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        // Mặc định hiển thị Dashboard
        navController.switchScreen("DASHBOARD");
    }
}