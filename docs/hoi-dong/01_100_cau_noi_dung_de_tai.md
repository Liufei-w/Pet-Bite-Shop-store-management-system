# Bộ câu hỏi hội đồng — 100 câu nội dung đề tài

**Đề tài:** PET BITE SHOP STORE MANAGEMENT SYSTEM  
**Vai trò:** Câu hỏi vấn đáp của hội đồng, bám source code và tài liệu `PROJECT_CONTEXT.md`.  
**Quy ước đáp án:** Trả lời theo hành vi đang có trong code (Java Swing, JDBC, SQL Server `PetBite`), không theo đặc tả cũ nếu hai nguồn lệch nhau.

---

## Phần A. Tổng quan và công nghệ (câu 1–15)

**Câu 1.** Đề tài giải quyết bài toán gì?  
**Đáp án:** Xây dựng phần mềm desktop quản lý cửa hàng thú cưng: khách hàng, thú cưng, sản phẩm, loại sản phẩm, dịch vụ, lịch hẹn, lịch sử chăm sóc, bán hàng–thanh toán, hóa đơn, phiếu trả hàng, nhân viên, tài khoản và thống kê–báo cáo.

**Câu 2.** Ứng dụng thuộc loại nào, vì sao không gọi là web app?  
**Đáp án:** Ứng dụng desktop Java Swing, một tiến trình. Không có frontend/backend tách rời, không có HTTP server hay API REST nội bộ. Giao tiếp là lời gọi hàm trong cùng tiến trình: View → DAO → JDBC → SQL Server.

**Câu 3.** Entry point của chương trình là lớp nào và màn hình đầu tiên là gì?  
**Đáp án:** `app.Main` mở `LoginFrame`. Đăng nhập thành công mới mở `MainFrame`.

**Câu 4.** Phiên bản Java và công cụ build được khai báo ở đâu?  
**Đáp án:** Java 21 (`maven.compiler.release=21` trong `pom.xml`, `.classpath` là JavaSE-21). Build bằng Apache Maven, đồng thời có cấu hình Eclipse (m2e).

**Câu 5.** Giao diện dùng thư viện nào và ngôn ngữ hiển thị là gì?  
**Đáp án:** Java Swing/AWT, package `view`. Toàn bộ nhãn, thông báo và dữ liệu nghiệp vụ hiển thị bằng tiếng Việt.

**Câu 6.** Hệ quản trị cơ sở dữ liệu và tên database là gì?  
**Đáp án:** Microsoft SQL Server, database `PetBite`, collation `Vietnamese_CI_AS`, cổng mặc định 1433.

**Câu 7.** Driver JDBC nào được khai báo trong Maven?  
**Đáp án:** `com.microsoft.sqlserver:mssql-jdbc:12.10.0.jre11`. Ngoài ra thư mục `libs/` còn có `sqljdbc42.jar` gắn qua classpath Eclipse/`run.bat`.

**Câu 8.** Thanh toán chuyển khoản dùng dịch vụ nào?  
**Đáp án:** PayOS qua payOS Java SDK 2.0.1 (`vn.payos:payos-java`). Ứng dụng tạo link thanh toán, lấy chuỗi VietQR và hỏi trạng thái bằng SDK, không dùng webhook hay ngrok.

**Câu 9.** Mã QR được vẽ bằng thư viện nào?  
**Đáp án:** ZXing (`QRCodeWriter` + `MatrixToImageWriter`) tạo `BufferedImage`, gắn vào `ImageIcon` trên `JLabel` trong `PayOSQrDialog`.

**Câu 10.** Vì sao `mvn package` thuần có thể không biên dịch được màn bán hàng?  
**Đáp án:** `pom.xml` chỉ khai báo `mssql-jdbc`. ZXing (`core`, `javase`) và một phần jar chỉ nằm trong `.classpath`/`libs`. Script `run.bat`/`run.ps1` nạp toàn bộ JAR trong `libs/` nên là cách chạy được khuyến nghị.

**Câu 11.** Các package chính và vai trò của từng package?  
**Đáp án:** `app` điều phối (Main, NavigationController, UserSession); `connectDB` giữ kết nối; `dao` truy cập dữ liệu; `entity` là POJO có kiểm tra ở setter; `view` là giao diện Swing; `database` chứa script tạo bảng và seed.

**Câu 12.** Có tầng Service riêng không?  
**Đáp án:** Không. Nghiệp vụ nằm trong DAO và entity (ví dụ `HoaDon_DAO.themHoaDon`, `SanPham.capNhatSoLuongTon`). Một số hàm DAO nhận `Connection` để tham gia transaction, nhưng không có lớp Service độc lập.

