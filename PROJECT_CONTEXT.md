# PROJECT_CONTEXT — PET BITE SHOP STORE MANAGEMENT SYSTEM

> Tài liệu bối cảnh dự án (Project Context) được tạo bằng cách đọc trực tiếp source code.
> Không suy đoán chức năng; những chỗ chưa xác minh được đều ghi rõ **"Chưa xác định"**.
> Không chứa API key / mật khẩu / token / thông tin nhạy cảm.

---

## 1. Project Overview

- **Tên dự án:** PET BITE SHOP STORE MANAGEMENT SYSTEM (Application Development).
- **Mục tiêu:** Phần mềm **desktop** quản lý cửa hàng thú cưng: khách hàng, thú cưng, sản phẩm, loại sản phẩm, dịch vụ, lịch hẹn chăm sóc, bán hàng – thanh toán, hóa đơn, phiếu trả hàng, nhân viên, tài khoản và thống kê.
- **Loại ứng dụng:** Ứng dụng desktop Java (Swing), **không phải** web app; không có frontend/backend tách rời theo mô hình client–server.
- **Ngôn ngữ giao diện:** Tiếng Việt.
- **Entry point:** `src/main/java/app/Main.java` → mở màn hình đăng nhập `LoginFrame`.
- **Cấu trúc gốc repo:**
  - `app/PetBiteShopManagementSystem/` — toàn bộ source code (Maven + Eclipse).
  - `Others/` — thư mục tài liệu/hình ảnh (chứa `File_tai_lieu/`, `IMG/`).
  - `README.md` — chỉ có tiêu đề dự án.
  - 2 file `.docx` (First Plan, REPORT V3) — tài liệu Word, **không đọc được nội dung** trong phiên phân tích này (Chưa xác định chi tiết).
  - `.github/modernize/java-upgrade/` — script/hook của công cụ nâng cấp Java (không phải CI/CD).

---

## 2. Technology Stack

| Thành phần | Công nghệ | Bằng chứng |
|---|---|---|
| Ngôn ngữ | Java (release 21) | `pom.xml` (`maven.compiler.release=21`), `.classpath` (JavaSE-21) |
| UI | Java Swing (AWT) | `javax.swing.*`, `java.awt.*` trong toàn bộ package `view` |
| Build | Apache Maven + Eclipse (m2e) | `pom.xml`, `.project`, `.classpath`, `.settings/` |
| Database | Microsoft SQL Server | `SQLTablePetBite.sql`, driver `mssql-jdbc` |
| JDBC driver | `com.microsoft.sqlserver:mssql-jdbc:12.10.0.jre11` | `pom.xml` |
| Driver cục bộ | `libs/sqljdbc42.jar` | `.classpath`, thư mục `libs/` |
| QR / Barcode | ZXing (`core-3.5.3.jar`, `javase-3.5.2.jar`) | `libs/core-3.5.3.jar`, `libs/zxing-javase-3.5.3.jar`, import `com.google.zxing.*` trong `BanHangPanel`, `PayOSQrDialog` |
| Thanh toán | Tích hợp **PayOS** qua **payOS Java SDK 2.0.1** (`vn.payos:payos-java`) | `view/PayOSQrDialog.java` (modal Swing), `view/BanHangPanel.java` dùng SDK tạo QR, `PayOS.paymentRequests().create()` + `.get(orderCode)` |
| Xuất Excel | Tự cài đặt bằng Swing (không dùng thư viện POI) | `ThongKePanel` (nút "Xuất Excel") — **cơ chế cụ thể: Chưa xác định đầy đủ** |

**Dependencies quan trọng:**
- `mssql-jdbc` (khai báo trong `pom.xml`).
- `payos-java:2.0.1` + transitive: `okhttp:4.12.0`, `okio:2.10.0`, `kotlin-stdlib:1.9.25`, `logging-interceptor:4.12.0`, `jackson-databind:2.20.0`, `jackson-core:2.20.0`, `jackson-annotations:2.19.0` (khai báo trong `pom.xml` + JAR trong `libs/`).
- `sqljdbc42.jar`, `core-3.5.3.jar`, `zxing-javase-3.5.3.jar` (khai báo trong `.classpath`/`run.bat`, **không** khai báo trong `pom.xml` → build bằng Maven thuần có thể thiếu 2 jar này; xem Known Issues).

---

