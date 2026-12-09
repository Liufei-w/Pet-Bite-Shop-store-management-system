package view;

import dao.TaiKhoan_DAO;
import entity.TaiKhoan;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Predicate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Giao diện hộp thoại "Cập nhật tài khoản" cho Pet Bite Shop.
 */
public class AccountUpdatePanel extends JPanel {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final Color mauNenChinh = Color.WHITE;
    private final Color mauCamChinh = new Color(245, 158, 35);
    private final Color mauCamHover = new Color(230, 142, 25);
    private final Color mauChuTieuDe = new Color(30, 41, 59);
    private final Color mauChuPhu = new Color(138, 153, 168);
    private final Color mauNhanCot = new Color(28, 43, 62);
    private final Color mauVienInput = new Color(229, 235, 242);
    private final Color mauNenInput = new Color(248, 250, 252);
    private final Color mauNenDisabled = new Color(241, 245, 249);
    private final Color mauChuDisabled = new Color(148, 163, 184);
    private final Color mauPlaceholder = new Color(170, 182, 194);
    private final Color mauNutHuyBg = new Color(245, 248, 250);
    private final Color mauNutHuyBorder = new Color(227, 234, 241);
    private final Color mauNutHuyText = new Color(74, 90, 107);

    private final Font fontTieuDe = new Font("Segoe UI", Font.BOLD, 26);
    private final Font fontMoTa = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontNhanField = new Font("Segoe UI", Font.BOLD, 13);
    private final Font fontInput = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontNut = new Font("Segoe UI", Font.BOLD, 14);

    private JTextField txtMaTK;
    private JTextField txtNhanVien;
    private JTextField txtTenDangNhap;
    private JComboBox<String> cbTrangThai;
    private JPasswordField txtMatKhau;
    private JPasswordField txtXacNhanMatKhau;
    private JCheckBox chkHienMatKhau;

    private TaiKhoan taiKhoanHienTai;
    private OnUpdateListener onUpdateListener;
    private Runnable onCancelListener;
    private Predicate<String> duplicateUsernameChecker;

    public interface OnUpdateListener {
        void onUpdateSuccess(TaiKhoan tk);
    }

    public AccountUpdatePanel(TaiKhoan tk, OnUpdateListener onUpdateListener, Runnable onCancelListener) {
        this(tk, onUpdateListener, onCancelListener, null);
    }

    public AccountUpdatePanel(TaiKhoan tk, OnUpdateListener onUpdateListener,
            Runnable onCancelListener, Predicate<String> duplicateUsernameChecker) {
        this.taiKhoanHienTai = tk;
        this.onUpdateListener = onUpdateListener;
        this.onCancelListener = onCancelListener;
        this.duplicateUsernameChecker = duplicateUsernameChecker;
        khoiTaoGiaoDien();
        napDuLieu(tk);
    }

