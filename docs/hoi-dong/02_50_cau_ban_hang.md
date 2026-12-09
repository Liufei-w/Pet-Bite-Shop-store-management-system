# Bộ câu hỏi hội đồng — 50 câu bán hàng

**Phạm vi:** `BanHangPanel`, `PayOSQrDialog`, `HoaDon`, `HoaDon_DAO`, `InvoiceManagementPanel`, phần phiếu trả gắn với hóa đơn bán.  
**Đáp án bám code hiện tại.**

---

**Câu 1.** Màn bán hàng đăng ký với mã nào và nằm trong menu nào?  
**Đáp án:** Mã `BANHANG`, tiêu đề menu “Lập hóa đơn (Bán hàng)”, nằm dưới cha `HOADON_PARENT` cùng với “Tra cứu hóa đơn” (`INVOICES`).

**Câu 2.** Vai trò nào mở được màn lập hóa đơn?  
**Đáp án:** Thu ngân (`QUYEN_THU_NGAN` có `BANHANG`). Chủ cửa hàng bị loại bởi `QUYEN_AN_CHU_CUA_HANG`. Chăm sóc không có mã này. Dashboard còn chặn chăm sóc nếu bấm sang bán hàng/hóa đơn/trả hàng.

**Câu 3.** POS gồm mấy bước màn hình chính?  
**Đáp án:** Hai card: lập hóa đơn tạm (chọn khách, thêm sản phẩm/dịch vụ) và `POS_PAYMENT` (chọn tiền mặt hoặc chuyển khoản rồi lưu). Nút thanh toán gọi `cardLayout.show(..., "POS_PAYMENT")`.

**Câu 4.** Điều kiện để được bấm sang màn thanh toán?  
**Đáp án:** Đã chọn khách trong CSDL hoặc đã chọn khách vãng lai; giỏ có ít nhất một dòng; tổng tạm > 0. Thiếu khách thì focus ô tìm khách. Giỏ trống hoặc tổng ≤ 0 thì báo và không chuyển màn.

**Câu 5.** Mã hóa đơn tạm được sinh lúc nào và theo công thức nào?  
**Đáp án:** Lúc mở màn thanh toán: `HD` + `yyMMdd` + số thứ tự 3 chữ số. Số thứ tự = `demSoLuongHoaDonTrongNgay(yyMMdd) + 1`. Ví dụ hóa đơn đầu tiên ngày 08/12/2025 là `HD251208001`.

**Câu 6.** Vì sao đếm số hóa đơn trong ngày có thể trùng mã nếu hai quầy lưu cùng lúc?  
**Đáp án:** Mã lấy bằng `COUNT` rồi cộng 1 trên ứng dụng, không phải `SEQUENCE` của SQL Server. Hai máy đọc cùng count trước khi insert sẽ ra cùng `maHD`. Khóa chính sẽ khiến transaction thứ hai rollback.

**Câu 7.** Giỏ hàng tạm có được ghi database không?  
**Đáp án:** Không. Giỏ nằm ở `modelHoaDonTam` trên giao diện. Chỉ khi `themHoaDon` thành công mới có `HoaDon` và chi tiết. Nút làm mới giỏ xóa bảng tạm sau khi người dùng xác nhận, không đụng kho.

**Câu 8.** Khách hàng trên POS được tìm theo gì?  
**Đáp án:** Ô tìm gọi DAO khách hàng (theo số điện thoại / từ khóa tên tùy ô). Chưa chọn thì nhãn là “Chưa chọn khách hàng nào”.

**Câu 9.** “Khách vãng lai” khác khách đã lưu chỗ nào?  
**Đáp án:** Cờ `daChonKhachVangLai` cho phép sang thanh toán dù `khachHangHienTai` null. Mã thật chỉ được gán trong `HoaDon_DAO.layHoacTaoMaKhachVangLai`: tìm tên `Khách vãng lai`, nếu chưa có thì tạo `KH000000000`, SĐT `0300000000`.

**Câu 10.** Dịch vụ trên hóa đơn tạm đến từ đâu?  
**Đáp án:** Hai nguồn: gõ/chọn dịch vụ bán trực tiếp tại quầy, và nạp tự động các dịch vụ thuộc lịch hẹn chưa thanh toán của khách đang chọn (`trangThaiThanhToan = 0`).

**Câu 11.** VAT trên POS tính theo hướng nào?  
**Đáp án:** Đơn giá bán/dịch vụ được hiểu là giá đã gồm VAT. `tienHang = tongGomVAT / 1.1` (HALF_UP, 2 số lẻ); `tienThue = tongGomVAT - tienHang`. Nhãn giao diện: “Tổng phụ (chưa VAT)”, “Thuế VAT (10%)”, “Tổng cần thanh toán”.