## 3. Project Structure

```
D:\PTUD
├─ README.md
├─ PROJECT_CONTEXT.md                (tài liệu này)
├─ .gitignore
├─ .github/modernize/java-upgrade/   (hook nâng cấp Java, không phải CI)
├─ Others/  (File_tai_lieu/, IMG/)
├─ [Nhom10_...docx]                  (tài liệu Word — chưa đọc)
└─ app/PetBiteShopManagementSystem/
   ├─ pom.xml                        (Maven, Java 21, mssql-jdbc)
   ├─ .classpath / .project / .settings/   (cấu hình Eclipse)
   ├─ libs/  (core-3.5.3.jar, sqljdbc42.jar, zxing-javase-3.5.3.jar, payos-java-2.0.1.jar, okhttp-4.12.0.jar, okio-2.10.0.jar, logging-interceptor-4.12.0.jar, jackson-databind-2.20.0.jar, jackson-core-2.20.0.jar, jackson-annotations-2.19.0.jar, kotlin-stdlib-1.9.25.jar)
   ├─ target/  (classes, jar đã build sẵn)
   └─ src/
      ├─ main/java/
      │  ├─ app/         (Main, NavigationController, UserSession)
      │  ├─ connectDB/   (ConnectDB — kết nối SQL Server)
      │  ├─ dao/         (8 lớp truy cập dữ liệu)
      │  ├─ database/    (SQLTablePetBite.sql, PetBite_SeedData_Full.sql)
      │  ├─ entity/      (15 thực thể + template.java)
      │  ├─ view/        (các màn hình/dialog Swing)
      │  └─ resources/   (Logo.png, logo_cua_hang.png)
      └─ test/java/      (TRỐNG — chưa có test)
```

**Vai trò từng module (package):**

- **`app`** — điều phối ứng dụng:
  - `Main`: entry point, bật `LoginFrame`.
  - `NavigationController`: chuyển màn hình bằng `CardLayout`, cập nhật tiêu đề sidebar/header.
  - `UserSession`: singleton lưu phiên đăng nhập (tài khoản, nhân viên, vai trò), có `laChuCuaHang()`.
- **`connectDB`** — `ConnectDB`: singleton giữ 1 `Connection` tĩnh tới SQL Server (URL/user/password **hard-code** trong file — xem Known Issues).
- **`dao`** — tầng truy cập dữ liệu (JDBC, PreparedStatement, transaction):
  - `TaiKhoan_DAO` (đăng nhập, hash SHA-256, thêm/sửa tài khoản, có **fallback** tài khoản mẫu khi mất DB),
  - `NhanVien_DAO`, `KhachHang_DAO`, `SanPham_DAO`, `LoaiSanPham_DAO`, `LichHen_DAO`, `HoaDon_DAO`, `PhieuTraHang_DAO`, `ThongKe_DAO`.
- **`entity`** — POJO tương ứng bảng DB, có kiểm tra ràng buộc trong setter (mã, SĐT, tuổi ≥ 18, giá > 0…).
- **`view`** — toàn bộ giao diện Swing (panel/dialog/frame) + `AppTheme` (màu/font) + `PayOSQrDialog` (modal QR VietQR).
- **`database`** — 2 file SQL: tạo schema và seed dữ liệu mẫu.

---

## 4. System Architecture

### 4.1 Tổng thể
Ứng dụng **1 tiến trình desktop**, kiến trúc phân lớp đơn giản:

```
[ LoginFrame ] --(đăng nhập)--> [ MainFrame ]
                                   │  BorderLayout
             ┌─────────────────────┼─────────────────────┐
        [SidebarPanel]        [HeaderPanel]        [contentPanel: CardLayout]
       (menu điều hướng)     (tiêu đề/avatar)      (các màn hình chức năng)
                                   │
                                   ▼
                            [ NavigationController ]
                                   │ cardLayout.show(code)
                                   ▼
        [ Dashboard / Customers / Products / Services / Appointments /
          History / BanHang / Invoices / Employees / ThongKe ... ]
                                   │
                                   ▼
                             [ DAO ]  (JDBC)
                                   │
                                   ▼
                          [ SQL Server: PetBite ]
```

- **Không có tầng service riêng** (một số getter DAO nhận `Connection` để phục vụ transaction, nhưng không có lớp Service độc lập).
- **Không có API REST nội bộ**; giao tiếp module là gọi hàm Java trực tiếp (in-process).