**Câu 13.** `ConnectDB` quản lý kết nối thế nào?  
**Đáp án:** Singleton giữ một `Connection` tĩnh dùng chung. URL, user và password đang hard-code trong source. DAO không đóng connection này; chỉ đóng `PreparedStatement` và `ResultSet`.

**Câu 14.** Rủi ro của một connection tĩnh là gì?  
**Đáp án:** Nhiều DAO gọi `setAutoCommit(false)` trên cùng connection. Transaction lồng nhau hoặc thao tác song song dễ làm hỏng `autoCommit` và trạng thái giao dịch của phiên làm việc khác.

**Câu 15.** Thư mục test hiện trạng ra sao?  
**Đáp án:** `src/test/java` trống. Repo không có kiểm thử tự động (JUnit). Hội đồng đánh giá hành vi qua code và chạy tay.

---

## Phần B. Kiến trúc giao diện và phiên làm việc (câu 16–30)

**Câu 16.** `MainFrame` bố cục thế nào?  
**Đáp án:** `BorderLayout`: `SidebarPanel` bên trái, `HeaderPanel` phía trên, `contentPanel` dùng `CardLayout` chứa các màn chức năng.

**Câu 17.** Điều hướng màn hình đi qua lớp nào?  
**Đáp án:** `NavigationController.switchScreen(code)` gọi `CardLayout.show`, cập nhật mục menu đang chọn và tiêu đề header.

**Câu 18.** Muốn thêm một màn hình mới phải làm những bước nào?  
**Đáp án:** Tạo panel; `contentPanel.add(panel, "CODE")` trong `MainFrame`; thêm mục menu trong `SidebarPanel`; nếu cần thì thêm tiêu đề trong `NavigationController`. Quyền xem menu còn phụ thuộc `UserSession.coQuyenTruyCap`.

**Câu 19.** `UserSession` là gì?  
**Đáp án:** Singleton toàn cục lưu tài khoản và nhân viên của phiên hiện tại. Đăng xuất phải gọi `clear()`, nếu không phiên cũ còn sót.

**Câu 20.** Ba vai trò hợp lệ trong hệ thống?  
**Đáp án:** `Thu ngân`, `Chăm sóc`, `Chủ cửa hàng`. Ràng buộc nằm ở CHECK của bảng `NhanVien` và setter của entity `NhanVien`.

**Câu 21.** Chủ cửa hàng có được vào mọi màn hình không?  
**Đáp án:** Không. `laChuCuaHang()` đúng là nhận diện vai trò chủ, nhưng `coQuyenTruyCap` loại trừ tập `QUYEN_AN_CHU_CUA_HANG`: `BANHANG`, `PETS`, `APPOINTMENTS`, `HISTORY`. Chủ vào được dashboard, danh mục, hóa đơn tra cứu, trả hàng, nhân viên và thống kê; không vào POS, thú cưng, lịch hẹn và lịch sử chăm sóc.

**Câu 22.** Thu ngân được vào những nhóm màn nào?  
**Đáp án:** `DASHBOARD`, nhóm hóa đơn (`HOADON_PARENT`, `BANHANG`, `INVOICES`), `CUSTOMERS`, `PETS`, `PRODUCT_TYPES`, `PRODUCTS`, `RETURNS`. Không có thống kê, nhân viên, dịch vụ, lịch hẹn, lịch sử chăm sóc.

**Câu 23.** Nhân viên chăm sóc được vào những màn nào?  
**Đáp án:** `DASHBOARD`, `CUSTOMERS`, `PETS`, `PRODUCT_TYPES`, `PRODUCTS`, `SERVICES`, `APPOINTMENTS`, `HISTORY`. Không có bán hàng, tra cứu hóa đơn, phiếu trả hàng, nhân viên và thống kê. Dashboard của vai trò này cũng ẩn số liệu tiền.

**Câu 24.** Vai trò lạ hoặc chuỗi rỗng được vào đâu?  
**Đáp án:** `coQuyenTruyCap` chỉ trả về true với mã `DASHBOARD`.

**Câu 25.** Menu ẩn mục không đủ quyền bằng cách nào?  
**Đáp án:** `SidebarPanel` gọi `UserSession.coQuyenTruyCap` khi dựng từng mục và từng mục con. Mục cha chỉ hiện nếu còn ít nhất một mục con được phép (hoặc chính mã cha được phép).

