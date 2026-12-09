package dao;

import entity.KhachHang;

import java.util.ArrayList;

import static dao.PetData.*;

public class KhachHang_DAO {

    private static final String COL =
            "maKH, hoTen, soDienThoai, gioiTinh, diaChi, trangThai";

    private KhachHang map(Object[] a) {
        return new KhachHang(
                (String) a[0],
                (String) a[1],
                (String) a[2],
                (String) a[3],
                (String) a[4],
                (Boolean) a[5]
        );
    }

    public ArrayList<KhachHang> getAllKhachHang() {
        ArrayList<KhachHang> out = new ArrayList<>();

        for (Object[] a : rows(
                "SELECT " + COL + " FROM KhachHang ORDER BY maKH DESC"
        )) {
            out.add(map(a));
        }

        return out;
    }

    public KhachHang getKhachHangTheoSDT(String sdt) {
        if (sdt == null) {
            return null;
        }

        ArrayList<Object[]> a = rows(
                "SELECT " + COL + " FROM KhachHang WHERE soDienThoai = ? OR maKH = ?",
                sdt.trim(),
                sdt.trim()
        );

        return a.isEmpty() ? null : map(a.get(0));
    }

    private void validate(KhachHang k) {
        text(k.getHoTen(), 50, true);
        text(k.getDiaChi(), 200, false);

        require(
                k.getSoDienThoai() != null
                && k.getSoDienThoai().matches("0[35789]\\d{8}"),
                "Số điện thoại không hợp lệ."
        );
    }

    public boolean createKhachHang(KhachHang k) {
        validate(k);

        return tx(c -> update(
                c,
                "INSERT INTO KhachHang (" + COL + ") VALUES (?,?,?,?,?,?)",
                k.getMaKH(),
                k.getHoTen(),
                k.getSoDienThoai(),
                k.getGioiTinh(),
                k.getDiaChi(),
                k.isTrangThai()
        ) == 1);
    }

    public String themKhachHang(
            String name,
            String phone,
            String gender,
            String address
    ) {
        return tx(c -> {
            String id = next(c, "KhachHang", "maKH", "KH");

            KhachHang k = new KhachHang(
                    id,
                    text(name, 50, true),
                    phone,
                    gender,
                    text(address, 200, false),
                    true
            );

            validate(k);

            update(
                    c,
                    "INSERT INTO KhachHang (" + COL + ") VALUES (?,?,?,?,?,1)",
                    id,
                    k.getHoTen(),
                    phone,
                    gender,
                    k.getDiaChi()
            );

            return id;
        });
    }

    public boolean capNhatKhachHang(KhachHang k) {
        validate(k);

        return tx(c -> {
            require(
                    !"KH000000000".equals(k.getMaKH()),
                    "Không sửa khách vãng lai."
            );

            if (!k.isTrangThai()) {
                require(
                        !exists(
                                c,
                                "SELECT 1 FROM ThuCung WHERE maKH=? AND trangThai=1",
                                k.getMaKH()
                        ),
                        "Hãy ngừng quản lý thú cưng trước."
                );
            }

            return update(
                    c,
                    "UPDATE KhachHang SET hoTen=?, soDienThoai=?, gioiTinh=?, "
                    + "diaChi=?, trangThai=? WHERE maKH=?",
                    k.getHoTen(),
                    k.getSoDienThoai(),
                    k.getGioiTinh(),
                    k.getDiaChi(),
                    k.isTrangThai(),
                    k.getMaKH()
            ) == 1;
        });
    }

    public boolean deleteKhachHang(String id) {
        return tx(c -> {
            require(
                    !"KH000000000".equals(id),
                    "Không xóa khách vãng lai."
            );

            require(
                    !exists(c, "SELECT 1 FROM ThuCung WHERE maKH=?", id)
                    && !exists(c, "SELECT 1 FROM HoaDon WHERE maKH=?", id),
                    "Khách hàng có dữ liệu liên kết; hãy ngừng hoạt động."
            );

            return update(
                    c,
                    "DELETE FROM KhachHang WHERE maKH=?",
                    id
            ) == 1;
        });
    }

    public int demSoLuongKhachHangTrongNgay(String yymmdd) {
        return ((Number) rows(
                "SELECT COUNT(*) FROM KhachHang WHERE maKH LIKE ?",
                "KH" + yymmdd + "%"
        ).get(0)[0]).intValue();
    }

}