### 4.2 "Frontend" (giao diện)
- Gồm `MainFrame` (khung chính) + `SidebarPanel` (menu) + `HeaderPanel` + `contentPanel` (CardLayout chứa từng màn hình).
- Điều hướng: `NavigationController.switchScreen(code)` → `CardLayout.show(...)` + cập nhật menu active + tiêu đề.
- Các màn hình đăng ký trong `MainFrame` (xem mục Core Features).

### 4.3 "Backend" (xử lý nghiệp vụ)
- Nằm trong DAO + entity (validate trong setter + logic nghiệp vụ như `HoaDon.tinhTongThanhTien`, `kiemTraThanhToan`, `SanPham.capNhatSoLuongTon`).
- Kết nối DB qua `ConnectDB.getConnection()` (connection tĩnh dùng chung).

### 4.4 API & giao tiếp module
- **API nội bộ:** không có (không có HTTP server, không có endpoint REST). "API Documentation" ở mục 7 mô tả lớp DAO + tích hợp PayOS bên ngoài.
- **Giao tiếp:** View → DAO → JDBC → SQL Server; View ↔ View qua `UserSession` (singleton) và `NavigationController`.

### 4.5 Database & quan hệ
- Xem mục 5 (Database Design).

### 4.6 Luồng xử lý dữ liệu (điển hình – bán hàng)
1. `BanHangPanel` (POS) chọn khách hàng (hoặc khách vãng lai), thêm sản phẩm/dịch vụ vào giỏ tạm.
2. Chuyển sang màn hình thanh toán → chọn tiền mặt / chuyển khoản (PayOS sinh QR).
3. `HoaDon_DAO.themHoaDon(...)` chạy **transaction**: insert `HoaDon`, insert `ChiTietHoaDon_SanPham`, **trừ tồn kho** `SanPham`, insert `ChiTietHoaDon_DichVu`, cập nhật `ChiTietLichHen.trangThaiThanhToan`; commit/rollback.
4. `ThongKe_DAO` đọc dữ liệu để tổng hợp báo cáo.

---

## 5. Database Design

- **Hệ quản trị:** SQL Server, database `PetBite`, collation `Vietnamese_CI_AS`.
- **Định dạng mã:** `tiền tố + YYMMDD + XXX` (9 chữ số), kiểm tra bằng CHECK (`LIKE 'SP[0-9]...'`).
- **VAT:** mặc định 10% (`thueSuat`), `tienThue` và `tongTien` là **cột tính toán (computed persisted)**.

### 5.1 Danh sách bảng (15 bảng)
1. `LoaiSanPham` (PK `maLoaiSP`)
2. `KhachHang` (PK `maKH`, UNIQUE `soDienThoai`)
3. `DichVu` (PK `maDV`)
4. `NhanVien` (PK `maNV`, UNIQUE `soDienThoai`, `vaiTro` ∈ {Thu ngân, Chăm sóc, Chủ cửa hàng})
5. `TaiKhoan` (PK `maTK`, UNIQUE `tenDangNhap`, UNIQUE `maNV`, FK→`NhanVien`; `matKhau` lưu **hash**)
6. `SanPham` (PK `maSP`, FK→`LoaiSanPham`; `giaBan = giaNhap + tienLoi` computed)
7. `ThuCung` (PK `maThuCung`, FK→`KhachHang`; UNIQUE `(maThuCung, maKH)`)
8. `LichHen` (PK `maLichHen`, FK→`ThuCung(maThuCung,maKH)`, FK→`NhanVien`; `trangThai` ∈ {Đã đặt, Đang thực hiện, Hoàn thành, Đã hủy})
9. `ChiTietLichHen` (PK `(maLichHen, maDV)`, FK→`LichHen`, FK→`DichVu`)
10. `LichSuChamSoc` (PK `maLS`, UNIQUE `maLichHen`, FK→`LichHen`)
11. `HoaDon` (PK `maHD`, FK→`KhachHang`, FK→`NhanVien`; `trangThai` luôn "Đã thanh toán"; `phuongThucTT` ∈ {Tiền mặt, Chuyển khoản})
12. `ChiTietHoaDon_SanPham` (PK `(maHD, maSP)`, FK→`HoaDon`, FK→`SanPham`; `thanhTien` computed)
13. `ChiTietHoaDon_DichVu` (PK `(maHD, maLichHen, maDV)`, FK→`HoaDon`, FK→`ChiTietLichHen(maLichHen,maDV)`)
14. `PhieuTraHang` (PK `maPhieuTra`, FK→`HoaDon`, FK→`NhanVien` (người lập/duyệt); nhiều CHECK phức tạp về duyệt/hoàn tất)
15. `ChiTietPhieuTraHang` (PK `(maPhieuTra, maSP, tinhTrang)`, FK→`PhieuTraHang(maPhieuTra,maHD)`, FK→`ChiTietHoaDon_SanPham(maHD,maSP)`)

