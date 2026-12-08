package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import static dao.PetData.*;

public class LichSuChamSoc_DAO {
    // Mỗi dòng tương ứng một lịch hẹn; dịch vụ được tra riêng để không nhân bản lịch sử.
    public ArrayList<Object[]> getAllLichSuChamSoc() {
        return rows("SELECT s.maLS,l.maLichHen,l.thoiDiemHoanThanh,t.maThuCung,t.tenThuCung," +
                "k.maKH,k.hoTen,n.maNV,n.hoTen,s.canNang,s.ghiChu,l.trangThai " +
                "FROM LichSuChamSoc s JOIN LichHen l ON l.maLichHen=s.maLichHen " +
                "JOIN ThuCung t ON t.maThuCung=l.maThuCung AND t.maKH=l.maKH " +
                "JOIN KhachHang k ON k.maKH=l.maKH JOIN NhanVien n ON n.maNV=l.maNV " +
                "ORDER BY l.thoiDiemHoanThanh DESC,s.maLS DESC");
    }
    static String insert(Connection c,String maLH,BigDecimal w,String note) throws SQLException {
        require(exists(c,"SELECT 1 FROM LichHen WHERE maLichHen=? AND trangThai=N'Hoàn thành'",maLH),"Lịch chưa hoàn thành.");
        require(!exists(c,"SELECT 1 FROM LichSuChamSoc WHERE maLichHen=?",maLH),"Lịch đã có lịch sử chăm sóc.");
        String id=next(c,"LichSuChamSoc","maLS","LS");
        update(c,"INSERT INTO LichSuChamSoc(maLS,canNang,ghiChu,maLichHen) VALUES(?,?,?,?)",id,w,note,maLH);
        return id;
    }
    // Chỉ dùng để bổ sung dữ liệu lịch sử còn thiếu do phiên bản cũ.
    public String boSungLichSu(String maLH,BigDecimal canNang,String ghiChu) {
        require(canNang!=null,"Phải nhập cân nặng thực tế.");
        BigDecimal w=weight(canNang.toPlainString(),true); String note=text(ghiChu,255,false);
        return tx(c -> insert(c,maLH,w,note));
    }
    public ArrayList<Object[]> getLichHenThieuLichSu() {
        return rows("SELECT l.maLichHen,l.thoiDiemHoanThanh,t.tenThuCung,k.hoTen FROM LichHen l " +
                "JOIN ThuCung t ON t.maThuCung=l.maThuCung AND t.maKH=l.maKH JOIN KhachHang k ON k.maKH=l.maKH " +
                "WHERE l.trangThai=N'Hoàn thành' AND NOT EXISTS(SELECT 1 FROM LichSuChamSoc s WHERE s.maLichHen=l.maLichHen) " +
                "ORDER BY l.thoiDiemHoanThanh DESC");
    }
    public boolean capNhatGhiChu(String maLS,String ghiChu) {
        String note=text(ghiChu,255,false);
        return tx(c -> update(c,"UPDATE LichSuChamSoc SET ghiChu=? WHERE maLS=?",note,maLS)==1);
    }
    public boolean deleteLichSuChamSoc(String maLS) {
        throw new IllegalArgumentException("Không xóa lịch sử của lịch hẹn đã hoàn thành; chỉ được cập nhật ghi chú.");
    }
}
