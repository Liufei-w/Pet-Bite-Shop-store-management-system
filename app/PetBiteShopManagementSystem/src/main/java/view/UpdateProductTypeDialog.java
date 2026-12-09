package view;

import entity.LoaiSanPham;
import app.UserSession;
import dao.LoaiSanPham_DAO;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Hộp thoại Popup: 05.2 - CẬP NHẬT LOẠI SẢN PHẨM (Chuẩn 100% theo thiết kế Figma node 130:1477)
 * Toàn bộ các biến được đặt tên theo tiếng Việt chuẩn cú pháp camelCase.
 */
public class UpdateProductTypeDialog extends JDialog {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	// Bảng màu chuẩn trích xuất từ thiết kế Figma
    private final Color mauNenTheTrang        = Color.WHITE;
    private final Color mauChuTieuDe          = new Color(0x1C, 0x38, 0x4C);
    private final Color mauChuPhu             = new Color(0x7F, 0x90, 0x9E);
    private final Color mauVienHop            = new Color(0xE3, 0xE8, 0xEE);
    private final Color mauVienNgoaiModal     = new Color(0xD0, 0xD8, 0xE2);
    private final Color mauNenOData           = new Color(0xF8, 0xFB, 0xFD);
    private final Color mauNenCanhBao         = new Color(0xFF, 0xF8, 0xEC);
    private final Color mauVienCanhBao        = new Color(0xFF, 0xE7, 0xC3);
    private final Color mauChuCanhBao         = new Color(0x8B, 0x69, 0x2A);
    private final Color mauNutHuy             = new Color(0x60, 0x74, 0x83);
    private final Color mauNenNutHuy          = new Color(0xF5, 0xF8, 0xFB);
    private final Color mauCamChinh           = new Color(0xF4, 0xA3, 0x2C);
    private final Color mauNutDong            = new Color(0x69, 0x80, 0x8F);
    private final Color mauNenNutDong         = new Color(0xF7, 0xFA, 0xFD);
//    private final Color mauXanhThuongHieu     = new Color(0x14, 0x39, 0x58);
//    private final Color mauVangShop           = new Color(0xF8, 0xB4, 0x4A);

    // Font chữ chuẩn thiết kế
    private final Font phongTieuDeChinh       = new Font("Segoe UI", Font.BOLD, 28);
    private final Font phongChuPhu            = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font phongNhanTruong        = new Font("Segoe UI", Font.BOLD, 14);
    private final Font phongNhapLieu          = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font phongCanhBao           = new Font("Segoe UI", Font.PLAIN, 12);
    private final Font phongNutThaoTac        = new Font("Segoe UI", Font.BOLD, 15);

    // Khai báo các thành phần giao diện
    private JPanel theChuaModal;
    private JLabel nhanBieuTuongLogo;
    private JLabel nhanChuThuongHieu;
    private JButton nutDongHopThoai;
    private JLabel nhanTieuDeModal;
    private JLabel nhanMoTaModal;
    private JLabel nhanMaLoaiSanPham;
    private JTextField oNhapMaLoaiSanPham;
    private JLabel nhanTenLoaiSanPham;
    private JTextField oNhapTenLoaiSanPham;
    private JLabel nhanTrangThai;
    private JComboBox<String> hopChonTrangThai;
    private JLabel nhanMoTa;
    private JTextArea vungNhapMoTa;
    private JScrollPane thanhCuonMoTa;
    private JLabel nhanKhungCanhBao;
    private JButton nutHuyBo;
    private JButton nutLuuCapNhat;
    private LoaiSanPham loaiDangSua;
    private Runnable sauKhiLuu;
    private final LoaiSanPham_DAO loaiSanPhamDAO = new LoaiSanPham_DAO();

    // Tọa độ phục vụ kéo thả cửa sổ modal
    private Point diemBamChuot;

    public UpdateProductTypeDialog(Frame cuaSoCha) {
        this(cuaSoCha, null, null);
    }

    public UpdateProductTypeDialog(Frame cuaSoCha, LoaiSanPham loai, Runnable sauKhiLuu) {
        super(cuaSoCha, true);
        this.sauKhiLuu = sauKhiLuu;
        if (loai != null && loai.getMaLoaiSanPham() != null) {
            LoaiSanPham tuCsdl = loaiSanPhamDAO.getLoaiSanPhamTheoMa(loai.getMaLoaiSanPham());
            this.loaiDangSua = tuCsdl != null ? tuCsdl : loai;
        }
        khoiTaoGiaoDien();
        dienDuLieu();
    }