### 5.2 Quan hệ chính
- `KhachHang 1—N ThuCung`, `KhachHang 1—N HoaDon`, `NhanVien 1—N HoaDon`.
- `LoaiSanPham 1—N SanPham`.
- `LichHen N—1 KhachHang`, `LichHen N—1 NhanVien`, `LichHen 1—N ChiTietLichHen`, `DichVu 1—N ChiTietLichHen`.
- `HoaDon 1—N ChiTietHoaDon_SanPham`, `HoaDon 1—N ChiTietHoaDon_DichVu`, `HoaDon 1—N PhieuTraHang`.
- `LichHen 1—1 LichSuChamSoc` (UNIQUE `maLichHen`).

### 5.3 Index
Có 13 index (FK lookups, `HoaDon(ngayLap)` INCLUDE, `PhieuTraHang(trangThai, thoiDiemHoanTat)`, v.v.) — xem cuối `SQLTablePetBite.sql`.

### 5.4 Dữ liệu mẫu
`PetBite_SeedData_Full.sql`: seed danh mục, khách hàng, dịch vụ, nhân viên, tài khoản (mật khẩu chung đã hash SHA-256), sản phẩm, thú cưng, lịch hẹn, hóa đơn, phiếu trả hàng. Có tài khoản mẫu bị khóa và nhân viên đã nghỉ để test các nhánh lỗi.

---

## 6. Core Features

> Phân biệt rõ: **Đã triển khai (có code)** vs **Placeholder/dang dở** vs **Chỉ là UI tĩnh (mock, chưa nối DB)**.

Các màn hình đăng ký trong `MainFrame` (mã screen → panel):

| Mã màn hình | Panel | Trạng thái |
|---|---|---|
| `DASHBOARD` | `DashboardPanel` | **UI tĩnh** — số liệu hard-code (124/12/48/5), chưa nối DB |
| `CUSTOMERS` | `CustomerManagementPanel` | **UI tĩnh (mock)** — bảng dữ liệu mẫu cứng, chưa gọi `KhachHang_DAO` |
| `PETS` | `PlaceholderPanel("QUẢN LÝ THÚ CƯNG")` | **Dang dở** — màn hình trống |
| `PRODUCT_TYPES` | `ProductTypeManagementPanel` (+ `AddProductTypeDialog`, `UpdateProductTypeDialog`) | **Đã triển khai** (gọi `LoaiSanPham_DAO`) |
| `PRODUCTS` | `ProductManagementPanel` (+ `AddProductDialog`, `UpdateProductDialog`) | **Đã triển khai** (gọi `SanPham_DAO`) |
| `SERVICES` | `ServiceManagementPanel` | **Đã triển khai** (quản lý dịch vụ) |
| `APPOINTMENTS` | `AppointmentManagementPanel` | **Đã triển khai** (gọi `LichHen_DAO`) |
| `HISTORY` | `CareHistoryManagementPanel` | **Đã triển khai** (lịch sử chăm sóc) |
| `BANHANG` | `BanHangPanel` | **Đã triển khai** (POS + thanh toán + PayOS/QR) |
| `INVOICES` | `InvoiceManagementPanel` | **Đã triển khai** (tra cứu/lọc hóa đơn, `HoaDon_DAO`) |
| `RETURNS` | `ReturnManagementPanel` | **Đã triển khai** (phiếu trả hàng & hoàn tiền: tạo/duyệt/từ chối/hoàn tất, hoàn tồn cho hàng nguyên vẹn) |
| `EMPLOYEES` | `EmployeeManagementPanel` (+ `EmployeeAddPanel`, `EmployeeUpdatePanel`, `AccountUpdatePanel`) | **Đã triển khai** (gọi `NhanVien_DAO`, `TaiKhoan_DAO`) |
| `STAT_REVENUE` / `STAT_PRODUCTS` / `STAT_SERVICES` / `STAT_INVENTORY` | `ThongKePanel(code)` | **Đã triển khai** (gọi `ThongKe_DAO`) |

