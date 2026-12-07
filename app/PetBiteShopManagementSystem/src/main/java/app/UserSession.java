package app;

import entity.NhanVien;
import entity.TaiKhoan;

/**
 * Quản lý phiên đăng nhập hiện tại của người dùng trong toàn ứng dụng.
 */
public class UserSession {
    private static UserSession instance;
    private TaiKhoan taiKhoanHienTai;

    private UserSession() {
    }

    public static synchronized UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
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
        if (taiKhoanHienTai != null && taiKhoanHienTai.getNhanVien() != null) {
            return taiKhoanHienTai.getNhanVien().getHoTen();
        }
        if (taiKhoanHienTai != null) {
            return taiKhoanHienTai.getTenDangNhap();
        }
        return "Khách";
    }

    public String getVaiTro() {
        if (taiKhoanHienTai != null && taiKhoanHienTai.getNhanVien() != null) {
            return taiKhoanHienTai.getNhanVien().getVaiTro();
        }
        return "Nhân viên";
    }

    /** Chủ cửa hàng được xem và sử dụng mọi chức năng trong ứng dụng. */
    public boolean laChuCuaHang() {
        String vaiTro = getVaiTro();
        return vaiTro != null && "Chủ cửa hàng".equalsIgnoreCase(vaiTro.trim());
    }

    /** Kiểm tra tài khoản hiện tại có vai trò Thu ngân hay không. */
    public boolean laThuNgan() {
        String vaiTro = getVaiTro();
        return vaiTro != null && "Thu ngân".equalsIgnoreCase(vaiTro.trim());
    }

    /** Kiểm tra tài khoản hiện tại có vai trò Nhân viên chăm sóc hay không. */
    public boolean laNhanVienChamSoc() {
        String vaiTro = getVaiTro();
        return vaiTro != null && "Chăm sóc".equalsIgnoreCase(vaiTro.trim());
    }

    /**
     * Kiểm tra quyền truy cập vào từng màn hình / tab theo vai trò đăng nhập.
     * - Chủ cửa hàng: toàn quyền tất cả các tab.
     * - Thu ngân: không thấy/dùng Dịch vụ, Nhân viên, Loại sản phẩm, Sản phẩm,
     *   Thống kê & báo cáo, Lịch hẹn, Lịch sử chăm sóc.
     * - Chăm sóc: không thấy/dùng Dịch vụ, Nhân viên, Loại sản phẩm, Sản phẩm,
     *   Thống kê & báo cáo, Lập hóa đơn (Bán hàng), Tra cứu hóa đơn, Phiếu trả hàng.
     */
    public boolean coQuyenTruyCap(String screenCode) {
        if (screenCode == null) {
            return false;
        }
        if (!isLoggedIn()) {
            return "DASHBOARD".equals(screenCode);
        }
        if (laChuCuaHang()) {
            return true;
        }
        if (laThuNgan()) {
            switch (screenCode) {
                case "DASHBOARD":
                case "HOADON_PARENT":
                case "BANHANG":
                case "INVOICES":
                case "CUSTOMERS":
                case "PETS":
                case "RETURNS":
                    return true;
                default:
                    return false;
            }
        }
        if (laNhanVienChamSoc()) {
            switch (screenCode) {
                case "DASHBOARD":
                case "CUSTOMERS":
                case "PETS":
                case "APPOINTMENTS":
                case "HISTORY":
                    return true;
                default:
                    return false;
            }
        }
        return "DASHBOARD".equals(screenCode);
    }

    public boolean isLoggedIn() {
        return taiKhoanHienTai != null;
    }

    public void clear() {
        this.taiKhoanHienTai = null;
    }
}
