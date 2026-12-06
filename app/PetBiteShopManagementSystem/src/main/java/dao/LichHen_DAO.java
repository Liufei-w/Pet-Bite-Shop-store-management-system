package dao;

import entity.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.*;
import static dao.PetData.*;

public class LichHen_DAO {
    public static final String DA_DAT = "Đã đặt";
    public static final String DANG_THUC_HIEN = "Đang thực hiện";
    public static final String HOAN_THANH = "Hoàn thành";
    public static final String DA_HUY = "Đã hủy";
    private final ChiTietLichHen_DAO chiTietDAO = new ChiTietLichHen_DAO();

    private static final String KH_COL = "k.maKH,k.hoTen,k.soDienThoai,k.gioiTinh,k.diaChi,k.trangThai";
    private static final String TC_COL = "t.maThuCung,t.tenThuCung,t.loai,t.giong,t.gioiTinh,t.ngaySinh,t.canNang,t.trangThai";
    private static final String NV_COL = "n.maNV,n.hoTen,n.soDienThoai,n.gioiTinh,n.ngaySinh,n.diaChi,n.vaiTro,n.trangThai";
    private static final String SELECT_LH = "SELECT l.maLichHen,l.ngayGioHen,l.trangThai,l.thoiDiemHoanThanh,l.tongThoiGianDuKien,"
            + KH_COL + "," + TC_COL + "," + NV_COL + " FROM LichHen l "
            + "JOIN ThuCung t ON t.maThuCung=l.maThuCung AND t.maKH=l.maKH "
            + "JOIN KhachHang k ON k.maKH=l.maKH JOIN NhanVien n ON n.maNV=l.maNV";

