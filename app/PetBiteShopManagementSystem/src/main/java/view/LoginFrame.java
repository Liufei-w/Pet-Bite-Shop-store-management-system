package view;

import app.UserSession;
import dao.TaiKhoan_DAO;
import dao.TaiKhoan_DAO.LoginResult;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Màn hình Đăng nhập (LoginFrame) - Pet Bite Shop.
 */
public class LoginFrame extends JFrame {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final Color TEAL_DARK = new Color(0x0C, 0x3A, 0x4A);
    private static final Color TEAL_GRADIENT_BOT = new Color(0x07, 0x2A, 0x36);
    private static final Color TEAL_ACCENT = new Color(0x1B, 0x6E, 0x7C);
    private static final Color TEAL_LIGHT_TEXT = new Color(0x94, 0xB6, 0xC4);
    private static final Color ORANGE_PRIMARY = new Color(0xF5, 0x9E, 0x0B);
    private static final Color ORANGE_HOVER = new Color(0xE8, 0x8E, 0x00);
    private static final Color TEXT_DARK = new Color(0x11, 0x18, 0x27);
    private static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    private static final Color BORDER_GRAY = new Color(0xE2, 0xE8, 0xF0);
    private static final Color BORDER_FOCUSED = new Color(0x1B, 0x6E, 0x7C);

    private final TaiKhoan_DAO taiKhoanDAO;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;
    private JButton btnLogin;
    private JLabel lblErrorMsg;
    private boolean isUsernameFocused = false;
    private boolean isPasswordFocused = false;

    public LoginFrame() {
        this.taiKhoanDAO = new TaiKhoan_DAO();

        setTitle("PET BITE SHOP - Đăng nhập hệ thống");
        setSize(1100, 720);
        setMinimumSize(new Dimension(980, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        URL iconUrl = getClass().getResource("/logo_cua_hang.png");
        setIconImage(new ImageIcon(iconUrl).getImage());

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.add(createLeftPanel(), BorderLayout.WEST);
        mainContainer.add(createRightPanel(), BorderLayout.CENTER);
        setContentPane(mainContainer);
    }

    ///////////////////////// PANEL BÊN TRÁI
    private JPanel createLeftPanel() {
        // tạo nền xanh bên trái
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, TEAL_DARK, 0, getHeight(), TEAL_GRADIENT_BOT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        leftPanel.setPreferredSize(new Dimension(440, 0));
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(36, 44, 36, 36));

        // thêm logo petbite
        JComponent logoComp = buildBrandLogo();
        logoComp.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(logoComp);
        leftPanel.add(Box.createVerticalStrut(28));

        // thêm thanh màu cam
        JPanel orangeBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ORANGE_PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        orangeBar.setOpaque(false);
        orangeBar.setMaximumSize(new Dimension(350, 4));
        orangeBar.setPreferredSize(new Dimension(350, 4));
        orangeBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(orangeBar);
        leftPanel.add(Box.createVerticalStrut(20));

        // thêm tiêu đề
        JLabel lblHeading1 = new JLabel("Yêu thương mỗi ngày,");
        lblHeading1.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblHeading1.setForeground(Color.WHITE);
        lblHeading1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHeading2 = new JLabel("chăm sóc trọn vẹn.");
        lblHeading2.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblHeading2.setForeground(Color.WHITE);
        lblHeading2.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(lblHeading1);
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(lblHeading2);
        leftPanel.add(Box.createVerticalStrut(12));

        // thêm mô tả
        JLabel lblDesc = new JLabel("Giải pháp quản lý dành riêng cho cửa hàng thú cưng.");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(TEAL_LIGHT_TEXT);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(lblDesc);
        leftPanel.add(Box.createVerticalStrut(26));

        // thêm hình
        URL loginImgUrl = getClass().getResource("/login.png");
        final Image loginImg = loginImgUrl != null ? new ImageIcon(loginImgUrl).getImage() : null;
        JLabel lblImage = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                if (loginImg != null) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2.drawImage(loginImg, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        lblImage.setPreferredSize(new Dimension(350, 196));
        lblImage.setMaximumSize(new Dimension(350, 196));
        lblImage.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(lblImage);
        leftPanel.add(Box.createVerticalStrut(28));

        // thêm 3 dòng feature
        leftPanel.add(createFeatureItem("Quản lý khách hàng & thú cưng"));
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(createFeatureItem("Lịch hẹn & dịch vụ chăm sóc"));
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(createFeatureItem("Bán hàng & báo cáo"));
        leftPanel.add(Box.createVerticalGlue());

        return leftPanel;
    }

    private JComponent buildBrandLogo() {
        URL imgUrl = getClass().getResource("/Logo.png");
        ImageIcon icon = new ImageIcon(imgUrl);
        int w = icon.getIconWidth();
        int h = icon.getIconHeight();
        double scale = Math.min(190.0 / w, 50.0 / h);
        Image img = icon.getImage().getScaledInstance((int) (w * scale), (int) (h * scale), Image.SCALE_SMOOTH);
        return new JLabel(new ImageIcon(img));
    }

    private JPanel createFeatureItem(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ORANGE_PRIMARY);
                g2.fillOval(0, 3, 7, 7);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(8, 14));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(new Color(0xD6, 0xE4, 0xEC));

        row.add(dot);
        row.add(lbl);
        return row;
    }

