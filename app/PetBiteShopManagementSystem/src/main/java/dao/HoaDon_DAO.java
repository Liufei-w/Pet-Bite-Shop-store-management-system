package dao;

import connectDB.ConnectDB;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import entity.HoaDon;

public class HoaDon_DAO {

    public HoaDon_DAO() {
    }

    // ==========================================
    // 1. PHẦN DÀNH CHO TRA CỨU HÓA ĐƠN
    // ==========================================
    
    // Lấy toàn bộ danh sách hóa đơn từ cơ sở dữ liệu để hiển thị lên JTable
    public ArrayList<Object[]> getAllHDBody() {
        ArrayList<Object[]> dshd = new ArrayList<Object[]>();
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        Statement statement = null;
        try {
            String sql = "SELECT h.maHD, h.ngayLap, kh.hoTen AS tenKH, nv.hoTen AS tenNV, " +
                         "h.phuongThucTT, h.tongTien, h.trangThai " +
                         "FROM HoaDon h " +
                         "JOIN KhachHang kh ON h.maKH = kh.maKH " +
                         "JOIN NhanVien nv ON h.maNV = nv.maNV";
            statement = con.createStatement();
            ResultSet rs = statement.executeQuery(sql);
            
            while (rs.next()) {
                String maHD = rs.getString(1);
                String ngayLap = rs.getString(2);
                String tenKH = rs.getString(3);
                String tenNV = rs.getString(4);
                String ptTT = rs.getString(5);
                double tongTien = rs.getDouble(6);
                String trangThai = rs.getString(7);
                
                Object[] row = {maHD, ngayLap, tenKH, tenNV, ptTT, tongTien, trangThai, "Chi tiết"};
                dshd.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) {
                    statement.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return dshd;
    }
 // Lấy 20 hóa đơn gần nhất để hiển thị ban đầu khi mở chức năng tra cứu
    public ArrayList<Object[]> getTop20HoaDonGanNhat() {
        ArrayList<Object[]> dshd = new ArrayList<Object[]>();
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        PreparedStatement statement = null;
        try {
            String sql = "SELECT TOP 20 h.maHD, h.ngayLap, kh.hoTen AS tenKH, nv.hoTen AS tenNV, " +
                         "h.phuongThucTT, h.tongTien, h.trangThai " +
                         "FROM HoaDon h " +
                         "JOIN KhachHang kh ON h.maKH = kh.maKH " +
                         "JOIN NhanVien nv ON h.maNV = nv.maNV " +
                         "ORDER BY h.ngayLap DESC, h.maHD DESC";
            statement = con.prepareStatement(sql);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getDouble(6),
                    rs.getString(7),
                    "Chi tiết"
                };
                dshd.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) statement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return dshd;
    }
    
    private String layHoacTaoMaKhachVangLai(Connection con) throws SQLException {
        String sqlCheck = "SELECT TOP 1 maKH FROM KhachHang WHERE hoTen = N'Khách vãng lai'";
        try (PreparedStatement ps = con.prepareStatement(sqlCheck);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("maKH");
            }
        }
        // Mã và SĐT hợp lệ theo CHECK của bảng KhachHang (KH + 9 chữ số; SĐT 10 số bắt đầu 03/05/07/08/09).
        String maKhachVangLai = "KH000000000";
        String sqlInsert = "INSERT INTO KhachHang (maKH, hoTen, soDienThoai, gioiTinh, diaChi, trangThai) "
                         + "VALUES (?, N'Khách vãng lai', ?, N'Khác', N'Tại quầy', 1)";
        try (PreparedStatement psIns = con.prepareStatement(sqlInsert)) {
            psIns.setString(1, maKhachVangLai);
            psIns.setString(2, "0300000000");
            psIns.executeUpdate();
        }
        return maKhachVangLai;
    }

    // Tìm kiếm hóa đơn theo mã HD hoặc tên khách hàng (lấy tối đa 20 kết quả gần nhất nếu rỗng)
    public ArrayList<Object[]> timKiemHoaDon(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getTop20HoaDonGanNhat();
        }