    private static KhachHang mapKH(ResultSet r, int i) throws SQLException {
        return new KhachHang(r.getString(i),r.getString(i+1),r.getString(i+2),r.getString(i+3),r.getString(i+4),r.getBoolean(i+5));
    }
    private static ThuCung mapTC(ResultSet r, int i, KhachHang kh) throws SQLException {
        ThuCung t = new ThuCung();
        t.setMaThuCung(r.getString(i)); t.setTenThuCung(r.getString(i+1));
        t.setLoai(r.getString(i+2)); t.setGiong(r.getString(i+3)); t.setGioiTinh(r.getString(i+4));
        java.sql.Date birth = r.getDate(i+5);
        t.setNgaySinh(birth == null ? null : birth.toLocalDate());
        t.setCanNangDecimal(r.getBigDecimal(i+6)); t.setDangQuanLy(r.getBoolean(i+7)); t.setKhachHang(kh);
        return t;
    }
    private static NhanVien mapNV(ResultSet r, int i) throws SQLException {
        return new NhanVien(r.getString(i),r.getString(i+1),r.getString(i+2),r.getString(i+3),
                r.getDate(i+4).toLocalDate(),r.getString(i+5),r.getString(i+6),r.getBoolean(i+7));
    }
    private ArrayList<LichHen> load(Connection c, String where, Object... args) throws SQLException {
        ArrayList<LichHen> list = new ArrayList<>();
        try (PreparedStatement p = prepare(c, SELECT_LH + where + " ORDER BY l.ngayGioHen DESC,l.maLichHen DESC", args);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                KhachHang kh = mapKH(r,6); ThuCung tc = mapTC(r,12,kh);
                Timestamp end = r.getTimestamp(4);
                LichHen lh = new LichHen(r.getString(1),r.getTimestamp(2).toLocalDateTime(),r.getString(3),
                        end == null ? null : end.toLocalDateTime(),kh,tc);
                lh.setTongThoiGianDuKien(r.getInt(5)); lh.setNhanVien(mapNV(r,20)); list.add(lh);
            }
        }
        for (LichHen lh : list) lh.getDsChiTietLichHen().addAll(chiTietDAO.getChiTietTheoLichHen(c,lh));
        return list;
    }
    public ArrayList<LichHen> getAllLichHen() { return tx(c -> load(c,"")); }
    public LichHen getLichHenTheoMa(String maLH) {
        return tx(c -> { ArrayList<LichHen> list=load(c," WHERE l.maLichHen=?",maLH); return list.isEmpty()?null:list.get(0); });
    }
    public ArrayList<KhachHang> getAllKhachHang() {
        return tx(c -> { ArrayList<KhachHang> list=new ArrayList<>();
            try(PreparedStatement p=prepare(c,"SELECT "+KH_COL+" FROM KhachHang k WHERE k.trangThai=1 AND k.maKH<>'KH000000000' ORDER BY k.hoTen");ResultSet r=p.executeQuery()){
                while(r.next()) list.add(mapKH(r,1));
            } return list; });
    }
    public ArrayList<ThuCung> getThuCungByKhachHang(String maKH) {
        return tx(c -> { ArrayList<ThuCung> list=new ArrayList<>();
            try(PreparedStatement p=prepare(c,"SELECT "+TC_COL+","+KH_COL+" FROM ThuCung t JOIN KhachHang k ON k.maKH=t.maKH WHERE t.maKH=? AND t.trangThai=1 AND k.trangThai=1 ORDER BY t.tenThuCung",maKH);ResultSet r=p.executeQuery()){
                while(r.next()) list.add(mapTC(r,1,mapKH(r,9)));
            } return list; });
    }
    public ArrayList<NhanVien> getNhanVienChamSoc() {
        return tx(c -> { ArrayList<NhanVien> list=new ArrayList<>();
            try(PreparedStatement p=prepare(c,"SELECT "+NV_COL+" FROM NhanVien n WHERE n.trangThai=1 AND n.vaiTro=N'Chăm sóc' ORDER BY n.hoTen");ResultSet r=p.executeQuery()){
                while(r.next()) list.add(mapNV(r,1));
            } return list; });
    }
    public ArrayList<DichVu> getDichVuDangCungCap() {
        return tx(c -> { ArrayList<DichVu> list=new ArrayList<>();
            try(PreparedStatement p=prepare(c,"SELECT maDV,tenDV,giaDichVu,thoiGianThucHien,moTa,trangThai FROM DichVu WHERE trangThai=1 ORDER BY tenDV");ResultSet r=p.executeQuery()){
                while(r.next()) list.add(new DichVu(r.getString(1),r.getString(2),r.getBigDecimal(3),r.getInt(4),r.getString(5),r.getBoolean(6)));
            } return list; });
    }
    private static String lockStatus(Connection c,String id) throws SQLException {
        try(PreparedStatement p=prepare(c,"SELECT trangThai FROM LichHen WITH (UPDLOCK,HOLDLOCK) WHERE maLichHen=?",id);ResultSet r=p.executeQuery()){
            require(r.next(),"Không tìm thấy lịch hẹn."); return r.getString(1);
        }
    }
    private static void requireUnpaid(Connection c,String id) throws SQLException {
        require(!ChiTietLichHen_DAO.coThanhToan(c,id),"Lịch hẹn đã có thanh toán; không được sửa, hủy hoặc xóa.");
    }
    private static int validateBooking(Connection c,String id,LocalDateTime time,String kh,String tc,String nv,List<ChiTietLichHen> details) throws SQLException {
        require(time!=null && time.isAfter(LocalDateTime.now()),"Ngày giờ hẹn phải ở tương lai.");
        require(exists(c,"SELECT 1 FROM ThuCung t JOIN KhachHang k ON k.maKH=t.maKH WHERE t.maThuCung=? AND t.maKH=? AND t.trangThai=1 AND k.trangThai=1 AND k.maKH<>'KH000000000'",tc,kh),"Thú cưng không thuộc khách hàng hoặc đã ngừng quản lý.");
        require(exists(c,"SELECT 1 FROM NhanVien WHERE maNV=? AND trangThai=1 AND vaiTro=N'Chăm sóc'",nv),"Nhân viên chăm sóc không hoạt động.");
        require(details!=null&&!details.isEmpty(),"Chọn ít nhất một dịch vụ.");
        Set<String> used=new HashSet<>(); int total=0;
        for(ChiTietLichHen ct:details){
            require(ct!=null&&ct.getDichVu()!=null,"Dịch vụ không hợp lệ.");
            String dv=ct.getDichVu().getMaDV(); require(used.add(dv),"Dịch vụ bị trùng.");
            require(ct.getThoiGianDuKien()>0,"Thời gian dịch vụ phải lớn hơn 0.");
            text(ct.getGhiChuRieng(),255,false);
            require(exists(c,"SELECT 1 FROM DichVu WHERE maDV=? AND trangThai=1",dv),"Dịch vụ đã ngừng cung cấp.");
            total=Math.addExact(total,ct.getThoiGianDuKien());
        }
        require(!exists(c,"SELECT 1 FROM LichHen WHERE maLichHen<>? AND trangThai IN (N'Đã đặt',N'Đang thực hiện') AND (maNV=? OR maThuCung=?) AND ngayGioHen<? AND DATEADD(minute,tongThoiGianDuKien,ngayGioHen)>?",id==null?"":id,nv,tc,Timestamp.valueOf(time.plusMinutes(total)),Timestamp.valueOf(time)),"Trùng giờ của nhân viên hoặc thú cưng.");
        return total;
    }
    private static void insertDetails(Connection c,String id,List<ChiTietLichHen> details) throws SQLException {
        for(ChiTietLichHen ct:details) update(c,"INSERT INTO ChiTietLichHen(maLichHen,maDV,ghiChuRieng,thoiGianDuKien,trangThaiThanhToan) VALUES(?,?,?,?,0)",id,ct.getDichVu().getMaDV(),text(ct.getGhiChuRieng(),255,false),ct.getThoiGianDuKien());
    }
    private String create(Connection c,String id,LocalDateTime time,String kh,String tc,String nv,List<ChiTietLichHen> details) throws SQLException {
        int total=validateBooking(c,id,time,kh,tc,nv,details);
        String ma=id==null?next(c,"LichHen","maLichHen","LH"):id;
        require(ma.matches("LH\\d{9}"),"Mã lịch hẹn không hợp lệ.");
        update(c,"INSERT INTO LichHen(maLichHen,ngayGioHen,trangThai,tongThoiGianDuKien,maKH,maThuCung,maNV) VALUES(?,?,N'Đã đặt',?,?,?,?)",ma,Timestamp.valueOf(time),total,kh,tc,nv);
        insertDetails(c,ma,details); return ma;
    }
    public String themLichHen(LocalDateTime time,String kh,String tc,String nv,List<ChiTietLichHen> details){
        return tx(c -> create(c,null,time,kh,tc,nv,details));
    }
    public boolean createLichHen(String maLH,LocalDateTime ngayGioHen,String trangThai,int tongTGDK,String maKH,String maThuCung,String maNV,String maDV,String ghiChu){
        require(DA_DAT.equals(trangThai),"Lịch hẹn mới phải có trạng thái Đã đặt.");
        DichVu dv=new DichVu(); dv.setMaDV(maDV);
        ChiTietLichHen ct=new ChiTietLichHen(ghiChu,tongTGDK,null,dv);
        return tx(c -> {create(c,maLH,ngayGioHen,maKH,maThuCung,maNV,Collections.singletonList(ct));return true;});
    }
    public boolean capNhatLichHen(String id,LocalDateTime time,String kh,String tc,String nv,List<ChiTietLichHen> details){
        return tx(c -> {require(DA_DAT.equals(lockStatus(c,id)),"Chỉ sửa lịch đang ở trạng thái Đã đặt."); requireUnpaid(c,id);
            require(!exists(c,"SELECT 1 FROM LichSuChamSoc WHERE maLichHen=?",id),"Lịch đã có lịch sử chăm sóc.");
            int total=validateBooking(c,id,time,kh,tc,nv,details);
            update(c,"UPDATE LichHen SET ngayGioHen=?,tongThoiGianDuKien=?,maKH=?,maThuCung=?,maNV=? WHERE maLichHen=?",Timestamp.valueOf(time),total,kh,tc,nv,id);
            update(c,"DELETE FROM ChiTietLichHen WHERE maLichHen=?",id); insertDetails(c,id,details); return true;});
    }
    public boolean updateTrangThai(String id,String status){
        require(!HOAN_THANH.equals(status),"Hãy nhập cân nặng và ghi chú bằng chức năng hoàn thành lịch hẹn.");
        return tx(c -> {String old=lockStatus(c,id);
            if(old.equals(status)) return true;
            require(DA_DAT.equals(old)&&(DANG_THUC_HIEN.equals(status)||DA_HUY.equals(status))||DANG_THUC_HIEN.equals(old)&&DA_HUY.equals(status),"Không được chuyển trạng thái này.");
            if(DA_HUY.equals(status)) requireUnpaid(c,id);
            return update(c,"UPDATE LichHen SET trangThai=?,thoiDiemHoanThanh=NULL WHERE maLichHen=?",status,id)==1;});
    }
    public String hoanThanhLichHen(String id,BigDecimal canNang,String ghiChu){
        require(canNang!=null,"Phải nhập cân nặng thực tế.");
        BigDecimal w=weight(canNang.toPlainString(),true); String note=text(ghiChu,255,false);
        return tx(c -> {require(DANG_THUC_HIEN.equals(lockStatus(c,id)),"Chỉ hoàn thành lịch đang thực hiện.");
            require(exists(c,"SELECT 1 FROM ChiTietLichHen WHERE maLichHen=?",id),"Lịch chưa có dịch vụ.");
            require(!exists(c,"SELECT 1 FROM LichSuChamSoc WHERE maLichHen=?",id),"Lịch đã có lịch sử chăm sóc.");
            update(c,"UPDATE LichHen SET trangThai=N'Hoàn thành',thoiDiemHoanThanh=SYSDATETIME() WHERE maLichHen=?",id);
            String maLS=LichSuChamSoc_DAO.insert(c,id,w,note);
            update(c,"UPDATE ThuCung SET canNang=? WHERE maThuCung=(SELECT maThuCung FROM LichHen WHERE maLichHen=?)",w,id);
            return maLS;});
    }
    public boolean deleteLichHen(String id){
        return tx(c -> {String status=lockStatus(c,id); require(DA_DAT.equals(status)||DA_HUY.equals(status),"Không xóa lịch đang thực hiện hoặc đã hoàn thành.");
            requireUnpaid(c,id); require(!exists(c,"SELECT 1 FROM LichSuChamSoc WHERE maLichHen=?",id),"Lịch đã có lịch sử chăm sóc.");
            update(c,"DELETE FROM ChiTietLichHen WHERE maLichHen=?",id);
            return update(c,"DELETE FROM LichHen WHERE maLichHen=?",id)==1;});
    }
}
