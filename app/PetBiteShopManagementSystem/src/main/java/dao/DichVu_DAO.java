package dao;

import connectDB.ConnectDB;
import entity.DichVu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;


public class DichVu_DAO {

    public DichVu_DAO() {
    }

    private Connection ketNoi() {
        ConnectDB.getInstance();
        return ConnectDB.getConnection();
    }

    /** Get DichVu by maDV. Returns null if not found. */
    public DichVu getDichVuTheoMa(String maDV) {
        if (maDV == null || maDV.isBlank()) {
            return null;
        }
        String sql = "SELECT maDV, tenDV, giaDichVu, thoiGianThucHien, moTa, trangThai FROM DichVu WHERE maDV = ?";
        Connection con = ketNoi();
        if (con == null) {
            return null;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maDV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                DichVu dv = new DichVu();
                dv.setMaDV(rs.getString("maDV"));
                dv.setTenDV(rs.getString("tenDV"));
                dv.setGiaDichVu(rs.getBigDecimal("giaDichVu"));
                dv.setThoiGianThucHien(rs.getInt("thoiGianThucHien"));
                dv.setMoTa(rs.getString("moTa"));
                dv.setTrangThai(rs.getBoolean("trangThai"));
                return dv;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Get all active DichVu. */
    public ArrayList<DichVu> getAllDichVuDangHoatDong() {
        ArrayList<DichVu> list = new ArrayList<>();
        String sql = "SELECT maDV, tenDV, giaDichVu, thoiGianThucHien, moTa, trangThai FROM DichVu WHERE trangThai = 1";
        Connection con = ketNoi();
        if (con == null) {
            return list;
        }
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DichVu dv = new DichVu();
                dv.setMaDV(rs.getString("maDV"));
                dv.setTenDV(rs.getString("tenDV"));
                dv.setGiaDichVu(rs.getBigDecimal("giaDichVu"));
                dv.setThoiGianThucHien(rs.getInt("thoiGianThucHien"));
                dv.setMoTa(rs.getString("moTa"));
                dv.setTrangThai(rs.getBoolean("trangThai"));
                list.add(dv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    // Danh sach quan ly gom ca dich vu da ngung cung cap.
    public ArrayList<DichVu> getAllDichVu() {
        ArrayList<DichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM DichVu ORDER BY maDV DESC";
        try (PreparedStatement ps = ketNoiQuanLy().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new DichVu(rs.getString("maDV"), rs.getString("tenDV"),
                        rs.getBigDecimal("giaDichVu"), rs.getInt("thoiGianThucHien"),
                        rs.getString("moTa"), rs.getBoolean("trangThai")));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Không tải được danh sách dịch vụ.", e);
        }
    }

    public boolean themDichVu(DichVu dv) {
        String prefix = "DV" + java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyMMdd"));
        // Khoa pham vi ma trong cung cau INSERT de tranh sinh trung ma.
        String sql = "INSERT INTO DichVu (maDV, tenDV, giaDichVu, thoiGianThucHien, moTa, trangThai) "
                + "SELECT ? + RIGHT('000' + CAST(ISNULL(MAX(CAST(RIGHT(maDV,3) AS INT)),0)+1 AS VARCHAR(4)),3), "
                + "?, ?, ?, ?, 1 FROM DichVu WITH (UPDLOCK, HOLDLOCK) WHERE maDV LIKE ? "
                + "HAVING ISNULL(MAX(CAST(RIGHT(maDV,3) AS INT)),0) < 999";
        try (PreparedStatement ps = ketNoiQuanLy().prepareStatement(sql)) {
            ps.setString(1, prefix);
            ps.setString(2, dv.getTenDV());
            ps.setBigDecimal(3, dv.getGiaDichVu());
            ps.setInt(4, dv.getThoiGianThucHien());
            ps.setString(5, dv.getMoTa());
            ps.setString(6, prefix + "%");
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Không thêm được dịch vụ.", e);
        }
    }

    public boolean capNhatDichVu(DichVu dv) {
        String sql = "UPDATE DichVu SET tenDV=?, giaDichVu=?, thoiGianThucHien=?, moTa=? WHERE maDV=?";
        try (PreparedStatement ps = ketNoiQuanLy().prepareStatement(sql)) {
            ps.setString(1, dv.getTenDV());
            ps.setBigDecimal(2, dv.getGiaDichVu());
            ps.setInt(3, dv.getThoiGianThucHien());
            ps.setString(4, dv.getMoTa());
            ps.setString(5, dv.getMaDV());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Không cập nhật được dịch vụ.", e);
        }
    }

    public boolean doiTrangThai(String maDV, boolean trangThai) {
        String sql = "UPDATE DichVu SET trangThai=? WHERE maDV=?";
        try (PreparedStatement ps = ketNoiQuanLy().prepareStatement(sql)) {
            ps.setBoolean(1, trangThai);
            ps.setString(2, maDV);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Không đổi được trạng thái dịch vụ.", e);
        }
    }

    private Connection ketNoiQuanLy() throws SQLException {
        Connection con = ketNoi();
        if (con == null || con.isClosed()) {
            throw new SQLException("Chưa kết nối database.");
        }
        return con;
    }
}
