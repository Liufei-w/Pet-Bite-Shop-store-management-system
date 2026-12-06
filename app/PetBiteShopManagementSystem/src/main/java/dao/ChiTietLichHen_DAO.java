package dao;

import entity.ChiTietLichHen;
import entity.DichVu;
import entity.LichHen;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import static dao.PetData.*;

public class ChiTietLichHen_DAO {
    public ArrayList<ChiTietLichHen> getChiTietTheoLichHen(String maLH) {
        return tx(c -> getChiTietTheoLichHen(c, new LichHen(maLH)));
    }

    ArrayList<ChiTietLichHen> getChiTietTheoLichHen(Connection c, LichHen lh) throws SQLException {
        String sql = "SELECT ct.ghiChuRieng,ct.thoiGianDuKien,ct.trangThaiThanhToan," +
                "dv.maDV,dv.tenDV,dv.giaDichVu,dv.thoiGianThucHien,dv.moTa,dv.trangThai " +
                "FROM ChiTietLichHen ct JOIN DichVu dv ON dv.maDV=ct.maDV " +
                "WHERE ct.maLichHen=? ORDER BY dv.maDV";
        ArrayList<ChiTietLichHen> list = new ArrayList<>();
        try (PreparedStatement p = prepare(c, sql, lh.getMaLichHen()); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                DichVu dv = new DichVu(r.getString(4), r.getString(5), r.getBigDecimal(6),
                        r.getInt(7), r.getString(8), r.getBoolean(9));
                ChiTietLichHen ct = new ChiTietLichHen(r.getString(1), r.getInt(2), lh, dv);
                ct.setTrangThaiThanhToan(r.getBoolean(3));
                list.add(ct);
            }
        }
        return list;
    }

    static boolean coThanhToan(Connection c, String maLH) throws SQLException {
        return exists(c, "SELECT 1 FROM ChiTietLichHen WHERE maLichHen=? AND trangThaiThanhToan=1", maLH)
                || exists(c, "SELECT 1 FROM ChiTietHoaDon_DichVu WHERE maLichHen=?", maLH);
    }
}