    private void khoiTaoGiaoDien() {
        setUndecorated(true);
        setSize(720, 650);
        setLocationRelativeTo(getOwner());

        try {
            setShape(new RoundRectangle2D.Double(0, 0, 720, 650, 16, 16));
        } catch (Exception e) {
            // Trường hợp OS không hỗ trợ shape
        }

        theChuaModal = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenTheTrang);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(mauVienNgoaiModal);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        theChuaModal.setBackground(mauNenTheTrang);

        // Kéo thả cửa sổ modal khi nhấn giữ vùng trên
        theChuaModal.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent suKien) {
                diemBamChuot = suKien.getPoint();
            }
        });
        theChuaModal.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent suKien) {
                Point viTriHienTai = getLocation();
                setLocation(viTriHienTai.x + suKien.getX() - diemBamChuot.x,
                            viTriHienTai.y + suKien.getY() - diemBamChuot.y);
            }
        });

        // 1. Logo Pet Bite Shop (x=34, y=18)
        java.net.URL duongDanAnhLogo = getClass().getResource("/logo_cua_hang.png");
        if (duongDanAnhLogo != null) {
            ImageIcon bieuTuongGoc = new ImageIcon(duongDanAnhLogo);
            Image anhDaCoTyLe = bieuTuongGoc.getImage().getScaledInstance(36, 35, Image.SCALE_SMOOTH);
            nhanBieuTuongLogo = new JLabel(new ImageIcon(anhDaCoTyLe));
        } else {
            nhanBieuTuongLogo = new JLabel();
        }
        nhanBieuTuongLogo.setBounds(34, 18, 36, 35);
        theChuaModal.add(nhanBieuTuongLogo);

        nhanChuThuongHieu = new JLabel("<html><span style='font-family:Arial;font-weight:bold;font-size:15px;color:#143958;'>PET BITE</span><br><span style='font-family:Arial;font-weight:bold;font-size:8px;color:#F8B44A;'>SHOP</span></html>");
        nhanChuThuongHieu.setBounds(76, 17, 120, 36);
        theChuaModal.add(nhanChuThuongHieu);

        // 2. Nút đóng modal góc phải (x=646, y=20, 40x40 bo góc)
        nutDongHopThoai = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenNutDong);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(mauVienHop);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

                // Vẽ dấu X sắc nét
                g2.setColor(mauNutDong);
                g2.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 5, cy - 5, cx + 5, cy + 5);
                g2.drawLine(cx + 5, cy - 5, cx - 5, cy + 5);
                g2.dispose();
            }
        };
        nutDongHopThoai.setBounds(646, 20, 40, 40);
        nutDongHopThoai.setFocusPainted(false);
        nutDongHopThoai.setContentAreaFilled(false);
        nutDongHopThoai.setBorderPainted(false);
        nutDongHopThoai.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nutDongHopThoai.addActionListener(suKien -> dispose());
        theChuaModal.add(nutDongHopThoai);

        // 3. Tiêu đề và phụ đề modal (x=34)
        nhanTieuDeModal = new JLabel("Cập nhật loại sản phẩm");
        nhanTieuDeModal.setBounds(34, 74, 450, 34);
        nhanTieuDeModal.setFont(phongTieuDeChinh);
        nhanTieuDeModal.setForeground(mauChuTieuDe);
        theChuaModal.add(nhanTieuDeModal);

        nhanMoTaModal = new JLabel("Chỉnh sửa thông tin và lưu cập nhật.");
        nhanMoTaModal.setBounds(34, 114, 450, 18);
        nhanMoTaModal.setFont(phongChuPhu);
        nhanMoTaModal.setForeground(mauChuPhu);
        theChuaModal.add(nhanMoTaModal);

        // 4. Trường Mã loại sản phẩm (x=34, y=154, w=290, h=42)
        nhanMaLoaiSanPham = new JLabel("Mã loại sản phẩm");
        nhanMaLoaiSanPham.setBounds(34, 154, 290, 18);
        nhanMaLoaiSanPham.setFont(phongNhanTruong);
        nhanMaLoaiSanPham.setForeground(mauChuTieuDe);
        theChuaModal.add(nhanMaLoaiSanPham);

        oNhapMaLoaiSanPham = taoONhapLieuBoGoc("", false);
        oNhapMaLoaiSanPham.setBounds(34, 178, 290, 42);
        theChuaModal.add(oNhapMaLoaiSanPham);

        // 5. Trường Tên loại sản phẩm (x=356, y=154, w=290, h=42)
        nhanTenLoaiSanPham = new JLabel("Tên loại sản phẩm");
        nhanTenLoaiSanPham.setBounds(356, 154, 290, 18);
        nhanTenLoaiSanPham.setFont(phongNhanTruong);
        nhanTenLoaiSanPham.setForeground(mauChuTieuDe);
        theChuaModal.add(nhanTenLoaiSanPham);

        oNhapTenLoaiSanPham = taoONhapLieuBoGoc("", true);
        oNhapTenLoaiSanPham.setBounds(356, 178, 290, 42);
        theChuaModal.add(oNhapTenLoaiSanPham);

        // 6. Trường Trạng thái (x=34, y=238, w=290, h=42)
        nhanTrangThai = new JLabel("Trạng thái");
        nhanTrangThai.setBounds(34, 238, 290, 18);
        nhanTrangThai.setFont(phongNhanTruong);
        nhanTrangThai.setForeground(mauChuTieuDe);
        theChuaModal.add(nhanTrangThai);

        hopChonTrangThai = new JComboBox<>(new String[]{"Đang hoạt động", "Ngừng hoạt động"});
        hopChonTrangThai.setBounds(34, 262, 290, 42);
        hopChonTrangThai.setFont(phongNhapLieu);
        hopChonTrangThai.setBackground(mauNenOData);
        hopChonTrangThai.setFocusable(false);
        theChuaModal.add(hopChonTrangThai);

        // 7. Trường Mô tả (x=34, y=322, w=612, h=96)
        nhanMoTa = new JLabel("Mô tả");
        nhanMoTa.setBounds(34, 322, 612, 18);
        nhanMoTa.setFont(phongNhanTruong);
        nhanMoTa.setForeground(mauChuTieuDe);
        theChuaModal.add(nhanMoTa);

        vungNhapMoTa = new JTextArea();
        vungNhapMoTa.setFont(phongNhapLieu);
        vungNhapMoTa.setForeground(mauChuTieuDe);
        vungNhapMoTa.setBackground(mauNenOData);
        vungNhapMoTa.setLineWrap(true);
        vungNhapMoTa.setWrapStyleWord(true);
        vungNhapMoTa.setBorder(new EmptyBorder(10, 14, 10, 14));

        thanhCuonMoTa = new JScrollPane(vungNhapMoTa);
        thanhCuonMoTa.setBounds(34, 346, 612, 96);
        thanhCuonMoTa.setBorder(BorderFactory.createLineBorder(mauVienHop, 1, true));
        theChuaModal.add(thanhCuonMoTa);

        // 8. Khung cảnh báo nghiệp vụ (x=34, y=462, w=612, h=54)
        nhanKhungCanhBao = new JLabel("<html>• Chỉ được chuyển sang <b>ngừng hoạt động</b> khi loại sản phẩm không còn liên kết với bất kỳ sản phẩm nào.</html>") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenCanhBao);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(mauVienCanhBao);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        nhanKhungCanhBao.setOpaque(false);
        nhanKhungCanhBao.setBounds(34, 462, 612, 54);
        nhanKhungCanhBao.setFont(phongCanhBao);
        nhanKhungCanhBao.setForeground(mauChuCanhBao);
        nhanKhungCanhBao.setBorder(new EmptyBorder(0, 16, 0, 16));
        theChuaModal.add(nhanKhungCanhBao);

        // 9. Nút Hủy và Nút Lưu cập nhật (y=546)
        nutHuyBo = new JButton("Hủy") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenNutHuy);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(mauVienHop);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        nutHuyBo.setBounds(384, 546, 118, 46);
        nutHuyBo.setFont(phongNutThaoTac);
        nutHuyBo.setForeground(mauNutHuy);
        nutHuyBo.setFocusPainted(false);
        nutHuyBo.setContentAreaFilled(false);
        nutHuyBo.setBorderPainted(false);
        nutHuyBo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nutHuyBo.addActionListener(suKien -> dispose());
        theChuaModal.add(nutHuyBo);

        nutLuuCapNhat = new JButton("Lưu cập nhật") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauCamChinh);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        nutLuuCapNhat.setBounds(506, 546, 140, 46);
        nutLuuCapNhat.setFont(phongNutThaoTac);
        nutLuuCapNhat.setForeground(mauChuTieuDe);
        nutLuuCapNhat.setFocusPainted(false);
        nutLuuCapNhat.setContentAreaFilled(false);
        nutLuuCapNhat.setBorderPainted(false);
        nutLuuCapNhat.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nutLuuCapNhat.addActionListener(suKien -> luuCapNhat());
        theChuaModal.add(nutLuuCapNhat);

        // Nhấn ESC để đóng modal
        theChuaModal.setFocusable(true);
        theChuaModal.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent suKien) {
                if (suKien.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    dispose();
                }
            }
        });

        setContentPane(theChuaModal);
    }

    private JTextField taoONhapLieuBoGoc(String chuMacDinh, boolean choPhepNhap) {
        JTextField oNhap = new JTextField(chuMacDinh) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mauNenOData);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        oNhap.setOpaque(false);
        oNhap.setFont(phongNhapLieu);
        oNhap.setForeground(mauChuTieuDe);
        oNhap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(mauVienHop, 1, true),
            new EmptyBorder(0, 14, 0, 14)
        ));
        oNhap.setEditable(choPhepNhap);
        return oNhap;
    }

    private void dienDuLieu() {
        if (loaiDangSua == null) {
            JOptionPane.showMessageDialog(this, "Không tải được loại sản phẩm được chọn.",
                    "Không có dữ liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        oNhapMaLoaiSanPham.setText(loaiDangSua.getMaLoaiSanPham());
        oNhapTenLoaiSanPham.setText(loaiDangSua.getTenLoai());
        vungNhapMoTa.setText(loaiDangSua.getMoTa() == null ? "" : loaiDangSua.getMoTa());
        hopChonTrangThai.setSelectedIndex(loaiDangSua.isTrangThai() ? 0 : 1);
    }

    private void luuCapNhat() {
        if (!UserSession.getInstance().laChuCuaHang()) {
            JOptionPane.showMessageDialog(this,
                    "Chỉ chủ cửa hàng được thêm, cập nhật hoặc đổi trạng thái loại sản phẩm.",
                    "Không có quyền", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (loaiDangSua == null || loaiDangSua.getMaLoaiSanPham() == null) {
            JOptionPane.showMessageDialog(this, "Không xác định được loại sản phẩm cần cập nhật.",
                    "Không có dữ liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String tenLoai = oNhapTenLoaiSanPham.getText().trim();
        if (tenLoai.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên loại sản phẩm không được để trống.",
                    "Thiếu dữ liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean muonHoatDong = hopChonTrangThai.getSelectedIndex() == 0;
        LoaiSanPham hienTai = loaiSanPhamDAO.getLoaiSanPhamTheoMa(loaiDangSua.getMaLoaiSanPham());
        if (hienTai == null) {
            JOptionPane.showMessageDialog(this, "Loại sản phẩm không còn tồn tại.",
                    "Không cập nhật được", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Boolean trungTen = loaiSanPhamDAO.tenLoaiDaTonTai(tenLoai, loaiDangSua.getMaLoaiSanPham());
        if (trungTen == null) {
            JOptionPane.showMessageDialog(this, "Không kết nối được cơ sở dữ liệu.",
                    "Không cập nhật được", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (trungTen) {
            JOptionPane.showMessageDialog(this, "Tên loại sản phẩm đã tồn tại.",
                    "Không cập nhật được", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (hienTai.isTrangThai() && !muonHoatDong) {
            Integer soLienKet = loaiSanPhamDAO.demSanPhamLienKet(loaiDangSua.getMaLoaiSanPham());
            if (soLienKet == null) {
                JOptionPane.showMessageDialog(this, "Không kết nối được cơ sở dữ liệu.",
                        "Không cập nhật được", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (soLienKet > 0) {
                JOptionPane.showMessageDialog(this,
                        "Loại này còn " + soLienKet
                                + " sản phẩm liên kết, kể cả sản phẩm đã ngừng kinh doanh. "
                                + "Hãy chuyển các sản phẩm sang loại khác trước khi ngừng hoạt động.",
                        "Không cập nhật được", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        try {
            loaiDangSua.setTenLoai(tenLoai);
            loaiDangSua.setMoTa(vungNhapMoTa.getText());
            loaiDangSua.setTrangThai(muonHoatDong);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String loi = loaiSanPhamDAO.capNhatLoaiSanPham(loaiDangSua);
        if (loi != null) {
            JOptionPane.showMessageDialog(this, loi, "Không cập nhật được", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Đã cập nhật loại sản phẩm " + loaiDangSua.getMaLoaiSanPham() + ".",
                "Thành công", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        if (sauKhiLuu != null) {
            sauKhiLuu.run();
        }
    }
}
