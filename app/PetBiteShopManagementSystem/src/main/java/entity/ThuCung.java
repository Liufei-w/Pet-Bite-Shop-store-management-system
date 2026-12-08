package entity;

import java.util.ArrayList;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Objects;

public class ThuCung {
    private String maThuCung;
    private String tenThuCung;
    private String loai;
    private String giong;
    private String gioiTinh;
    private BigDecimal canNang;
    private LocalDate ngaySinh;
    private String trangThai;

    private KhachHang khachHang;
    private ArrayList<LichSuChamSoc> dsLichSuChamSoc;

    public ThuCung() {
        super();
        this.dsLichSuChamSoc = new ArrayList<>();
    }

    public ThuCung(String maThuCung) {
        super();
        this.maThuCung = maThuCung;
        this.dsLichSuChamSoc = new ArrayList<>();
    }

    public ThuCung(String maThuCung, String tenThuCung, String loai, String giong, 
                   String gioiTinh, double canNang, String trangThai, KhachHang khachHang) {
        super();
        setMaThuCung(maThuCung);
        setTenThuCung(tenThuCung);
        setLoai(loai);
        setGiong(giong);
        setGioiTinh(gioiTinh);
        setCanNang(canNang);
        setTrangThai(trangThai);
        this.khachHang = khachHang;
        this.dsLichSuChamSoc = new ArrayList<>();
    }

    public String getMaThuCung() {
        return maThuCung;
    }

    public void setMaThuCung(String maThuCung) {
        if (maThuCung == null || maThuCung.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã thú cưng không được để trống.");
        }
        this.maThuCung = maThuCung;
    }

    public String getTenThuCung() {
        return tenThuCung;
    }

    public void setTenThuCung(String tenThuCung) {
        if (tenThuCung == null || tenThuCung.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên thú cưng không được để trống.");
        }
        this.tenThuCung = tenThuCung.trim();
    }

    public String getLoai() {
        return loai;
    }

    public void setLoai(String loai) {
        this.loai = loai;
    }

    public String getGiong() {
        return giong;
    }

    public void setGiong(String giong) {
        this.giong = giong;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public double getCanNang() {
        return canNang == null ? 0.0 : canNang.doubleValue();
    }

    public void setCanNang(double canNang) {
        if (!Double.isFinite(canNang) || canNang < 0) {
            throw new IllegalArgumentException("Cân nặng không hợp lệ.");
        }
        setCanNangDecimal(canNang == 0 ? null : BigDecimal.valueOf(canNang));
    }

    public BigDecimal getCanNangDecimal() { return canNang; }

    public void setCanNangDecimal(BigDecimal value) {
        if (value != null && (value.signum() <= 0 || value.compareTo(new BigDecimal("999.99")) > 0
                || value.stripTrailingZeros().scale() > 2)) {
            throw new IllegalArgumentException("Cân nặng phải từ 0.01 đến 999.99 kg, tối đa 2 số lẻ.");
        }
        this.canNang = value;
    }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) {
        if (ngaySinh != null && ngaySinh.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày sinh không được ở tương lai.");
        }
        this.ngaySinh = ngaySinh;
    }

    public boolean isDangQuanLy() { return "Đang quản lý".equals(trangThai); }
    public void setDangQuanLy(boolean active) {
        this.trangThai = active ? "Đang quản lý" : "Ngừng quản lý";
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public ArrayList<LichSuChamSoc> getDsLichSuChamSoc() {
        return dsLichSuChamSoc;
    }

    public void addLichSuChamSoc(LichSuChamSoc lichSu) {
        if (lichSu != null) {
            this.dsLichSuChamSoc.add(lichSu);
            lichSu.setThuCung(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(maThuCung);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ThuCung other = (ThuCung) obj;
        return Objects.equals(maThuCung, other.maThuCung);
    }

    @Override
    public String toString() {
        String tenKhach = (khachHang == null) ? "?" : khachHang.getHoTen();
        return "ThuCung [maThuCung=" + maThuCung + ", tenThuCung=" + tenThuCung 
                + ", loai=" + loai + ", canNang=" + canNang + ", chuNhan=" + tenKhach + "]";
    }
}