**Câu 12.** Vì sao DAO lại chia `tongTien` cho 1.1 một lần nữa?  
**Đáp án:** `HoaDon.getTongTien()` mà POS đưa xuống là tổng đã gồm VAT. `themHoaDon` tính `tongTienHang = tongTien / 1.1` rồi chỉ INSERT `tongTienHang`. `tienThue` và `tongTien` do SQL Server tính lại bằng `thueSuat` mặc định 0.10. Hai phép chia phải cùng cách làm tròn thì khớp cột computed.

**Câu 13.** Ví dụ: giỏ có thành tiền đã gồm VAT là 110.000 đồng. Hãy nêu tiền hàng, thuế và tổng thanh toán.  
**Đáp án:** Tiền hàng chưa VAT = 110.000 / 1.1 = 100.000. Thuế = 10.000. Khách phải trả 110.000. Cột `tongTienHang` lưu 100.000; `tongTien` computed ra 110.000.

**Câu 14.** Hóa đơn chỉ toàn dịch vụ 200.000 đồng đã gồm VAT thì `tongTienHang` là bao nhiêu?  
**Đáp án:** 200.000 / 1.1 = 181.818,18 (làm tròn HALF_UP hai số lẻ). Thuế = 18.181,82. Tổng computed = 200.000 nếu tích `tongTienHang * 1.10` làm tròn khớp; lệch 0,01 có thể xảy ra do làm tròn hai lần — đây là điểm cần giải thích khi hội đồng soi số lẻ.

**Câu 15.** Hai phương thức thanh toán trên hóa đơn là gì?  
**Đáp án:** Hằng `HoaDon.TIEN_MAT` = “Tiền mặt” và `HoaDon.CHUYEN_KHOAN` = “Chuyển khoản”. Đúng tập CHECK `CK_HoaDon_phuongThucTT`. Màn thanh toán mặc định chọn tiền mặt khi vừa mở.

**Câu 16.** Tiền mặt cần nhập những số nào?  
**Đáp án:** Tiền khách đưa. Tiền thừa = tiền khách đưa − tổng phải trả. Nếu tiền thừa ≥ 0 thì hiển thị số thừa; nếu khách đưa ít hơn tổng thì không cho lưu và báo “Số tiền khách đưa không đủ để thanh toán!”. Ô trống hoặc không phải số thì báo chưa nhập hoặc không hợp lệ.

**Câu 17.** Tiền khách đưa và tiền thừa có bắt buộc với chuyển khoản không?  
**Đáp án:** Schema cho phép cả hai NULL (`tienKhachDua IS NULL OR >= 0`). Nhánh chuyển khoản không đòi nhập tiền mặt. DAO ghi NULL khi getter trả null.

**Câu 18.** Vì sao bấm “Lưu hóa đơn” khi đang chọn chuyển khoản lại không ghi ngay?  
**Đáp án:** `xuLyLuuHoaDon(false)` từ chối nếu phương thức là chuyển khoản. Hóa đơn chỉ được lưu khi cờ `tuDongSauQR = true`, tức PayOS đã báo đã nhận tiền. Tránh tạo hóa đơn “Đã thanh toán” khi khách chưa quét.

**Câu 19.** Luồng QR diễn ra thế nào?  
**Đáp án:** Sinh `orderCode`, gọi `PayOS.paymentRequests().create(...)`, lấy chuỗi `qrCode` dạng VietQR (`000201...`). `PayOSQrDialog` vẽ QR bằng ZXing. `Timer` 3 giây gọi `paymentRequests().get(orderCode)`. `status == PAID` thì đóng dialog và gọi lưu hóa đơn.

**Câu 20.** Mô tả gửi sang PayOS lấy từ đâu?  
**Đáp án:** Nếu đã có `maHDTam` thì dùng mã hóa đơn; không thì `ORD` + `orderCode`. Số tiền gửi là số tiền phải thu.

**Câu 21.** Cấu hình PayOS lấy ở đâu?  
**Đáp án:** Biến môi trường `PAYOS_CLIENT_ID`, `PAYOS_API_KEY`, `PAYOS_CHECKSUM_KEY`. Code còn fallback hard-code trong `BanHangPanel` để chạy đồ án khi máy chưa set env. Hội đồng nên nói rõ fallback là nợ bảo mật, không phải cách triển khai thật.

**Câu 22.** Nếu PayOS báo đã trả tiền nhưng `themHoaDon` thất bại thì hệ thống xử lý ra sao?  
**Đáp án:** Hiện thông báo lưu hóa đơn thất bại kèm cảnh báo PayOS. Tiền có thể đã vào PayOS trong khi database rollback (không trừ kho, không có hóa đơn). Đây là điểm chưa có bảng đối soát `orderCode`.

