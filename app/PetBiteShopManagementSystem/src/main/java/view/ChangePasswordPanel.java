package view;

import app.UserSession;
import dao.TaiKhoan_DAO;
import entity.TaiKhoan;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Màn hình Đổi mật khẩu (ChangePasswordPanel) - Pet Bite Shop.
 */
public class ChangePasswordPanel extends JPanel {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final Color TEXT_DARK = new Color(0x1E, 0x29, 0x3B);
    private static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);

    private final TaiKhoan_DAO taiKhoanDAO;
    private final JDialog parentDialog;

    private JPasswordField txtCurrentPassword;
    private JPasswordField txtNewPassword;
    private JPasswordField txtConfirmPassword;

    public ChangePasswordPanel(JDialog parentDialog) {
        this.parentDialog = parentDialog;
        this.taiKhoanDAO = new TaiKhoan_DAO();

        setBackground(AppTheme.CARD_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(24, 32, 24, 32));
        setPreferredSize(new Dimension(460, 445));

        initUI();
    }

    public static void moHopThoaiDoiMatKhau(Component parent) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, "Đổi mật khẩu", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.setContentPane(new ChangePasswordPanel(dialog));
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private void initUI() {
        JLabel lblTitle = new JLabel("Đổi mật khẩu tài khoản");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setForeground(AppTheme.SIDEBAR_BG);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblTitle);
        add(Box.createVerticalStrut(6));

        UserSession session = UserSession.getInstance();
        String username = session.getTaiKhoan() != null ? session.getTaiKhoan().getTenDangNhap() : "";
        JLabel lblAccountInfo = new JLabel(
                "Tài khoản: " + username + "  •  " + session.getTenNguoiDung() + " (" + session.getVaiTro() + ")");
        lblAccountInfo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblAccountInfo.setForeground(TEXT_MUTED);
        lblAccountInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblAccountInfo);

        add(Box.createVerticalStrut(16));
        add(createDivider());
        add(Box.createVerticalStrut(16));

        add(createFieldLabel("Mật khẩu hiện tại *"));
        add(Box.createVerticalStrut(6));
        txtCurrentPassword = createPasswordField();
        add(txtCurrentPassword);
        add(Box.createVerticalStrut(14));

        add(createFieldLabel("Mật khẩu mới *"));
        add(Box.createVerticalStrut(6));
        txtNewPassword = createPasswordField();
        add(txtNewPassword);
        add(Box.createVerticalStrut(14));

        add(createFieldLabel("Xác nhận mật khẩu mới *"));
        add(Box.createVerticalStrut(6));
        txtConfirmPassword = createPasswordField();
        add(txtConfirmPassword);
        add(Box.createVerticalStrut(12));

        JCheckBox chkShowPassword = new JCheckBox("Hiện mật khẩu");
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
        add(chkShowPassword);
        add(Box.createVerticalStrut(18));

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
            }
        });

        JButton btnSave = new JButton("Đổi mật khẩu");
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
        btnPanel.add(btnSave);
        add(btnPanel);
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
        field.setPreferredSize(new Dimension(396, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)));
        return field;
    }

    private JSeparator createDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sep;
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
            baoKetQua(true, "Đổi mật khẩu thành công!");
            if (parentDialog != null) {
                parentDialog.dispose();
            }
        } else {
            baoKetQua(false, errorMsg);
        }
    }

    private void baoKetQua(boolean thanhCong, String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                thanhCong ? "Thành công" : "Đổi mật khẩu không thành công",
                thanhCong ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}
