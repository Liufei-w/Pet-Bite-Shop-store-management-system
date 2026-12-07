package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;

import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;

import entity.NhanVien;
import entity.TaiKhoan;

/**
 * Giao diện màn hình / hộp thoại "Thêm nhân viên" cho Pet Bite Shop.
 * Chuẩn thiết kế UI theo Figma (ảnh đính kèm).
 */
public class EmployeeAddPanel extends JPanel {

    // Màu sắc theo chuẩn giao diện mẫu
    private final Color mauNenChinh        = Color.WHITE;
    private final Color mauCamChinh        = new Color(245, 158, 35);   // #F59E23 (Nút Lưu cam)
    private final Color mauCamHover        = new Color(230, 142, 25);
    private final Color mauChuTieuDe       = new Color(30, 41, 59);     // #1E293B
    private final Color mauChuPhu          = new Color(138, 153, 168);  // #8A99A8
    private final Color mauNhanCot         = new Color(28, 43, 62);     // #1C2B3E
    private final Color mauVienInput       = new Color(229, 235, 242);  // #E5EBF2 viền xám xanh nhạt
    private final Color mauNenInput        = new Color(248, 250, 252);  // #F8FAFC
    private final Color mauPlaceholder     = new Color(170, 182, 194);  // #AAB6C2
    private final Color mauNenLuuY         = new Color(254, 248, 237);  // Nền banner ghi chú vàng kem
    private final Color mauChuLuuY         = new Color(160, 95, 20);    // Chữ ghi chú nâu cam
    private final Color mauNutHuyBg        = new Color(245, 248, 250);  // Nền nút Hủy
    private final Color mauNutHuyBorder    = new Color(227, 234, 241);  // Viền nút Hủy
    private final Color mauNutHuyText      = new Color(74, 90, 107);    // Màu chữ nút Hủy

    // Font chữ chuẩn
    private final Font fontTieuDe          = new Font("Segoe UI", Font.BOLD, 26);
    private final Font fontMoTa            = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontNhanField       = new Font("Segoe UI", Font.BOLD, 13);
    private final Font fontInput           = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontGhiChu          = new Font("Segoe UI", Font.BOLD, 12);
    private final Font fontNut             = new Font("Segoe UI", Font.BOLD, 14);

    // Các thành phần nhập liệu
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

    // Các nút thao tác
    private JButton btnHuy;
    private JButton btnLuu;

    // Callback khi thêm thành công hoặc hủy
    public interface OnSaveListener {
        void onSaveSuccess(NhanVien nv, TaiKhoan tk, String email);
    }
    private OnSaveListener onSaveListener;
    private Runnable onCancelListener;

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

        // 1. PHẦN ĐẦU (Header): Tiêu đề và mô tả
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

        // 2. PHẦN THÂN (Form Body):
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setOpaque(false);
        formContainer.setBorder(new EmptyBorder(18, 0, 16, 0));

        // Hàng 1: Mã nhân viên, Họ và tên, Giới tính, Ngày sinh (4 cột)
        JPanel row1 = new JPanel(new GridLayout(1, 4, 16, 0));
        row1.setOpaque(false);

        txtMaNV = taoTextField("NV241018005 (tự động)", false);
        txtMaNV.setForeground(mauPlaceholder);

        txtHoTen = taoTextFieldWithPlaceholder("Nhập họ và tên nhân viên");
        cbGioiTinh = taoComboBox(new String[]{"Chọn giới tính", "Nam", "Nữ"});
        datePickerNgaySinh = taoDatePicker();

        row1.add(taoFormItem("Mã nhân viên", txtMaNV));
        row1.add(taoFormItem("Họ và tên", txtHoTen));
        row1.add(taoFormItem("Giới tính", cbGioiTinh));
        row1.add(taoFormItem("Ngày sinh", datePickerNgaySinh));
        formContainer.add(row1);
        formContainer.add(Box.createVerticalStrut(14));