**Câu 26.** Footer sidebar có những thao tác nào?  
**Đáp án:** Đổi mật khẩu (mở `ChangePasswordPanel`) và Đăng xuất. Đăng xuất hỏi xác nhận, đóng cửa sổ chính, `UserSession.clear()`, rồi mở lại `LoginFrame`.

**Câu 27.** Mục “Cá nhân” / mã `PROFILE` hiện ra sao?  
**Đáp án:** Trong tài liệu phân tích, `PROFILE` từng được gọi nhưng `MainFrame` không đăng ký card này nên bấm không chuyển màn. Phiên bản sidebar hiện tại dùng hộp thoại đổi mật khẩu thay cho màn profile riêng.

**Câu 28.** Mã `ACCOUNTS` có dùng được không?  
**Đáp án:** `NavigationController` có thể có tiêu đề, nhưng không có panel đăng ký và không có mục menu đang hoạt động. Quản lý tài khoản nằm trong luồng nhân viên (`EmployeeManagementPanel`, `AccountUpdatePanel`).

**Câu 29.** Mật khẩu được lưu thế nào?  
**Đáp án:** `TaiKhoan_DAO.hashPassword` băm SHA-256, lưu chuỗi hex. Cột `TaiKhoan.matKhau` là hash, không phải mật khẩu thô. Khi đăng nhập, code chấp nhận hash khớp (không phân biệt hoa thường) hoặc chuỗi lưu sẵn trùng mật khẩu gốc.

**Câu 30.** Đăng nhập thất bại có những nhánh nào?  
**Đáp án:** Thiếu user/password; không kết nối được SQL Server (`DATABASE_ERROR`); sai tài khoản; tài khoản `trangThai = 0` (bị khóa); nhân viên `trangThai = 0` (đã nghỉ). Không còn fallback tài khoản mẫu khi mất DB trong `dangNhap` hiện tại: mất kết nối thì báo lỗi cơ sở dữ liệu.

---

## Phần C. Thiết kế cơ sở dữ liệu (câu 31–55)

**Câu 31.** Hệ thống có bao nhiêu bảng nghiệp vụ?  
**Đáp án:** 15 bảng: `LoaiSanPham`, `KhachHang`, `DichVu`, `NhanVien`, `TaiKhoan`, `SanPham`, `ThuCung`, `LichHen`, `ChiTietLichHen`, `LichSuChamSoc`, `HoaDon`, `ChiTietHoaDon_SanPham`, `ChiTietHoaDon_DichVu`, `PhieuTraHang`, `ChiTietPhieuTraHang`.

**Câu 32.** Quy tắc sinh mã định danh là gì?  
**Đáp án:** Tiền tố + `yyMMdd` + 3 chữ số (tổng 9 chữ số sau tiền tố). Ví dụ `SP251208001`. CHECK dùng `LIKE 'SP[0-9]...'` với đúng 9 chữ số. Hàm sinh mã có sẵn (`sinhMa...`); không tự đặt mã ngoài mẫu.

**Câu 33.** Các tiền tố mã là gì?  
**Đáp án:** `LSP` loại sản phẩm, `KH` khách hàng, `DV` dịch vụ, `NV` nhân viên, `TK` tài khoản, `SP` sản phẩm, `TC` thú cưng, `LH` lịch hẹn, `LS` lịch sử chăm sóc, `HD` hóa đơn, `PT` phiếu trả hàng.

**Câu 34.** Số điện thoại hợp lệ phải thỏa điều kiện nào?  
**Đáp án:** 10 chữ số, bắt đầu bằng 03, 05, 07, 08 hoặc 09. Áp cho `KhachHang` và `NhanVien` cả ở CHECK SQL và setter Java.

**Câu 35.** Nhân viên phải đủ bao nhiêu tuổi?  
**Đáp án:** Đủ 18 tuổi. SQL: `ngaySinh <= DATEADD(YEAR, -18, ngày hiện tại)`. Entity `NhanVien` tính `Period` và ném `IllegalArgumentException` nếu dưới 18.

**Câu 36.** Giới tính khách hàng, nhân viên và thú cưng khác nhau thế nào?  
**Đáp án:** Khách và nhân viên: Nam, Nữ, Khác (khách được NULL). Thú cưng: Đực, Cái, Khác (được NULL).

**Câu 37.** `giaBan` của sản phẩm được lưu ra sao?  
**Đáp án:** Cột tính toán persisted: `giaBan = giaNhap + tienLoi`. Không INSERT/UPDATE cột này. `giaNhap > 0`, `tienLoi >= 0`, `soLuongTon >= 0`.

