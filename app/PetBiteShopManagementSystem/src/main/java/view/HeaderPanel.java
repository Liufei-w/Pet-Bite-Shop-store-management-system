package view;

import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

import app.UserSession;

public class HeaderPanel extends JPanel {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final int HEADER_HEIGHT  = 96;
    private static final int LEFT_PADDING   = 36;
    private static final int RIGHT_PADDING  = 36;

    private static final Color SUBTITLE_COLOR = new Color(0x7A, 0x8C, 0xA0);
    private static final Color TODAY_BG       = new Color(0xED, 0xF1, 0xF5);
    private static final Color ROLE_COLOR     = new Color(0xD9, 0x77, 0x06);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JLabel lblTitle;
    private JLabel lblSubtitle;
    private JLabel lblToday;
    private JLabel lblUserName;
    private JLabel lblUserRole;
    private Timer dateTimer;

    public HeaderPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(0, HEADER_HEIGHT));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER));

        // ===== Bên trái: tiêu đề + mô tả =====
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBorder(BorderFactory.createEmptyBorder(0, LEFT_PADDING, 0, 0));

        lblTitle = new JLabel("Quản lý khách hàng");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitle.setForeground(AppTheme.SIDEBAR_BG);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblSubtitle = new JLabel("");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(SUBTITLE_COLOR);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleBox.add(Box.createVerticalGlue());
        titleBox.add(lblTitle);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(lblSubtitle);
        titleBox.add(Box.createVerticalGlue());
        add(titleBox, BorderLayout.WEST);

        // ===== Bên phải: ngày giờ thực + Xin chào / Tên / Chức vụ =====
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, RIGHT_PADDING));

        RoundPanel todayBtn = new RoundPanel(TODAY_BG, 12);
        todayBtn.setLayout(new GridBagLayout());
        todayBtn.setPreferredSize(new Dimension(205, 40));

        JLabel lblClock = new JLabel("◷");
        lblClock.setFont(new Font("Dialog", Font.PLAIN, 13));
        lblClock.setForeground(AppTheme.SIDEBAR_BG);

        lblToday = new JLabel(formatRealtimeDate());
        lblToday.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblToday.setForeground(AppTheme.SIDEBAR_BG);

        GridBagConstraints tg = new GridBagConstraints();
        tg.gridy = 0;
        tg.gridx = 0;
        tg.insets = new Insets(0, 12, 0, 6);
        todayBtn.add(lblClock, tg);
        tg.gridx = 1;
        tg.insets = new Insets(0, 0, 0, 12);
        todayBtn.add(lblToday, tg);

        // Cập nhật thứ, DD/MM/YYYY theo thời gian thực
        dateTimer = new Timer(1000, e -> lblToday.setText(formatRealtimeDate()));
        dateTimer.start();

        // Khối thông tin người dùng: Xin chào, -> Tên người dùng -> Chức vụ tài khoản
        JPanel userInfoBox = new JPanel();
        userInfoBox.setOpaque(false);
        userInfoBox.setLayout(new BoxLayout(userInfoBox, BoxLayout.Y_AXIS));

        JLabel lblGreeting = new JLabel("Xin chào,");
        lblGreeting.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblGreeting.setForeground(SUBTITLE_COLOR);
        lblGreeting.setAlignmentX(Component.LEFT_ALIGNMENT);

        UserSession session = UserSession.getInstance();
        String userName = session.isLoggedIn() ? session.getTenNguoiDung() : "Khách";
        String userRole = session.isLoggedIn() ? session.getVaiTro() : "Nhân viên";

        lblUserName = new JLabel(userName);
        lblUserName.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblUserName.setForeground(AppTheme.SIDEBAR_BG);
        lblUserName.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblUserRole = new JLabel(userRole);
        lblUserRole.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUserRole.setForeground(ROLE_COLOR);
        lblUserRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        userInfoBox.add(lblGreeting);
        userInfoBox.add(Box.createVerticalStrut(1));
        userInfoBox.add(lblUserName);
        userInfoBox.add(Box.createVerticalStrut(1));
        userInfoBox.add(lblUserRole);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.gridx = 0;
        rightPanel.add(todayBtn, gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 24, 0, 0);
        rightPanel.add(userInfoBox, gbc);

        add(rightPanel, BorderLayout.EAST);
    }

    private static String formatRealtimeDate() {
        LocalDate now = LocalDate.now();
        String thu;
        DayOfWeek dow = now.getDayOfWeek();
        switch (dow) {
            case MONDAY:    thu = "Thứ Hai"; break;
            case TUESDAY:   thu = "Thứ Ba"; break;
            case WEDNESDAY: thu = "Thứ Tư"; break;
            case THURSDAY:  thu = "Thứ Năm"; break;
            case FRIDAY:    thu = "Thứ Sáu"; break;
            case SATURDAY:  thu = "Thứ Bảy"; break;
            case SUNDAY:    thu = "Chủ Nhật"; break;
            default:        thu = ""; break;
        }
        return thu + ", " + now.format(DATE_FMT);
    }

    /** Đặt tiêu đề + mô tả của màn hình hiện tại. */
    public void setHeader(String title, String subtitle) {
        lblTitle.setText(title);
        lblSubtitle.setText(subtitle == null ? "" : subtitle);
    }

    /** Giữ lại để tương thích code cũ: chỉ đổi tiêu đề, xóa mô tả. */
    public void setBreadcrumb(String title) {
        setHeader(title, "");
    }

    /** Panel bo góc dùng chung cho nút "Hôm nay" và avatar tròn. */
    private static class RoundPanel extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private final Color fill;
        private final int arc;

        RoundPanel(Color fill, int arc) {
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}