        // Hàng 2: Số điện thoại, Email, Chức vụ
        JPanel row2 = new JPanel(new GridLayout(1, 3, 16, 0));
        row2.setOpaque(false);

        txtSoDienThoai = taoTextFieldWithPlaceholder("Nhập số điện thoại");
        txtEmail = taoTextFieldWithPlaceholder("Nhập địa chỉ email");
        cbChucVu = taoComboBox(new String[]{"Chọn chức vụ", "Thu ngân", "Chăm sóc"});

        row2.add(taoFormItem("Số điện thoại", txtSoDienThoai));
        row2.add(taoFormItem("Email", txtEmail));
        row2.add(taoFormItem("Chức vụ", cbChucVu));
        formContainer.add(row2);
        formContainer.add(Box.createVerticalStrut(14));

        // Hàng 3: Địa chỉ (chiều cao 76px bo góc mềm mại như hình mẫu)
        JPanel row3 = new JPanel(new BorderLayout());
        row3.setOpaque(false);
        txtDiaChi = taoTextFieldWithPlaceholder("Nhập địa chỉ nhân viên");
        txtDiaChi.setPreferredSize(new Dimension(txtDiaChi.getPreferredSize().width, 76));
        row3.add(taoFormItem("Địa chỉ", txtDiaChi), BorderLayout.CENTER);
        formContainer.add(row3);
        formContainer.add(Box.createVerticalStrut(14));

        // Hàng 4: Tên đăng nhập & Trạng thái (2 cột, mỗi cột rộng 1/4 hàng ngang giống 2 ô đầu của hàng 1 & 2)
        JPanel row4 = new JPanel(new GridLayout(1, 4, 16, 0));
        row4.setOpaque(false);

        txtTenDangNhap = taoTextFieldWithPlaceholder("Nhập tên đăng nhập");
        cbTrangThai = taoComboBox(new String[]{"Hoạt động", "Bị khóa"});

        row4.add(taoFormItem("Tên đăng nhập", txtTenDangNhap));
        row4.add(taoFormItem("Trạng thái", cbTrangThai));
        row4.add(Box.createGlue());
        row4.add(Box.createGlue());
        formContainer.add(row4);
        formContainer.add(Box.createVerticalStrut(14));

        // Hàng 5: Mật khẩu & Xác nhận mật khẩu (2 cột, rộng tương tự 2 ô đầu)
        JPanel row5 = new JPanel(new GridLayout(1, 4, 16, 0));
        row5.setOpaque(false);

        txtMatKhau = taoPasswordFieldWithPlaceholder("Nhập mật khẩu");
        JPanel pMatKhauWithEye = taoPasswordFieldWithToggleEye(txtMatKhau);

        txtXacNhanMatKhau = taoPasswordFieldWithPlaceholder("Nhập lại mật khẩu");
        JPanel pXacNhanMatKhauWithEye = taoPasswordFieldWithToggleEye(txtXacNhanMatKhau);

        row5.add(taoFormItem("Mật khẩu", pMatKhauWithEye));
        row5.add(taoFormItem("Xác nhận mật khẩu", pXacNhanMatKhauWithEye));
        row5.add(Box.createGlue());
        row5.add(Box.createGlue());
        formContainer.add(row5);
        formContainer.add(Box.createVerticalStrut(10));

        JPanel rowShowPass = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rowShowPass.setOpaque(false);
        chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
        chkHienMatKhau.setOpaque(false);
        chkHienMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkHienMatKhau.setForeground(mauChuTieuDe);
        chkHienMatKhau.setFocusPainted(false);
        chkHienMatKhau.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkHienMatKhau.addActionListener(e -> {
            char echo = chkHienMatKhau.isSelected() ? (char) 0 : '\u2022';
            txtMatKhau.setEchoChar(echo);
            txtXacNhanMatKhau.setEchoChar(echo);
        });
        rowShowPass.add(chkHienMatKhau);
        formContainer.add(rowShowPass);
        formContainer.add(Box.createVerticalStrut(10));