**Câu 38.** Công thức tiền trên hóa đơn?  
**Đáp án:** `tongTienHang` là tiền hàng chưa VAT, do ứng dụng ghi. `thueSuat` mặc định 0.10. `tienThue = tongTienHang * thueSuat` và `tongTien = tongTienHang + tongTienHang * thueSuat` là cột tính persisted. Không ghi hai cột computed.

**Câu 39.** Trạng thái hóa đơn được phép những giá trị nào?  
**Đáp án:** CHECK chỉ cho `Đã thanh toán`. Hóa đơn trong hệ thống là chứng từ đã thu tiền, không có trạng thái chờ thanh toán trên bảng `HoaDon`.

**Câu 40.** Phương thức thanh toán hợp lệ?  
**Đáp án:** `Tiền mặt` và `Chuyển khoản`.

**Câu 41.** Vì sao `tongTienHang` phải lớn hơn 0?  
**Đáp án:** CHECK `CK_HoaDon_tongTienHang`. Hóa đơn rỗng hoặc tổng bằng 0 bị database từ chối. Màn POS cũng chặn tổng tạm ≤ 0 trước khi sang thanh toán.

**Câu 42.** Quan hệ khách hàng – thú cưng – lịch hẹn?  
**Đáp án:** Một khách có nhiều thú cưng. `ThuCung` có unique `(maThuCung, maKH)`. `LichHen` tham chiếu đúng cặp `(maThuCung, maKH)`, nên không gán lịch của thú cưng này cho khách khác.

**Câu 43.** Bốn trạng thái lịch hẹn?  
**Đáp án:** `Đã đặt` (mặc định), `Đang thực hiện`, `Hoàn thành`, `Đã hủy`. Chỉ trạng thái Hoàn thành được có `thoiDiemHoanThanh`; các trạng thái kia bắt buộc cột này NULL.

**Câu 44.** `LichSuChamSoc` quan hệ với lịch hẹn thế nào?  
**Đáp án:** Quan hệ 1–1 logic: `maLichHen` UNIQUE. Một lịch hoàn thành có tối đa một hồ sơ cân nặng/ghi chú.

**Câu 45.** Chi tiết lịch hẹn khóa chính là gì?  
**Đáp án:** `(maLichHen, maDV)`. Mỗi dịch vụ xuất hiện một lần trong một lịch. `trangThaiThanhToan` mặc định 0 (chưa thu tiền).

**Câu 46.** Khóa chính chi tiết hóa đơn sản phẩm và dịch vụ?  
**Đáp án:** Sản phẩm: `(maHD, maSP)`, `thanhTien = soLuong * donGia`. Dịch vụ: `(maHD, maLichHen, maDV)`, `thanhTien = donGia`. Cặp `(maLichHen, maDV)` còn UNIQUE để một dịch vụ của một lịch không bị thu hai lần.

**Câu 47.** Bốn trạng thái phiếu trả hàng?  
**Đáp án:** `Chờ xác nhận` (mặc định), `Đã duyệt`, `Đã từ chối`, `Đã hoàn tất`.

**Câu 48.** Các CHECK đáng chú ý của phiếu trả?  
**Đáp án:** Từ chối thì phải có `lyDoTuChoi`. Đã duyệt hoặc đã hoàn tất thì phải có `soTienDuocDuyet` và `nguoiDuyet`. Hoàn tất thì phải có `thoiDiemHoanTat` và `soTienThucTra`; trạng thái khác thì hai cột này NULL. `soTienDuocDuyet` không vượt `tongTienDuKien`. Nếu duyệt thấp hơn dự kiến thì phải có `lyDoGiamHoan`.

**Câu 49.** Tình trạng hàng trả nhận những giá trị nào?  
**Đáp án:** `Nguyên vẹn` và `Lỗi`. Khóa chính chi tiết phiếu trả là `(maPhieuTra, maSP, tinhTrang)`, nên cùng một sản phẩm có thể tách hai dòng nếu vừa nguyên vẹn vừa lỗi.

**Câu 50.** Số lượng index được tạo thêm trong script là bao nhiêu, nêu vài index quan trọng?  
**Đáp án:** 13 index. Nổi bật: `IX_HoaDon_ngayLap` INCLUDE `tongTienHang, tongTien` phục vụ báo cáo theo ngày; `IX_LichHen_maNV_ngayGioHen`; `IX_PhieuTraHang_hoanTat` trên `(trangThai, thoiDiemHoanTat)`; index khóa ngoại vì SQL Server không tự tạo index cho FK.

