package view;

import entity.NhanVien;
import entity.TaiKhoan;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;

/**
 * Giao diện hộp thoại "Thêm nhân viên" cho Pet Bite Shop.
 */
public class EmployeeAddPanel extends JPanel {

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
    private final Color mauPlaceholder = new Color(170, 182, 194);
    private final Color mauNutHuyBg = new Color(245, 248, 250);
    private final Color mauNutHuyBorder = new Color(227, 234, 241);
    private final Color mauNutHuyText = new Color(74, 90, 107);

    private final Font fontTieuDe = new Font("Segoe UI", Font.BOLD, 26);
    private final Font fontMoTa = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontNhanField = new Font("Segoe UI", Font.BOLD, 13);
    private final Font fontInput = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontNut = new Font("Segoe UI", Font.BOLD, 14);

    private JTextField txtMaNV;
    private JTextField txtHoTen;
    private JComboBox<String> cbGioiTinh;
    private JDatePickerImpl datePickerNgaySinh;
    private JTextField txtSoDienThoai;
    private JTextField txtEmail;
    private JComboBox<String> cbChucVu;
    private JTextField txtDiaChi;
    private JTextField txtTenDangNhap;
    private JComboBox<String> cbTrangThai;
    private JPasswordField txtMatKhau;
    private JPasswordField txtXacNhanMatKhau;
    private JCheckBox chkHienMatKhau;

    private OnSaveListener onSaveListener;
    private Runnable onCancelListener;

    public interface OnSaveListener {
        void onSaveSuccess(NhanVien nv, TaiKhoan tk, String email);
    }

    public EmployeeAddPanel() {
        this(null, null);
    }

    public EmployeeAddPanel(OnSaveListener onSaveListener, Runnable onCancelListener) {
        this.onSaveListener = onSaveListener;
        this.onCancelListener = onCancelListener;
        khoiTaoGiaoDien();
    }

