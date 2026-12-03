package dao;

import connectDB.ConnectDB;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Truy cập dữ liệu cho phiếu trả hàng và chi tiết phiếu trả hàng.
 * Tuân thủ các ràng buộc CHECK của bảng PhieuTraHang / ChiTietPhieuTraHang.
 * Số tiền (tongTienDuKien, soTienDuocDuyệt, soTienThựcTrả) lưu CHƯA VAT.
 */
public class PhieuTraHang_DAO {

    public static final String CHUO_XAC_NHAN = "Chờ xác nhận";
    public static final String DA_DUYET = "Đã duyệt";
    public static final String DA_TU_CHOI = "Đã từ chối";
    public static final String DA_HOAN_TAT = "Đã hoàn tất";

    public static final String NGUYEN_VEN = "Nguyên vẹn";
    public static final String LOI = "Lỗi";

    /** Số giờ hạn trả hàng theo quy định. */
    public static final int SO_GIO_HAN_TRA = 168;

    public PhieuTraHang_DAO() {
    }

    private Connection ketNoi() {
        ConnectDB.getInstance();
        return ConnectDB.getConnection();
    }

    // ============================================================
    // 1. DANH SÁCH PHIẾU
    // ============================================================
    /** Trả về Object[]{maPhieuTra, ngayLap, maHD, tenKH, thueSuat, tongTienDuKien, soTienDuocDuyet, soTienThucTra, trangThai}. */
    public ArrayList<Object[]> getAllPhieuTraHang(String keyword, String trangThai) {
        ArrayList<Object[]> data = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.maPhieuTra, p.ngayLap, p.maHD, kh.hoTen AS tenKH, h.thueSuat, "
                        + "p.tongTienDuKien, p.soTienDuocDuyet, p.soTienThucTra, p.trangThai "
                        + "FROM PhieuTraHang p "
                        + "JOIN HoaDon h ON p.maHD = h.maHD "
                        + "LEFT JOIN KhachHang kh ON h.maKH = kh.maKH "
                        + "WHERE 1 = 1 ");
        ArrayList<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (p.maPhieuTra LIKE ? OR p.maHD LIKE ? OR kh.hoTen LIKE ?) ");
            String k = "%" + keyword.trim() + "%";
            params.add(k);
            params.add(k);
            params.add(k);
        }
        if (trangThai != null && !trangThai.trim().isEmpty()) {
            sql.append("AND p.trangThai = ? ");
            params.add(trangThai.trim());
        }
        sql.append("ORDER BY p.ngayLap DESC, p.maPhieuTra DESC");

        Connection con = ketNoi();
        if (con == null) {
            return data;
        }
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(new Object[]{
                            rs.getString("maPhieuTra"),
                            rs.getString("ngayLap"),
                            rs.getString("maHD"),
                            rs.getString("tenKH"),
                            rs.getBigDecimal("thueSuat"),
                            rs.getBigDecimal("tongTienDuKien"),
                            rs.getBigDecimal("soTienDuocDuyet"),
                            rs.getBigDecimal("soTienThucTra"),
                            rs.getString("trangThai")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    /** Chi tiết một phiếu: Object[]{maSP, tenSP, tinhTrang, soLuongTra, donGia, lyDoTra}. */
    public ArrayList<Object[]> getChiTietPhieuTra(String maPhieuTra) {
        ArrayList<Object[]> data = new ArrayList<>();
        String sql = "SELECT ct.maSP, sp.tenSP, ct.tinhTrang, ct.soLuongTra, ct.donGia, ct.lyDoTra "
                + "FROM ChiTietPhieuTraHang ct "
                + "JOIN SanPham sp ON ct.maSP = sp.maSP "
                + "WHERE ct.maPhieuTra = ? "
                + "ORDER BY ct.maSP, ct.tinhTrang";
        Connection con = ketNoi();
        if (con == null) {
            return data;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieuTra);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(new Object[]{
                            rs.getString("maSP"),
                            rs.getString("tenSP"),
                            rs.getString("tinhTrang"),
                            rs.getInt("soLuongTra"),
                            rs.getBigDecimal("donGia"),
                            rs.getString("lyDoTra")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    // ============================================================
    // 2. HÓA ĐƠN GỐC & SỐ LƯỢNG CÒN ĐƯỢC TRẢ
    // ============================================================
    /** Kiểm tra hóa đơn còn trong hạn 168 giờ kể từ thời điểm thanh toán (ngayLap). */
    public boolean conHanTra(String maHD) {
        String sql = "SELECT ngayLap FROM HoaDon WHERE maHD = ?";
        Connection con = ketNoi();
        if (con == null) {
            return false;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp t = rs.getTimestamp("ngayLap");
                    if (t == null) {
                        return false;
                    }
                    LocalDateTime ngayLap = t.toLocalDateTime();
                    return !LocalDateTime.now().isAfter(ngayLap.plusHours(SO_GIO_HAN_TRA));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Thuế suất VAT của hóa đơn gốc (mặc định 0.10 nếu không đọc được). */
    public BigDecimal getThueSuat(String maHD) {
        String sql = "SELECT thueSuat FROM HoaDon WHERE maHD = ?";
        Connection con = ketNoi();
        if (con == null) {
            return new BigDecimal("0.10");
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal t = rs.getBigDecimal("thueSuat");
                    return t != null ? t : new BigDecimal("0.10");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new BigDecimal("0.10");
    }

    /**
     * Danh sách sản phẩm của hóa đơn gốc còn có thể trả.
     * Object[]{maSP, tenSP, soLuongMua, donGia, soLuongConTra}.
     */
    public ArrayList<Object[]> getSanPhamCoTheTra(String maHD) {
        ArrayList<Object[]> data = new ArrayList<>();
        String sql = "SELECT ct.maSP, sp.tenSP, ct.soLuong AS soLuongMua, ct.donGia, "
                + "       (ct.soLuong - COALESCE(tr.soLuongTra, 0)) AS soLuongConTra "
                + "FROM ChiTietHoaDon_SanPham ct "
                + "JOIN SanPham sp ON ct.maSP = sp.maSP "
                + "LEFT JOIN ( "
                + "    SELECT ctp.maSP, SUM(ctp.soLuongTra) AS soLuongTra "
                + "    FROM ChiTietPhieuTraHang ctp "
                + "    JOIN PhieuTraHang p ON ctp.maPhieuTra = p.maPhieuTra "
                + "    WHERE ctp.maHD = ? AND p.trangThai IN (N'Chờ xác nhận', N'Đã duyệt', N'Đã hoàn tất') "
                + "    GROUP BY ctp.maSP "
                + ") tr ON ct.maSP = tr.maSP "
                + "WHERE ct.maHD = ? "
                + "ORDER BY sp.tenSP";
        Connection con = ketNoi();
        if (con == null) {
            return data;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHD);
            ps.setString(2, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(new Object[]{
                            rs.getString("maSP"),
                            rs.getString("tenSP"),
                            rs.getInt("soLuongMua"),
                            rs.getBigDecimal("donGia"),
                            rs.getInt("soLuongConTra")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    /** Sinh mã phiếu trả hàng: PT + yyMMdd + XXX. */
    public String sinhMaPhieuTra() {
        String prefix = "PT" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        Connection con = ketNoi();
        if (con == null) {
            return prefix + "001";
        }
        String sql = "SELECT MAX(maPhieuTra) FROM PhieuTraHang WHERE maPhieuTra LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String max = rs.getString(1);
                    if (max != null && max.length() >= prefix.length() + 3) {
                        int stt = Integer.parseInt(max.substring(prefix.length())) + 1;
                        if (stt > 999) {
                            return null;
                        }
                        return prefix + String.format("%03d", stt);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return prefix + "001";
    }

    // ============================================================
    // 3. LẬP PHIẾU (THU NGÂN)
    // ============================================================
    /**
     * Lập phiếu trả hàng mới ở trạng thái Chờ xác nhận.
     * dsChiTiet: Object[]{maSP, tinhTrang, soLuongTra, lyDoTra, donGia}.
     * Trả về null nếu thành công, ngược lại là thông báo lỗi.
     */
    public String themPhieuTraHang(String maPhieuTra, String maHD, String nguoiLap,
                                    ArrayList<Object[]> dsChiTiet) {
        if (maPhieuTra == null || maHD == null || nguoiLap == null) {
            return "Thiếu thông tin phiếu trả hàng.";
        }
        if (dsChiTiet == null || dsChiTiet.isEmpty()) {
            return "Phiếu phải có ít nhất một sản phẩm trả.";
        }
        if (!conHanTra(maHD)) {
            return "Hóa đơn đã quá hạn 168 giờ kể từ thời điểm thanh toán.";
        }

        // Kiểm tra số lượng còn được trả theo từng sản phẩm
        ArrayList<Object[]> dsConTra = getSanPhamCoTheTra(maHD);
        for (Object[] ct : dsChiTiet) {
            String maSP = (String) ct[0];
            int soLuongTra = (int) ct[2];
            int conTra = 0;
            for (Object[] x : dsConTra) {
                if (((String) x[0]).equals(maSP)) {
                    conTra = (int) x[4];
                    break;
                }
            }
            if (soLuongTra <= 0) {
                return "Số lượng trả phải lớn hơn 0.";
            }
            if (soLuongTra > conTra) {
                return "Số lượng trả vượt quá số lượng còn được phép trả của sản phẩm " + maSP + ".";
            }
        }

        BigDecimal tongTienDuKien = BigDecimal.ZERO;
        for (Object[] ct : dsChiTiet) {
            BigDecimal donGia = (BigDecimal) ct[4];
            int soLuongTra = (int) ct[2];
            tongTienDuKien = tongTienDuKien.add(donGia.multiply(BigDecimal.valueOf(soLuongTra)));
        }
        tongTienDuKien = tongTienDuKien.setScale(2, RoundingMode.HALF_UP);

        Connection con = ketNoi();
        if (con == null) {
            return "Không kết nối được cơ sở dữ liệu.";
        }
        boolean daBatDau = false;
        try {
            con.setAutoCommit(false);
            daBatDau = true;

            String sqlPhieu = "INSERT INTO PhieuTraHang "
                    + "(maPhieuTra, ngayLap, trangThai, tongTienDuKien, maHD, nguoiLap) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlPhieu)) {
                ps.setString(1, maPhieuTra);
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(3, CHUO_XAC_NHAN);
                ps.setBigDecimal(4, tongTienDuKien);
                ps.setString(5, maHD);
                ps.setString(6, nguoiLap);
                ps.executeUpdate();
            }

            String sqlChiTiet = "INSERT INTO ChiTietPhieuTraHang "
                    + "(maPhieuTra, maHD, maSP, tinhTrang, soLuongTra, lyDoTra, donGia) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlChiTiet)) {
                for (Object[] ct : dsChiTiet) {
                    ps.setString(1, maPhieuTra);
                    ps.setString(2, maHD);
                    ps.setString(3, (String) ct[0]);
                    ps.setString(4, (String) ct[1]);
                    ps.setInt(5, (int) ct[2]);
                    ps.setString(6, (String) ct[3]);
                    ps.setBigDecimal(7, (BigDecimal) ct[4]);
                    ps.executeUpdate();
                }
            }

            con.commit();
            return null;
        } catch (SQLException ex) {
            rollback(con, daBatDau);
            ex.printStackTrace();
            String msg = ex.getMessage();
            if (msg != null && (msg.contains("CK_PhieuTraHang") || msg.contains("CK_CTPTH"))) {
                return "Dữ liệu không hợp lệ theo ràng buộc: " + msg;
            }
            return "Không lập được phiếu trả hàng.";
        } finally {
            khoiPhucAutoCommit(con, daBatDau);
        }
    }

    // ============================================================
    // 4. DUYỆT / TỪ CHỐI (CHỦ CỬA HÀNG)
    // ============================================================
    /** Duyệt phiếu. soTienDuocDuyetNet là số tiền CHƯA VAT. Trả về null nếu thành công. */
    public String duyetPhieuTraHang(String maPhieuTra, BigDecimal soTienDuocDuyetNet,
                                     String lyDoGiamHoan, String nguoiDuyet) {
        Connection con = ketNoi();
        if (con == null) {
            return "Không kết nối được cơ sở dữ liệu.";
        }
        Object[] info = layPhieu(maPhieuTra);
        if (info == null) {
            return "Không tìm thấy phiếu trả hàng.";
        }
        String trangThai = (String) info[8];
        if (!CHUO_XAC_NHAN.equals(trangThai)) {
            return "Chỉ duyệt phiếu đang Chờ xác nhận.";
        }
        BigDecimal tongDuKien = (BigDecimal) info[5];
        if (soTienDuocDuyetNet == null || soTienDuocDuyetNet.signum() < 0) {
            return "Số tiền duyệt không hợp lệ.";
        }
        soTienDuocDuyetNet = soTienDuocDuyetNet.setScale(2, RoundingMode.HALF_UP);
        if (soTienDuocDuyetNet.compareTo(tongDuKien) > 0) {
            return "Số tiền duyệt không được vượt quá tiền hoàn dự kiến.";
        }
        if (soTienDuocDuyetNet.compareTo(tongDuKien) < 0
                && (lyDoGiamHoan == null || lyDoGiamHoan.trim().isEmpty())) {
            return "Phải ghi rõ lý do giảm tiền hoàn.";
        }

        boolean daBatDau = false;
        try {
            con.setAutoCommit(false);
            daBatDau = true;
            String sql = "UPDATE PhieuTraHang SET trangThai = ?, soTienDuocDuyet = ?, nguoiDuyet = ?, lyDoGiamHoan = ? "
                    + "WHERE maPhieuTra = ? AND trangThai = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, DA_DUYET);
                ps.setBigDecimal(2, soTienDuocDuyetNet);
                ps.setString(3, nguoiDuyet);
                if (lyDoGiamHoan == null || lyDoGiamHoan.trim().isEmpty()) {
                    ps.setNull(4, java.sql.Types.NVARCHAR);
                } else {
                    ps.setString(4, lyDoGiamHoan.trim());
                }
                ps.setString(5, maPhieuTra);
                ps.setString(6, CHUO_XAC_NHAN);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    con.rollback();
                    return "Không cập nhật được phiếu (có thể đã được xử lý).";
                }
            }
            con.commit();
            return null;
        } catch (SQLException ex) {
            rollback(con, daBatDau);
            ex.printStackTrace();
            return "Không duyệt được phiếu.";
        } finally {
            khoiPhucAutoCommit(con, daBatDau);
        }
    }

    /** Từ chối phiếu, bắt buộc có lý do. Trả về null nếu thành công. */
    public String tuChoiPhieuTraHang(String maPhieuTra, String lyDoTuChoi, String nguoiDuyet) {
        if (lyDoTuChoi == null || lyDoTuChoi.trim().isEmpty()) {
            return "Phải ghi rõ lý do từ chối.";
        }
        Connection con = ketNoi();
        if (con == null) {
            return "Không kết nối được cơ sở dữ liệu.";
        }
        Object[] info = layPhieu(maPhieuTra);
        if (info == null) {
            return "Không tìm thấy phiếu trả hàng.";
        }
        if (!CHUO_XAC_NHAN.equals((String) info[8])) {
            return "Chỉ từ chối phiếu đang Chờ xác nhận.";
        }

        boolean daBatDau = false;
        try {
            con.setAutoCommit(false);
            daBatDau = true;
            String sql = "UPDATE PhieuTraHang SET trangThai = ?, lyDoTuChoi = ?, nguoiDuyet = ? "
                    + "WHERE maPhieuTra = ? AND trangThai = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, DA_TU_CHOI);
                ps.setString(2, lyDoTuChoi.trim());
                ps.setString(3, nguoiDuyet);
                ps.setString(4, maPhieuTra);
                ps.setString(5, CHUO_XAC_NHAN);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    con.rollback();
                    return "Không cập nhật được phiếu (có thể đã được xử lý).";
                }
            }
            con.commit();
            return null;
        } catch (SQLException ex) {
            rollback(con, daBatDau);
            ex.printStackTrace();
            return "Không từ chối được phiếu.";
        } finally {
            khoiPhucAutoCommit(con, daBatDau);
        }
    }

    // ============================================================
    // 5. HOÀN TIỀN (THU NGÂN) — CHUYỂN SANG ĐÃ HOÀN TẤT
    // ============================================================
    /**
     * Thực hiện hoàn tiền: chuyển phiếu Đã duyệt -> Đã hoàn tất, cộng tồn cho hàng Nguyên vẹn.
     * Trả về null nếu thành công.
     */
    public String hoanTienPhieuTraHang(String maPhieuTra) {
        Connection con = ketNoi();
        if (con == null) {
            return "Không kết nối được cơ sở dữ liệu.";
        }
        Object[] info = layPhieu(maPhieuTra);
        if (info == null) {
            return "Không tìm thấy phiếu trả hàng.";
        }
        if (!DA_DUYET.equals((String) info[8])) {
            return "Chỉ hoàn tiền phiếu đã được duyệt.";
        }
        BigDecimal soTienThucTra = (BigDecimal) info[6];
        if (soTienThucTra == null) {
            return "Phiếu chưa có số tiền được duyệt.";
        }

        ArrayList<Object[]> dsChiTiet = getChiTietPhieuTra(maPhieuTra);

        boolean daBatDau = false;
        try {
            con.setAutoCommit(false);
            daBatDau = true;

            String sql = "UPDATE PhieuTraHang SET trangThai = ?, soTienThucTra = ?, thoiDiemHoanTat = SYSDATETIME() "
                    + "WHERE maPhieuTra = ? AND trangThai = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, DA_HOAN_TAT);
                ps.setBigDecimal(2, soTienThucTra);
                ps.setString(3, maPhieuTra);
                ps.setString(4, DA_DUYET);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    con.rollback();
                    return "Không cập nhật được phiếu (có thể đã được xử lý).";
                }
            }

            // Cộng tồn cho hàng Nguyên vẹn đủ điều kiện bán lại
            String sqlTon = "UPDATE SanPham SET soLuongTon = soLuongTon + ? WHERE maSP = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlTon)) {
                for (Object[] ct : dsChiTiet) {
                    String tinhTrang = (String) ct[2];
                    if (NGUYEN_VEN.equals(tinhTrang)) {
                        int soLuongTra = (int) ct[3];
                        ps.setInt(1, soLuongTra);
                        ps.setString(2, (String) ct[0]);
                        ps.executeUpdate();
                    }
                }
            }

            con.commit();
            return null;
        } catch (SQLException ex) {
            rollback(con, daBatDau);
            ex.printStackTrace();
            return "Không hoàn tiền được phiếu.";
        } finally {
            khoiPhucAutoCommit(con, daBatDau);
        }
    }

    // ============================================================
    // TIỆN ÍCH
    // ============================================================
    /** Lấy 1 phiếu dạng Object[] (như getAllPhieuTraHang) theo mã. */
    public Object[] layPhieu(String maPhieuTra) {
        String sql = "SELECT p.maPhieuTra, p.ngayLap, p.maHD, kh.hoTen AS tenKH, h.thueSuat, "
                + "p.tongTienDuKien, p.soTienDuocDuyet, p.soTienThucTra, p.trangThai "
                + "FROM PhieuTraHang p "
                + "JOIN HoaDon h ON p.maHD = h.maHD "
                + "LEFT JOIN KhachHang kh ON h.maKH = kh.maKH "
                + "WHERE p.maPhieuTra = ?";
        Connection con = ketNoi();
        if (con == null) {
            return null;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieuTra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                            rs.getString("maPhieuTra"),
                            rs.getString("ngayLap"),
                            rs.getString("maHD"),
                            rs.getString("tenKH"),
                            rs.getBigDecimal("thueSuat"),
                            rs.getBigDecimal("tongTienDuKien"),
                            rs.getBigDecimal("soTienDuocDuyet"),
                            rs.getBigDecimal("soTienThucTra"),
                            rs.getString("trangThai")
                    };
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void rollback(Connection con, boolean daBatDau) {
        if (!daBatDau) {
            return;
        }
        try {
            con.rollback();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void khoiPhucAutoCommit(Connection con, boolean daBatDau) {
        if (!daBatDau) {
            return;
        }
        try {
            con.setAutoCommit(true);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}