**Câu 23.** `themHoaDon` ghi những bảng nào, theo thứ tự nào?  
**Đáp án:** Trong một transaction: INSERT `HoaDon`; với từng sản phẩm INSERT `ChiTietHoaDon_SanPham` rồi `UPDATE SanPham` trừ tồn; với dịch vụ INSERT `ChiTietHoaDon_DichVu`; nếu có `maLichHen` thì UPDATE `ChiTietLichHen.trangThaiThanhToan = 1`. Cuối cùng `commit`.

**Câu 24.** Cột nào không xuất hiện trong câu INSERT hóa đơn?  
**Đáp án:** `tienThue`, `tongTien`, `thueSuat` (để default 0.10). Ứng dụng ghi `maHD, ngayLap, trangThai, phuongThucTT, tienKhachDua, tienThua, tongTienHang, maKH, maNV`.

**Câu 25.** Trạng thái ghi xuống hóa đơn là gì?  
**Đáp án:** `Đã thanh toán`. CHECK không cho trạng thái khác. Không có hóa đơn nháp trong database.

**Câu 26.** Chi tiết sản phẩm lưu đơn giá nào?  
**Đáp án:** Đơn giá chưa VAT tại thời điểm bán (`donGia` trong mảng `[maSP, soLuong, donGia, thanhTien]`). `thanhTien` trên bảng là computed `soLuong * donGia`, không ghi vào INSERT.

**Câu 27.** Trừ tồn có kiểm tra đủ hàng trong câu UPDATE không?  
**Đáp án:** Câu lệnh là `soLuongTon = soLuongTon - ?` theo `maSP`, không có `AND soLuongTon >= ?`. Nếu bán vượt tồn, CHECK `soLuongTon >= 0` làm UPDATE thất bại, cả transaction rollback, hóa đơn không được tạo. Tồn không bị âm.

**Câu 28.** Bán một dịch vụ số lượng 3 tại quầy tạo mấy dòng chi tiết?  
**Đáp án:** 3 dòng. DAO thấy phần tử thứ hai là `Number` thì lặp `soLuong` lần, mỗi lần `maLichHen` = NULL, cùng `donGia`. Không cộng dồn một dòng số lượng vì bảng dịch vụ không có cột số lượng.

**Câu 29.** Thanh toán dịch vụ của lịch hẹn cập nhật gì thêm so với bán lẻ?  
**Đáp án:** Ghi `maLichHen` thật và `UPDATE ChiTietLichHen SET trangThaiThanhToan = 1` đúng cặp `(maLichHen, maDV)`. Dashboard thu ngân hết thấy lịch đó trong “dịch vụ chờ thanh toán”.

**Câu 30.** UNIQUE `(maLichHen, maDV)` trên chi tiết hóa đơn dịch vụ chặn tình huống nào?  
**Đáp án:** Thu cùng một dịch vụ của cùng một lịch vào hai hóa đơn. Lần thứ hai insert sẽ lỗi và rollback.

**Câu 31.** Nhân viên trên hóa đơn lấy từ đâu?  
**Đáp án:** Nhân viên của `UserSession` đang đăng nhập (`maNV`). Hóa đơn không cho chọn thu ngân khác trên form.

**Câu 32.** `ngayLap` lấy thời điểm nào?  
**Đáp án:** Thời điểm lưu trên máy client, đưa vào cột `DATETIME2(0)`. CHECK không cho ngày lớn hơn `SYSDATETIME()` quá 1 phút.

**Câu 33.** Sau khi lưu thành công, giao diện làm gì?  
**Đáp án:** Popup “Mã hóa đơn: …”, tự đóng sau khoảng 5 giây (`Timer` 5000 ms), xóa `maHDTam`, xóa giỏ và trả trạng thái chưa chọn khách.

**Câu 34.** Cờ `dangLuuHoaDon` để làm gì?  
**Đáp án:** Chống bấm lưu hai lần. Khi đang lưu thì nút bị disable và lần gọi sau return ngay, tránh hai transaction cùng một mã.

**Câu 35.** Preview hóa đơn tạm in những dòng nào?  
**Đáp án:** HTML: mã dự kiến, bảng hàng, dòng thuế 10%, dòng tổng đã gồm VAT, câu “Cảm ơn quý khách đã mua sắm!”. Đây là xem trước, chưa phải file in.

**Câu 36.** Màn tra cứu hóa đơn trả về những cột nào?  
**Đáp án:** Mã hóa đơn, ngày lập, tên khách, tên nhân viên, phương thức, `tongTien`, trạng thái, và nút/nhãn “Chi tiết”.

**Câu 37.** Tìm với từ khóa rỗng thì ra sao?  
**Đáp án:** `timKiemHoaDon` gọi `getTop20HoaDonGanNhat`. `locHoaDon` với mốc “20 gần đây nhất” (hoặc mốc null) và không có từ khóa/khoảng ngày cũng `SELECT TOP 20`, sắp `ngayLap DESC, maHD DESC`.