        // Tự động gợi ý username khi nhập Họ và tên nếu username đang rỗng
        txtHoTen.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (txtTenDangNhap.getText().trim().isEmpty() && !txtHoTen.getText().trim().isEmpty()) {
                    txtTenDangNhap.setText(EmployeeManagementPanel.boDauTiengViet(txtHoTen.getText().trim()).replaceAll("\\s+", ""));
                }
            }
        });

        // Banner Ghi chú / Cảnh báo hợp lệ đã được gỡ bỏ theo yêu cầu
        add(formContainer, BorderLayout.CENTER);

        // 3. PHẦN ĐÁY (Footer): Nút Hủy và Nút Lưu bên phải
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(12, 0, 4, 0));

        btnHuy = new JButton("Hủy") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNutHuyBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(mauNutHuyBorder);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnHuy.setPreferredSize(new Dimension(116, 44));
        btnHuy.setFont(fontNut);
        btnHuy.setForeground(mauNutHuyText);
        btnHuy.setFocusPainted(false);
        btnHuy.setBorderPainted(false);
        btnHuy.setContentAreaFilled(false);
        btnHuy.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHuy.addActionListener(e -> xuLyHuy());

        btnLuu = new JButton("Lưu") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? mauCamHover : mauCamChinh);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLuu.setPreferredSize(new Dimension(116, 44));
        btnLuu.setFont(fontNut);
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFocusPainted(false);
        btnLuu.setBorderPainted(false);
        btnLuu.setContentAreaFilled(false);
        btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLuu.addActionListener(e -> xuLyLuu());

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

    private JTextField taoTextField(String text, boolean editable) {
        JTextField tf = new JTextField(text) {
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
            }
        };
        tf.setOpaque(false);
        tf.setEditable(editable);
        tf.setFont(fontInput);
        tf.setPreferredSize(new Dimension(150, 42));
        tf.setBorder(new EmptyBorder(0, 14, 0, 14));
        return tf;
    }

    private JTextField taoTextFieldWithPlaceholder(String placeholder) {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenInput);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(mauVienInput);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                super.paintComponent(g);

                if (getText().isEmpty() && !hasFocus()) {
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(mauPlaceholder);
                    g2.setFont(fontInput);
                    Insets insets = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, insets.left, y);
                }
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setFont(fontInput);
        tf.setForeground(mauChuTieuDe);
        tf.setPreferredSize(new Dimension(150, 42));
        tf.setBorder(new EmptyBorder(0, 14, 0, 14));
        return tf;
    }

    private JPasswordField taoPasswordFieldWithPlaceholder(String placeholder) {
        JPasswordField pf = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                if (getPassword().length == 0 && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(mauPlaceholder);
                    g2.setFont(fontInput);
                    Insets insets = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, insets.left, y);
                    g2.dispose();
                }
            }
        };
        pf.setOpaque(false);
        pf.setFont(fontInput);
        pf.setForeground(mauChuTieuDe);
        pf.setBorder(null);
        return pf;
    }

    /**
     * Bọc ô JPasswordField trong khung bo góc
     */
    private JPanel taoPasswordFieldWithToggleEye(JPasswordField passwordField) {
        JPanel wrapper = new JPanel(new BorderLayout()) {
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
            }
        };
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(150, 42));
        wrapper.setBorder(new EmptyBorder(0, 14, 0, 14));

        wrapper.add(passwordField, BorderLayout.CENTER);
        return wrapper;
    }

    private JComboBox<String> taoComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(fontInput);
        cb.setForeground(mauPlaceholder);
        cb.setBackground(mauNenInput);
        cb.setPreferredSize(new Dimension(150, 42));
        cb.setFocusable(false);

        cb.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(mauPlaceholder);
                        int midX = getWidth() / 2 - 2;
                        int midY = getHeight() / 2 - 1;
                        int[] xPoints = {midX - 4, midX + 4, midX};
                        int[] yPoints = {midY - 2, midY - 2, midY + 3};
                        g2.fillPolygon(xPoints, yPoints, 3);
                        g2.dispose();
                    }
                };
                btn.setBorder(BorderFactory.createEmptyBorder());
                btn.setContentAreaFilled(false);
                btn.setFocusPainted(false);
                return btn;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(mauNenInput);
                g2.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
                g2.dispose();
            }
        });

        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBorder(new EmptyBorder(8, 12, 8, 12));
                lbl.setFont(fontInput);
                if (index < 0) {
                    lbl.setForeground(mauPlaceholder);
                } else {
                    lbl.setForeground(mauChuTieuDe);
                }
                return lbl;
            }
        });

        cb.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.AbstractBorder() {
                @Override
                public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(mauVienInput);
                    g2.drawRoundRect(x, y, width - 1, height - 1, 10, 10);
                    g2.dispose();
                }
            },
            new EmptyBorder(0, 4, 0, 4)
        ));

        cb.addActionListener(e -> {
            int idx = cb.getSelectedIndex();
            if (idx == 0 && (cb.getItemAt(0).startsWith("Chọn"))) {
                cb.setForeground(mauPlaceholder);
            } else {
                cb.setForeground(mauChuTieuDe);
            }
        });

        return cb;
    }

    public void setMaNhanVienTuDong(String maNV) {
        if (txtMaNV != null) {
            txtMaNV.setText(maNV + " (tự động)");
        }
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
        String ngaySinh = datePickerNgaySinh.getJFormattedTextField().getText().trim();
        if ("DD/MM/YYYY".equalsIgnoreCase(ngaySinh)) {
            ngaySinh = "";
        }
        if (ngaySinh.isEmpty() && datePickerNgaySinh.getModel().getValue() instanceof Date) {
            ngaySinh = new SimpleDateFormat("dd/MM/yyyy").format((Date) datePickerNgaySinh.getModel().getValue());
        }
        String sdt = txtSoDienThoai.getText().trim();
        String email = txtEmail.getText().trim();
        String chucVu = (String) cbChucVu.getSelectedItem();
        String diaChi = txtDiaChi.getText().trim();
        String tenDangNhap = txtTenDangNhap.getText().trim();
        String trangThai = (String) cbTrangThai.getSelectedItem();
        String matKhau = new String(txtMatKhau.getPassword());
        String xacNhanMatKhau = new String(txtXacNhanMatKhau.getPassword());

        // 1. Kiểm tra trống các trường cơ bản
        if (hoTen.isEmpty() || sdt.isEmpty() || email.isEmpty() || ngaySinh.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin: Họ tên, Ngày sinh, Số điện thoại và Email!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!hoTen.matches("^[\\p{L}]{2,}(\\s+[\\p{L}]{2,})*$")) {
            JOptionPane.showMessageDialog(this, "Họ và tên không hợp lệ! Phải có ít nhất 1 từ, mỗi từ từ 2 chữ cái trở lên.", "Lỗi họ và tên", JOptionPane.ERROR_MESSAGE);
            txtHoTen.requestFocusInWindow();
            return;
        }

        if (!email.matches("^[A-Za-z0-9]+([._+-][A-Za-z0-9]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Địa chỉ email không đúng định dạng (ví dụ: ten@gmail.com)!", "Lỗi email", JOptionPane.ERROR_MESSAGE);
            txtEmail.requestFocusInWindow();
            return;
        }

        if (gioiTinh == null || gioiTinh.equals("Chọn giới tính")) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn giới tính!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (chucVu == null || chucVu.equals("Chọn chức vụ")) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chức vụ cho nhân viên!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Kiểm tra định dạng ngày sinh & tuổi >= 18
        LocalDate dob = parseNgaySinh(ngaySinh);
        if (dob == null) {
            JOptionPane.showMessageDialog(this, "Định dạng ngày sinh không hợp lệ! Vui lòng nhập theo định dạng dd/mm/yyyy (ví dụ: 15/05/2000).", "Lỗi ngày sinh", JOptionPane.ERROR_MESSAGE);
            return;
        }
        long tuoi = ChronoUnit.YEARS.between(dob, LocalDate.now());
        if (tuoi < 18) {
            JOptionPane.showMessageDialog(this, "Nhân viên phải từ đủ 18 tuổi trở lên (Hiện tại: " + tuoi + " tuổi)!", "Quy định tuổi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. Kiểm tra số điện thoại Việt Nam (10 số, bắt đầu bằng 0)
        if (!sdt.matches("^0[0-9]{9}$")) {
            JOptionPane.showMessageDialog(this, "Số điện thoại phải đúng định dạng số Việt Nam gồm 10 chữ số (bắt đầu bằng số 0)!", "Lỗi số điện thoại", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 4. Kiểm tra tài khoản & mật khẩu
        if (tenDangNhap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên đăng nhập!", "Lỗi tài khoản", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (matKhau.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu!", "Lỗi tài khoản", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (matKhau.length() < 8
                || matKhau.chars().anyMatch(Character::isWhitespace)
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
            JOptionPane.showMessageDialog(this, "Xác nhận mật khẩu không trùng khớp!", "Lỗi mật khẩu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Tạo entity NhanVien và TaiKhoan
        String rawMaNV = txtMaNV.getText().trim();
        String maNV = rawMaNV.contains(" ") ? rawMaNV.substring(0, rawMaNV.indexOf(" ")) : rawMaNV;
        boolean tt = "Hoạt động".equalsIgnoreCase(trangThai);
        String diaChiLuu = diaChi.isEmpty() ? "TP. Hồ Chí Minh" : diaChi;

        NhanVien nvMoi;
        try {
            nvMoi = new NhanVien(maNV, hoTen, sdt, gioiTinh, dob, diaChiLuu, chucVu, tt);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        TaiKhoan tkMoi = new TaiKhoan(tenDangNhap, matKhau, tt, "", nvMoi);

        if (onSaveListener != null) {
            onSaveListener.onSaveSuccess(nvMoi, tkMoi, email);
        }

        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JDialog) {
            ((JDialog) window).dispose();
        }
    }

    private LocalDate parseNgaySinh(String dobStr) {
        DateTimeFormatter[] formatters = new DateTimeFormatter[]{
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("d-M-yyyy")
        };
        for (DateTimeFormatter fmt : formatters) {
            try {
                return LocalDate.parse(dobStr, fmt);
            } catch (Exception ignored) {}
        }
        return null;
    }

    private JDatePickerImpl taoDatePicker() {
        UtilDateModel model = new UtilDateModel();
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

        JFormattedTextField tf = picker.getJFormattedTextField();
        tf.setEditable(true);
        tf.setFont(fontInput);
        tf.setBackground(mauNenInput);
        tf.setBorder(new EmptyBorder(0, 10, 0, 6));
        tf.setText("DD/MM/YYYY");
        tf.setForeground(mauPlaceholder);

        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if ("DD/MM/YYYY".equalsIgnoreCase(tf.getText().trim())) {
                    tf.setText("");
                    tf.setForeground(mauChuTieuDe);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (tf.getText().trim().isEmpty()) {
                    tf.setText("DD/MM/YYYY");
                    tf.setForeground(mauPlaceholder);
                } else {
                    tf.setForeground(mauChuTieuDe);
                }
            }
        });

        model.addChangeListener(e -> {
            if (model.isSelected() && model.getValue() != null) {
                tf.setForeground(mauChuTieuDe);
            }
        });
        return picker;
    }

    private static class DateLabelFormatter extends JFormattedTextField.AbstractFormatter {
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
