package entity;

public class ChiTietLichHen {
    private String ghiChuRieng;
    private int thoiGianDuKien;
    private boolean trangThaiThanhToan;
    
    private LichHen lichHen;
    private DichVu dichVu;

    public ChiTietLichHen() {
    }

    public ChiTietLichHen(String ghiChuRieng, int thoiGianDuKien, LichHen lichHen, DichVu dichVu) {
        this.ghiChuRieng = ghiChuRieng;
        setThoiGianDuKien(thoiGianDuKien);
        this.lichHen = lichHen;
        this.dichVu = dichVu;
    }

    public String getGhiChuRieng() {
        return ghiChuRieng;
    }

    public void setGhiChuRieng(String ghiChuRieng) {
        this.ghiChuRieng = ghiChuRieng;
    }

    public int getThoiGianDuKien() {
        return thoiGianDuKien;
    }

    public void setThoiGianDuKien(int thoiGianDuKien) {
        if (thoiGianDuKien <= 0) throw new IllegalArgumentException("Thời gian dự kiến phải lớn hơn 0.");
        this.thoiGianDuKien = thoiGianDuKien;
    }

    public boolean isTrangThaiThanhToan() { return trangThaiThanhToan; }
    public void setTrangThaiThanhToan(boolean value) { this.trangThaiThanhToan = value; }

    public LichHen getLichHen() {
        return lichHen;
    }

    public void setLichHen(LichHen lichHen) {
        this.lichHen = lichHen;
    }

    public DichVu getDichVu() {
        return dichVu;
    }

    public void setDichVu(DichVu dichVu) {
        this.dichVu = dichVu;
    }
}