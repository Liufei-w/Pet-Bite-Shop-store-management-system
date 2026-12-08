package app;

import entity.NhanVien;
import entity.TaiKhoan;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Quản lý phiên đăng nhập hiện tại của người dùng trong toàn ứng dụng.
 */
public class UserSession {
    private static final UserSession INSTANCE = new UserSession();

    private static final Set<String> QUYEN_AN_CHU_CUA_HANG = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "BANHANG", "PETS", "APPOINTMENTS", "HISTORY")));

    private static final Set<String> QUYEN_THU_NGAN = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "DASHBOARD", "HOADON_PARENT", "BANHANG", "INVOICES", "CUSTOMERS", "PETS", "PRODUCT_TYPES", "PRODUCTS", "RETURNS")));

    private static final Set<String> QUYEN_CHAM_SOC = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "DASHBOARD", "CUSTOMERS", "PETS", "PRODUCT_TYPES", "PRODUCTS", "SERVICES", "APPOINTMENTS", "HISTORY")));

    private TaiKhoan taiKhoanHienTai;

    private UserSession() {
    }

    public static UserSession getInstance() {
        return INSTANCE;
    }

    public void setTaiKhoan(TaiKhoan taiKhoan) {
        this.taiKhoanHienTai = taiKhoan;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoanHienTai;
    }

    public NhanVien getNhanVien() {
        return taiKhoanHienTai != null ? taiKhoanHienTai.getNhanVien() : null;
    }

    public String getTenNguoiDung() {
        NhanVien nv = getNhanVien();
        if (nv != null) {
            return nv.getHoTen();
        }
        return taiKhoanHienTai != null ? taiKhoanHienTai.getTenDangNhap() : "";
    }

    public String getVaiTro() {
        NhanVien nv = getNhanVien();
        return nv != null && nv.getVaiTro() != null ? nv.getVaiTro() : "";
    }

    private boolean coVaiTro(String vaiTroCanKiemTra) {
        return vaiTroCanKiemTra.equalsIgnoreCase(getVaiTro().trim());
    }

    /** Chủ cửa hàng được xem và sử dụng mọi chức năng trong ứng dụng. */
    public boolean laChuCuaHang() {
        return coVaiTro("Chủ cửa hàng");
    }

    /**
     * Kiểm tra quyền truy cập vào từng màn hình / tab theo vai trò đăng nhập.
     */
    public boolean coQuyenTruyCap(String screenCode) {
        if (screenCode == null || !isLoggedIn()) {
            return false;
        }
        if (laChuCuaHang()) {
            return !QUYEN_AN_CHU_CUA_HANG.contains(screenCode);
        }
        if (coVaiTro("Thu ngân")) {
            return QUYEN_THU_NGAN.contains(screenCode);
        }
        if (coVaiTro("Chăm sóc")) {
            return QUYEN_CHAM_SOC.contains(screenCode);
        }
        return "DASHBOARD".equals(screenCode);
    }

    /** Kiểm tra người dùng hiện tại có phải Thu ngân hay không. */
    public boolean laThuNgan() {
        String vaiTro = getVaiTro();
        return vaiTro != null && "Thu ngân".equalsIgnoreCase(vaiTro.trim());
    }

    /** Kiểm tra người dùng hiện tại có phải nhân viên Chăm sóc hay không. */
    public boolean laChamSoc() {
        String vaiTro = getVaiTro();
        return vaiTro != null && "Chăm sóc".equalsIgnoreCase(vaiTro.trim());
    }

    public boolean isLoggedIn() {
        return taiKhoanHienTai != null;
    }

    public void clear() {
        this.taiKhoanHienTai = null;
    }
}
