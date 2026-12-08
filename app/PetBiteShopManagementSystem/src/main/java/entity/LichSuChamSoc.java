package entity;

import java.util.Objects;

public class LichSuChamSoc {
    private String maLichSuChamSoc;
    private double canNang;
    private String ghiChu;
    
    private ThuCung thuCung;
    private LichHen lichHen;

    public LichSuChamSoc() {
        super();
    }

    public LichSuChamSoc(String maLichSuChamSoc, double canNang, String ghiChu, ThuCung thuCung) {
        super();
        setMaLichSuChamSoc(maLichSuChamSoc);
        setCanNang(canNang);
        this.ghiChu = ghiChu;
        this.thuCung = thuCung;
    }

    public String getMaLichSuChamSoc() {
        return maLichSuChamSoc;
    }

    public void setMaLichSuChamSoc(String maLichSuChamSoc) {
        if (maLichSuChamSoc == null || maLichSuChamSoc.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã lịch sử chăm sóc không được để trống.");
        }
        this.maLichSuChamSoc = maLichSuChamSoc;
    }

    public double getCanNang() {
        return canNang;
    }

    public void setCanNang(double canNang) {
        if (!Double.isFinite(canNang) || canNang <= 0 || canNang > 999.99 || java.math.BigDecimal.valueOf(canNang).stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Cân nặng phải lớn hơn 0.");
        }
        this.canNang = canNang;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public ThuCung getThuCung() {
        return thuCung;
    }

    public void setThuCung(ThuCung thuCung) {
        this.thuCung = thuCung;
    }

    public LichHen getLichHen() { return lichHen; }
    public void setLichHen(LichHen lichHen) {
        this.lichHen = lichHen;
        if (lichHen != null) this.thuCung = lichHen.getThuCung();
    }

    public String getMaLS() { return getMaLichSuChamSoc(); }
    public void setMaLS(String maLS) { setMaLichSuChamSoc(maLS); }

    @Override
    public int hashCode() {
        return Objects.hash(maLichSuChamSoc);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LichSuChamSoc other = (LichSuChamSoc) obj;
        return Objects.equals(maLichSuChamSoc, other.maLichSuChamSoc);
    }

    @Override
    public String toString() {
        return "LichSuChamSoc [maLichSuChamSoc=" + maLichSuChamSoc + ", canNang=" + canNang 
                + ", ghiChu=" + ghiChu + "]";
    }
}