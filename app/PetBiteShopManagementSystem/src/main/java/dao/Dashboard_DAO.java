package dao;

import connectDB.ConnectDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO chuyên trách truy vấn dữ liệu tổng hợp cho màn hình Dashboard.
 *
 * Quy tắc kiến trúc 2 lớp:
 * - DAO chỉ chạy truy vấn SQL và trả về dữ liệu thô (BigDecimal, Map, List<Object[]>).
 * - Logic tính %, định dạng tiền tệ và phân quyền hiển thị xử lý tại DashboardPanel.
 * - Không đóng Connection dùng chung của ConnectDB; chỉ đóng PreparedStatement và ResultSet.
 */
public class Dashboard_DAO {

    private static final DateTimeFormatter FMT_GIO = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FMT_NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public Dashboard_DAO() {
    }

    // =========================================================================
    // NHÓM 1: KPI TÀI CHÍNH, HÓA ĐƠN & PHIẾU TRẢ HÀNG
    // =========================================================================

    /**
     * Tính doanh thu thuần (đã có VAT) = Tổng bán từ HoaDon - Tổng thực hoàn quy đổi có VAT từ PhieuTraHang.
     *
     * @param tu   ngày bắt đầu
     * @param den  ngày kết thúc
     * @param maNV mã nhân viên nếu lọc theo thu ngân; null nếu tính toàn cửa hàng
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
            BigDecimal tongHoan = tinhTongHoanTra(con, tu, den, maNV);
            return tongBan.subtract(tongHoan);
        } catch (SQLException e) {
            e.printStackTrace();
            return BigDecimal.ZERO;
        }
    }

    /** Hỗ trợ getDoanhThuThuan: tính tổng HoaDon.tongTien trong khoảng ngày (tùy chọn lọc maNV). */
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
                    BigDecimal kq = rs.getBigDecimal("tong");
                    return kq != null ? kq : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /** Hỗ trợ getDoanhThuThuan: tính tổng tiền hoàn đã hoàn tất (quy đổi có VAT theo HoaDon gốc). */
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
                    BigDecimal kq = rs.getBigDecimal("tong");
                    return kq != null ? kq : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * Thống kê hóa đơn cho Thu ngân: tổng số HĐ, số HĐ tiền mặt, số HĐ chuyển khoản, tổng tiền.
     *
     * @return Object[]{tongHD (int), soTienMat (int), soChuyenKhoan (int), tongTien (BigDecimal)}
     */
    public Object[] getThongKeHoaDonThuNgan(LocalDate tu, LocalDate den, String maNV) {
        Object[] macDinh = new Object[]{0, 0, 0, BigDecimal.ZERO};
        if (!khoangNgayHopLe(tu, den)) {
            return macDinh;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return macDinh;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) AS tongHD, ")
           .append("COALESCE(SUM(CASE WHEN h.phuongThucTT = N'Tiền mặt' THEN 1 ELSE 0 END), 0) AS soTienMat, ")
           .append("COALESCE(SUM(CASE WHEN h.phuongThucTT = N'Chuyển khoản' THEN 1 ELSE 0 END), 0) AS soCK, ")
           .append("COALESCE(SUM(h.tongTien), 0) AS tongTien ")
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
                    BigDecimal tongTien = rs.getBigDecimal("tongTien");
                    return new Object[]{
                            rs.getInt("tongHD"),
                            rs.getInt("soTienMat"),
                            rs.getInt("soCK"),
                            tongTien != null ? tongTien : BigDecimal.ZERO
                    };
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return macDinh;
    }