        ArrayList<Object[]> dshd = new ArrayList<Object[]>();
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        PreparedStatement statement = null;
        try {
            String sql = "SELECT h.maHD, h.ngayLap, kh.hoTen AS tenKH, nv.hoTen AS tenNV, " +
                         "h.phuongThucTT, h.tongTien, h.trangThai " +
                         "FROM HoaDon h " +
                         "JOIN KhachHang kh ON h.maKH = kh.maKH " +
                         "JOIN NhanVien nv ON h.maNV = nv.maNV " +
                         "WHERE h.maHD LIKE ? OR kh.hoTen LIKE ? " +
                         "ORDER BY h.ngayLap DESC, h.maHD DESC";
            statement = con.prepareStatement(sql);
            String pattern = "%" + keyword.trim() + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getDouble(6),
                    rs.getString(7),
                    "Chi tiết"
                };
                dshd.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) statement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return dshd;
    }
 // Lấy tổng số hóa đơn trong cơ sở dữ liệu
    public int demTongSoHoaDon() {
        int tong = 0;
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        PreparedStatement statement = null;
        try {
            String sql = "SELECT COUNT(*) FROM HoaDon";
            statement = con.prepareStatement(sql);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                tong = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) statement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return tong;
    }

 // Lọc hóa đơn theo từ khóa, mốc thời gian nhanh hoặc khoảng ngày (yyyy-MM-dd)
    public ArrayList<Object[]> locHoaDon(String keyword, String mucThoiGian, String tuNgay, String denNgay) {
        ArrayList<Object[]> dshd = new ArrayList<Object[]>();
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        PreparedStatement statement = null;

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasTuNgay = tuNgay != null && !tuNgay.trim().isEmpty();
        boolean hasDenNgay = denNgay != null && !denNgay.trim().isEmpty();

        boolean isTop20Mode = ("20 gần đây nhất".equals(mucThoiGian) || mucThoiGian == null)
                && !hasKeyword && !hasTuNgay && !hasDenNgay;

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        if (isTop20Mode) {
            sql.append("TOP 20 ");
        }
        sql.append("h.maHD, h.ngayLap, kh.hoTen AS tenKH, nv.hoTen AS tenNV, ")
           .append("h.phuongThucTT, h.tongTien, h.trangThai ")
           .append("FROM HoaDon h ")
           .append("JOIN KhachHang kh ON h.maKH = kh.maKH ")
           .append("JOIN NhanVien nv ON h.maNV = nv.maNV ")
           .append("WHERE 1=1 ");

        ArrayList<Object> params = new ArrayList<>();

        if (hasKeyword) {
            sql.append("AND (h.maHD LIKE ? OR kh.hoTen LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
        }

        if ("Hôm nay".equals(mucThoiGian)) {
            sql.append("AND CAST(h.ngayLap AS DATE) = CAST(GETDATE() AS DATE) ");
        } else if ("7 ngày qua".equals(mucThoiGian)) {
            sql.append("AND CAST(h.ngayLap AS DATE) >= DATEADD(DAY, -6, CAST(GETDATE() AS DATE)) ")
               .append("AND CAST(h.ngayLap AS DATE) <= CAST(GETDATE() AS DATE) ");
        } else if ("30 ngày qua".equals(mucThoiGian)) {
            sql.append("AND CAST(h.ngayLap AS DATE) >= DATEADD(DAY, -29, CAST(GETDATE() AS DATE)) ")
               .append("AND CAST(h.ngayLap AS DATE) <= CAST(GETDATE() AS DATE) ");
        } else {
            if (hasTuNgay) {
                sql.append("AND CAST(h.ngayLap AS DATE) >= ? ");
                params.add(tuNgay.trim());
            }
            if (hasDenNgay) {
                sql.append("AND CAST(h.ngayLap AS DATE) <= ? ");
                params.add(denNgay.trim());
            }
        }

        sql.append("ORDER BY h.ngayLap DESC, h.maHD DESC");

        try {
            statement = con.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getDouble(6),
                    rs.getString(7),
                    "Chi tiết"
                };
                dshd.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) statement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return dshd;
    }

    // ==========================================
    // 2. PHẦN DÀNH CHO BÁN HÀNG & THANH TOÁN
    // ==========================================

    /**
     * Thực hiện thêm hóa đơn mới vào cơ sở dữ liệu kèm theo chi tiết sản phẩm và dịch vụ.
     * Sử dụng cơ chế Transaction (Giao dịch) để bảo đảm tính toàn vẹn dữ liệu.
     * 
     * @param hd Đối tượng Hóa đơn chính
     * @param dsChiTietSP Danh sách chi tiết sản phẩm gồm: [maSP (String), soLuong (int), donGia (BigDecimal), thanhTien (BigDecimal)]
     * @param dsChiTietDV Danh sách chi tiết dịch vụ gồm: [maDV (String), maLichHen (String), donGia (BigDecimal), thanhTien (BigDecimal)]
     * @return true nếu thanh toán và lưu thành công, false nếu có lỗi xảy ra.
     */
    public boolean themHoaDon(HoaDon hd, ArrayList<Object[]> dsChiTietSP, ArrayList<Object[]> dsChiTietDV) {
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        PreparedStatement stmtHD = null;
        PreparedStatement stmtCTSP = null;
        PreparedStatement stmtUpdateTon = null;
        PreparedStatement stmtCTDV = null;
        PreparedStatement stmtUpdateDV = null;

        try {
            // Tắt chế độ commit tự động để bắt đầu Transaction
            con.setAutoCommit(false);

            // Tính tổng tiền hàng chưa gồm VAT từ tổng tiền thanh toán (đã gồm VAT 10%)
            BigDecimal tongTienHang = hd.getTongTien().divide(new BigDecimal("1.1"), 2, RoundingMode.HALF_UP);

            String sqlHD = "INSERT INTO HoaDon (maHD, ngayLap, trangThai, phuongThucTT, tienKhachDua, tienThua, tongTienHang, maKH, maNV) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            stmtHD = con.prepareStatement(sqlHD);
            stmtHD.setString(1, hd.getMaHD());
            stmtHD.setTimestamp(2, Timestamp.valueOf(hd.getNgayLap()));
            stmtHD.setString(3, hd.getTrangThai());
            stmtHD.setString(4, hd.getPhuongThucTT());
            
            if (hd.getTienKhachDua() != null) {
                stmtHD.setBigDecimal(5, hd.getTienKhachDua());
            } else {
                stmtHD.setNull(5, java.sql.Types.DECIMAL);
            }
            
            if (hd.getTienThua() != null) {
                stmtHD.setBigDecimal(6, hd.getTienThua());
            } else {
                stmtHD.setNull(6, java.sql.Types.DECIMAL);
            }
            
            String maKH = (hd.getKhachHang() != null && hd.getKhachHang().getMaKH() != null
                    && !hd.getKhachHang().getMaKH().trim().isEmpty())
                    ? hd.getKhachHang().getMaKH().trim()
                    : layHoacTaoMaKhachVangLai(con);

            stmtHD.setBigDecimal(7, tongTienHang);
            stmtHD.setString(8, maKH);
            stmtHD.setString(9, hd.getNhanVien().getMaNV());
            stmtHD.executeUpdate();

            // 1. INSERT CHI TIẾT SẢN PHẨM VÀ TRỪ TỒN KHO (Đã bổ sung phần này)
            if (dsChiTietSP != null && !dsChiTietSP.isEmpty()) {
                String sqlCTSP = "INSERT INTO ChiTietHoaDon_SanPham (maHD, maSP, soLuong, donGia) VALUES (?, ?, ?, ?)";
                String sqlUpdateTon = "UPDATE SanPham SET soLuongTon = soLuongTon - ? WHERE maSP = ?";
                stmtCTSP = con.prepareStatement(sqlCTSP);
                stmtUpdateTon = con.prepareStatement(sqlUpdateTon);

                for (Object[] ct : dsChiTietSP) {
                    String maSP = (String) ct[0];
                    int soLuong = (int) ct[1];
                    BigDecimal donGia = (BigDecimal) ct[2];

                    // Lưu chi tiết sản phẩm
                    stmtCTSP.setString(1, hd.getMaHD());
                    stmtCTSP.setString(2, maSP);
                    stmtCTSP.setInt(3, soLuong);
                    stmtCTSP.setBigDecimal(4, donGia);
                    stmtCTSP.executeUpdate();

                    // Cập nhật giảm số lượng tồn kho
                    stmtUpdateTon.setInt(1, soLuong);
                    stmtUpdateTon.setString(2, maSP);
                    stmtUpdateTon.executeUpdate();
                }
            }

         // 2. INSERT CHI TIẾT DỊCH VỤ VÀ CẬP NHẬT TRẠNG THÁI LỊCH HẸN (NẾU CÓ)
            if (dsChiTietDV != null && !dsChiTietDV.isEmpty()) {
                String sqlCTDV = "INSERT INTO ChiTietHoaDon_DichVu (maHD, maDV, maLichHen, donGia) VALUES (?, ?, ?, ?)";
                String sqlUpdateDV = "UPDATE ChiTietLichHen SET trangThaiThanhToan = 1 WHERE maLichHen = ? AND maDV = ?";
                stmtCTDV = con.prepareStatement(sqlCTDV);
                stmtUpdateDV = con.prepareStatement(sqlUpdateDV);

                for (Object[] dv : dsChiTietDV) {
                    String maDV = (String) dv[0];
                    BigDecimal donGia = (BigDecimal) dv[2];

                    if (dv[1] instanceof Number) {
                        // Trường hợp bán dịch vụ trực tiếp tại quầy POS: {maDV, soLuong, donGia}
                        int soLuong = ((Number) dv[1]).intValue();
                        for (int k = 0; k < soLuong; k++) {
                            stmtCTDV.setString(1, hd.getMaHD());
                            stmtCTDV.setString(2, maDV);
                            stmtCTDV.setNull(3, java.sql.Types.VARCHAR);
                            stmtCTDV.setBigDecimal(4, donGia);
                            stmtCTDV.executeUpdate();
                        }
                    } else {
                        // Trường hợp thanh toán từ Lịch hẹn: {maDV, maLichHen, donGia}
                        String maLichHen = (String) dv[1];
                        stmtCTDV.setString(1, hd.getMaHD());
                        stmtCTDV.setString(2, maDV);
                        stmtCTDV.setString(3, maLichHen);
                        stmtCTDV.setBigDecimal(4, donGia);
                        stmtCTDV.executeUpdate();

                        if (maLichHen != null && !maLichHen.trim().isEmpty()) {
                            stmtUpdateDV.setString(1, maLichHen);
                            stmtUpdateDV.setString(2, maDV);
                            stmtUpdateDV.executeUpdate();
                        }
                    }
                }
            }

            // Commit toàn bộ giao dịch khi thành công
            con.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (con != null) {
                    con.rollback(); // Hoàn tác nếu có lỗi xảy ra
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            try {
                if (stmtHD != null) stmtHD.close();
                if (stmtCTSP != null) stmtCTSP.close();
                if (stmtUpdateTon != null) stmtUpdateTon.close();
                if (stmtCTDV != null) stmtCTDV.close();
                if (stmtUpdateDV != null) stmtUpdateDV.close();
                if (con != null) con.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Đếm số lượng hóa đơn trong ngày để sinh mã STT (001, 002,...)
    /** Lấy thông tin header của một hóa đơn theo mã. Trả về null nếu không tìm thấy. */
    public Object[] getHoaDonByMa(String maHD) {
        if (maHD == null || maHD.trim().isEmpty()) return null;
        String sql = "SELECT h.maHD, h.ngayLap, h.trangThai, h.phuongThucTT, h.tienKhachDua, "
                + "h.tienThua, h.tongTienHang, h.thueSuat, h.tongTien, kh.hoTen AS tenKH, h.maNV "
                + "FROM HoaDon h LEFT JOIN KhachHang kh ON h.maKH = kh.maKH WHERE h.maHD = ?";
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        if (con == null) return null;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHD.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                            rs.getString("maHD"),
                            rs.getString("ngayLap"),
                            rs.getString("trangThai"),
                            rs.getString("phuongThucTT"),
                            rs.getBigDecimal("tienKhachDua"),
                            rs.getBigDecimal("tienThua"),
                            rs.getBigDecimal("tongTienHang"),
                            rs.getBigDecimal("thueSuat"),
                            rs.getBigDecimal("tongTien"),
                            rs.getString("tenKH"),
                            rs.getString("maNV")
                    };
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Chi tiết sản phẩm của hóa đơn: Object[]{maSP, tenSP, soLuong, donGia, thanhTien}. */
    public ArrayList<Object[]> getChiTietSanPhamByMaHD(String maHD) {
        ArrayList<Object[]> data = new ArrayList<>();
        if (maHD == null || maHD.trim().isEmpty()) return data;
        String sql = "SELECT ct.maSP, sp.tenSP, ct.soLuong, ct.donGia, ct.thanhTien "
                + "FROM ChiTietHoaDon_SanPham ct JOIN SanPham sp ON ct.maSP = sp.maSP "
                + "WHERE ct.maHD = ? ORDER BY sp.tenSP";
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        if (con == null) return data;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHD.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(new Object[]{
                            rs.getString("maSP"),
                            rs.getString("tenSP"),
                            rs.getInt("soLuong"),
                            rs.getBigDecimal("donGia"),
                            rs.getBigDecimal("thanhTien")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    /** Chi tiết dịch vụ của hóa đơn: Object[]{maDV, tenDV, soLuong, donGia}. */
    public ArrayList<Object[]> getChiTietDichVuByMaHD(String maHD) {
        ArrayList<Object[]> data = new ArrayList<>();
        if (maHD == null || maHD.trim().isEmpty()) return data;
        String sql = "SELECT ct.maDV, dv.tenDV, COUNT(*) AS soLuong, ct.donGia "
                + "FROM ChiTietHoaDon_DichVu ct JOIN DichVu dv ON ct.maDV = dv.maDV "
                + "WHERE ct.maHD = ? GROUP BY ct.maDV, dv.tenDV, ct.donGia ORDER BY dv.tenDV";
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        if (con == null) return data;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHD.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(new Object[]{
                            rs.getString("maDV"),
                            rs.getString("tenDV"),
                            rs.getInt("soLuong"),
                            rs.getBigDecimal("donGia")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }
    public int demSoLuongHoaDonTrongNgay(String yymmdd) {
        int count = 0;
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        PreparedStatement statement = null;
        try {
            String sql = "SELECT COUNT(*) FROM HoaDon WHERE maHD LIKE ?";
            statement = con.prepareStatement(sql);
            statement.setString(1, "HD" + yymmdd + "%");
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) statement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return count;
    }
}