**Chức năng đã hoàn thành (có bằng chứng code):**
- Đăng nhập + phân quyền cơ bản theo vai trò (`UserSession.laChuCuaHang()`), hash mật khẩu SHA-256, chặn tài khoản khóa / nhân viên nghỉ.
- Quản lý loại sản phẩm, sản phẩm (CRUD + transaction + sinh mã + trừ/cộng tồn).
- Quản lý dịch vụ, lịch hẹn (tạo/đổi trạng thái/xóa, transaction), lịch sử chăm sóc.
- Bán hàng POS: tìm sản phẩm/dịch vụ/khách, tính tiền, VAT 10%, tiền thừa, in QR thanh toán, tự động kiểm tra trạng thái PayOS, lưu hóa đơn (transaction, trừ tồn kho, đánh dấu dịch vụ đã thanh toán).
- Tra cứu/lọc hóa đơn (theo từ khóa, mốc thời gian, khoảng ngày) + xem chi tiết hóa đơn (dialog chỉ đọc).
- Quản lý nhân viên + tài khoản (thêm/sửa/đổi trạng thái, sinh mã).
- Thống kê: doanh thu (biểu đồ cột + KPI + phân trang 10 dòng), số lượng sản phẩm, lượt dịch vụ, tồn kho.

**Chức năng dang dở / chưa nối:**
- `PETS` (quản lý thú cưng) là `PlaceholderPanel` dù schema + entity đã có.
- `CUSTOMERS` và `DASHBOARD`: chỉ hiển thị dữ liệu tĩnh/mock, chưa truy vấn DB.
- Màn hình `PROFILE` ("Cá nhân" ở footer sidebar) **được gọi nhưng chưa đăng ký** trong `MainFrame` → bấm vào không chuyển màn hình (lỗi điều hướng).
- `ACCOUNTS` có tiêu đề trong `NavigationController` nhưng **không có panel** đăng ký (không truy cập được từ menu chính).

---

## 7. API Documentation

- **API nội bộ (REST/HTTP):** **Chưa xác định / Không có.** Đây là ứng dụng desktop, không tồn tại server API.
- **Tầng truy cập dữ liệu (DAO) — "hợp đồng" chính giữa View và DB:**

| Lớp DAO | Hàm tiêu biểu | Mô tả |
|---|---|---|
| `TaiKhoan_DAO` | `dangNhap(user,pass)`, `getAllTaiKhoan()`, `themTaiKhoan()`, `capNhatTaiKhoan()`, `generateNextMaTK()`, `hashPassword()` | Xác thực + quản lý tài khoản; có fallback seed khi mất DB |
| `NhanVien_DAO` | `getAllNhanVien()`, `themNhanVien()`, `capNhatNhanVien()`, `generateNextMaNV()` | CRUD nhân viên |
| `KhachHang_DAO` | `getKhachHangTheoSDT()`, `createKhachHang()`, `demSoLuongKhachHangTrongNgay()` | Tra cứu/tạo khách hàng |
| `SanPham_DAO` | `timSanPhamTheoMaHoacTen()`, `getSanPhamTheoMa()`, `themSanPham()`, `capNhatSanPham()`, `locDanhSachQuanLy()`, `sinhMa()` | CRUD sản phẩm + transaction |
| `LoaiSanPham_DAO` | `getAllLoaiSanPham()`, `themLoaiSanPham()`, `capNhatLoaiSanPham()`, `locLoaiSanPham()`, `sinhMaLoaiSanPham()` | CRUD loại sản phẩm + transaction |
| `LichHen_DAO` | `getAllLichHen()`, `createLichHen()`, `updateTrangThai()`, `deleteLichHen()`, `getThuCungByKhachHang()` | Quản lý lịch hẹn + transaction |
| `HoaDon_DAO` | `themHoaDon(hd, dsSP, dsDV)`, `getAllHDBody()`, `timKiemHoaDon()`, `locHoaDon()`, `getTop20HoaDonGanNhat()`, `demSoLuongHoaDonTrongNgay()`, `getHoaDonByMa()`, `getChiTietSanPhamByMaHD()`, `getChiTietDichVuByMaHD()` | Bán hàng + tra cứu hóa đơn (transaction) |
| `PhieuTraHang_DAO` | `themPhieuTraHang()`, `duyetPhieuTraHang()`, `tuChoiPhieuTraHang()`, `hoanTienPhieuTraHang()`, `conHanTra()`, `getSanPhamCoTheTra()` | Phiếu trả hàng & hoàn tiền (transaction) |
| `ThongKe_DAO` | `getThongKeDoanhThu()`, `getThongKeSanPham()`, `getThongKeDichVu()`, `getBaoCaoTonKho()` | Báo cáo + biểu đồ doanh thu |