**Câu 51.** `TaiKhoan` ràng buộc với nhân viên ra sao?  
**Đáp án:** `maNV` NOT NULL, UNIQUE, FK tới `NhanVien`. `tenDangNhap` UNIQUE. Một nhân viên tối đa một tài khoản.

**Câu 52.** `SanPham.trangThai` nghĩa là gì?  
**Đáp án:** BIT, mặc định 1 = đang kinh doanh. Dashboard chỉ đếm cảnh báo tồn thấp trên sản phẩm `trangThai = 1`.

**Câu 53.** Script tạo database xóa bảng theo thứ tự nào?  
**Đáp án:** Bảng con trước, bảng cha sau: chi tiết phiếu trả → phiếu trả → chi tiết hóa đơn → hóa đơn → lịch sử chăm sóc → chi tiết lịch → lịch hẹn → thú cưng → sản phẩm → tài khoản → nhân viên → dịch vụ → khách → loại sản phẩm.

**Câu 54.** Seed data dùng để làm gì?  
**Đáp án:** `PetBite_SeedData_Full.sql` nạp danh mục, khách, dịch vụ, nhân viên, tài khoản (mật khẩu đã hash), sản phẩm, thú cưng, lịch, hóa đơn, phiếu trả. Có tài khoản khóa và nhân viên nghỉ để thử các nhánh từ chối đăng nhập.

**Câu 55.** Vì sao không được ghi đè cột computed khi INSERT?  
**Đáp án:** SQL Server tự tính `SanPham.giaBan`, `HoaDon.tienThue`, `HoaDon.tongTien`, `ChiTietHoaDon_SanPham.thanhTien`, `ChiTietHoaDon_DichVu.thanhTien`. Đưa các cột này vào INSERT/UPDATE sẽ lỗi. `HoaDon_DAO` chỉ ghi `tongTienHang`.

---

## Phần D. Nghiệp vụ danh mục, lịch và nhân sự (câu 56–80)

**Câu 56.** Thêm sản phẩm phải đảm bảo những gì?  
**Đáp án:** Mã đúng dạng `SP` + 9 số (thường do `sinhMa`), tên không rỗng, đơn vị tính không rỗng, giá nhập > 0, tiền lời ≥ 0, tồn ≥ 0, loại sản phẩm tồn tại. Thao tác nhiều bước dùng transaction `setAutoCommit(false)` rồi commit/rollback.

**Câu 57.** Tên loại sản phẩm có được trùng không?  
**Đáp án:** Không. `UQ_LoaiSanPham_tenLoaiSP`. DAO còn kiểm tra trùng tên trước khi ghi.

**Câu 58.** Khách hàng được nhận diện bằng gì khi bán hàng?  
**Đáp án:** Tra theo số điện thoại (`getKhachHangTheoSDT`). SĐT là UNIQUE. Có thể tạo khách mới ngay trong luồng quầy nếu chưa có.

**Câu 59.** Giá dịch vụ và thời gian thực hiện ràng buộc thế nào?  
**Đáp án:** `giaDichVu > 0`, `thoiGianThucHien > 0` (phút). Entity `DichVu` cũng từ chối giá ≤ 0.

**Câu 60.** Tạo lịch hẹn ghi những bảng nào?  
**Đáp án:** `LichHen_DAO.createLichHen` ghi `LichHen` và các dòng `ChiTietLichHen` trong một transaction. `tongThoiGianDuKien` phải > 0.

**Câu 61.** Khi nào được ghi `thoiDiemHoanThanh`?  
**Đáp án:** Khi chuyển lịch sang `Hoàn thành`. Các trạng thái khác phải để NULL, nếu không CHECK `CK_LichHen_hoanThanh` thất bại.

**Câu 62.** Hồ sơ chăm sóc bắt buộc dữ liệu gì?  
**Đáp án:** `canNang > 0` (entity thú cưng còn giới hạn 0.01–999.99 kg khi nhập cân thú). Ghi chú tối đa 255 ký tự, được NULL. Mỗi lịch chỉ một mã `LS`.

**Câu 63.** Dashboard chăm sóc coi hồ sơ nào là “chưa ghi”?  
**Đáp án:** Lịch của đúng nhân viên, trạng thái `Hoàn thành`, LEFT JOIN `LichSuChamSoc` mà `maLS` IS NULL.

**Câu 64.** Xóa lịch hẹn có được phép tùy ý không?  
**Đáp án:** `deleteLichHen` chỉ an toàn khi chưa phát sinh chứng từ phụ thuộc (chi tiết đã thanh toán, lịch sử, hóa đơn dịch vụ). Nếu còn FK, SQL Server từ chối và DAO rollback.

