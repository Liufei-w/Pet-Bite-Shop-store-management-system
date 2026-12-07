package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import app.UserSession;
import dao.TaiKhoan_DAO;
import entity.TaiKhoan;

/**
 * Màn hình Đổi mật khẩu (ChangePasswordPanel) - Pet Bite Shop.
 * Cho phép tài khoản đang đăng nhập tự đổi mật khẩu của chính mình.
 */
public class ChangePasswordPanel extends JPanel {

    private static final Color TEXT_DARK  = new Color(0x1E, 0x29, 0x3B);
    private static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    private static final Color ERR_COLOR  = new Color(0xDC, 0x26, 0x26);
    private static final Color OK_COLOR   = new Color(0x16, 0xA3, 0x4A);

    private final TaiKhoan_DAO taiKhoanDAO;

    private JPasswordField txtCurrentPassword;
    private JPasswordField txtNewPassword;
    private JPasswordField txtConfirmPassword;
    private JCheckBox chkShowPassword;
    private JLabel lblStatus;
    private JButton btnSave;
    private JDialog parentDialog;

    public ChangePasswordPanel() {
        this(null);
    }

    public ChangePasswordPanel(JDialog parentDialog) {
        this.parentDialog = parentDialog;
        this.taiKhoanDAO = new TaiKhoan_DAO();

        setBackground(AppTheme.MAIN_BG);
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(buildCard(), new GridBagConstraints());
    }

    /** Mở popup Đổi mật khẩu cho tài khoản đang đăng nhập. */
    public static void moHopThoaiDoiMatKhau(Component parent) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, "Đổi mật khẩu", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.setLayout(new BorderLayout());
        dialog.add(new ChangePasswordPanel(dialog), BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setBackground(AppTheme.CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(28, 36, 28, 36)
        ));
        card.setPreferredSize(new Dimension(500, 470));