- **Tích hợp API bên ngoài — PayOS (qua `PayOSQrDialog` + `BanHangPanel`):**
  - Thư viện: **payOS Java SDK 2.0.1** (`vn.payos:payos-java`), phụ thuộc: OkHttp 4.12, Okio 2.10, Kotlin stdlib 1.9.25, Jackson 2.20.
  - Tạo yêu cầu thanh toán: `PayOS.paymentRequests().create(CreatePaymentLinkRequest)` → trả về raw `qrCode` (chuỗi VietQR, dạng `000201010212...`).
  - Hiển thị QR: ZXing (`QRCodeWriter` + `MatrixToImageWriter`) vẽ `BufferedImage` → `ImageIcon` trên `JLabel` trong `JDialog` modal Swing.
  - Kiểm tra trạng thái: `javax.swing.Timer` (3 giây) gọi `PayOS.paymentRequests().get(orderCode)` → khi `status == "PAID"` tự đóng dialog + `HoaDon_DAO.themHoaDon()`.
  - **Không dùng ngrok / webhook / trình duyệt**; chạy hoàn toàn desktop. Cấu hình: `PAYOS_CLIENT_ID`, `PAYOS_API_KEY`, `PAYOS_CHECKSUM_KEY` (biến môi trường, có fallback hard-code trong code).

---

## 8. Main User Flows

1. **Đăng nhập:** `Main` → `LoginFrame` → nhập user/pass → `TaiKhoan_DAO.dangNhap` → lưu `UserSession` → mở `MainFrame`.
2. **Điều hướng:** Sidebar → `NavigationController.switchScreen(code)` → đổi panel + tiêu đề.
3. **Bán hàng:** POS chọn khách/SP/DV → màn thanh toán → tiền mặt (nhập tiền khách đưa, tính tiền thừa) hoặc chuyển khoản (PayOS QR, tự kiểm tra Paid) → `HoaDon_DAO.themHoaDon` (transaction) → lưu hóa đơn, trừ tồn, đánh dấu DV đã TT.
4. **Đặt lịch hẹn:** `AppointmentManagementPanel` → `LichHen_DAO.createLichHen` (transaction Lịch hẹn + Chi tiết) → đổi trạng thái khi hoàn tất (set `thoiDiemHoanThanh`).
5. **Quản lý danh mục:** thêm/sửa sản phẩm & loại sản phẩm (sinh mã tự động, kiểm tra trùng tên, transaction).
6. **Nhân viên & tài khoản:** thêm/sửa nhân viên, tạo/cập nhật tài khoản (đổi mật khẩu, khóa/mở).
7. **Thống kê:** chọn khoảng thời gian → `ThongKe_DAO` → bảng + thẻ tổng quan (+ nút Xuất Excel).
8. **Đăng xuất:** footer sidebar → xác nhận → `UserSession.clear()` → mở lại `LoginFrame`.

---

## 9. Setup and Installation

### 9.1 Yêu cầu môi trường
- **JDK 21** (theo `pom.xml` và `.classpath`).
- **Microsoft SQL Server** (đang chạy, cổng 1433) + công cụ chạy script SQL (SSMS/sqlcmd).
- Maven (nếu build bằng Maven) hoặc Eclipse (m2e) — repo có sẵn cấu hình Eclipse.
- Kết nối Internet nếu dùng thanh toán PayOS.

### 9.2 Cài đặt
1. Cài JDK 21, SQL Server.
2. Mở SQL Server, chạy lần lượt:
   - `src/main/java/database/SQLTablePetBite.sql` (tạo DB `PetBite` + bảng + index).
   - `src/main/java/database/PetBite_SeedData_Full.sql` (seed dữ liệu mẫu).