**Câu 65.** Thú cưng bắt buộc những trường nào?  
**Đáp án:** Mã `TC` + 9 số, tên, loài, `maKH`. Giống, giới tính, ngày sinh, cân nặng được NULL nhưng nếu có thì ngày sinh không ở tương lai và cân nặng > 0.

**Câu 66.** Vì sao lịch hẹn join thú cưng bằng cả mã thú và mã khách?  
**Đáp án:** FK `(maThuCung, maKH)` → `ThuCung(maThuCung, maKH)`. Chống gắn nhầm thú của khách A vào lịch của khách B.

**Câu 67.** Thêm nhân viên tạo những thực thể nào?  
**Đáp án:** Bản ghi `NhanVien` (vai trò, SĐT unique, đủ 18 tuổi, địa chỉ không rỗng) và có thể tạo `TaiKhoan` gắn `maNV`. Mã nhân viên và mã tài khoản theo quy tắc ngày + số thứ tự.

**Câu 68.** Khóa tài khoản khác với cho nhân viên nghỉ chỗ nào?  
**Đáp án:** Khóa tài khoản: `TaiKhoan.trangThai = 0` → `ACCOUNT_LOCKED`. Nhân viên nghỉ: `NhanVien.trangThai = 0` → `EMPLOYEE_INACTIVE`, dù mật khẩu đúng.

**Câu 69.** Đổi mật khẩu kiểm tra gì?  
**Đáp án:** Mật khẩu hiện tại phải khớp hash đang lưu; mật khẩu mới được băm SHA-256 rồi UPDATE theo `maNV`. Thao tác mở từ footer, không cần màn `PROFILE`.

**Câu 70.** `PreparedStatement` được dùng để làm gì trong đề tài?  
**Đáp án:** Chống ghép chuỗi SQL (SQL injection) và gắn tham số ngày, mã, từ khóa tìm kiếm. Hướng dẫn phát triển yêu cầu giữ chuẩn này.

**Câu 71.** Validate nằm mấy lớp?  
**Đáp án:** Hai lớp: setter entity (fail-fast trong Java) và CHECK/UNIQUE/FK trên SQL Server. Không nới CHECK để “cho qua” dữ liệu xấu.

**Câu 72.** Đơn vị tiền trong schema?  
**Đáp án:** `DECIMAL(12,2)`. Thuế suất `DECIMAL(4,2)`. Cân nặng thú và hồ sơ chăm sóc `DECIMAL(5,2)`.

**Câu 73.** `ngayLap` hóa đơn có được ở tương lai không?  
**Đáp án:** CHECK cho phép lệch tối đa khoảng 1 phút so với `SYSDATETIME()` (`DATEADD(MINUTE, 1, ...)`), để tránh lệch đồng hồ nhỏ, không cho ngày lập tương lai thật.

**Câu 74.** Hàng trả “Nguyên vẹn” và “Lỗi” khác nhau lúc hoàn tất phiếu?  
**Đáp án:** `hoanTienPhieuTraHang` cộng lại `soLuongTon` chỉ với dòng `Nguyên vẹn`. Hàng `Lỗi` không nhập kho bán lại.

**Câu 75.** Hạn trả hàng là bao lâu?  
**Đáp án:** 168 giờ (7 ngày) kể từ `HoaDon.ngayLap`. `PhieuTraHang_DAO.conHanTra` trả false nếu hiện tại sau `ngayLap + 168 giờ`. Quá hạn thì `themPhieuTraHang` báo lỗi và không ghi phiếu.

**Câu 76.** Số lượng được trả tính thế nào?  
**Đáp án:** `soLuongMua - tổng soLuongTra` của các phiếu cùng hóa đơn ở trạng thái Chờ xác nhận, Đã duyệt hoặc Đã hoàn tất. Phiếu đã từ chối không chiếm suất. Không được trả quá số còn lại.

**Câu 77.** Tiền trên phiếu trả là trước hay sau VAT?  
**Đáp án:** Cột phiếu (`tongTienDuKien`, `soTienDuocDuyet`, `soTienThucTra`) lưu tiền chưa VAT, theo đơn giá gốc trên hóa đơn. Khi dashboard/báo cáo cần số có VAT thì nhân `(1 + thueSuat)`.

