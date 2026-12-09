package view;

import entity.NhanVien;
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
 * Giao diện hộp thoại "Cập nhật nhân viên" cho Pet Bite Shop.
 */
public class EmployeeUpdatePanel extends JPanel {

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

    private JTextField txtMaNV;
    private JTextField txtHoTen;
    private JComboBox<String> cbGioiTinh;
    private JDatePickerImpl datePickerNgaySinh;
    private JTextField txtSoDienThoai;
    private JTextField txtEmail;
    private JComboBox<String> cbChucVu;
    private JTextField txtDiaChi;

    private NhanVien nhanVienHienTai;
    private OnUpdateListener onUpdateListener;
    private Runnable onCancelListener;

    public interface OnUpdateListener {
        void onUpdateSuccess(NhanVien nv, String email);
    }

    public EmployeeUpdatePanel(NhanVien nv, String email, OnUpdateListener onUpdateListener, Runnable onCancelListener) {
        this.nhanVienHienTai = nv;
        this.onUpdateListener = onUpdateListener;
        this.onCancelListener = onCancelListener;
        khoiTaoGiaoDien();
        napDuLieu(nv, email);
    }

    private void khoiTaoGiaoDien() {
        setLayout(new BorderLayout());
        setBackground(mauNenChinh);
        setBorder(new EmptyBorder(26, 32, 24, 32));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Cập nhật nhân viên");
        lblTitle.setFont(fontTieuDe);
        lblTitle.setForeground(mauChuTieuDe);
        headerPanel.add(lblTitle);
        headerPanel.add(Box.createVerticalStrut(4));

        JLabel lblDesc = new JLabel("Chỉnh sửa thông tin nhân viên và lưu cập nhật.");
        lblDesc.setFont(fontMoTa);
        lblDesc.setForeground(mauChuPhu);
        headerPanel.add(lblDesc);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setOpaque(false);
        formContainer.setBorder(new EmptyBorder(18, 0, 16, 0));

        JPanel row1 = new JPanel(new GridLayout(1, 2, 20, 0));
        row1.setOpaque(false);
        txtMaNV = taoTextFieldDisabled();
        txtHoTen = taoTextFieldWithPlaceholder("Nhập họ và tên");
        row1.add(taoFormItem("Mã nhân viên", txtMaNV));
        row1.add(taoFormItem("Họ và tên", txtHoTen));
        formContainer.add(row1);
        formContainer.add(Box.createVerticalStrut(14));

        JPanel row2 = new JPanel(new GridLayout(1, 3, 20, 0));
        row2.setOpaque(false);
        cbGioiTinh = taoComboBox(new String[]{"Nam", "Nữ"});
        datePickerNgaySinh = taoDatePicker();
        txtSoDienThoai = taoTextFieldWithPlaceholder("Nhập số điện thoại");
        row2.add(taoFormItem("Giới tính", cbGioiTinh));
        row2.add(taoFormItem("Ngày sinh", datePickerNgaySinh));
        row2.add(taoFormItem("Số điện thoại", txtSoDienThoai));
        formContainer.add(row2);
        formContainer.add(Box.createVerticalStrut(14));

        JPanel row3 = new JPanel(new GridLayout(1, 2, 20, 0));
        row3.setOpaque(false);
        txtEmail = taoTextFieldWithPlaceholder("Nhập địa chỉ email");
        cbChucVu = taoComboBox(new String[]{"Chăm sóc", "Thu ngân"});
        row3.add(taoFormItem("Email", txtEmail));
        row3.add(taoFormItem("Chức vụ", cbChucVu));
        formContainer.add(row3);
        formContainer.add(Box.createVerticalStrut(14));

        JPanel row4 = new JPanel(new BorderLayout());
        row4.setOpaque(false);
        txtDiaChi = taoTextFieldWithPlaceholder("Nhập địa chỉ nhân viên");
        txtDiaChi.setPreferredSize(new Dimension(txtDiaChi.getPreferredSize().width, 68));
        row4.add(taoFormItem("Địa chỉ", txtDiaChi), BorderLayout.CENTER);
        formContainer.add(row4);

        add(formContainer, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(12, 0, 4, 0));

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

    private void napDuLieu(NhanVien nv, String email) {
        if (nv == null) {
            return;
        }
        txtMaNV.setText(nv.getMaNV());
        txtHoTen.setText(nv.getHoTen());
        cbGioiTinh.setSelectedItem(nv.getGioiTinh());

        LocalDate dob = nv.getNgaySinh();
        if (dob != null) {
            UtilDateModel model = (UtilDateModel) datePickerNgaySinh.getModel();
            model.setDate(dob.getYear(), dob.getMonthValue() - 1, dob.getDayOfMonth());
            model.setSelected(true);
            datePickerNgaySinh.getJFormattedTextField().setForeground(mauChuTieuDe);
        } else {
            datePickerNgaySinh.getJFormattedTextField().setText("DD/MM/YYYY");
            datePickerNgaySinh.getJFormattedTextField().setForeground(mauPlaceholder);
        }

        txtSoDienThoai.setText(nv.getSoDienThoai());
        txtEmail.setText(email != null ? email : "");
        cbChucVu.setSelectedItem(nv.getVaiTro());
        txtDiaChi.setText(nv.getDiaChi() != null ? nv.getDiaChi() : "");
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

    private JTextField taoTextFieldDisabled() {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenDisabled);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(mauVienInput);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setEditable(false);
        tf.setFocusable(false);
        tf.setFont(fontInput);
        tf.setForeground(mauChuDisabled);
        tf.setPreferredSize(new Dimension(150, 42));
        tf.setBorder(new EmptyBorder(0, 14, 0, 14));
        return tf;
    }

    private JTextField taoTextFieldWithPlaceholder(final String placeholder) {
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
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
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

        LocalDate dob = EmployeeManagementPanel.validateThongTinNhanVien(
                this, txtHoTen, txtEmail, datePickerNgaySinh, sdt, gioiTinh, chucVu);
        if (dob == null) {
            return;
        }

        String diaChiLuu = diaChi.isEmpty()
                ? (nhanVienHienTai.getDiaChi() != null && !nhanVienHienTai.getDiaChi().trim().isEmpty()
                        ? nhanVienHienTai.getDiaChi()
                        : "TP. Hồ Chí Minh")
                : diaChi;

        nhanVienHienTai.setHoTen(hoTen);
        nhanVienHienTai.setGioiTinh(gioiTinh);
        nhanVienHienTai.setNgaySinh(dob);
        nhanVienHienTai.setSoDienThoai(sdt);
        nhanVienHienTai.setVaiTro(chucVu);
        nhanVienHienTai.setDiaChi(diaChiLuu);

        if (onUpdateListener != null) {
            onUpdateListener.onUpdateSuccess(nhanVienHienTai, email);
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
}
