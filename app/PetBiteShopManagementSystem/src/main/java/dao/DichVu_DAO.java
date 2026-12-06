package dao;

import connectDB.ConnectDB;
import entity.DichVu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object for DichVu (Services).
 * Provides basic CRUD and lookup operations.
 */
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
}