**Câu 78.** Ai được lập và ai được duyệt phiếu trả?  
**Đáp án:** `nguoiLap` và `nguoiDuyet` đều là `maNV`. Thu ngân lập phiếu (trạng thái Chờ xác nhận). Duyệt/từ chối/hoàn tất ghi `nguoiDuyet`. Menu trả hàng mở với chủ cửa hàng và thu ngân, không mở với chăm sóc.

**Câu 79.** Mã phiếu trả sinh ra sao khi đã có phiếu trong ngày?  
**Đáp án:** Tiền tố `PT` + `yyMMdd`, lấy `MAX` mã cùng tiền tố rồi +1, định dạng 3 chữ số. Hết 999 thì hàm trả `null`. Mất kết nối thì tạm trả `prefix + 001`.

**Câu 80.** Vì sao chi tiết phiếu trả phải tham chiếu chi tiết hóa đơn sản phẩm?  
**Đáp án:** FK `(maHD, maSP)` → `ChiTietHoaDon_SanPham`. Chỉ trả được sản phẩm đã có trên hóa đơn gốc, không trả dịch vụ bằng phiếu này.

---

## Phần E. Luồng tổng thể, vận hành và điểm hội đồng hay hỏi (câu 81–100)

**Câu 81.** Luồng đăng nhập đầy đủ?  
**Đáp án:** `Main` → `LoginFrame` → `TaiKhoan_DAO.dangNhap` → nếu `SUCCESS` thì `UserSession.setTaiKhoan` → `MainFrame`. Sidebar tự ẩn mục ngoài quyền của vai trò.

**Câu 82.** Luồng bán hàng ở mức kiến trúc (không cần thao tác nút)?  
**Đáp án:** POS chọn khách hoặc khách vãng lai, thêm sản phẩm/dịch vụ vào giỏ tạm, sang thanh toán tiền mặt hoặc chuyển khoản. Thành công thì `HoaDon_DAO.themHoaDon` trong một transaction: insert hóa đơn, insert chi tiết, trừ tồn, đánh dấu dịch vụ lịch hẹn đã thanh toán, commit hoặc rollback.

**Câu 83.** Khách vãng lai được lưu thế nào?  
**Đáp án:** Nếu hóa đơn không có `maKH`, DAO tìm khách tên `Khách vãng lai`; chưa có thì insert `KH000000000`, SĐT `0300000000`, giới tính Khác, địa chỉ `Tại quầy`. Mã này thỏa CHECK vì là `KH` + 9 số 0 và SĐT bắt đầu bằng 03.

**Câu 84.** VAT trong toàn hệ thống lấy mốc nào?  
**Đáp án:** 10% (`0.10`). POS chia tổng đã gồm VAT cho 1.1 để ra tiền hàng, phần còn lại là thuế. Cột `thueSuat` mặc định 0.10 nếu không ghi đè.

**Câu 85.** Transaction của `themHoaDon` rollback khi nào?  
**Đáp án:** Bất kỳ `SQLException` nào (trùng mã, vi phạm CHECK, hết hàng nếu có ràng buộc, FK sai). `rollback()` rồi trả `false`. `finally` luôn bật lại `autoCommit`.

**Câu 86.** Tồn kho giảm ở đâu và tăng ở đâu?  
**Đáp án:** Giảm trong `themHoaDon` (`soLuongTon = soLuongTon - soLuong`). Tăng khi hoàn tất phiếu trả với hàng `Nguyên vẹn`. Tồn không âm nhờ CHECK.

**Câu 87.** Vì sao dịch vụ bán tại quầy và dịch vụ từ lịch hẹn khác cấu trúc?  
**Đáp án:** Bán tại quầy, phần tử thứ hai là số lượng (kiểu số): DAO insert nhiều dòng và `maLichHen` NULL. Thanh toán từ lịch: phần tử thứ hai là `maLichHen`, sau insert thì `UPDATE ChiTietLichHen SET trangThaiThanhToan = 1`.

**Câu 88.** Tra cứu hóa đơn lọc được những mốc nào?  
**Đáp án:** `locHoaDon` hỗ trợ từ khóa (mã hóa đơn hoặc tên khách), `Hôm nay`, `7 ngày qua` (lùi 6 ngày), `30 ngày qua` (lùi 29 ngày), hoặc khoảng `tuNgay`–`denNgay`. Không từ khóa và không khoảng ngày với mốc “20 gần đây nhất” thì `SELECT TOP 20`.

**Câu 89.** Bốn màn thống kê mã gì?  
**Đáp án:** `STAT_REVENUE` doanh thu, `STAT_PRODUCTS` số lượng sản phẩm, `STAT_SERVICES` lượt dịch vụ, `STAT_INVENTORY` tồn kho. Cùng lớp `ThongKePanel`, đổi mode bằng `setupScreenMode`.