    private void khoiTaoGiaoDien() {
        setLayout(new BorderLayout());
        setBackground(mauNenChinh);
        setBorder(new EmptyBorder(26, 32, 24, 32));

        // header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Thêm nhân viên");
        lblTitle.setFont(fontTieuDe);
        lblTitle.setForeground(mauChuTieuDe);
        headerPanel.add(lblTitle);
        headerPanel.add(Box.createVerticalStrut(4));

        JLabel lblDesc = new JLabel("Nhập đầy đủ thông tin nhân viên trước khi lưu.");
        lblDesc.setFont(fontMoTa);
        lblDesc.setForeground(mauChuPhu);
        headerPanel.add(lblDesc);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setOpaque(false);
        formContainer.setBorder(new EmptyBorder(18, 0, 16, 0));

        // Hàng 1: Mã NV, Họ tên, Giới tính, Ngày sinh
        JPanel row1 = new JPanel(new GridLayout(1, 4, 16, 0));
        row1.setOpaque(false);
        txtMaNV = taoTextField("NV241018005 (tự động)", false, null);
        txtMaNV.setForeground(mauPlaceholder);
        txtHoTen = taoTextField("Nhập họ và tên nhân viên");
        cbGioiTinh = taoComboBox(new String[] { "Chọn giới tính", "Nam", "Nữ" });
        datePickerNgaySinh = taoDatePicker();

        row1.add(taoFormItem("Mã nhân viên", txtMaNV));
        row1.add(taoFormItem("Họ và tên", txtHoTen));
        row1.add(taoFormItem("Giới tính", cbGioiTinh));
        row1.add(taoFormItem("Ngày sinh", datePickerNgaySinh));
        formContainer.add(row1);
        formContainer.add(Box.createVerticalStrut(14));

        // Hàng 2: SĐT, Email, Chức vụ
        JPanel row2 = new JPanel(new GridLayout(1, 3, 16, 0));
        row2.setOpaque(false);
        txtSoDienThoai = taoTextField("Nhập số điện thoại");
        txtEmail = taoTextField("Nhập địa chỉ email");
        cbChucVu = taoComboBox(new String[] { "Chọn chức vụ", "Thu ngân", "Chăm sóc" });

        row2.add(taoFormItem("Số điện thoại", txtSoDienThoai));
        row2.add(taoFormItem("Email", txtEmail));
        row2.add(taoFormItem("Chức vụ", cbChucVu));
        formContainer.add(row2);
        formContainer.add(Box.createVerticalStrut(14));

        // Hàng 3: Địa chỉ
        JPanel row3 = new JPanel(new BorderLayout());
        row3.setOpaque(false);
        txtDiaChi = taoTextField("Nhập địa chỉ nhân viên");
        txtDiaChi.setPreferredSize(new Dimension(txtDiaChi.getPreferredSize().width, 76));
        row3.add(taoFormItem("Địa chỉ", txtDiaChi), BorderLayout.CENTER);
        formContainer.add(row3);
        formContainer.add(Box.createVerticalStrut(14));

        // Hàng 4: Tên đăng nhập & Trạng thái
        JPanel row4 = new JPanel(new GridLayout(1, 4, 16, 0));
        row4.setOpaque(false);
        txtTenDangNhap = taoTextField("Nhập tên đăng nhập");
        cbTrangThai = taoComboBox(new String[] { "Hoạt động", "Bị khóa" });

        row4.add(taoFormItem("Tên đăng nhập", txtTenDangNhap));
        row4.add(taoFormItem("Trạng thái", cbTrangThai));
        row4.add(Box.createGlue());
        row4.add(Box.createGlue());
        formContainer.add(row4);
        formContainer.add(Box.createVerticalStrut(14));

        // Hàng 5: Mật khẩu & Xác nhận mật khẩu
        JPanel row5 = new JPanel(new GridLayout(1, 4, 16, 0));
        row5.setOpaque(false);
        txtMatKhau = taoPasswordField("Nhập mật khẩu");
        txtXacNhanMatKhau = taoPasswordField("Nhập lại mật khẩu");

        row5.add(taoFormItem("Mật khẩu", txtMatKhau));
        row5.add(taoFormItem("Xác nhận mật khẩu", txtXacNhanMatKhau));
        row5.add(Box.createGlue());
        row5.add(Box.createGlue());
        formContainer.add(row5);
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
        formContainer.add(Box.createVerticalStrut(10));

        txtHoTen.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (txtTenDangNhap.getText().trim().isEmpty() && !txtHoTen.getText().trim().isEmpty()) {
                    txtTenDangNhap.setText(
                            EmployeeManagementPanel.boDauTiengViet(txtHoTen.getText().trim()).replaceAll("\\s+", ""));
                }
            }
        });

        add(formContainer, BorderLayout.CENTER);

        // footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(12, 0, 4, 0));

        JButton btnHuy = taoNut("Hủy", mauNutHuyBg, mauNutHuyBg, mauNutHuyBorder, mauNutHuyText);
        btnHuy.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyHuy();
            }
        });

        JButton btnLuu = taoNut("Lưu", mauCamChinh, mauCamHover, null, Color.WHITE);
        btnLuu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyLuu();
            }
        });

        footerPanel.add(btnHuy);
        footerPanel.add(btnLuu);
        add(footerPanel, BorderLayout.SOUTH);
    }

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

    private JTextField taoTextField(final String placeholder) {
        return taoTextField("", true, placeholder);
    }

    private JTextField taoTextField(String text, boolean editable, final String placeholder) {
        JTextField tf = new JTextField(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenInput);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(mauVienInput);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                super.paintComponent(g);

                if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty() && !hasFocus()) {
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(mauPlaceholder);
                    g2.setFont(fontInput);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                }
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setEditable(editable);
        tf.setFont(fontInput);
        tf.setForeground(mauChuTieuDe);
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
        final JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(fontInput);
        cb.setForeground(items[0].startsWith("Chọn") ? mauPlaceholder : mauChuTieuDe);
        cb.setBackground(mauNenInput);
        cb.setPreferredSize(new Dimension(150, 42));
        cb.setFocusable(false);
        cb.setBorder(BorderFactory.createLineBorder(mauVienInput, 1, true));
        cb.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (cb.getSelectedIndex() == 0 && cb.getItemAt(0).startsWith("Chọn")) {
                    cb.setForeground(mauPlaceholder);
                } else {
                    cb.setForeground(mauChuTieuDe);
                }
            }
        });
        return cb;
    }

    private JButton taoNut(String text, final Color bg, final Color hoverBg, final Color border, Color fg) {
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
        btn.setPreferredSize(new Dimension(116, 44));
        btn.setFont(fontNut);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void setMaNhanVienTuDong(String maNV) {
        if (txtMaNV != null) {
            txtMaNV.setText(maNV + " (tự động)");
        }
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
        String hoTen = txtHoTen.getText().trim();
        String gioiTinh = (String) cbGioiTinh.getSelectedItem();
        String sdt = txtSoDienThoai.getText().trim();
        String email = txtEmail.getText().trim();
        String chucVu = (String) cbChucVu.getSelectedItem();
        String diaChi = txtDiaChi.getText().trim();
        String tenDangNhap = txtTenDangNhap.getText().trim();
        String trangThai = (String) cbTrangThai.getSelectedItem();
        String matKhau = new String(txtMatKhau.getPassword());
        String xacNhanMatKhau = new String(txtXacNhanMatKhau.getPassword());

        LocalDate dob = EmployeeManagementPanel.validateThongTinNhanVien(
                this, txtHoTen, txtEmail, datePickerNgaySinh, sdt, gioiTinh, chucVu);
        if (dob == null) {
            return;
        }

        if (tenDangNhap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên đăng nhập!", "Lỗi tài khoản",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (matKhau.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu!", "Lỗi tài khoản", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (matKhau.length() < 8
                || coKhoangTrang(matKhau)
                || !matKhau.matches(".*[A-Z].*")
                || !matKhau.matches(".*[a-z].*")
                || !matKhau.matches(".*[0-9].*")
                || !matKhau.matches(".*[^A-Za-z0-9\\s].*")) {
            JOptionPane.showMessageDialog(this,
                    "Mật khẩu phải có tối thiểu 8 ký tự, có chữ hoa, chữ thường, chữ số và ký tự đặc biệt, không chứa khoảng trắng!",
                    "Quy định mật khẩu", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!matKhau.equals(xacNhanMatKhau)) {
            JOptionPane.showMessageDialog(this, "Xác nhận mật khẩu không trùng khớp!", "Lỗi mật khẩu",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String rawMaNV = txtMaNV.getText().trim();
        String maNV = rawMaNV.contains(" ") ? rawMaNV.substring(0, rawMaNV.indexOf(" ")) : rawMaNV;
        if (!maNV.matches("NV\\d{9}")) {
            JOptionPane.showMessageDialog(this, "Mã nhân viên phải có dạng NVYYMMDDXXX (NV + 9 chữ số).",
                    "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean tt = "Hoạt động".equalsIgnoreCase(trangThai);
        String diaChiLuu = diaChi.isEmpty() ? "TP. Hồ Chí Minh" : diaChi;

        NhanVien nvMoi = new NhanVien(maNV, hoTen, sdt, gioiTinh, dob, diaChiLuu, chucVu, tt);
        TaiKhoan tkMoi = new TaiKhoan(tenDangNhap, matKhau, tt, "", nvMoi);

        if (onSaveListener != null) {
            onSaveListener.onSaveSuccess(nvMoi, tkMoi, email);
        }

        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JDialog) {
            ((JDialog) window).dispose();
        }
    }

    private JDatePickerImpl taoDatePicker() {
        final UtilDateModel model = new UtilDateModel();
        Properties p = new Properties();
        p.put("text.today", "Hôm nay");
        p.put("text.month", "Tháng");
        p.put("text.year", "Năm");

        JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
        JDatePickerImpl picker = new JDatePickerImpl(datePanel, new DateLabelFormatter());
        picker.setTextEditable(true);
        picker.setPreferredSize(new Dimension(150, 42));
        picker.setBackground(mauNenInput);
        picker.setBorder(BorderFactory.createLineBorder(mauVienInput, 1, true));

        final JFormattedTextField tf = picker.getJFormattedTextField();
        tf.setEditable(true);
        tf.setFont(fontInput);
        tf.setBackground(mauNenInput);
        tf.setBorder(new EmptyBorder(0, 10, 0, 6));
        tf.setText("DD/MM/YYYY");
        tf.setForeground(mauPlaceholder);

        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("DD/MM/YYYY".equalsIgnoreCase(tf.getText().trim())) {
                    tf.setText("");
                    tf.setForeground(mauChuTieuDe);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (tf.getText().trim().isEmpty()) {
                    tf.setText("DD/MM/YYYY");
                    tf.setForeground(mauPlaceholder);
                } else {
                    tf.setForeground(mauChuTieuDe);
                }
            }
        });

        model.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (model.isSelected() && model.getValue() != null) {
                    tf.setForeground(mauChuTieuDe);
                }
            }
        });
        return picker;
    }

    private static class DateLabelFormatter extends JFormattedTextField.AbstractFormatter {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private final SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy");

        @Override
        public Object stringToValue(String text) throws ParseException {
            if (text == null || text.trim().isEmpty()) {
                return null;
            }
            return dateFormatter.parse(text.trim());
        }

        @Override
        public String valueToString(Object value) throws ParseException {
            if (value == null) {
                return "";
            }
            if (value instanceof Calendar) {
                return dateFormatter.format(((Calendar) value).getTime());
            }
            if (value instanceof Date) {
                return dateFormatter.format((Date) value);
            }
            return "";
        }
    }

    public void setOnSaveListener(OnSaveListener listener) {
        this.onSaveListener = listener;
    }

    public void setOnCancelListener(Runnable listener) {
        this.onCancelListener = listener;
    }
}