    /**
     * Đếm số phiếu trả hàng và tổng tiền dự kiến hoàn (quy đổi VAT 10% mặc định hoặc từ HoaDon).
     *
     * @param trangThai null nếu lấy tất cả; hoặc "Chờ xác nhận", "Đã duyệt", ...
     * @param tu        null nếu không lọc từ ngày
     * @param den       null nếu không lọc đến ngày
     * @param nguoiLap  null nếu lấy toàn cửa hàng; truyền maNV nếu lọc theo thu ngân lập
     * @return Object[]{soPhieu (int), tongTienDuKien (BigDecimal)}
     */
    public Object[] getTongQuanPhieuTra(String trangThai, LocalDate tu, LocalDate den, String nguoiLap) {
        Object[] macDinh = new Object[]{0, BigDecimal.ZERO};
        Connection con = layKetNoi();
        if (con == null) {
            return macDinh;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) AS soPhieu, ")
           .append("COALESCE(SUM(p.tongTienDuKien * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tongTien ")
           .append("FROM PhieuTraHang p ")
           .append("LEFT JOIN HoaDon h ON p.maHD = h.maHD ")
           .append("WHERE 1 = 1 ");

        List<Object> params = new ArrayList<>();
        if (coGiaTri(trangThai)) {
            sql.append("AND p.trangThai = ? ");
            params.add(trangThai.trim());
        }
        if (tu != null && den != null && !tu.isAfter(den)) {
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
                    BigDecimal tong = rs.getBigDecimal("tongTien");
                    return new Object[]{rs.getInt("soPhieu"), tong != null ? tong : BigDecimal.ZERO};
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return macDinh;
    }

    /**
     * Đếm số lịch hẹn đã hoàn thành nhưng còn dịch vụ chưa thanh toán (dành cho Thu ngân).
     *
     * @return Object[]{soLichHen (int), tongTienChoThu (BigDecimal)}
     */
    public Object[] getDichVuChoThanhToan() {
        Object[] macDinh = new Object[]{0, BigDecimal.ZERO};
        Connection con = layKetNoi();
        if (con == null) {
            return macDinh;
        }

        String sql = "SELECT COUNT(DISTINCT lh.maLichHen) AS soLH, "
                + "COALESCE(SUM(dv.giaDichVu), 0) AS tongTien "
                + "FROM LichHen lh "
                + "JOIN ChiTietLichHen ct ON lh.maLichHen = ct.maLichHen "
                + "JOIN DichVu dv ON ct.maDV = dv.maDV "
                + "WHERE lh.trangThai = N'Hoàn thành' AND ct.trangThaiThanhToan = 0";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                BigDecimal tong = rs.getBigDecimal("tongTien");
                return new Object[]{rs.getInt("soLH"), tong != null ? tong : BigDecimal.ZERO};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return macDinh;
    }

    // =========================================================================
    // NHÓM 2: KPI LỊCH HẸN, CHĂM SÓC & TỒN KHO
    // =========================================================================

    /**
     * Đếm số lượng lịch hẹn theo 4 trạng thái chuẩn trong khoảng ngày.
     *
     * @return Map luôn có đủ 4 key: "Đã đặt", "Đang thực hiện", "Hoàn thành", "Đã hủy"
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
        String sql = "SELECT COUNT(*) AS sl FROM SanPham WHERE trangThai = 1 AND soLuongTon <= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nguong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("sl");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lấy lịch hẹn "Đã đặt" gần nhất sắp tới cho nhân viên chăm sóc.
     *
     * @return String[]{thoiGian ("dd/MM HH:mm"), tenThuCung, tenKH} hoặc null nếu không có
     */
    public String[] getLichSapToiGanNhat(String maNV) {
        if (!coGiaTri(maNV)) {
            return null;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return null;
        }

        String sql = "SELECT TOP 1 lh.ngayGioHen, tc.tenThuCung, kh.hoTen AS tenKH "
                + "FROM LichHen lh "
                + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                + "JOIN KhachHang kh ON lh.maKH = kh.maKH "
                + "WHERE lh.trangThai = N'Đã đặt' "
                + "AND lh.ngayGioHen >= GETDATE() "
                + "AND lh.maNV = ? "
                + "ORDER BY lh.ngayGioHen ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("ngayGioHen");
                    String gio = ts != null ? ts.toLocalDateTime().format(FMT_NGAY_GIO) : "--:--";
                    return new String[]{gio, rs.getString("tenThuCung"), rs.getString("tenKH")};
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Đếm số lịch hẹn đã Hoàn thành nhưng chưa có bản ghi tương ứng trong LichSuChamSoc. */
    public int demHoSoChuaGhiChamSoc(String maNV) {
        if (!coGiaTri(maNV)) {
            return 0;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return 0;
        }

        String sql = "SELECT COUNT(*) AS sl "
                + "FROM LichHen lh "
                + "LEFT JOIN LichSuChamSoc ls ON lh.maLichHen = ls.maLichHen "
                + "WHERE lh.trangThai = N'Hoàn thành' "
                + "AND ls.maLS IS NULL "
                + "AND lh.maNV = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("sl");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // =========================================================================
    // NHÓM 3: DỮ LIỆU BIỂU ĐỒ & CƠ CẤU / TOP NỔI BẬT (TẦNG 2)
    // =========================================================================

    /**
     * Lấy doanh thu bán hàng theo ngày (hoặc theo giờ nếu theoGio = true), tách riêng Sản phẩm và Dịch vụ.
     * Phần Sản phẩm đã trừ tiền hoàn trả hàng của các phiếu "Đã hoàn tất" (tính theo ngày hoàn tất).
     *
     * @return Map theo key nguyên: nếu theoGio=true thì key là giờ (0..23); nếu false thì key là epochDay (long)
     *         Value là double[]{tienSanPham, tienDichVu} (đơn vị VNĐ)
     */
    public Map<Long, double[]> getDoanhThuTachSPVaDV(LocalDate tu, LocalDate den, boolean theoGio, String maNV) {
        Map<Long, double[]> ketQua = new LinkedHashMap<>();
        if (!khoangNgayHopLe(tu, den)) {
            return ketQua;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return ketQua;
        }

        boolean locNV = coGiaTri(maNV);
        String bieuThucMocBan = theoGio ? "DATEPART(HOUR, h.ngayLap)" : "CAST(h.ngayLap AS DATE)";
        String bieuThucMocTra = theoGio ? "DATEPART(HOUR, p.thoiDiemHoanTat)" : "CAST(p.thoiDiemHoanTat AS DATE)";

        // 1. Cộng doanh thu Sản phẩm (đã quy đổi VAT theo thueSuat hóa đơn)
        String sqlSP = "SELECT " + bieuThucMocBan + " AS moc, "
                + "COALESCE(SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                + "FROM ChiTietHoaDon_SanPham ct "
                + "JOIN HoaDon h ON ct.maHD = h.maHD "
                + "WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? "
                + (locNV ? "AND h.maNV = ? " : "")
                + "GROUP BY " + bieuThucMocBan;

        // 2. Cộng doanh thu Dịch vụ (đã quy đổi VAT theo thueSuat hóa đơn)
        String sqlDV = "SELECT " + bieuThucMocBan + " AS moc, "
                + "COALESCE(SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                + "FROM ChiTietHoaDon_DichVu ct "
                + "JOIN HoaDon h ON ct.maHD = h.maHD "
                + "WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? "
                + (locNV ? "AND h.maNV = ? " : "")
                + "GROUP BY " + bieuThucMocBan;

        // 3. Trừ tiền hoàn trả sản phẩm (Phiếu trả hàng chỉ áp dụng cho sản phẩm)
        String sqlTra = "SELECT " + bieuThucMocTra + " AS moc, "
                + "COALESCE(SUM(COALESCE(p.soTienThucTra, 0) * (1 + COALESCE(h.thueSuat, 0.10))), 0) AS tong "
                + "FROM PhieuTraHang p "
                + "LEFT JOIN HoaDon h ON p.maHD = h.maHD "
                + "WHERE p.trangThai = N'Đã hoàn tất' AND p.thoiDiemHoanTat IS NOT NULL "
                + "AND CAST(p.thoiDiemHoanTat AS DATE) BETWEEN ? AND ? "
                + (locNV ? "AND h.maNV = ? " : "")
                + "GROUP BY " + bieuThucMocTra;

        try {
            napDuLieuMoc(con, sqlSP, tu, den, maNV, theoGio, ketQua, 0, 1);
            napDuLieuMoc(con, sqlDV, tu, den, maNV, theoGio, ketQua, 1, 1);
            napDuLieuMoc(con, sqlTra, tu, den, maNV, theoGio, ketQua, 0, -1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    /** Hỗ trợ getDoanhThuTachSPVaDV: chạy 1 câu GROUP BY mốc và cộng/trừ vào mảng [SP, DV]. */
    private void napDuLieuMoc(Connection con, String sql, LocalDate tu, LocalDate den, String maNV,
                              boolean theoGio, Map<Long, double[]> map, int index, int dau) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            if (coGiaTri(maNV)) {
                ps.setString(3, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long key;
                    if (theoGio) {
                        key = rs.getInt("moc");
                    } else {
                        Date d = rs.getDate("moc");
                        if (d == null) {
                            continue;
                        }
                        key = d.toLocalDate().toEpochDay();
                    }
                    double val = rs.getDouble("tong");
                    double[] arr = map.computeIfAbsent(key, k -> new double[]{0.0, 0.0});
                    arr[index] += dau * val;
                }
            }
        }
    }

    /** Đếm số ca chăm sóc theo từng ngày (dành cho biểu đồ của nhân viên Chăm sóc). */
    public Map<LocalDate, Integer> getSoCaChamSocTheoNgay(LocalDate tu, LocalDate den, String maNV) {
        Map<LocalDate, Integer> ketQua = new LinkedHashMap<>();
        if (!khoangNgayHopLe(tu, den) || !coGiaTri(maNV)) {
            return ketQua;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return ketQua;
        }

        String sql = "SELECT CAST(lh.ngayGioHen AS DATE) AS ngay, COUNT(*) AS soCa "
                + "FROM LichHen lh "
                + "WHERE lh.trangThai <> N'Đã hủy' "
                + "AND CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? "
                + "AND lh.maNV = ? "
                + "GROUP BY CAST(lh.ngayGioHen AS DATE) "
                + "ORDER BY ngay ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tu));
            ps.setDate(2, Date.valueOf(den));
            ps.setString(3, maNV.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("ngay");
                    if (d != null) {
                        ketQua.put(d.toLocalDate(), rs.getInt("soCa"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    /**
     * Lấy Top sản phẩm & dịch vụ có doanh thu cao nhất trong kỳ (Chủ cửa hàng).
     *
     * @return List Object[]{tenMatHang, thongTinPhu, doanhThu (BigDecimal)}
     */
    public List<Object[]> getTopSanPhamVaDichVu(LocalDate tu, LocalDate den, int top) {
        List<Object[]> list = new ArrayList<>();
        if (!khoangNgayHopLe(tu, den) || top <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) ten, moTaPhu, doanhThu FROM ("
                + "  SELECT sp.tenSP AS ten, "
                + "         N'Sản phẩm • Đã bán: ' + CAST(SUM(ct.soLuong) AS NVARCHAR(20)) AS moTaPhu, "
                + "         SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))) AS doanhThu "
                + "  FROM ChiTietHoaDon_SanPham ct "
                + "  JOIN HoaDon h ON ct.maHD = h.maHD "
                + "  JOIN SanPham sp ON ct.maSP = sp.maSP "
                + "  WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? "
                + "  GROUP BY sp.maSP, sp.tenSP "
                + "  UNION ALL "
                + "  SELECT dv.tenDV AS ten, "
                + "         N'Dịch vụ • ' + CAST(COUNT(*) AS NVARCHAR(20)) + N' lượt' AS moTaPhu, "
                + "         SUM(ct.thanhTien * (1 + COALESCE(h.thueSuat, 0.10))) AS doanhThu "
                + "  FROM ChiTietHoaDon_DichVu ct "
                + "  JOIN HoaDon h ON ct.maHD = h.maHD "
                + "  JOIN DichVu dv ON ct.maDV = dv.maDV "
                + "  WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? "
                + "  GROUP BY dv.maDV, dv.tenDV "
                + ") AS gop "
                + "ORDER BY doanhThu DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, top);
            ps.setDate(2, Date.valueOf(tu));
            ps.setDate(3, Date.valueOf(den));
            ps.setDate(4, Date.valueOf(tu));
            ps.setDate(5, Date.valueOf(den));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal dt = rs.getBigDecimal("doanhThu");
                    list.add(new Object[]{
                            rs.getString("ten"),
                            rs.getString("moTaPhu"),
                            dt != null ? dt : BigDecimal.ZERO
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Đếm số lượt Chó / Mèo phục vụ trong khoảng ngày cho nhân viên Chăm sóc. */
    public int[] getTyLeLoaiThuCung(LocalDate tu, LocalDate den, String maNV) {
        int[] kq = new int[]{0, 0}; // [soCho, soMeo]
        if (!khoangNgayHopLe(tu, den) || !coGiaTri(maNV)) {
            return kq;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return kq;
        }

        String sql = "SELECT "
                + "COALESCE(SUM(CASE WHEN LOWER(tc.loai) LIKE N'%chó%' OR LOWER(tc.loai) LIKE '%dog%' THEN 1 ELSE 0 END), 0) AS soCho, "
                + "COALESCE(SUM(CASE WHEN LOWER(tc.loai) LIKE N'%mèo%' OR LOWER(tc.loai) LIKE '%cat%' THEN 1 ELSE 0 END), 0) AS soMeo "
                + "FROM LichHen lh "
                + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                + "WHERE lh.trangThai <> N'Đã hủy' "
                + "AND CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? "
                + "AND lh.maNV = ?";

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

    /** Lấy Top dịch vụ thực hiện nhiều nhất của nhân viên Chăm sóc. */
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
                + "AND CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? "
                + "AND lh.maNV = ? "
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
    // NHÓM 4: BẢNG TÁC NGHIỆP & DANH SÁCH CẦN XỬ LÝ NGAY (TẦNG 3)
    // =========================================================================

    /**
     * Lấy danh sách lịch hẹn hiển thị trên bảng chính (dùng cho Chủ cửa hàng và Chăm sóc).
     *
     * @return List Object[]{thoiGian, khachVaThuCung, danhSachDV, nhanVienHoacGhiChu, trangThai}
     */
    public List<Object[]> getLichHenBangChinh(LocalDate tu, LocalDate den, String maNV, boolean cheDoChamSoc, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (!khoangNgayHopLe(tu, den) || limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        boolean locNV = coGiaTri(maNV);
        String sql = "SELECT TOP (?) lh.ngayGioHen, kh.hoTen AS tenKH, tc.tenThuCung, tc.loai, "
                + "nv.hoTen AS tenNV, lh.trangThai, "
                + "STUFF((SELECT N', ' + dv2.tenDV "
                + "       FROM ChiTietLichHen ct2 JOIN DichVu dv2 ON ct2.maDV = dv2.maDV "
                + "       WHERE ct2.maLichHen = lh.maLichHen FOR XML PATH(''), TYPE).value('.', 'NVARCHAR(MAX)'), 1, 2, N'') AS dsDV, "
                + "STUFF((SELECT N'; ' + ct3.ghiChuRieng "
                + "       FROM ChiTietLichHen ct3 "
                + "       WHERE ct3.maLichHen = lh.maLichHen AND ct3.ghiChuRieng IS NOT NULL AND LTRIM(RTRIM(ct3.ghiChuRieng)) <> '' "
                + "       FOR XML PATH(''), TYPE).value('.', 'NVARCHAR(MAX)'), 1, 2, N'') AS ghiChu "
                + "FROM LichHen lh "
                + "JOIN KhachHang kh ON lh.maKH = kh.maKH "
                + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                + "JOIN NhanVien nv ON lh.maNV = nv.maNV "
                + "WHERE CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? "
                + (locNV ? "AND lh.maNV = ? " : "")
                + "ORDER BY lh.ngayGioHen ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setDate(2, Date.valueOf(tu));
            ps.setDate(3, Date.valueOf(den));
            if (locNV) {
                ps.setString(4, maNV.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                boolean nhieuNgay = !tu.equals(den);
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("ngayGioHen");
                    String thoiGian = ts == null ? "--"
                            : ts.toLocalDateTime().format(nhieuNgay ? FMT_NGAY_GIO : FMT_GIO);

                    String tenKH = rs.getString("tenKH");
                    String tenTC = rs.getString("tenThuCung");
                    String loaiTC = rs.getString("loai");
                    String dv = rs.getString("dsDV");
                    if (dv == null || dv.isEmpty()) {
                        dv = "--";
                    }

                    String cot1 = cheDoChamSoc
                            ? (tenTC + " (" + loaiTC + ") • " + tenKH)
                            : (tenKH + " • " + tenTC);

                    String cot4 = cheDoChamSoc
                            ? (coGiaTri(rs.getString("ghiChu")) ? rs.getString("ghiChu") : "Không có ghi chú")
                            : rs.getString("tenNV");

                    list.add(new Object[]{thoiGian, cot1, dv, cot4, rs.getString("trangThai")});
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách lịch hẹn đã Hoàn thành cho bảng Thu ngân (ưu tiên lịch chưa thanh toán lên đầu).
     *
     * @return List Object[]{maLichHen, khachVaThuCung, danhSachDV, tongTienDV (BigDecimal), trangThaiTT}
     */
    public List<Object[]> getLichHenChoThuTien(LocalDate tu, LocalDate den, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (!khoangNgayHopLe(tu, den) || limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) lh.maLichHen, kh.hoTen AS tenKH, tc.tenThuCung, "
                + "STUFF((SELECT N', ' + dv2.tenDV "
                + "       FROM ChiTietLichHen ct2 JOIN DichVu dv2 ON ct2.maDV = dv2.maDV "
                + "       WHERE ct2.maLichHen = lh.maLichHen FOR XML PATH(''), TYPE).value('.', 'NVARCHAR(MAX)'), 1, 2, N'') AS dsDV, "
                + "COALESCE(SUM(dv.giaDichVu), 0) AS tongTienDV, "
                + "MIN(CAST(ct.trangThaiThanhToan AS INT)) AS daTT "
                + "FROM LichHen lh "
                + "JOIN KhachHang kh ON lh.maKH = kh.maKH "
                + "JOIN ThuCung tc ON lh.maThuCung = tc.maThuCung AND lh.maKH = tc.maKH "
                + "JOIN ChiTietLichHen ct ON lh.maLichHen = ct.maLichHen "
                + "JOIN DichVu dv ON ct.maDV = dv.maDV "
                + "WHERE lh.trangThai = N'Hoàn thành' "
                + "AND CAST(lh.ngayGioHen AS DATE) BETWEEN ? AND ? "
                + "GROUP BY lh.maLichHen, kh.hoTen, tc.tenThuCung, lh.ngayGioHen "
                + "ORDER BY daTT ASC, lh.ngayGioHen DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setDate(2, Date.valueOf(tu));
            ps.setDate(3, Date.valueOf(den));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal tien = rs.getBigDecimal("tongTienDV");
                    boolean daTT = rs.getInt("daTT") == 1;
                    list.add(new Object[]{
                            rs.getString("maLichHen"),
                            rs.getString("tenKH") + " • " + rs.getString("tenThuCung"),
                            rs.getString("dsDV"),
                            tien != null ? tien : BigDecimal.ZERO,
                            daTT ? "Đã thanh toán" : "Chưa thanh toán"
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Lấy danh sách sản phẩm tồn kho thấp (<= ngưỡng) cho tab "Sắp hết hàng". */
    public List<Object[]> getDanhSachSanPhamTonThap(int nguong, int limit) {
        List<Object[]> list = new ArrayList<>();
        Connection con = layKetNoi();
        if (con == null || limit <= 0) {
            return list;
        }

        String sql = "SELECT TOP (?) sp.maSP, sp.tenSP, lsp.tenLoaiSP, sp.soLuongTon "
                + "FROM SanPham sp "
                + "JOIN LoaiSanPham lsp ON sp.maLoaiSP = lsp.maLoaiSP "
                + "WHERE sp.trangThai = 1 AND sp.soLuongTon <= ? "
                + "ORDER BY sp.soLuongTon ASC, sp.tenSP ASC";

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

    /** Lấy danh sách phiếu trả cần xử lý cho tab "Trả hàng chờ duyệt" / "Phiếu trả của quầy". */
    public List<Object[]> getDanhSachPhieuTraCanXuLy(String nguoiLap, boolean gomDaDuyetChoHoan, int limit) {
        List<Object[]> list = new ArrayList<>();
        Connection con = layKetNoi();
        if (con == null || limit <= 0) {
            return list;
        }

        boolean locNV = coGiaTri(nguoiLap);
        String dieuKienTrangThai = gomDaDuyetChoHoan
                ? "p.trangThai IN (N'Chờ xác nhận', N'Đã duyệt') "
                : "p.trangThai = N'Chờ xác nhận' ";

        String sql = "SELECT TOP (?) p.maPhieuTra, p.maHD, COALESCE(kh.hoTen, N'Khách lẻ') AS tenKH, "
                + "p.tongTienDuKien * (1 + COALESCE(h.thueSuat, 0.10)) AS tienDuKienVAT, p.trangThai "
                + "FROM PhieuTraHang p "
                + "JOIN HoaDon h ON p.maHD = h.maHD "
                + "LEFT JOIN KhachHang kh ON h.maKH = kh.maKH "
                + "WHERE " + dieuKienTrangThai
                + (locNV ? "AND p.nguoiLap = ? " : "")
                + "ORDER BY p.ngayLap DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            if (locNV) {
                ps.setString(2, nguoiLap.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal tien = rs.getBigDecimal("tienDuKienVAT");
                    list.add(new Object[]{
                            rs.getString("maPhieuTra"),
                            rs.getString("maHD"),
                            rs.getString("tenKH"),
                            tien != null ? tien : BigDecimal.ZERO,
                            rs.getString("trangThai")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Lấy các hóa đơn gần nhất (lọc theo maNV nếu là Thu ngân, null nếu Chủ cửa hàng). */
    public List<Object[]> getDanhSachHoaDonGanNhat(String maNV, int limit) {
        List<Object[]> list = new ArrayList<>();
        Connection con = layKetNoi();
        if (con == null || limit <= 0) {
            return list;
        }

        boolean locNV = coGiaTri(maNV);
        String sql = "SELECT TOP (?) h.maHD, COALESCE(kh.hoTen, N'Khách lẻ') AS tenKH, "
                + "h.phuongThucTT, h.tongTien, h.ngayLap "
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
                    Timestamp ts = rs.getTimestamp("ngayLap");
                    String thoiGian = ts != null ? ts.toLocalDateTime().format(FMT_NGAY_GIO) : "";
                    BigDecimal tien = rs.getBigDecimal("tongTien");
                    list.add(new Object[]{
                            rs.getString("maHD"),
                            rs.getString("tenKH"),
                            rs.getString("phuongThucTT"),
                            tien != null ? tien : BigDecimal.ZERO,
                            thoiGian
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Lấy danh sách lịch hẹn đã Hoàn thành nhưng chưa ghi vào LichSuChamSoc. */
    public List<Object[]> getDanhSachLichHenChuaGhiHoSo(String maNV, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (!coGiaTri(maNV) || limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) lh.maLichHen, lh.ngayGioHen, tc.tenThuCung, kh.hoTen AS tenKH "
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
                    Timestamp ts = rs.getTimestamp("ngayGioHen");
                    String thoiGian = ts != null ? ts.toLocalDateTime().format(FMT_NGAY_GIO) : "--";
                    list.add(new Object[]{
                            rs.getString("maLichHen"),
                            thoiGian,
                            rs.getString("tenThuCung"),
                            rs.getString("tenKH")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Lấy các lịch hẹn trạng thái "Đã đặt" sắp tới cho nhân viên Chăm sóc. */
    public List<Object[]> getDanhSachLichSapToi(String maNV, int limit) {
        List<Object[]> list = new ArrayList<>();
        if (!coGiaTri(maNV) || limit <= 0) {
            return list;
        }
        Connection con = layKetNoi();
        if (con == null) {
            return list;
        }

        String sql = "SELECT TOP (?) lh.maLichHen, lh.ngayGioHen, tc.tenThuCung, kh.hoTen AS tenKH, "
                + "STUFF((SELECT N', ' + dv2.tenDV "
                + "       FROM ChiTietLichHen ct2 JOIN DichVu dv2 ON ct2.maDV = dv2.maDV "
                + "       WHERE ct2.maLichHen = lh.maLichHen FOR XML PATH(''), TYPE).value('.', 'NVARCHAR(MAX)'), 1, 2, N'') AS dsDV "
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
                    Timestamp ts = rs.getTimestamp("ngayGioHen");
                    String thoiGian = ts != null ? ts.toLocalDateTime().format(FMT_NGAY_GIO) : "--";
                    list.add(new Object[]{
                            rs.getString("maLichHen"),
                            thoiGian,
                            rs.getString("tenThuCung"),
                            rs.getString("tenKH"),
                            rs.getString("dsDV")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // HÀM HỖ TRỢ DÙNG CHUNG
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

    private void ganThamSo(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }
}
