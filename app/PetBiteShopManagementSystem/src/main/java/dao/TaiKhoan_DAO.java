package dao;

import connectDB.ConnectDB;
import entity.NhanVien;
import entity.TaiKhoan;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TaiKhoan_DAO {

    public enum LoginStatus {
        SUCCESS,
        INVALID_CREDENTIALS,
        ACCOUNT_LOCKED,
        EMPLOYEE_INACTIVE,
        DATABASE_ERROR
    }

    public static class LoginResult {
        private final LoginStatus status;
        private final TaiKhoan taiKhoan;
        private final String message;

        public LoginResult(LoginStatus status, TaiKhoan taiKhoan, String message) {
            this.status = status;
            this.taiKhoan = taiKhoan;
            this.message = message;
        }

        public LoginStatus getStatus() {
            return status;
        }

        public TaiKhoan getTaiKhoan() {
            return taiKhoan;
        }

        public String getMessage() {
            return message;
        }

        public boolean isSuccess() {
            return status == LoginStatus.SUCCESS;
        }
    }

    public TaiKhoan_DAO() {
    }

    /**
     * Băm mật khẩu theo chuẩn SHA-256 (chuỗi hex 64 ký tự thường).
     */
    public static String hashPassword(String password) {
        if (password == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(64);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Thực hiện kiểm tra đăng nhập bằng tên đăng nhập và mật khẩu.
     */
    public LoginResult dangNhap(String tenDangNhap, String matKhau) {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            return new LoginResult(LoginStatus.INVALID_CREDENTIALS, null, "Vui lòng nhập tên đăng nhập!");
        }
        if (matKhau == null || matKhau.trim().isEmpty()) {
            return new LoginResult(LoginStatus.INVALID_CREDENTIALS, null, "Vui lòng nhập mật khẩu!");
        }

        String username = tenDangNhap.trim();
        String hashedPassword = hashPassword(matKhau);

        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        if (con == null) {
            return new LoginResult(LoginStatus.DATABASE_ERROR, null,
                    "Không thể kết nối đến cơ sở dữ liệu! Vui lòng kiểm tra SQL Server.");
        }

        String sql = "SELECT t.maTK, t.tenDangNhap, t.matKhau, t.trangThai AS tk_trangThai, "
                + "n.maNV, n.hoTen, n.soDienThoai, n.gioiTinh, n.ngaySinh, n.diaChi, n.vaiTro, n.trangThai AS nv_trangThai "
                + "FROM TaiKhoan t LEFT JOIN NhanVien n ON t.maNV = n.maNV WHERE t.tenDangNhap = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new LoginResult(LoginStatus.INVALID_CREDENTIALS, null,
                            "Tên đăng nhập hoặc mật khẩu không chính xác!");
                }

                String storedHash = rs.getString("matKhau");
                boolean tkTrangThai = rs.getBoolean("tk_trangThai");
                boolean passwordMatches = storedHash.equalsIgnoreCase(hashedPassword) || storedHash.equals(matKhau);
                if (!passwordMatches) {
                    return new LoginResult(LoginStatus.INVALID_CREDENTIALS, null,
                            "Tên đăng nhập hoặc mật khẩu không chính xác!");
                }
                if (!tkTrangThai) {
                    return new LoginResult(LoginStatus.ACCOUNT_LOCKED, null,
                            "Tài khoản của bạn đã bị khóa! Vui lòng liên hệ quản trị viên.");
                }

                NhanVien nv = null;
                String maNV = rs.getString("maNV");
                if (maNV != null) {
                    boolean nvTrangThai = rs.getBoolean("nv_trangThai");
                    if (!nvTrangThai) {
                        return new LoginResult(LoginStatus.EMPLOYEE_INACTIVE, null,
                                "Nhân viên đã ngừng làm việc tại hệ thống!");
                    }
                    Date ngaySinhSql = rs.getDate("ngaySinh");
                    LocalDate ngaySinh = ngaySinhSql != null ? ngaySinhSql.toLocalDate() : LocalDate.of(1990, 1, 1);
                    nv = new NhanVien(
                            maNV,
                            rs.getString("hoTen"),
                            rs.getString("soDienThoai"),
                            rs.getString("gioiTinh"),
                            ngaySinh,
                            rs.getString("diaChi"),
                            rs.getString("vaiTro"),
                            nvTrangThai);
                }

                TaiKhoan tk = new TaiKhoan(username, storedHash, tkTrangThai, rs.getString("maTK"), nv);
                return new LoginResult(LoginStatus.SUCCESS, tk, "Đăng nhập thành công!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new LoginResult(LoginStatus.DATABASE_ERROR, null,
                    "Lỗi kết nối cơ sở dữ liệu! Vui lòng thử lại sau.");
        }
    }

    public List<TaiKhoan> getAllTaiKhoan() {
        List<TaiKhoan> list = new ArrayList<>();
        Connection con = ConnectDB.getConnection();
        if (con == null) {
            return list;
        }

        String sql = "SELECT t.maTK, t.tenDangNhap, t.matKhau, t.trangThai, t.maNV, n.hoTen "
                + "FROM TaiKhoan t LEFT JOIN NhanVien n ON t.maNV = n.maNV";
        try (Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNV(rs.getString("maNV"));
                nv.setHoTen(rs.getString("hoTen"));
                list.add(new TaiKhoan(
                        rs.getString("tenDangNhap"),
                        rs.getString("matKhau"),
                        rs.getBoolean("trangThai"),
                        rs.getString("maTK"),
                        nv));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean themTaiKhoan(TaiKhoan tk) {
        Connection con = ConnectDB.getConnection();
        if (con == null) {
            return false;
        }

        String hashedPass = hashPassword(tk.getMatKhau());
        String sql = "INSERT INTO TaiKhoan (maTK, tenDangNhap, matKhau, trangThai, maNV) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tk.getMaTaiKhoan());
            ps.setString(2, tk.getTenDangNhap());
            ps.setString(3, hashedPass);
            ps.setBoolean(4, tk.isTrangThai());
            ps.setString(5, tk.getNhanVien() != null ? tk.getNhanVien().getMaNV() : null);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean capNhatTaiKhoan(String maNV, String matKhauMoi, boolean trangThai) {
        return capNhatTaiKhoan(maNV, null, matKhauMoi, trangThai);
    }

    public boolean capNhatTaiKhoan(String maNV, String tenDangNhapMoi, String matKhauMoi, boolean trangThai) {
        Connection con = ConnectDB.getConnection();
        if (con == null) {
            return false;
        }

        boolean doiUsername = tenDangNhapMoi != null && !tenDangNhapMoi.trim().isEmpty();
        boolean doiMatKhau = matKhauMoi != null && !matKhauMoi.trim().isEmpty();

        StringBuilder sql = new StringBuilder("UPDATE TaiKhoan SET ");
        if (doiUsername) {
            sql.append("tenDangNhap = ?, ");
        }
        if (doiMatKhau) {
            sql.append("matKhau = ?, ");
        }
        sql.append("trangThai = ? WHERE maNV = ?");

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            if (doiUsername) {
                ps.setString(idx++, tenDangNhapMoi.trim());
            }
            if (doiMatKhau) {
                ps.setString(idx++, hashPassword(matKhauMoi));
            }
            ps.setBoolean(idx++, trangThai);
            ps.setString(idx, maNV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean kiemTraTrungTenDangNhap(String tenDangNhap, String maNVHienTai) {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            return false;
        }
        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        if (con == null) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM TaiKhoan WHERE LOWER(tenDangNhap) = LOWER(?) AND maNV <> ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap.trim());
            ps.setString(2, maNVHienTai != null ? maNVHienTai : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Đổi mật khẩu cho tài khoản đang đăng nhập.
     */
    public String doiMatKhau(String tenDangNhap, String matKhauHienTai, String matKhauMoi) {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            return "Không xác định được tài khoản đang đăng nhập!";
        }
        if (matKhauHienTai == null || matKhauHienTai.isEmpty()) {
            return "Vui lòng nhập mật khẩu hiện tại!";
        }
        if (matKhauMoi == null || matKhauMoi.isEmpty()) {
            return "Vui lòng nhập mật khẩu mới!";
        }

        ConnectDB.getInstance();
        Connection con = ConnectDB.getConnection();
        if (con == null) {
            return "Không thể kết nối cơ sở dữ liệu!";
        }

        String sqlSelect = "SELECT matKhau FROM TaiKhoan WHERE tenDangNhap = ?";
        try (PreparedStatement psSelect = con.prepareStatement(sqlSelect)) {
            psSelect.setString(1, tenDangNhap.trim());
            try (ResultSet rs = psSelect.executeQuery()) {
                if (!rs.next()) {
                    return "Không tìm thấy tài khoản trong hệ thống!";
                }
                String storedHash = rs.getString("matKhau");
                String hashedCurrent = hashPassword(matKhauHienTai);
                boolean matched = storedHash != null
                        && (storedHash.equalsIgnoreCase(hashedCurrent) || storedHash.equals(matKhauHienTai));
                if (!matched) {
                    return "Mật khẩu hiện tại không chính xác!";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Lỗi hệ thống khi kiểm tra mật khẩu: " + e.getMessage();
        }

        String sqlUpdate = "UPDATE TaiKhoan SET matKhau = ? WHERE tenDangNhap = ?";
        try (PreparedStatement psUpdate = con.prepareStatement(sqlUpdate)) {
            psUpdate.setString(1, hashPassword(matKhauMoi));
            psUpdate.setString(2, tenDangNhap.trim());
            if (psUpdate.executeUpdate() > 0) {
                return null;
            }
            return "Không thể cập nhật mật khẩu. Vui lòng thử lại!";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Lỗi hệ thống khi cập nhật mật khẩu: " + e.getMessage();
        }
    }

    public String generateNextMaTK() {
        String prefix = "TK" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        Connection con = ConnectDB.getConnection();
        if (con == null) {
            return prefix + "001";
        }

        String sql = "SELECT MAX(maTK) AS maxMa FROM TaiKhoan WHERE maTK LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String maxMa = rs.getString("maxMa");
                    if (maxMa != null && maxMa.length() >= prefix.length() + 3) {
                        String tail = maxMa.substring(prefix.length());
                        if (tail.matches("\\d+")) {
                            int stt = Integer.parseInt(tail) + 1;
                            return prefix + String.format("%03d", stt);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prefix + "001";
    }
}