        // Tiêu đề card
        JLabel lblTitle = new JLabel("Đổi mật khẩu tài khoản");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setForeground(AppTheme.SIDEBAR_BG);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTitle);

        card.add(Box.createVerticalStrut(6));

        UserSession session = UserSession.getInstance();
        String username = session.getTaiKhoan() != null ? session.getTaiKhoan().getTenDangNhap() : "";
        String infoText = "Tài khoản: " + username + "  •  " + session.getTenNguoiDung() + " (" + session.getVaiTro() + ")";
        JLabel lblAccountInfo = new JLabel(infoText);
        lblAccountInfo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblAccountInfo.setForeground(TEXT_MUTED);
        lblAccountInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblAccountInfo);

        card.add(Box.createVerticalStrut(18));
        card.add(createDivider());
        card.add(Box.createVerticalStrut(18));

        // Mật khẩu hiện tại
        card.add(createFieldLabel("Mật khẩu hiện tại *"));
        card.add(Box.createVerticalStrut(6));
        txtCurrentPassword = createPasswordField();
        card.add(txtCurrentPassword);
        card.add(Box.createVerticalStrut(14));

        // Mật khẩu mới
        card.add(createFieldLabel("Mật khẩu mới *"));
        card.add(Box.createVerticalStrut(6));
        txtNewPassword = createPasswordField();
        card.add(txtNewPassword);
        card.add(Box.createVerticalStrut(14));

        // Xác nhận mật khẩu mới
        card.add(createFieldLabel("Xác nhận mật khẩu mới *"));
        card.add(Box.createVerticalStrut(6));
        txtConfirmPassword = createPasswordField();
        card.add(txtConfirmPassword);
        card.add(Box.createVerticalStrut(12));

        // Hiện mật khẩu
        chkShowPassword = new JCheckBox("Hiện mật khẩu");
        chkShowPassword.setOpaque(false);
        chkShowPassword.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chkShowPassword.setForeground(TEXT_MUTED);
        chkShowPassword.setFocusPainted(false);
        chkShowPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkShowPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShowPassword.addActionListener(e -> {
            char echo = chkShowPassword.isSelected() ? (char) 0 : '\u2022';
            txtCurrentPassword.setEchoChar(echo);
            txtNewPassword.setEchoChar(echo);
            txtConfirmPassword.setEchoChar(echo);
        });
        card.add(chkShowPassword);
        card.add(Box.createVerticalStrut(10));

        // Thông báo trạng thái
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblStatus);
        card.add(Box.createVerticalStrut(14));

        // Nút thao tác
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton btnClose = new JButton("Hủy");
        btnClose.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnClose.setForeground(TEXT_DARK);
        btnClose.setBackground(new Color(0xE2, 0xE8, 0xF0));
        btnClose.setFocusPainted(false);
        btnClose.setBorder(new EmptyBorder(9, 18, 9, 18));
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> {
            if (parentDialog != null) {
                parentDialog.dispose();
            } else {
                resetForm();
            }
        });

        JButton btnClear = new JButton("Làm mới");
        btnClear.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnClear.setForeground(TEXT_DARK);
        btnClear.setBackground(new Color(0xE2, 0xE8, 0xF0));
        btnClear.setFocusPainted(false);
        btnClear.setBorder(new EmptyBorder(9, 18, 9, 18));
        btnClear.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClear.addActionListener(e -> resetForm());

        btnSave = new JButton("Đổi mật khẩu");
        btnSave.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(AppTheme.SIDEBAR_BG);
        btnSave.setFocusPainted(false);
        btnSave.setBorder(new EmptyBorder(9, 20, 9, 20));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.addActionListener(e -> xuLyDoiMatKhau());

        if (parentDialog != null) {
            btnPanel.add(btnClose);
        }
        btnPanel.add(btnClear);
        btnPanel.add(btnSave);
        card.add(btnPanel);

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setEchoChar('\u2022');
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(420, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        return field;
    }

    private JSeparator createDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sep;
    }

    private void resetForm() {
        txtCurrentPassword.setText("");
        txtNewPassword.setText("");
        txtConfirmPassword.setText("");
        lblStatus.setText(" ");
        txtCurrentPassword.requestFocusInWindow();
    }

    private void xuLyDoiMatKhau() {
        UserSession session = UserSession.getInstance();
        TaiKhoan tk = session.getTaiKhoan();
        if (!session.isLoggedIn() || tk == null) {
            baoKetQua(false, "Bạn chưa đăng nhập vào hệ thống!");
            return;
        }

        String currentPass = new String(txtCurrentPassword.getPassword());
        String newPass = new String(txtNewPassword.getPassword());
        String confirmPass = new String(txtConfirmPassword.getPassword());

        if (currentPass.trim().isEmpty()) {
            baoKetQua(false, "Vui lòng nhập mật khẩu hiện tại!");
            txtCurrentPassword.requestFocusInWindow();
            return;
        }
        if (newPass.trim().isEmpty()) {
            baoKetQua(false, "Vui lòng nhập mật khẩu mới!");
            txtNewPassword.requestFocusInWindow();
            return;
        }
        if (confirmPass.trim().isEmpty()) {
            baoKetQua(false, "Vui lòng nhập xác nhận mật khẩu mới!");
            txtConfirmPassword.requestFocusInWindow();
            return;
        }
        if (!newPass.equals(confirmPass)) {
            baoKetQua(false, "Mật khẩu mới và xác nhận mật khẩu mới không trùng khớp!");
            txtConfirmPassword.requestFocusInWindow();
            return;
        }
        if (newPass.equals(currentPass)) {
            baoKetQua(false, "Mật khẩu mới không được trùng với mật khẩu hiện tại!");
            txtNewPassword.requestFocusInWindow();
            return;
        }

        String errorMsg = taiKhoanDAO.doiMatKhau(tk.getTenDangNhap(), currentPass, newPass);
        if (errorMsg == null) {
            tk.setMatKhau(TaiKhoan_DAO.hashPassword(newPass));
            resetForm();
            baoKetQua(true, "Đổi mật khẩu thành công!");
            if (parentDialog != null) {
                parentDialog.dispose();
            }
        } else {
            baoKetQua(false, errorMsg);
        }
    }

    private void baoKetQua(boolean thanhCong, String message) {
        lblStatus.setForeground(thanhCong ? OK_COLOR : ERR_COLOR);
        lblStatus.setText(message);
        JOptionPane.showMessageDialog(
                this,
                message,
                thanhCong ? "Thành công" : "Đổi mật khẩu không thành công",
                thanhCong ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
        );
    }
}