    private void khoiTaoGiaoDien() {
        setLayout(new BorderLayout());
        setBackground(mauNenChinh);
        setBorder(new EmptyBorder(26, 32, 24, 32));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        // tiêu đề
        JLabel lblTitle = new JLabel("Cập nhật tài khoản");
        lblTitle.setFont(fontTieuDe);
        lblTitle.setForeground(mauChuTieuDe);
        headerPanel.add(lblTitle);
        headerPanel.add(Box.createVerticalStrut(4));

        JLabel lblDesc = new JLabel("Chỉnh sửa thông tin tài khoản và lưu cập nhật.");
        lblDesc.setFont(fontMoTa);
        lblDesc.setForeground(mauChuPhu);
        headerPanel.add(lblDesc);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setOpaque(false);
        formContainer.setBorder(new EmptyBorder(20, 0, 16, 0));

        // dòng 1 mã tài khoản & tên nhân viên
        JPanel row1 = new JPanel(new GridLayout(1, 2, 20, 0));
        row1.setOpaque(false);
        txtMaTK = taoTextField(false);
        txtNhanVien = taoTextField(false);
        row1.add(taoFormItem("Mã tài khoản", txtMaTK));
        row1.add(taoFormItem("Nhân viên", txtNhanVien));
        formContainer.add(row1);
        formContainer.add(Box.createVerticalStrut(16));

        // dòng 2 tên đăng nhập & trạng thái tài khoản
        JPanel row2 = new JPanel(new GridLayout(1, 2, 20, 0));
        row2.setOpaque(false);
        txtTenDangNhap = taoTextField(true);
        cbTrangThai = taoComboBox(new String[] { "Hoạt động", "Bị khóa" });
        row2.add(taoFormItem("Tên đăng nhập", txtTenDangNhap));
        row2.add(taoFormItem("Trạng thái", cbTrangThai));
        formContainer.add(row2);
        formContainer.add(Box.createVerticalStrut(16));

        // dòng 3 mật khẩu & xác nhận mật khẩu
        JPanel row3 = new JPanel(new GridLayout(1, 2, 20, 0));
        row3.setOpaque(false);
        txtMatKhau = taoPasswordField("Để trống nếu không đổi");
        txtXacNhanMatKhau = taoPasswordField("Nhập lại mật khẩu mới");
        row3.add(taoFormItem("Đổi mật khẩu", txtMatKhau));
        row3.add(taoFormItem("Xác nhận mật khẩu", txtXacNhanMatKhau));
        formContainer.add(row3);
        formContainer.add(Box.createVerticalStrut(10));

        // ô checkbox hiện mật khẩu
        JPanel rowShowPass = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rowShowPass.setOpaque(false);
        chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
        chkHienMatKhau.setOpaque(false);
        chkHienMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkHienMatKhau.setForeground(mauChuTieuDe);
        chkHienMatKhau.setFocusPainted(false);
        chkHienMatKhau.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkHienMatKhau.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                char echo = chkHienMatKhau.isSelected() ? (char) 0 : '\u2022';
                txtMatKhau.setEchoChar(echo);
                txtXacNhanMatKhau.setEchoChar(echo);
            }
        });
        rowShowPass.add(chkHienMatKhau);
        formContainer.add(rowShowPass);

        add(formContainer, BorderLayout.CENTER);

        // footer nút hủy & lưu
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(14, 0, 4, 0));

        JButton btnHuy = taoNut("Hủy", mauNutHuyBg, mauNutHuyBg, mauNutHuyBorder, mauNutHuyText, 116);
        btnHuy.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyHuy();
            }
        });

        JButton btnLuuCapNhat = taoNut("Lưu cập nhật", mauCamChinh, mauCamHover, null, Color.WHITE, 150);
        btnLuuCapNhat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyLuu();
            }
        });

        footerPanel.add(btnHuy);
        footerPanel.add(btnLuuCapNhat);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private void napDuLieu(TaiKhoan tk) {
        if (tk == null) {
            return;
        }
        String maNV = tk.getNhanVien() != null ? tk.getNhanVien().getMaNV() : "";
        String hoTen = tk.getNhanVien() != null ? tk.getNhanVien().getHoTen() : "";
        String maTK = tk.getMaTaiKhoan();
        if (maTK == null || maTK.trim().isEmpty()) {
            maTK = maNV != null && maNV.startsWith("NV") ? "TK" + maNV.substring(2) : "TK" + maNV;
        }
        txtMaTK.setText(maTK);
        txtNhanVien.setText(maNV + " - " + hoTen);
        txtTenDangNhap.setText(tk.getTenDangNhap());
        cbTrangThai.setSelectedItem(tk.isTrangThai() ? "Hoạt động" : "Bị khóa");

        txtMatKhau.setText("");
        txtXacNhanMatKhau.setText("");
    }

    // tạo 1 ô nhập trong form
    private JPanel taoFormItem(String labelText, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(fontNhanField);
        lbl.setForeground(mauNhanCot);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));

        panel.add(lbl);
        panel.add(Box.createVerticalStrut(7));
        panel.add(field);
        return panel;
    }

    private JTextField taoTextField(final boolean editable) {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(editable ? mauNenInput : mauNenDisabled);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(mauVienInput);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setEditable(editable);
        tf.setFocusable(editable);
        tf.setFont(fontInput);
        tf.setForeground(editable ? mauChuTieuDe : mauChuDisabled);
        tf.setPreferredSize(new Dimension(150, 42));
        tf.setBorder(new EmptyBorder(0, 14, 0, 14));
        return tf;
    }

    private JPasswordField taoPasswordField(final String placeholder) {
        JPasswordField pf = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenInput);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(mauVienInput);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();

                super.paintComponent(g);
                if (getPassword().length == 0 && !hasFocus()) {
                    Graphics2D g2Text = (Graphics2D) g.create();
                    g2Text.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2Text.setColor(mauPlaceholder);
                    g2Text.setFont(fontInput);
                    FontMetrics fm = g2Text.getFontMetrics();
                    g2Text.drawString(placeholder, getInsets().left,
                            (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2Text.dispose();
                }
            }
        };
        pf.setOpaque(false);
        pf.setFont(fontInput);
        pf.setForeground(mauChuTieuDe);
        pf.setPreferredSize(new Dimension(150, 42));
        pf.setBorder(new EmptyBorder(0, 14, 0, 14));
        return pf;
    }

    private JComboBox<String> taoComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(fontInput);
        cb.setForeground(mauChuTieuDe);
        cb.setBackground(mauNenInput);
        cb.setPreferredSize(new Dimension(150, 42));
        cb.setFocusable(false);
        cb.setBorder(BorderFactory.createLineBorder(mauVienInput, 1, true));
        return cb;
    }

    private JButton taoNut(String text, final Color bg, final Color hoverBg, final Color border, Color fg, int width) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (border != null) {
                    g2.setColor(border);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(new Dimension(width, 44));
        btn.setFont(fontNut);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private boolean coKhoangTrang(String str) {
        for (int i = 0; i < str.length(); i++) {
            if (Character.isWhitespace(str.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private void xuLyHuy() {
        if (onCancelListener != null) {
            onCancelListener.run();
        } else {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof JDialog) {
                ((JDialog) window).dispose();
            }
        }
    }

    private void xuLyLuu() {
        String tenDangNhapMoi = txtTenDangNhap.getText().trim();
        String matKhau = new String(txtMatKhau.getPassword()).trim();
        String xacNhanMatKhau = new String(txtXacNhanMatKhau.getPassword()).trim();
        String trangThai = (String) cbTrangThai.getSelectedItem();

        if (tenDangNhapMoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên đăng nhập!", "Lỗi nhập liệu",
                    JOptionPane.ERROR_MESSAGE);
            txtTenDangNhap.requestFocusInWindow();
            return;
        }
        if (coKhoangTrang(tenDangNhapMoi)) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập không được chứa khoảng trắng!", "Lỗi nhập liệu",
                    JOptionPane.ERROR_MESSAGE);
            txtTenDangNhap.requestFocusInWindow();
            return;
        }

        String maNV = taiKhoanHienTai.getNhanVien() != null ? taiKhoanHienTai.getNhanVien().getMaNV() : "";
        boolean trungLocal = duplicateUsernameChecker != null && duplicateUsernameChecker.test(tenDangNhapMoi);
        boolean trungDB = new TaiKhoan_DAO().kiemTraTrungTenDangNhap(tenDangNhapMoi, maNV);
        if (trungLocal || trungDB) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập \"" + tenDangNhapMoi + "\" đã tồn tại trong hệ thống!",
                    "Trùng tên đăng nhập", JOptionPane.ERROR_MESSAGE);
            txtTenDangNhap.requestFocusInWindow();
            return;
        }

        if (!matKhau.isEmpty() || !xacNhanMatKhau.isEmpty()) {
            if (matKhau.length() < 8) {
                JOptionPane.showMessageDialog(this, "Mật khẩu tối thiểu phải từ 8 ký tự trở lên!", "Quy định mật khẩu",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!matKhau.equals(xacNhanMatKhau)) {
                JOptionPane.showMessageDialog(this, "Xác nhận mật khẩu không trùng khớp!", "Lỗi xác nhận mật khẩu",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        taiKhoanHienTai.setTenDangNhap(tenDangNhapMoi);
        taiKhoanHienTai.setMatKhau(matKhau);
        taiKhoanHienTai.setTrangThai("Hoạt động".equalsIgnoreCase(trangThai));

        if (onUpdateListener != null) {
            onUpdateListener.onUpdateSuccess(taiKhoanHienTai);
        }

        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JDialog) {
            ((JDialog) window).dispose();
        }
    }
}