**Câu 90.** Dashboard khác thống kê chỗ nào?  
**Đáp án:** Dashboard (`DashboardPanel` + `Dashboard_DAO`) là trang điều hành theo vai trò, có KPI, biểu đồ và việc cần làm, lọc Hôm nay / 7 ngày / tháng này. Thống kê là báo cáo chi tiết có bảng, thẻ tổng và khoảng ngày, dành cho vai trò được cấp mã `STAT_*` (chủ cửa hàng).

**Câu 91.** Nút Xuất Excel trên thống kê làm gì?  
**Đáp án:** Hiện hộp thoại “Chức năng xuất Excel đang được phát triển!”. Chưa ghi file, không dùng Apache POI.

**Câu 92.** Phân trang báo cáo thực tế là gì?  
**Đáp án:** Không chia trang số. Lần đầu hiện 10 dòng, nút xem thêm cộng thêm 10. Nhãn dạng “Hiển thị x/y hoá đơn” dùng chung mọi loại báo cáo.

**Câu 93.** Bí mật nào đang nằm trong source và hướng xử lý?  
**Đáp án:** Chuỗi kết nối SQL trong `ConnectDB`. PayOS đọc `PAYOS_CLIENT_ID`, `PAYOS_API_KEY`, `PAYOS_CHECKSUM_KEY`, nhưng `BanHangPanel` còn fallback hard-code cho đồ án. Hướng xử lý: đưa ra biến môi trường hoặc file cấu hình ngoài repo, không commit secret.

**Câu 94.** PayOS biết đã trả tiền bằng cách nào?  
**Đáp án:** `PayOSQrDialog` dùng `javax.swing.Timer` 3 giây gọi `paymentRequests().get(orderCode)`. Khi `status` là `PAID` thì đóng dialog và gọi lưu hóa đơn. Không có webhook.

**Câu 95.** Đồ án có CI/CD không?  
**Đáp án:** Không. Thư mục `.github/modernize/java-upgrade/` là hook công cụ nâng cấp Java, không phải pipeline build/test.

**Câu 96.** Tài liệu Word trong repo có được dùng làm nguồn đáp án không?  
**Đáp án:** `PROJECT_CONTEXT.md` ghi hai file `.docx` (First Plan, REPORT V3) không đọc được nội dung trong lần phân tích đó. Đáp án hội đồng nên bám source và `PROJECT_CONTEXT.md`. Nếu tài liệu Word lệch code, ưu tiên code đang chạy.

**Câu 97.** Một điểm `PROJECT_CONTEXT.md` đã cũ so với code hiện tại?  
**Đáp án:** Mục hướng phát triển vẫn nói “nối dashboard/khách hàng/thú cưng với DAO”. Code hiện tại các panel này đã gọi DAO thật. Phần quyền chủ cửa hàng trong tài liệu cũng rộng hơn code: code cố ý ẩn POS, thú cưng, lịch hẹn và lịch sử chăm sóc với chủ.

**Câu 98.** Quy ước đặt tên khi sửa code?  
**Đáp án:** Package tiếng Anh (`dao`, `entity`, `view`). Lớp và hàm nghiệp vụ tiếng Việt không dấu (`HoaDon_DAO`, `themHoaDon`). Giữ PreparedStatement, transaction nhiều bảng, và không ghi cột computed.

**Câu 99.** Nếu mất kết nối, một số hàm lọc trả về gì?  
**Đáp án:** `SanPham_DAO.locDanhSachQuanLy` và `LoaiSanPham_DAO.locLoaiSanPham` có thể trả `null` thay vì list rỗng. View phải kiểm tra null trước khi duyệt, nếu không sẽ `NullPointerException`.

**Câu 100.** Hãy nêu năm quyết định thiết kế hội đồng nên ghi nhận.  
**Đáp án:** (1) Desktop phân lớp View–DAO–Entity, không REST. (2) SQL Server với CHECK chặt và cột tính VAT/giá bán. (3) Phân quyền ba vai trò trên `UserSession`, dashboard đổi KPI theo vai trò. (4) Bán hàng là một transaction: hóa đơn + trừ tồn + đánh dấu dịch vụ. (5) Trả hàng có hạn 168 giờ, duyệt tiền và chỉ cộng kho hàng nguyên vẹn; doanh thu thuần trừ phiếu đã hoàn tất đã quy đổi VAT.