3. Cấu hình kết nối DB trong `connectDB/ConnectDB.java` (URL host/port, tên database, user, password) cho khớp SQL Server cục bộ.
4. (Nếu dùng PayOS) Set biến môi trường `PAYOS_CLIENT_ID`, `PAYOS_API_KEY`, `PAYOS_CHECKSUM_KEY` (hoặc sửa fallback trong `BanHangPanel.java`).
5. Build & chạy:
   - **Script run (khuyên dùng):** `run.bat` (Windows) hoặc `run.ps1` (PowerShell) — tự nạp tất cả JAR trong `libs/`.
   - Maven: `mvn clean package` (cần thêm ZXing, sqljdbc vào `pom.xml` để build ổn định).
   - Eclipse: import project → Run `app.Main` (đã add `libs/` vào Build Path).

### 9.3 Biến môi trường / cấu hình cần thiết
- **PayOS:** dùng biến môi trường `PAYOS_CLIENT_ID`, `PAYOS_API_KEY`, `PAYOS_CHECKSUM_KEY` (code đọc qua `System.getenv()`).
- **DB:** hard-code trong `ConnectDB.java` (URL, user, password — **giá trị không nêu trong tài liệu**).
- Tài khoản đăng nhập mẫu: xem `PetBite_SeedData_Full.sql` (mật khẩu đã hash; **giá trị không nêu**).

---

## 10. Development Guidelines

- **Convention đặt tên:** package tiếng Anh (`app`, `dao`, `entity`, `view`), class/function tiếng Việt không dấu theo miền nghiệp vụ (VD `HoaDon_DAO`, `themHoaDon`, `capNhatSoLuongTon`). Giữ nguyên phong cách này khi thêm code.
- **Mã định danh:** theo mẫu `tiền tố + yyMMdd + XXX` (9 số); dùng hàm `sinhMa...` có sẵn, không tự chế.
- **Ràng buộc:** validate ở setter entity **và** CHECK trong DB; không nới lỏng CHECK tùy tiện.
- **Transaction:** thao tác nhiều bảng phải dùng `setAutoCommit(false)` + commit/rollback (mẫu ở `HoaDon_DAO.themHoaDon`, `SanPham_DAO.themSanPham`).
- **Computed columns:** `giaBan`, `thanhTien`, `tienThue`, `tongTien` là cột tính toán — **không INSERT/UPDATE** các cột này.
- **Bảo mật:** dùng `PreparedStatement` (đã áp dụng); không log/hiết lộ secret; lưu mật khẩu dạng hash.
- **Điều hướng:** thêm màn hình phải (1) tạo panel, (2) `contentPanel.add(panel, "CODE")` trong `MainFrame`, (3) thêm mục menu trong `SidebarPanel`, (4) thêm tiêu đề trong `NavigationController` nếu cần.
- **Không có test tự động** trong repo; cân nhắc thêm JUnit khi mở rộng.

### Điểm cần lưu ý khi sửa code
- `ConnectDB` dùng **1 Connection tĩnh dùng chung** → cẩn thận khi chạy đa luồng/transaction lồng nhau.
- `TaiKhoan_DAO.dangNhap` có **fallback tài khoản mẫu** khi mất kết nối DB → có thể che lỗi cấu hình DB.
- `SanPham_DAO.locDanhSachQuanLy` / `LoaiSanPham_DAO.locLoaiSanPham` trả `null` khi lỗi kết nối (không phải list rỗng) → xử lý null ở view.
- `BanHangPanel` rất lớn (~1874 dòng) và chứa logic POS + PayOS + QR; chỉnh sửa cần cẩn trọng.
- `UserSession` là singleton toàn cục; đăng nhập/đăng xuất phải `set/clear` đúng.

---

## 11. Known Issues

