package dao;

import connectDB.ConnectDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO chuyên trách truy vấn dữ liệu tổng hợp cho Dashboard theo 3 vai trò:
 * Chủ cửa hàng, Thu ngân và Chăm sóc.
 *
 * Nguyên tắc:
 * - Chỉ thực hiện truy vấn SQL và trả về dữ liệu thô; logic tính %, định dạng và phân quyền nằm ở DashboardPanel.
 * - Không đóng Connection tĩnh dùng chung của ConnectDB (chỉ đóng PreparedStatement và ResultSet).
 */
public class Dashboard_DAO {

    public Dashboard_DAO() {
    }

    // =========================================================================
    // 1. NHÓM HÀM KPI TẦNG 1
    // =========================================================================

    /**
     * Tính doanh thu thuần (đã có VAT) = Tổng tiền bán - Tổng tiền hoàn trả đã hoàn tất (quy đổi có VAT).
     * Nếu truyền maNV != null, lọc theo nhân viên lập hóa đơn (phục vụ Thu ngân).
     */
    public BigDecimal getDoanhThuThuan(LocalDate tu, LocalDate den, String maNV) {
        if (!khoangNgayHopLe(tu, den)) {
            return BigDecimal.ZERO;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal tongBan = tinhTongBan(con, tu, den, maNV);
            BigDecimal tongTienHoan = tinhTongHoanTra(con, tu, den, maNV);
            return tongBan.subtract(tongTienHoan);
        } catch (SQLException e) {
            e.printStackTrace();
            return BigDecimal.ZERO;
        }
    }

    /** Tính tổng tiền hóa đơn bán hàng (đã gồm VAT) trong khoảng ngày. */
    private BigDecimal tinhTongBan(Connection con, LocalDate tu, LocalDate den, String maNV) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COALESCE(SUM(h.tongTien), 0) AS tong ")
           .append("FROM HoaDon h ")
           .append("WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? ");

