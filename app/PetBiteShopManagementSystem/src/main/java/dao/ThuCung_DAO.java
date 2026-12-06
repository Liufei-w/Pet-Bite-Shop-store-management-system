package dao;
import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import static dao.PetData.*;
public class ThuCung_DAO {
    public ArrayList<Object[]> getAllThuCung(){return rows("SELECT t.maThuCung,t.tenThuCung,t.loai,t.giong,t.gioiTinh,t.ngaySinh,t.canNang,t.maKH,k.hoTen,k.soDienThoai,t.trangThai FROM ThuCung t JOIN KhachHang k ON k.maKH=t.maKH ORDER BY t.maThuCung DESC");}
    public String save(String id,String name,String type,String breed,String gender,LocalDate birth,BigDecimal w,String owner,boolean active){
        String n=text(name,50,true), l=text(type,50,true), b=text(breed,50,false);
        require(gender==null||java.util.Arrays.asList("Đực","Cái","Khác").contains(gender),"Giới tính không hợp lệ.");require(birth==null||!birth.isAfter(LocalDate.now()),"Ngày sinh không được ở tương lai.");if(w!=null)weight(w.toPlainString(),true);
        return tx(c->{if(active||id==null)require(exists(c,"SELECT 1 FROM KhachHang WHERE maKH=? AND trangThai=1 AND maKH<>'KH000000000'",owner),"Chủ sở hữu không hoạt động.");
            if(id==null){String x=next(c,"ThuCung","maThuCung","TC");update(c,"INSERT INTO ThuCung(maThuCung,tenThuCung,loai,giong,gioiTinh,ngaySinh,canNang,maKH,trangThai) VALUES(?,?,?,?,?,?,?,?,?)",x,n,l,b,gender,birth==null?null:Date.valueOf(birth),w,owner,active);return x;}
            if(!active)require(!exists(c,"SELECT 1 FROM LichHen WHERE maThuCung=? AND trangThai IN (N'Đã đặt',N'Đang thực hiện')",id),"Thú cưng còn lịch hẹn chưa kết thúc.");
            require(!exists(c,"SELECT 1 FROM LichHen WHERE maThuCung=? AND maKH<>?",id,owner),"Không đổi chủ sở hữu khi đã có lịch hẹn.");require(update(c,"UPDATE ThuCung SET tenThuCung=?,loai=?,giong=?,gioiTinh=?,ngaySinh=?,canNang=?,maKH=?,trangThai=? WHERE maThuCung=?",n,l,b,gender,birth==null?null:Date.valueOf(birth),w,owner,active,id)==1,"Không tìm thấy thú cưng.");return id;});
    }
    public boolean deleteThuCung(String id){return tx(c->{require(!exists(c,"SELECT 1 FROM LichHen WHERE maThuCung=?",id),"Thú cưng đã có lịch hẹn; hãy ngừng quản lý.");return update(c,"DELETE FROM ThuCung WHERE maThuCung=?",id)==1;});}
}