1. **Bí mật hard-code trong source:** `ConnectDB.java` chứa URL/user/password SQL Server dạng literal → rủi ro bảo mật; cần chuyển ra cấu hình ngoài.
2. **PayOS:** dùng **payOS Java SDK 2.0.1** (`vn.payos:payos-java`), cấu hình qua biến môi trường (`PAYOS_CLIENT_ID/API_KEY/CHECKSUM_KEY`), có fallback hard-code trong `BanHangPanel` cho đồ án. Luồng QR: `PayOSQrDialog` (modal Swing) + ZXing vẽ QR từ raw `qrCode` + poll 3s qua SDK. Không cần ngrok/webhook. Thanh toán chuyển khoản/QR hoạt động khi cấu hình đúng.
3. **Build Maven thiếu jar:** `pom.xml` chỉ khai báo `mssql-jdbc`; `core-3.5.3.jar` (ZXing) và `sqljdbc42.jar` chỉ có trong `.classpath` → `mvn package` có thể lỗi biên dịch `BanHangPanel`.
4. **Điều hướng hỏng:** `SidebarPanel` gọi `switchScreen("PROFILE")` nhưng `MainFrame` không đăng ký màn hình `PROFILE` → mục "Cá nhân" không hoạt động. Tương tự `ACCOUNTS` có tiêu đề nhưng không có panel.
5. **Chức năng là mock/tĩnh:** `DashboardPanel` (số liệu cứng), `CustomerManagementPanel` (bảng dữ liệu mẫu) chưa nối DB.
6. **Chức năng dang dở:** `PETS` là `PlaceholderPanel` dù schema + entity đã sẵn sàng.
7. **Không có test:** `src/test/java` trống → không có kiểm thử tự động.
8. **Connection tĩnh dùng chung:** dễ phát sinh lỗi khi nhiều transaction/đa luồng; `autoCommit` bị thay đổi ở nhiều nơi.
9. **Fallback đăng nhập** có thể gây nhầm lẫn giữa "sai mật khẩu" và "mất kết nối DB".
10. **Không đọc được 2 file .docx** (First Plan, REPORT V3) → chưa đối chiếu được đặc tả thiết kế với code.

---

## 12. Future Development Notes

- Hoàn thiện `PETS` (CRUD thú cưng, gắn khách hàng) — DB và entity đã có sẵn.
- Nối `CustomerManagementPanel` và `DashboardPanel` với DAO (thay dữ liệu mock bằng truy vấn thật).
- Thêm màn hình `PROFILE` (đổi mật khẩu/thông tin cá nhân) và `ACCOUNTS` (quản lý tài khoản hệ thống) hoặc gỡ tham chiếu chết.
- Tách cấu hình DB/PayOS ra file ngoài/biến môi trường; không để secret trong source.
- Bổ sung dependency ZXing (`com.google.zxing:core`, `javase`), sqljdbc vào `pom.xml` để build Maven ổn định; thêm JUnit.
- Cân nhắc tách lớp Service khỏi DAO và dùng connection pool thay cho 1 `Connection` tĩnh.
- Cân nhắc phân quyền chi tiết hơn theo vai trò (hiện `laChuCuaHang()` mới dừng ở mức cơ bản).
- Hoàn thiện PayOS: xử lý webhook (nếu cần backend), lưu `orderCode` vào DB để đối soát, retry logic khi poll timeout.

---

## Phụ lục — Phạm vi & phần chưa xác minh

**Đã đọc/phân tích trực tiếp:**
- Toàn bộ `src/main/java` (app, connectDB, dao, database, entity, view) — 8 DAO, 15 entity, các view chính (Main, Navigation, Sidebar, Header, Login, Dashboard, Customer, ThongKe, BanHang, **PayOSQrDialog**, Placeholder, AppTheme) và cấu hình `.classpath/.project/pom.xml`.
- `SQLTablePetBite.sql`, `PetBite_SeedData_Full.sql` (phần đầu), `README.md`, `.gitignore`, `.github`, `run.bat`, `run.ps1`.

**Chưa xác minh / Chưa xác định:**
- Nội dung chi tiết 2 file `.docx` (First Plan, REPORT V3) và `Others/File_tai_lieu`, `Others/IMG`.
- Cơ chế "Xuất Excel" cụ thể trong `ThongKePanel` (chỉ xác nhận có nút, chưa đọc toàn bộ phần thực thi).
- Chi tiết đầy đủ của các view lớn chưa đọc hết (VD `EmployeeManagementPanel`, `ProductManagementPanel`, `AppointmentManagementPanel`, phần còn lại của `BanHangPanel`) — chỉ xác nhận mục đích qua tên, import và điểm gọi DAO.
- Cấu hình PayOS thật (đang dùng biến môi trường + fallback) và khả năng chạy thực tế của luồng thanh toán.