        boolean locNV = coGiaTri(maNV);
        if (locNV) {
            sql.append("AND h.maNV = ? ");
        }

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            if (locNV) {
                ps.setString(3, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return giaTriKhongNull(rs.getBigDecimal("tong"));
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /** Tính tổng tiền thực hoàn trả (quy đổi có VAT từ hóa đơn gốc) của các phiếu "Đã hoàn tất". */
    private BigDecimal tinhTongHoanTra(Connection con, LocalDate tu, LocalDate den, String maNV) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COALESCE(SUM(COALESCE(p.soTienThucTra, 0) * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong ")
           .append("FROM PhieuTraHang p ")
           .append("LEFT JOIN HoaDon h ON p.maHD = h.maHD ")
           .append("WHERE p.trangThai = N'Đã hoàn tất' ")
           .append("AND p.thoiDiemHoanTat IS NOT NULL ")
           .append("AND CAST(p.thoiDiemHoanTat AS DATE) BETWEEN ? AND ? ");

        boolean locNV = coGiaTri(maNV);
        if (locNV) {
            sql.append("AND h.maNV = ? ");
        }

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            if (locNV) {
                ps.setString(3, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return giaTriKhongNull(rs.getBigDecimal("tong"));
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * Đếm số lượng lịch hẹn theo 4 trạng thái ("Đã đặt", "Đang thực hiện", "Hoàn thành", "Đã hủy").
     * Nếu truyền maNV != null thì chỉ đếm lịch hẹn của nhân viên đó.
     */
    public Map<String, Integer> getThongKeLichHenTheoTrangThai(LocalDate tu, LocalDate den, String maNV) {
        Map<String, Integer> ketQua = new LinkedHashMap<>();
        ketQua.put("Đã đặt", 0);
        ketQua.put("Đang thực hiện", 0);
        ketQua.put("Hoàn thành", 0);
        ketQua.put("Đã hủy", 0);

        if (!khoangNgayHopLe(tu, den)) {
            return ketQua;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return ketQua;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT lh.trangThai, COUNT(*) AS soLuong ")
           .append("FROM LichHen lh ")
           .append("WHERE CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? ");

        boolean locNV = coGiaTri(maNV);
        if (locNV) {
            sql.append("AND lh.maNV = ? ");
        }
        sql.append("GROUP BY lh.trangThai");

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            if (locNV) {
                ps.setString(3, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String trangThai = rs.getString("trangThai");
                    if (trangThai != null) {
                        ketQua.put(trangThai, rs.getInt("soLuong"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    /** Đếm số sản phẩm đang kinh doanh có tồn kho <= ngưỡng cảnh báo. */
    public int demSanPhamTonThap(int nguong) {
        Connection con = layKetNoi();
        if (con == null) {
            return 0;
        }
        String sql = "SELECT COUNT(*) AS tong FROM SanPham WHERE trangThai = 1 AND soLuongTon <= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nguong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("tong");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Thống kê số lượng và tổng tiền dự kiến (chưa VAT) của phiếu trả hàng.
     * - Chủ cửa hàng: truyền trangThai = "Chờ xác nhận", tu/den/nguoiLap = null để đếm toàn bộ phiếu chờ duyệt.
     * - Thu ngân: truyền trangThai = null, tu/den + nguoiLap = maNV để đếm phiếu thu ngân đã lập trong kỳ.
     * @return Object[]{int soPhieu, BigDecimal tongTienDuKien}
     */
    public Object[] getTongQuanPhieuTra(String trangThai, LocalDate tu, LocalDate den, String nguoiLap) {
        Object[] kq = new Object[]{0, BigDecimal.ZERO};
        Connection con = layKetNoi();
        if (con == null) {
            return kq;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) AS soPhieu, COALESCE(SUM(p.tongTienDuKien), 0) AS tongTien ")
           .append("FROM PhieuTraHang p WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        if (coGiaTri(trangThai)) {
            sql.append("AND p.trangThai = ? ");
            params.add(trangThai.trim());
        }
        if (khoangNgayHopLe(tu, den)) {
            sql.append("AND CAST(p.ngayLap AS DATE) BETWEEN ? AND ? ");
            params.add(Date.valueOf(tu));
            params.add(Date.valueOf(den));
        }
        if (coGiaTri(nguoiLap)) {
            sql.append("AND p.nguoiLap = ? ");
            params.add(nguoiLap.trim());
        }

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ganThamSo(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kq[0] = rs.getInt("soPhieu");
                    kq[1] = giaTriKhongNull(rs.getBigDecimal("tongTien"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return kq;
    }

    /**
     * Đếm hóa đơn thu ngân đã lập trong kỳ, tách theo Tiền mặt và Chuyển khoản (PayOS).
     * @return int[]{tongHD, soTienMat, soChuyenKhoan}
     */
    public int[] getThongKeHoaDonThuNgan(LocalDate tu, LocalDate den, String maNV) {
        int[] kq = new int[]{0, 0, 0};
        if (!khoangNgayHopLe(tu, den) || !coGiaTri(maNV)) {
            return kq;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return kq;
        }

        String sql = "SELECT COUNT(*) AS tongHD, "
                   + "COALESCE(SUM(CASE WHEN phuongThucTT = N'Tiền mặt' THEN 1 ELSE 0 END), 0) AS tienMat, "
                   + "COALESCE(SUM(CASE WHEN phuongThucTT = N'Chuyển khoản' THEN 1 ELSE 0 END), 0) AS chuyenKhoan "
                   + "FROM HoaDon WHERE CAST(ngayLap AS DATE) BETWEEN ? AND ? AND maNV = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            ps.setString(3, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kq[0] = rs.getInt("tongHD");
                    kq[1] = rs.getInt("tienMat");
                    kq[2] = rs.getInt("chuyenKhoan");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return kq;
    }

    /**
     * Đếm số lịch hẹn đã Hoàn thành nhưng còn dịch vụ chưa thanh toán và tổng tiền dự kiến thu (chưa VAT).
     * @return Object[]{int soLichHen, BigDecimal tongTienChoThu}
     */
    public Object[] getDichVuChoThanhToan() {
        Object[] kq = new Object[]{0, BigDecimal.ZERO};
        Connection con = layKetNoi();
        if (con == null) {
            return kq;
        }

        String sql = "SELECT COUNT(DISTINCT lh.maLichHen) AS soLich, COALESCE(SUM(dv.giaDichVu), 0) AS tongTien "
                   + "FROM LichHen lh "
                   + "JOIN ChiTietLichHen ct ON lh.maLichHen = ct.maLichHen "
                   + "JOIN DichVu dv ON ct.maDV = dv.maDV "
                   + "WHERE lh.trangThai = N'Hoàn thành' AND ct.trangThaiThanhToan = 0";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                kq[0] = rs.getInt("soLich");
                kq[1] = giaTriKhongNull(rs.getBigDecimal("tongTien"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return kq;
    }

    /**
     * Lấy lịch hẹn "Đã đặt" gần nhất sắp diễn ra của nhân viên chăm sóc.
     * @return Object[]{String gioHen, String tenThuCung, String tenKH} hoặc null nếu không có
     */
    public Object[] getLichSapToiGanNhat(String maNV) {
        if (!coGiaTri(maNV)) {
            return null;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return null;
        }

        String sql = "SELECT TOP 1 CONVERT(VARCHAR(5), lh.ngayGioHen, 108) AS gio, "
                   + "CONVERT(VARCHAR(5), lh.ngayGioHen, 103) AS ngay, tc.tenThuCung, kh.hoTen "
                   + "FROM LichHen lh "
                   + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                   + "JOIN KhachHang kh ON lh.maKH = kh.maKH "
                   + "WHERE lh.trangThai = N'Đã đặt' AND lh.ngayGioHen >= GETDATE() AND lh.maNV = ? "
                   + "ORDER BY lh.ngayGioHen ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String thoiGian = rs.getString("gio") + " (" + rs.getString("ngay") + ")";
                    return new Object[]{thoiGian, rs.getString("tenThuCung"), rs.getString("hoTen")};
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Đếm số lịch hẹn đã Hoàn thành của nhân viên chăm sóc nhưng chưa có bản ghi LichSuChamSoc. */
    public int demHoSoChuaGhiChamSoc(String maNV) {
        if (!coGiaTri(maNV)) {
            return 0;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return 0;
        }

        String sql = "SELECT COUNT(*) AS tong "
                   + "FROM LichHen lh "
                   + "LEFT JOIN LichSuChamSoc ls ON lh.maLichHen = ls.maLichHen "
                   + "WHERE lh.trangThai = N'Hoàn thành' AND ls.maLS IS NULL AND lh.maNV = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("tong");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // =========================================================================
    // 2. NHÓM HÀM BIỂU ĐỒ & CƠ CẤU TẦNG 2
    // =========================================================================

    /**
     * Lấy doanh thu tách theo Sản phẩm (đã trừ trả hàng hoàn tất) và Dịch vụ theo từng ngày.
     * @return Map theo ngày (LocalDate) -> BigDecimal[]{tienSanPham, tienDichVu} (đã gồm VAT)
     */
    public Map<LocalDate, BigDecimal[]> getBieuDoDoanhThuTheoNgay(LocalDate tu, LocalDate den, String maNV) {
        Map<LocalDate, BigDecimal[]> map = new LinkedHashMap<>();
        if (!khoangNgayHopLe(tu, den)) {
            return map;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return map;
        }

        // Khởi tạo đủ các ngày trong khoảng để biểu đồ không bị thiếu cột
        for (LocalDate d = tu; !d.isAfter(den); d = d.plusDays(1)) {
            map.put(d, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
        }

        boolean locNV = coGiaTri(maNV);

        // 1. Cộng doanh thu Sản phẩm theo ngày lập hóa đơn
        String sqlSP = "SELECT CAST(h.ngayLap AS DATE) AS ngay, "
                     + "COALESCE(SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                     + "FROM ChiTietHoaDon_SanPham ct "
                     + "JOIN HoaDon h ON ct.maHD = h.maHD "
                     + "WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? "
                     + (locNV ? "AND h.maNV = ? " : "")
                     + "GROUP BY CAST(h.ngayLap AS DATE)";
        capNhatBieuDoNgay(con, sqlSP, tu, den, maNV, map, 0, true);

        // 2. Trừ hoàn trả sản phẩm đã hoàn tất theo ngày hoàn tất
        String sqlTra = "SELECT CAST(p.thoiDiemHoanTat AS DATE) AS ngay, "
                      + "COALESCE(SUM(COALESCE(p.soTienThucTra, 0) * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                      + "FROM PhieuTraHang p "
                      + "LEFT JOIN HoaDon h ON p.maHD = h.maHD "
                      + "WHERE p.trangThai = N'Đã hoàn tất' AND p.thoiDiemHoanTat IS NOT NULL "
                      + "AND CAST(p.thoiDiemHoanTat AS DATE) BETWEEN ? AND ? "
                      + (locNV ? "AND h.maNV = ? " : "")
                      + "GROUP BY CAST(p.thoiDiemHoanTat AS DATE)";
        capNhatBieuDoNgay(con, sqlTra, tu, den, maNV, map, 0, false);

        // 3. Cộng doanh thu Dịch vụ theo ngày lập hóa đơn
        String sqlDV = "SELECT CAST(h.ngayLap AS DATE) AS ngay, "
                     + "COALESCE(SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                     + "FROM ChiTietHoaDon_DichVu ct "
                     + "JOIN HoaDon h ON ct.maHD = h.maHD "
                     + "WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? "
                     + (locNV ? "AND h.maNV = ? " : "")
                     + "GROUP BY CAST(h.ngayLap AS DATE)";
        capNhatBieuDoNgay(con, sqlDV, tu, den, maNV, map, 1, true);

        return map;
    }

    /**
     * Lấy doanh thu tách Sản phẩm / Dịch vụ theo từng giờ (0..23) trong 1 ngày (chế độ "Hôm nay").
     * @return Map giờ (0..23) -> BigDecimal[]{tienSanPham, tienDichVu}
     */
    public Map<Integer, BigDecimal[]> getBieuDoDoanhThuTheoGio(LocalDate ngay, String maNV) {
        Map<Integer, BigDecimal[]> map = new LinkedHashMap<>();
        if (ngay == null) {
            return map;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return map;
        }

        boolean locNV = coGiaTri(maNV);

        String sqlSP = "SELECT DATEPART(HOUR, h.ngayLap) AS gio, "
                     + "COALESCE(SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                     + "FROM ChiTietHoaDon_SanPham ct "
                     + "JOIN HoaDon h ON ct.maHD = h.maHD "
                     + "WHERE CAST(h.ngayLap AS DATE) = ? "
                     + (locNV ? "AND h.maNV = ? " : "")
                     + "GROUP BY DATEPART(HOUR, h.ngayLap)";
        capNhatBieuDoGio(con, sqlSP, ngay, maNV, map, 0, true);

        String sqlTra = "SELECT DATEPART(HOUR, p.thoiDiemHoanTat) AS gio, "
                      + "COALESCE(SUM(COALESCE(p.soTienThucTra, 0) * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                      + "FROM PhieuTraHang p "
                      + "LEFT JOIN HoaDon h ON p.maHD = h.maHD "
                      + "WHERE p.trangThai = N'Đã hoàn tất' AND p.thoiDiemHoanTat IS NOT NULL "
                      + "AND CAST(p.thoiDiemHoanTat AS DATE) = ? "
                      + (locNV ? "AND h.maNV = ? " : "")
                      + "GROUP BY DATEPART(HOUR, p.thoiDiemHoanTat)";
        capNhatBieuDoGio(con, sqlTra, ngay, maNV, map, 0, false);

        String sqlDV = "SELECT DATEPART(HOUR, h.ngayLap) AS gio, "
                     + "COALESCE(SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                     + "FROM ChiTietHoaDon_DichVu ct "
                     + "JOIN HoaDon h ON ct.maHD = h.maHD "
                     + "WHERE CAST(h.ngayLap AS DATE) = ? "
                     + (locNV ? "AND h.maNV = ? " : "")
                     + "GROUP BY DATEPART(HOUR, h.ngayLap)";
        capNhatBieuDoGio(con, sqlDV, ngay, maNV, map, 1, true);

        return map;
    }

    /**
     * Đếm số ca chăm sóc (không tính lịch đã hủy) theo từng ngày cho nhân viên chăm sóc.
     */
    public Map<LocalDate, Integer> getBieuDoSoCaChamSocTheoNgay(LocalDate tu, LocalDate den, String maNV) {
        Map<LocalDate, Integer> map = new LinkedHashMap<>();
        if (!khoangNgayHopLe(tu, den) || !coGiaTri(maNV)) {
            return map;
        }
        for (LocalDate d = tu; !d.isAfter(den); d = d.plusDays(1)) {
            map.put(d, 0);
        }
        Connection con = layKetNoi();
        if (con == null) {
            return map;
        }

        String sql = "SELECT CAST(ngayGioHen AS DATE) AS ngay, COUNT(*) AS soCa "
                   + "FROM LichHen "
                   + "WHERE trangThai <> N'Đã hủy' AND CAST(ngayGioHen AS DATE) BETWEEN ? AND ? AND maNV = ? "
                   + "GROUP BY CAST(ngayGioHen AS DATE)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            ps.setString(3, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("ngay");
                    if (d != null) {
                        map.put(d.toLocalDate(), rs.getInt("soCa"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Tính tổng doanh thu (có VAT) tách theo Sản phẩm và Dịch vụ trong khoảng ngày.
     * @return BigDecimal[]{tongSanPham, tongDichVu}
     */
    public BigDecimal[] getTyTrongDoanhThuSPvaDV(LocalDate tu, LocalDate den) {
        BigDecimal[] kq = new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO};
        Map<LocalDate, BigDecimal[]> theoNgay = getBieuDoDoanhThuTheoNgay(tu, den, null);
        for (BigDecimal[] v : theoNgay.values()) {
            kq[0] = kq[0].add(v[0]);
            kq[1] = kq[1].add(v[1]);
        }
        if (kq[0].compareTo(BigDecimal.ZERO) < 0) {
            kq[0] = BigDecimal.ZERO;
        }
        return kq;
    }

    /**
     * Lấy Top sản phẩm & dịch vụ mang lại doanh thu cao nhất trong kỳ (đã gồm VAT).
     * @return List Object[]{String ten, String loai("Sản phẩm"|"Dịch vụ"), int soLuong, BigDecimal doanhThu}
     */
    public List<Object[]> getTopMatHangNoiBat(LocalDate tu, LocalDate den, int top) {
        List<Object[]> list = new ArrayList<>();
        if (!khoangNgayHopLe(tu, den) || top <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) ten, loai, soLuong, doanhThu FROM ( "
                   + "  SELECT sp.tenSP AS ten, N'Sản phẩm' AS loai, "
                   + "         SUM(ct.soLuong) AS soLuong, "
                   + "         SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))) AS doanhThu "
                   + "  FROM ChiTietHoaDon_SanPham ct "
                   + "  JOIN HoaDon h ON ct.maHD = h.maHD "
                   + "  JOIN SanPham sp ON ct.maSP = sp.maSP "
                   + "  WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? "
                   + "  GROUP BY sp.maSP, sp.tenSP "
                   + "  UNION ALL "
                   + "  SELECT dv.tenDV AS ten, N'Dịch vụ' AS loai, "
                   + "         COUNT(*) AS soLuong, "
                   + "         SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))) AS doanhThu "
                   + "  FROM ChiTietHoaDon_DichVu ct "
                   + "  JOIN HoaDon h ON ct.maHD = h.maHD "
                   + "  JOIN DichVu dv ON ct.maDV = dv.maDV "
                   + "  WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? "
                   + "  GROUP BY dv.maDV, dv.tenDV "
                   + ") t ORDER BY doanhThu DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, top);
            ps.setDate(2, Date.valueOf(tu));
            ps.setDate(3, Date.valueOf(den));
            ps.setDate(4, Date.valueOf(tu));
            ps.setDate(5, Date.valueOf(den));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("ten"),
                        rs.getString("loai"),
                        rs.getInt("soLuong"),
                        giaTriKhongNull(rs.getBigDecimal("doanhThu"))
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách hóa đơn gần nhất (lọc theo maNV nếu là Thu ngân, hoặc toàn cửa hàng nếu maNV == null).
     * @return List Object[]{String maHD, String gioNgay, String tenKH, String phuongThucTT, BigDecimal tongTien}
     */
    public List<Object[]> getHoaDonGanNhat(String maNV, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        boolean locNV = coGiaTri(maNV);
        String sql = "SELECT TOP (?) h.maHD, "
                   + "CONVERT(VARCHAR(5), h.ngayLap, 108) + ' ' + CONVERT(VARCHAR(5), h.ngayLap, 103) AS thoiGian, "
                   + "COALESCE(kh.hoTen, N'Khách lẻ') AS tenKH, h.phuongThucTT, h.tongTien "
                   + "FROM HoaDon h "
                   + "LEFT JOIN KhachHang kh ON h.maKH = kh.maKH "
                   + (locNV ? "WHERE h.maNV = ? " : "")
                   + "ORDER BY h.ngayLap DESC, h.maHD DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            if (locNV) {
                ps.setString(2, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("maHD"),
                        rs.getString("thoiGian"),
                        rs.getString("tenKH"),
                        rs.getString("phuongThucTT"),
                        giaTriKhongNull(rs.getBigDecimal("tongTien"))
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Đếm tỷ lệ loại thú cưng ("Chó" vs "Mèo") mà nhân viên chăm sóc phục vụ trong kỳ.
     * @return int[]{soCho, soMeo}
     */
    public int[] getTyLeChoMeo(LocalDate tu, LocalDate den, String maNV) {
        int[] kq = new int[]{0, 0};
        if (!khoangNgayHopLe(tu, den) || !coGiaTri(maNV)) {
            return kq;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return kq;
        }

        String sql = "SELECT "
                   + "COALESCE(SUM(CASE WHEN tc.loai LIKE N'%Chó%' THEN 1 ELSE 0 END), 0) AS soCho, "
                   + "COALESCE(SUM(CASE WHEN tc.loai LIKE N'%Mèo%' THEN 1 ELSE 0 END), 0) AS soMeo "
                   + "FROM LichHen lh "
                   + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                   + "WHERE lh.trangThai <> N'Đã hủy' AND CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? AND lh.maNV = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            ps.setString(3, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kq[0] = rs.getInt("soCho");
                    kq[1] = rs.getInt("soMeo");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return kq;
    }

    /**
     * Lấy Top dịch vụ được nhân viên chăm sóc thực hiện nhiều nhất (không trả về đơn giá/doanh thu).
     * @return List Object[]{String tenDV, int thoiGianPhut, int soLuot}
     */
    public List<Object[]> getTopDichVuChamSoc(LocalDate tu, LocalDate den, String maNV, int top) {
        List<Object[]> list = new ArrayList<>();
        if (!khoangNgayHopLe(tu, den) || !coGiaTri(maNV) || top <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) dv.tenDV, dv.thoiGianThucHien, COUNT(*) AS soLuot "
                   + "FROM ChiTietLichHen ct "
                   + "JOIN LichHen lh ON ct.maLichHen = lh.maLichHen "
                   + "JOIN DichVu dv ON ct.maDV = dv.maDV "
                   + "WHERE lh.trangThai <> N'Đã hủy' "
                   + "AND CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? AND lh.maNV = ? "
                   + "GROUP BY dv.maDV, dv.tenDV, dv.thoiGianThucHien "
                   + "ORDER BY soLuot DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, top);
            ps.setDate(2, Date.valueOf(tu));
            ps.setDate(3, Date.valueOf(den));
            ps.setString(4, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("tenDV"),
                        rs.getInt("thoiGianThucHien"),
                        rs.getInt("soLuot")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // 3. NHÓM HÀM BẢNG TÁC NGHIỆP & CẦN XỬ LÝ NGAY TẦNG 3
    // =========================================================================

    /**
     * Lấy danh sách lịch hẹn hiển thị ở bảng trái tầng 3 cho Chủ cửa hàng và Chăm sóc.
     * @return List Object[]{String gioNgay, String khachVaThuCung, String dsDichVu, String nhanVien, String ghiChu, String trangThai}
     */
    public List<Object[]> getLichHenBangChinh(LocalDate tu, LocalDate den, String maNV, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (!khoangNgayHopLe(tu, den) || limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        boolean locNV = coGiaTri(maNV);
        String sql = "SELECT TOP (?) "
                   + "CONVERT(VARCHAR(5), lh.ngayGioHen, 108) + ' (' + CONVERT(VARCHAR(5), lh.ngayGioHen, 103) + ')' AS thoiGian, "
                   + "kh.hoTen + N' • ' + tc.tenThuCung + N' (' + tc.loai + N')' AS khachThuCung, "
                   + "COALESCE(STUFF((SELECT N', ' + dv.tenDV FROM ChiTietLichHen ct JOIN DichVu dv ON ct.maDV = dv.maDV WHERE ct.maLichHen = lh.maLichHen FOR XML PATH(''), TYPE).value('.', 'NVARCHAR(MAX)'), 1, 2, N''), N'--') AS dsDV, "
                   + "nv.hoTen AS tenNV, "
                   + "COALESCE(STUFF((SELECT N'; ' + ct.ghiChuRieng FROM ChiTietLichHen ct WHERE ct.maLichHen = lh.maLichHen AND ct.ghiChuRieng IS NOT NULL AND LTRIM(RTRIM(ct.ghiChuRieng)) <> N'' FOR XML PATH(''), TYPE).value('.', 'NVARCHAR(MAX)'), 1, 2, N''), N'Không có ghi chú') AS ghiChu, "
                   + "lh.trangThai "
                   + "FROM LichHen lh "
                   + "JOIN KhachHang kh ON lh.maKH = kh.maKH "
                   + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                   + "JOIN NhanVien nv ON lh.maNV = nv.maNV "
                   + "WHERE CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? "
                   + (locNV ? "AND lh.maNV = ? " : "")
                   + "ORDER BY lh.ngayGioHen DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setDate(2, Date.valueOf(tu));
            ps.setDate(3, Date.valueOf(den));
            if (locNV) {
                ps.setString(4, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("thoiGian"),
                        rs.getString("khachThuCung"),
                        rs.getString("dsDV"),
                        rs.getString("tenNV"),
                        rs.getString("ghiChu"),
                        rs.getString("trangThai")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách lịch hẹn đã Hoàn thành (ưu tiên chưa thanh toán lên trước) cho bảng trái của Thu ngân.
     * @return List Object[]{String maLH, String khachThuCung, String dsDichVu, BigDecimal tongTien, String trangThaiTT}
     */
    public List<Object[]> getLichHenChoThuTienChiTiet(int limit) {
        List<Object[]> list = new ArrayList<>();
        if (limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) lh.maLichHen, "
                   + "kh.hoTen + N' • ' + tc.tenThuCung AS khachThuCung, "
                   + "COALESCE(STUFF((SELECT N', ' + dv2.tenDV FROM ChiTietLichHen ct2 JOIN DichVu dv2 ON ct2.maDV = dv2.maDV WHERE ct2.maLichHen = lh.maLichHen FOR XML PATH(''), TYPE).value('.', 'NVARCHAR(MAX)'), 1, 2, N''), N'--') AS dsDV, "
                   + "SUM(dv.giaDichVu) AS tongTien, "
                   + "MIN(CAST(ct.trangThaiThanhToan AS INT)) AS minTT "
                   + "FROM LichHen lh "
                   + "JOIN KhachHang kh ON lh.maKH = kh.maKH "
                   + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                   + "JOIN ChiTietLichHen ct ON lh.maLichHen = ct.maLichHen "
                   + "JOIN DichVu dv ON ct.maDV = dv.maDV "
                   + "WHERE lh.trangThai = N'Hoàn thành' "
                   + "GROUP BY lh.maLichHen, kh.hoTen, tc.tenThuCung, lh.thoiDiemHoanThanh "
                   + "ORDER BY MIN(CAST(ct.trangThaiThanhToan AS INT)) ASC, lh.thoiDiemHoanThanh DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    boolean daTT = rs.getInt("minTT") == 1;
                    list.add(new Object[]{
                        rs.getString("maLichHen"),
                        rs.getString("khachThuCung"),
                        rs.getString("dsDV"),
                        giaTriKhongNull(rs.getBigDecimal("tongTien")),
                        daTT ? "Đã thanh toán" : "Chưa thanh toán"
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách sản phẩm tồn kho <= ngưỡng cảnh báo (tab "Sắp hết hàng" của Chủ cửa hàng).
     * @return List Object[]{String maSP, String tenSP, String tenLoaiSP, int soLuongTon}
     */
    public List<Object[]> getDanhSachSanPhamTonThap(int nguong, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) sp.maSP, sp.tenSP, lsp.tenLoaiSP, sp.soLuongTon "
                   + "FROM SanPham sp "
                   + "JOIN LoaiSanPham lsp ON sp.maLoaiSP = lsp.maLoaiSP "
                   + "WHERE sp.trangThai = 1 AND sp.soLuongTon <= ? "
                   + "ORDER BY sp.soLuongTon ASC, sp.maSP ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, nguong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("maSP"),
                        rs.getString("tenSP"),
                        rs.getString("tenLoaiSP"),
                        rs.getInt("soLuongTon")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách phiếu trả hàng cần xử lý (tab "Trả hàng chờ duyệt" / "Phiếu trả của quầy").
     * @return List Object[]{String maPhieuTra, String maHD, String tenKH, BigDecimal tongTienDuKien, String trangThai}
     */
    public List<Object[]> getDanhSachPhieuTraCanXuLy(boolean chiChoXacNhan, String nguoiLap, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT TOP (?) p.maPhieuTra, p.maHD, COALESCE(kh.hoTen, N'Khách lẻ') AS tenKH, ")
           .append("p.tongTienDuKien, p.trangThai ")
           .append("FROM PhieuTraHang p ")
           .append("JOIN HoaDon h ON p.maHD = h.maHD ")
           .append("LEFT JOIN KhachHang kh ON h.maKH = kh.maKH ")
           .append("WHERE ");

        if (chiChoXacNhan) {
            sql.append("p.trangThai = N'Chờ xác nhận' ");
        } else {
            sql.append("p.trangThai IN (N'Chờ xác nhận', N'Đã duyệt') ");
        }

        boolean locNV = coGiaTri(nguoiLap);
        if (locNV) {
            sql.append("AND p.nguoiLap = ? ");
        }
        sql.append("ORDER BY p.ngayLap DESC");

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setInt(1, limit);
            if (locNV) {
                ps.setString(2, nguoiLap.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("maPhieuTra"),
                        rs.getString("maHD"),
                        rs.getString("tenKH"),
                        giaTriKhongNull(rs.getBigDecimal("tongTienDuKien")),
                        rs.getString("trangThai")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách lịch hẹn đã Hoàn thành nhưng chưa ghi LichSuChamSoc (tab "Chưa ghi hồ sơ" của Chăm sóc).
     * @return List Object[]{String maLH, String thoiGian, String tenThuCung, String tenKH}
     */
    public List<Object[]> getDanhSachLichHenChuaGhiHoSo(String maNV, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (!coGiaTri(maNV) || limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) lh.maLichHen, "
                   + "CONVERT(VARCHAR(5), lh.ngayGioHen, 108) + ' ' + CONVERT(VARCHAR(5), lh.ngayGioHen, 103) AS thoiGian, "
                   + "tc.tenThuCung, kh.hoTen "
                   + "FROM LichHen lh "
                   + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                   + "JOIN KhachHang kh ON lh.maKH = kh.maKH "
                   + "LEFT JOIN LichSuChamSoc ls ON lh.maLichHen = ls.maLichHen "
                   + "WHERE lh.trangThai = N'Hoàn thành' AND ls.maLS IS NULL AND lh.maNV = ? "
                   + "ORDER BY lh.ngayGioHen DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setString(2, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("maLichHen"),
                        rs.getString("thoiGian"),
                        rs.getString("tenThuCung"),
                        rs.getString("hoTen")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách lịch hẹn trạng thái "Đã đặt" sắp diễn ra của nhân viên chăm sóc (tab "Lịch sắp tới").
     * @return List Object[]{String maLH, String thoiGian, String tenThuCung, String tenKH}
     */
    public List<Object[]> getDanhSachLichSapToi(String maNV, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (!coGiaTri(maNV) || limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) lh.maLichHen, "
                   + "CONVERT(VARCHAR(5), lh.ngayGioHen, 108) + ' ' + CONVERT(VARCHAR(5), lh.ngayGioHen, 103) AS thoiGian, "
                   + "tc.tenThuCung, kh.hoTen "
                   + "FROM LichHen lh "
                   + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                   + "JOIN KhachHang kh ON lh.maKH = kh.maKH "
                   + "WHERE lh.trangThai = N'Đã đặt' AND lh.ngayGioHen >= GETDATE() AND lh.maNV = ? "
                   + "ORDER BY lh.ngayGioHen ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setString(2, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("maLichHen"),
                        rs.getString("thoiGian"),
                        rs.getString("tenThuCung"),
                        rs.getString("hoTen")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // 4. HÀM TIỆN ÍCH NỘI BỘ
    // =========================================================================

    private Connection layKetNoi() {
        ConnectDB.getInstance();
        return ConnectDB.getConnection();
    }

    private boolean khoangNgayHopLe(LocalDate tu, LocalDate den) {
        return tu != null && den != null && !tu.isAfter(den);
    }

    private boolean coGiaTri(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private BigDecimal giaTriKhongNull(BigDecimal val) {
        return val != null ? val : BigDecimal.ZERO;
    }

    private void ganThamSo(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private void capNhatBieuDoNgay(Connection con, String sql, LocalDate tu, LocalDate den, String maNV,
                                    Map<LocalDate, BigDecimal[]> map, int index, boolean cong) {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            if (coGiaTri(maNV)) {
                ps.setString(3, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("ngay");
                    if (d != null) {
                        LocalDate ld = d.toLocalDate();
                        BigDecimal[] arr = map.get(ld);
                        if (arr != null) {
                            BigDecimal val = giaTriKhongNull(rs.getBigDecimal("tong"));
                            arr[index] = cong ? arr[index].add(val) : arr[index].subtract(val);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void capNhatBieuDoGio(Connection con, String sql, LocalDate ngay, String maNV,
                                   Map<Integer, BigDecimal[]> map, int index, boolean cong) {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(ngay));
            if (coGiaTri(maNV)) {
                ps.setString(2, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int gio = rs.getInt("gio");
                    BigDecimal[] arr = map.computeIfAbsent(gio, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
                    BigDecimal val = giaTriKhongNull(rs.getBigDecimal("tong"));
                    arr[index] = cong ? arr[index].add(val) : arr[index].subtract(val);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