**Câu 38.** “7 ngày qua” và “30 ngày qua” tính mốc thế nào?  
**Đáp án:** 7 ngày qua: từ `GETDATE()-6` đến hết hôm nay (đủ 7 ngày lịch). 30 ngày qua: từ `GETDATE()-29` đến hôm nay. So sánh bằng `CAST(ngayLap AS DATE)`, bỏ phần giờ.

**Câu 39.** Dialog chi tiết hóa đơn cho sửa không?  
**Đáp án:** Không. `getHoaDonByMa`, `getChiTietSanPhamByMaHD`, `getChiTietDichVuByMaHD` chỉ đọc. Không có UPDATE hóa đơn đã phát hành trong DAO.

**Câu 40.** Chi tiết sản phẩm trong dialog gồm những trường nào?  
**Đáp án:** `maSP`, `tenSP`, `soLuong`, `donGia`, `thanhTien`, sắp theo tên sản phẩm.

**Câu 41.** Muốn trả hàng thì xuất phát từ dữ liệu bán nào?  
**Đáp án:** Chỉ sản phẩm có trong `ChiTietHoaDon_SanPham` của hóa đơn đã thanh toán, còn trong 168 giờ, và còn số lượng chưa nằm trên phiếu chờ/đã duyệt/đã hoàn tất. Dịch vụ không có dòng trong `ChiTietPhieuTraHang`.

**Câu 42.** Phiếu trả mới sinh ra ở trạng thái nào và ai là người lập?  
**Đáp án:** `Chờ xác nhận`. `nguoiLap` là nhân viên đang đăng nhập. Chưa có `nguoiDuyet`, chưa có tiền thực trả.

**Câu 43.** Duyệt thấp hơn số dự kiến thì bắt buộc gì?  
**Đáp án:** `lyDoGiamHoan` không rỗng, và `soTienDuocDuyet <= tongTienDuKien`. CHECK `CK_PhieuTraHang_giamHoan` và `CK_PhieuTraHang_duyetKhongVuot`.

**Câu 44.** Từ chối phiếu bắt buộc dữ liệu gì?  
**Đáp án:** `lyDoTuChoi` không rỗng và có `nguoiDuyet`. Số lượng của phiếu từ chối không còn bị tính vào “đã chiếm suất trả”.

**Câu 45.** Hoàn tất phiếu tác động kho ra sao?  
**Đáp án:** Chuyển `Đã duyệt` → `Đã hoàn tất`, ghi `soTienThucTra` và `thoiDiemHoanTat`, cộng `soLuongTon` đúng `soLuongTra` của dòng `Nguyên vẹn`. Dòng `Lỗi` không cộng kho.

**Câu 46.** Doanh thu bán và tiền trả có bị trừ ngay trên hóa đơn gốc không?  
**Đáp án:** Không sửa `HoaDon.tongTien`. Hóa đơn gốc giữ nguyên. Tiền trả là chứng từ `PhieuTraHang`. Doanh thu thuần chỉ trừ khi thống kê/dashboard đọc phiếu `Đã hoàn tất`.

**Câu 47.** Đơn giá trên dòng trả lấy ở đâu?  
**Đáp án:** Đơn giá chưa VAT đã lưu trên chi tiết hóa đơn gốc, không lấy `giaBan` hiện tại của sản phẩm. Đổi giá sau này không đổi số tiền được trả của hóa đơn cũ.

**Câu 48.** Một sản phẩm vừa trả 1 cái lỗi vừa 2 cái nguyên vẹn thì mấy dòng?  
**Đáp án:** Hai dòng vì khóa `(maPhieuTra, maSP, tinhTrang)`. Mỗi dòng có `soLuongTra` và `lyDoTra` riêng.

**Câu 49.** Footer POS ghi quy định nào cho người dùng?  
**Đáp án:** “Hóa đơn tự động tính thuế VAT 10% và giảm tồn kho khi thanh toán thành công.” Đúng với transaction `themHoaDon`: chưa thành công thì chưa trừ kho.

**Câu 50.** Hãy kể năm tình huống bán hàng bị từ chối và tầng nào từ chối.  
**Đáp án:** (1) Chưa chọn khách — `BanHangPanel` trước khi mở thanh toán. (2) Giỏ rỗng hoặc tổng ≤ 0 — cùng tầng view. (3) Tiền mặt không đủ — view, trước DAO. (4) Chuyển khoản mà bấm lưu tay — view bắt buộc chờ `PAID`. (5) Trùng mã, âm tồn hoặc quá hạn trả — SQL/DAO rollback hoặc `themPhieuTraHang` trả câu lỗi “quá hạn 168 giờ”.