    ///////////////////////// PANEL BÊN PHẢI
    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(255, 253, 247));

        JPanel centerContent = new JPanel();
        centerContent.setOpaque(false);
        centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));
        centerContent.setPreferredSize(new Dimension(470, 600));

        JPanel headerBox = new JPanel();
        headerBox.setOpaque(false);
        headerBox.setLayout(new BoxLayout(headerBox, BoxLayout.Y_AXIS));
        headerBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        // tiêu đề
        JLabel lblKicker = new JLabel("PET BITE SHOP - PHẦN MỀM QUẢN LÝ CỬA HÀNG");
        lblKicker.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblKicker.setForeground(TEAL_ACCENT);
        lblKicker.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("Chào mừng trở lại!");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 29));
        lblTitle.setForeground(TEXT_DARK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Đăng nhập để tiếp tục quản lý hoạt động cửa hàng.");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(TEXT_MUTED);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerBox.add(lblKicker);
        headerBox.add(Box.createVerticalStrut(12));
        headerBox.add(lblTitle);
        headerBox.add(Box.createVerticalStrut(6));
        headerBox.add(lblSubtitle);
        headerBox.setPreferredSize(new Dimension(345, headerBox.getPreferredSize().height));
        headerBox.setMaximumSize(new Dimension(345, headerBox.getPreferredSize().height));

        centerContent.add(headerBox);
        centerContent.add(Box.createVerticalStrut(12));

        // thêm form
        JPanel formCard = createFormCard();
        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerContent.add(formCard);
        centerContent.add(Box.createVerticalStrut(22));

        // thêm footer
        JLabel lblNote = new JLabel("Chỉ dành cho nhân viên và chủ cửa hàng được cấp quyền.", SwingConstants.CENTER);
        lblNote.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNote.setForeground(new Color(0x94, 0xA3, 0xB8));
        lblNote.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerContent.add(lblNote);
        centerContent.add(Box.createVerticalStrut(18));

        JLabel lblCopyright = new JLabel("© 2026 PET BITE SHOP", SwingConstants.CENTER);
        lblCopyright.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblCopyright.setForeground(new Color(0x94, 0xA3, 0xB8));
        lblCopyright.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerContent.add(lblCopyright);

        rightPanel.add(centerContent);
        return rightPanel;
    }

    private JPanel createFormCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - 1;
                int h = getHeight() - 1;
                g2.setColor(new Color(0, 0, 0, 6));
                g2.fillRoundRect(2, 3, w - 2, h - 2, 20, 20);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(1, 2, w - 1, h - 1, 20, 20);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, 20, 20);
                g2.setColor(BORDER_GRAY);
                g2.drawRoundRect(0, 0, w, h, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 30, 30, 30));
        card.setPreferredSize(new Dimension(345, 360));
        card.setMaximumSize(new Dimension(345, 370));

        JLabel lblFormTitle = new JLabel("Thông tin đăng nhập");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblFormTitle.setForeground(new Color(0x1E, 0x29, 0x3B));
        lblFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblFormTitle);
        card.add(Box.createVerticalStrut(18));

        // ô tên đăng nhập
        card.add(createInputLabel("Tên đăng nhập"));
        card.add(Box.createVerticalStrut(8));
        JPanel usernameContainer = createInputContainer(true);
        usernameContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(usernameContainer);
        card.add(Box.createVerticalStrut(16));

        // ô chữ mật khẩu
        card.add(createInputLabel("Mật khẩu"));
        card.add(Box.createVerticalStrut(8));
        JPanel passwordContainer = createInputContainer(false);
        passwordContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passwordContainer);
        card.add(Box.createVerticalStrut(14));

        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        optionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // hiện mật khẩu
        chkShowPassword = new JCheckBox("Hiện mật khẩu");
        chkShowPassword.setOpaque(false);
        chkShowPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkShowPassword.setForeground(new Color(0x47, 0x55, 0x69));
        chkShowPassword.setFocusPainted(false);
        chkShowPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkShowPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : '\u2022');
            }
        });
        optionsRow.add(chkShowPassword, BorderLayout.WEST);
        card.add(optionsRow);
        card.add(Box.createVerticalStrut(12));

        // message
        lblErrorMsg = new JLabel("");
        lblErrorMsg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblErrorMsg.setForeground(new Color(0xDC, 0x26, 0x26));
        lblErrorMsg.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblErrorMsg.setVisible(false);
        card.add(lblErrorMsg);
        card.add(Box.createVerticalStrut(6));

        // nút đăng nhập
        btnLogin = new JButton("Đăng nhập") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                if (getModel().isPressed()) {
                    g2.setColor(new Color(0xD9, 0x77, 0x06));
                } else if (getModel().isRollover()) {
                    g2.setColor(ORANGE_HOVER);
                } else {
                    g2.setColor(ORANGE_PRIMARY);
                }
                g2.fillRoundRect(0, 0, w, h, 12, 12);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                FontMetrics fm = g2.getFontMetrics();
                String text = getText();
                g2.drawString(text, (w - fm.stringWidth(text)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnLogin.setPreferredSize(new Dimension(390, 46));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        ActionListener loginAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyDangNhap();
            }
        };
        btnLogin.addActionListener(loginAction);
        txtUsername.addActionListener(loginAction);
        txtPassword.addActionListener(loginAction);

        card.add(btnLogin);
        return card;
    }

    // label ô nhập
    private JLabel createInputLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(0x37, 0x41, 0x51));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // tạo ô nhập
    private JPanel createInputContainer(final boolean isUsername) {

        // tạo ô nhập
        final JPanel container = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - 1;
                int h = getHeight() - 1;
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, 10, 10);

                boolean focused = isUsername ? isUsernameFocused : isPasswordFocused;
                g2.setColor(focused ? BORDER_FOCUSED : BORDER_GRAY);
                g2.setStroke(new BasicStroke(focused ? 1.5f : 1.0f));
                g2.drawRoundRect(0, 0, w, h, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        container.setOpaque(false);
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        container.setPreferredSize(new Dimension(285, 44));
        container.setBorder(new EmptyBorder(0, 14, 0, 14));

        // tạo icon ô nhập
        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean focused = isUsername ? isUsernameFocused : isPasswordFocused;
                g2.setColor(focused ? TEAL_ACCENT : new Color(0x94, 0xA3, 0xB8));
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.translate(0, (getHeight() - 18) / 2);

                if (isUsername) {
                    g2.drawOval(4, 1, 8, 8);
                    g2.drawArc(1, 10, 14, 10, 0, 180);
                } else {
                    g2.drawRoundRect(4, 0, 8, 8, 4, 4);
                    g2.drawRoundRect(2, 6, 12, 10, 3, 3);
                    g2.fillOval(7, 9, 2, 2);
                    g2.drawLine(8, 11, 8, 13);
                }
                g2.dispose();
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(18, 20));
        container.add(iconPanel, BorderLayout.WEST);

        // placeholder
        if (isUsername) {
            txtUsername = new JTextField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getText().isEmpty() && !isFocusOwner()) {
                        vePlaceholder(g, "Nhập tên đăng nhập", getFont(), getHeight());
                    }
                }
            };
            cauHinhInput(txtUsername, container, true);
            container.add(txtUsername, BorderLayout.CENTER);
        } else {
            txtPassword = new JPasswordField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getPassword().length == 0 && !isFocusOwner()) {
                        vePlaceholder(g, "••••••••", new Font("Segoe UI", Font.PLAIN, 16), getHeight());
                    }
                }
            };
            txtPassword.setEchoChar('\u2022');
            cauHinhInput(txtPassword, container, false);
            container.add(txtPassword, BorderLayout.CENTER);
        }

        return container;
    }

    private void vePlaceholder(Graphics g, String text, Font font, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(0x94, 0xA3, 0xB8));
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 0, (height - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    // phát hiện focus cho ô nhập
    private void cauHinhInput(final JTextField field, final JPanel container, final boolean isUsername) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setBorder(null);
        field.setOpaque(false);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (isUsername) {
                    isUsernameFocused = true;
                } else {
                    isPasswordFocused = true;
                }
                container.repaint();
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (isUsername) {
                    isUsernameFocused = false;
                } else {
                    isPasswordFocused = false;
                }
                container.repaint();
                field.repaint();
            }
        });
    }

    private void xuLyDangNhap() {
        final String username = txtUsername.getText().trim();
        final String password = new String(txtPassword.getPassword()).trim();

        lblErrorMsg.setVisible(false);

        if (username.isEmpty()) {
            hienLoi("Vui lòng nhập tên đăng nhập!");
            txtUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            hienLoi("Vui lòng nhập mật khẩu!");
            txtPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginResult result = taiKhoanDAO.dangNhap(username, password);
                if (result.isSuccess()) {
                    UserSession.getInstance().setTaiKhoan(result.getTaiKhoan());
                    lblErrorMsg.setForeground(new Color(0x16, 0xA3, 0x4A));
                    lblErrorMsg.setText(result.getMessage());
                    lblErrorMsg.setVisible(true);

                    Timer timer = new Timer(350, new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent evt) {
                            dispose();
                            MainFrame mainFrame = new MainFrame();
                            mainFrame.setVisible(true);
                        }
                    });
                    timer.setRepeats(false);
                    timer.start();
                } else {
                    hienLoi(result.getMessage());
                    btnLogin.setEnabled(true);
                }
            }
        });
    }

    private void hienLoi(String msg) {
        lblErrorMsg.setForeground(new Color(0xDC, 0x26, 0x26));
        lblErrorMsg.setText(msg);
        lblErrorMsg.setVisible(true);
    }
}
