# Bộ câu hỏi hội đồng — 50 câu thống kê và báo cáo

**Phạm vi:** `ThongKePanel`, `ThongKe_DAO`, menu “Thống kê & báo cáo”.  
**Đáp án bám code hiện tại.**

---

**Câu 1.** Menu thống kê gồm những mục nào và mã màn hình tương ứng?  
**Đáp án:** Cha `STAT_PARENT`. Bốn mục: `STAT_REVENUE` “Thống kê doanh thu”, `STAT_PRODUCTS` “Thống kê số lượng sản phẩm”, `STAT_SERVICES` “Thống kê lượt sử dụng dịch vụ”, `STAT_INVENTORY` “Báo cáo tồn kho”.

**Câu 2.** Ai vào được các màn này?  
**Đáp án:** Chủ cửa hàng, vì `coQuyenTruyCap` của chủ chỉ loại `BANHANG`, `PETS`, `APPOINTMENTS`, `HISTORY`. Thu ngân và chăm sóc không có mã `STAT_*` trong tập quyền, nên mục menu bị ẩn. KPI doanh thu của chủ bấm thẳng vào `STAT_REVENUE`; KPI tồn kho bấm vào `STAT_INVENTORY`.

**Câu 3.** Bốn mã có phải bốn lớp giao diện khác nhau không?  
**Đáp án:** Không. Cùng một `ThongKePanel`. `MainFrame` tạo bốn instance hoặc gọi `setupScreenMode(code)` để đổi cột, bộ lọc và câu DAO.

**Câu 4.** `ThongKe_DAO` có mấy hàm báo cáo?  
**Đáp án:** Bốn: `getThongKeDoanhThu`, `getThongKeSanPham`, `getThongKeDichVu`, `getBaoCaoTonKho`. Không nhận `maNV`. Mọi số là toàn cửa hàng.

**Câu 5.** Bộ lọc thời gian trên panel có những lựa chọn nào?  
**Đáp án:** “Hôm nay”, “Theo Tháng”, “Theo Năm”, “Tùy chọn khoảng”. Ô từ ngày / đến ngày là chuỗi `yyyy-MM-dd` (`LocalDate.toString()`).

**Câu 6.** Mỗi lựa chọn điền khoảng ngày ra sao?  
**Đáp án:** Hôm nay: cả hai ô = hôm nay, khóa sửa. Theo Tháng: từ ngày đầu tháng đến hôm nay, khóa sửa. Theo Năm: từ 1 tháng 1 của năm `now.minusYears(4)` đến hôm nay (cửa sổ 5 năm lịch), khóa sửa. Tùy chọn: mở khóa hai ô để gõ.

**Câu 7.** Báo cáo tồn kho có dùng bộ lọc ngày không?  
**Đáp án:** Không. `setupScreenMode` ẩn `panelFilter` khi mã là `STAT_INVENTORY`. `getBaoCaoTonKho` là `SELECT` toàn bộ `SanPham`, không mệnh đề `WHERE` theo ngày.

**Câu 8.** Nút “Thống kê” và nút “Xuất Excel” làm gì?  
**Đáp án:** “Thống kê” gọi `loadDataToTable`. “Xuất Excel” chỉ `JOptionPane`: “Chức năng xuất Excel đang được phát triển!”. Không tạo file `.xls`/`.xlsx`, không dùng Apache POI.

**Câu 9.** Biểu đồ cột được hiện ở màn nào?  
**Đáp án:** `chartWrapper.setVisible` chỉ true với `STAT_REVENUE`. Sản phẩm và dịch vụ vẫn gọi `chartRevenue.setData` trong `loadDataToTable`, nhưng vỏ biểu đồ đang bị ẩn. Tồn kho gọi `clearData` và cũng ẩn biểu đồ.

**Câu 10.** Cách “phân trang” của bảng?  
**Đáp án:** Không có số trang. `renderPage` lần đầu lấy 10 dòng (`displayedCount` từ 0 được gán 10). “Xem thêm” tăng 10 cho đến hết `allRows`. Nút ẩn khi đã hiện hết. Nhãn luôn là “Hiển thị {đang hiện}/{tổng} hoá đơn” dù bảng đang là sản phẩm, dịch vụ hay tồn kho.

**Câu 11.** Cột bảng doanh thu?  
**Đáp án:** STT, Mã HĐ / Phiếu, Ngày tạo, Loại, Khách hàng, Tiền chưa VAT, Thành tiền.

**Câu 12.** Câu SQL doanh thu gồm mấy nhánh?  
**Đáp án:** Hai nhánh `UNION ALL`. Nhánh “Bán hàng” từ `HoaDon` theo `CAST(ngayLap AS DATE)`. Nhánh “Trả hàng” từ `PhieuTraHang` trạng thái `Đã hoàn tất`, `thoiDiemHoanTat` không null, lọc theo ngày hoàn tất chứ không theo ngày lập phiếu.

**Câu 13.** Nhánh bán hàng lấy những số nào?  
**Đáp án:** `tongTienHang` ghi vào “Tiền chưa VAT”; `tongTien` (computed, đã VAT) ghi vào “Thành tiền”. Khách null thì nhãn `Khách lẻ` qua `COALESCE`. Loại cố định `Bán hàng`.

**Câu 14.** Nhánh trả hàng lấy những số nào?  
**Đáp án:** Tiền chưa VAT = `-(soTienThucTra)` (0 nếu null). Thành tiền = `-(soTienThucTra) * (1 + thueSuat)`, thuế null thì 0.10. Cả hai âm để khi cộng dồn trên biểu đồ theo ngày thì tự trừ. Loại = `Trả hàng`. Mã cột vẫn alias `maHD` nhưng giá trị là `maPhieuTra`.

**Câu 15.** Bốn thẻ tổng của màn doanh thu và công thức?  
**Đáp án:** (1) TỔNG DOANH THU (CHƯA VAT) = tổng `tienChuaVAT` của dòng loại Bán hàng. (2) TỔNG THANH TOÁN (GỒM VAT) = tổng `thanhTien` dòng Bán hàng. (3) TỔNG TIỀN HOÀN TRẢ = tổng trị tuyệt đối `thanhTien` dòng Trả hàng (tức đã gồm VAT). (4) DOANH THU THỰC TẾ = thẻ 1 − thẻ 3.

**Câu 16.** Vì sao “doanh thu thực tế” trên thẻ 4 dễ bị hỏi là lệch đơn vị?  
**Đáp án:** Thẻ 1 là chưa VAT, thẻ 3 là hoàn đã nhân `(1+thueSuat)`. Hiệu hai số không cùng căn cứ thuế. Doanh thu thuần trên dashboard thì trừ trên mặt đã VAT (`tongTien` bán trừ hoàn đã VAT). Hai màn không dùng chung một công thức.

**Câu 17.** Ví dụ trong kỳ: bán `tongTienHang` 1.000.000 (VAT 100.000, tổng 1.100.000), hoàn tất một phiếu `soTienThucTra` 100.000, thuế hóa đơn gốc 10%. Bốn thẻ ra sao?  
**Đáp án:** Thẻ 1 = 1.000.000. Thẻ 2 = 1.100.000. Dòng trả: chưa VAT hiển thị −100.000; thành tiền = −110.000. Thẻ 3 = 110.000. Thẻ 4 = 1.000.000 − 110.000 = 890.000. Con số 890.000 không phải “tiền hàng trừ giá vốn trả” thuần một loại thuế.

**Câu 18.** Biểu đồ doanh thu group theo gì?  
**Đáp án:** Nếu combo đang là “Theo Năm”: lấy 4 ký tự đầu của chuỗi ngày (năm) và cộng `thanhTien`. Ngược lại lấy 10 ký tự đầu (ngày `yyyy-MM-dd`). Dòng trả âm làm cột ngày hôm hoàn tiền thấp xuống. Tiêu đề: “Doanh thu theo năm (VNĐ)” hoặc “Doanh thu theo ngày (VNĐ)”.

**Câu 19.** Phiếu trả “Chờ xác nhận” hoặc “Đã duyệt” có xuất hiện trong báo cáo doanh thu không?  
**Đáp án:** Không. SQL bắt `trangThai = Đã hoàn tất` và `thoiDiemHoanTat IS NOT NULL`. Tiền chưa chi không làm giảm doanh thu kỳ.

**Câu 20.** Cột bảng thống kê sản phẩm?  
**Đáp án:** STT, Mã SP, Tên sản phẩm, ĐVT, SL Bán, SL Trả, SL Thực tế.

**Câu 21.** SL Bán, SL Trả, SL Thực tế định nghĩa thế nào?  
**Đáp án:** SL Bán = tổng `ChiTietHoaDon_SanPham.soLuong` của hóa đơn có `ngayLap` trong kỳ. SL Trả = tổng `soLuongTra` trên phiếu đã hoàn tất có `thoiDiemHoanTat` trong kỳ (mọi tình trạng Nguyên vẹn và Lỗi). SL Thực tế = SL Bán − SL Trả. Sản phẩm không phát sinh vẫn ra dòng nhờ `FROM SanPham` và `COALESCE(...,0)`.

**Câu 22.** Bốn thẻ của màn sản phẩm?  
**Đáp án:** TỔNG SL BÁN THỰC TẾ (tổng cột sl thực tế, hậu tố “ SP”); TỔNG SL ĐÃ BÁN; TỔNG SL KHÁCH TRẢ; SẢN PHẨM GHI NHẬN = `list.size()` tức số mặt hàng trong bảng `SanPham`, không phải số mặt hàng có bán trong kỳ. Hậu tố thẻ 4 là “ Mặt hàng”.

**Câu 23.** Một sản phẩm bán 10 trong kỳ, khách trả 4 cái của hóa đơn tháng trước nhưng hoàn tất trong kỳ. SL thực tế?  
**Đáp án:** 10 − 4 = 6. Ngày bán và ngày hoàn tất là hai mốc độc lập, giống cách trừ doanh thu. Có thể ra số âm nếu trong kỳ trả nhiều hơn bán.

**Câu 24.** Hàng trả tình trạng “Lỗi” có bị trừ khỏi SL thực tế không?  
**Đáp án:** Có. Subquery trả không lọc `tinhTrang`. Lỗi hay nguyên vẹn đều giảm sản lượng bán thực tế. Khác với kho: chỉ nguyên vẹn mới được cộng tồn khi hoàn tất.

**Câu 25.** Vì sao báo cáo sản phẩm không có `ORDER BY` ở SQL ngoài STT tăng dần lúc đọc?  
**Đáp án:** DAO không `ORDER BY`. Thứ tự dòng phụ thuộc kế hoạch thực thi của SQL Server. STT là biến `stt++` trên Java theo thứ tự ResultSet, không phải xếp theo sản lượng.

**Câu 26.** Cột bảng dịch vụ?  
**Đáp án:** STT, Mã DV, Tên dịch vụ, Đơn giá, Số lượt, Doanh thu DV.

**Câu 27.** Hai nguồn cộng vào thống kê dịch vụ?  
**Đáp án:** (1) `ChiTietLichHen` join `LichHen` trạng thái `Hoàn thành`, lọc `CAST(ngayGioHen AS DATE)` trong kỳ — không phải ngày hoàn thành. Doanh thu nhánh này = `COUNT(*) * giaDichVu` hiện tại trong danh mục. (2) `ChiTietHoaDon_DichVu` với `maLichHen IS NULL`, lọc theo `ngayLap` hóa đơn, doanh thu = `SUM(donGia)` đã chốt lúc bán.

**Câu 28.** Hệ quả của cách tính nhánh lịch hẹn?  
**Đáp án:** Đổi giá dịch vụ hôm nay sẽ đổi doanh thu báo cáo của các lịch cũ còn trong kỳ, vì giá không lấy từ hóa đơn mà lấy giá danh mục. Lượt vẫn là số dòng chi tiết lịch. Dịch vụ chưa từng hoàn thành và chưa bán lẻ (maLichHen null) không có trong kết quả vì dùng `JOIN` chứ không `LEFT JOIN` — khác báo cáo sản phẩm vốn liệt kê cả mặt hàng 0.

**Câu 29.** Bốn thẻ màn dịch vụ?  
**Đáp án:** TỔNG LƯỢT DỊCH VỤ (tổng số lượt); TỔNG DOANH THU DỊCH VỤ (tổng `tongDoanhThuDV`, format tiền); DỊCH VỤ CUNG CẤP = số dòng kết quả; TRẠNG THÁI luôn chữ “Hoàn thành” (nhãn tĩnh, không đếm trạng thái khác).

**Câu 30.** Dịch vụ của lịch “Đang thực hiện” có được tính không?  
**Đáp án:** Không. Nhánh lịch chỉ lấy `Hoàn thành`. Nhánh hóa đơn chỉ lấy dòng bán lẻ `maLichHen IS NULL`. Dịch vụ đã gắn lịch nhưng mới thu tiền, lịch chưa hoàn thành, không vào nhánh 1; nếu đã có `maLichHen` trên hóa đơn thì cũng không vào nhánh 2.

**Câu 31.** Cột báo cáo tồn kho?  
**Đáp án:** STT, Mã SP, Tên sản phẩm, ĐVT, Đơn giá bán, Số lượng tồn.

**Câu 32.** Đơn giá bán trên báo cáo tồn lấy từ đâu?  
**Đáp án:** `SanPham.getGiaBan()`, tức `giaNhap + tienLoi`. Format `#,##0 VNĐ`. Null thì chuỗi “0 VNĐ”. DAO không chọn cột computed trong SELECT mà đọc `giaNhap` và `tienLoi` rồi entity tính lại.

**Câu 33.** Bốn thẻ tồn kho?  
**Đáp án:** TỔNG LOẠI SẢN PHẨM = số dòng `SanPham` (đếm sản phẩm, chữ “Loại” trên thẻ dễ gây nhầm với `LoaiSanPham`); TỔNG SỐ LƯỢNG TỒN = tổng `soLuongTon`; TRẠNG THÁI KHO luôn “Ổn định” (không nhìn ngưỡng 10); CẬP NHẬT LÚC luôn “Hôm nay”.

**Câu 34.** Tồn kho có phân biệt đang kinh doanh và ngừng bán không?  
**Đáp án:** Không. `SELECT` không lọc `trangThai`. Sản phẩm ngừng kinh doanh vẫn cộng vào tổng tồn. Dashboard thì chỉ cảnh báo tồn ≤ 10 với `trangThai = 1`. Hai màn cố ý khác tập dữ liệu.

**Câu 35.** Báo cáo tồn có cảnh báo hàng dưới ngưỡng 10 không?  
**Đáp án:** Bản thân `ThongKePanel` không tô dòng và không đếm ngưỡng. Ngưỡng 10 chỉ có trên dashboard (`NGUONG_TON_THAP`). Người dùng sang tồn kho để xem sổ lượng, không thấy danh sách “sắp hết” được tính sẵn.

**Câu 36.** Index nào phục vụ trực tiếp báo cáo doanh thu theo ngày?  
**Đáp án:** `IX_HoaDon_ngayLap` trên `HoaDon(ngayLap)` INCLUDE `(tongTienHang, tongTien)`. Truy vấn lọc ngày và lấy hai cột tiền đỡ phải tra về bảng chính. Phiếu trả dùng `IX_PhieuTraHang_hoanTat (trangThai, thoiDiemHoanTat)`.

**Câu 37.** Vì sao so sánh ngày đều `CAST(... AS DATE)`?  
**Đáp án:** `ngayLap` và `thoiDiemHoanTat` là `DATETIME2`. CAST bỏ giờ để “Hôm nay” và khoảng ngày gồm mọi chứng từ trong các ngày đó, kể cả cuối ngày.

**Câu 38.** Khoảng từ ngày > đến ngày thì DAO xử lý thế nào?  
**Đáp án:** Không kiểm tra trên Java. SQL `BETWEEN` không trả dòng nếu cận dưới lớn hơn cận trên. Bảng và thẻ bằng 0 / rỗng, không có thông báo “khoảng ngày sai”.

**Câu 39.** Mất kết nối lúc bấm Thống kê thì người dùng thấy gì?  
**Đáp án:** DAO bắt `SQLException`, `printStackTrace`, trả list rỗng. Panel vẽ thẻ 0 và bảng trống, không hộp thoại lỗi riêng. Dễ hiểu nhầm là kỳ đó không có doanh thu.

**Câu 40.** Định dạng tiền trên thẻ dùng mẫu nào?  
**Đáp án:** `DecimalFormat("#,##0 VNĐ")`. Không có số lẻ. Tiền lẻ dưới 1 đồng bị làm tròn theo `DecimalFormat` mặc định. Cột bảng doanh thu vẫn đưa `double` thô từ ResultSet vào model.

**Câu 41.** `getBaoCaoTonKho` dùng `Statement` hay `PreparedStatement`?  
**Đáp án:** `Statement`, vì câu SQL không có tham số. Ba hàm kia dùng `PreparedStatement` với bốn dấu `?` (hai cho nhánh bán/lịch, hai cho nhánh trả hoặc nhánh hóa đơn dịch vụ).

**Câu 42.** Tham số ngày được set kiểu gì?  
**Đáp án:** `setString` với chuỗi `yyyy-MM-dd`. SQL Server so sánh được với `CAST(cột AS DATE)`. Khác dashboard, nơi `Dashboard_DAO` dùng `ps.setDate`.

**Câu 43.** STT có lưu trong database không?  
**Đáp án:** Không. Cả bốn báo cáo đánh STT trên Java khi duyệt ResultSet. Đổi thứ tự ResultSet là đổi STT. “Xem thêm” không đánh lại số.

**Câu 44.** Biểu đồ sản phẩm (dù đang bị ẩn) group theo cột nào?  
**Đáp án:** `byProd.merge(tên sản phẩm ở row[2], sl thực tế row[6])`. Tiêu đề chuỗi “Số lượng bán thực tế theo sản phẩm”, đơn vị “SP”. Nhiều sản phẩm trùng tên sẽ bị cộng chung một cột.

**Câu 45.** Biểu đồ dịch vụ group theo gì?  
**Đáp án:** Theo tên dịch vụ (`row[2]`), giá trị là doanh thu (`row[5]`), tiêu đề “Doanh thu dịch vụ theo loại”, đơn vị “VNĐ”. Không group theo số lượt.

**Câu 46.** Màn doanh thu có tách riêng doanh thu sản phẩm và doanh thu dịch vụ không?  
**Đáp án:** Không. Mỗi hóa đơn là một dòng `tongTien` gộp. Muốn tách hai nguồn phải xem dashboard (`getDoanhThuTachSPVaDV`) hoặc tự suy từ chi tiết hóa đơn. Thống kê dịch vụ là báo cáo riêng, không trừ phiếu trả.

**Câu 47.** Khách của dòng trả hàng hiển thị tên nào?  
**Đáp án:** Join phiếu → hóa đơn → khách. `COALESCE(hoTen, N'Khách lẻ')`. Khách vãng lai có tên thật “Khách vãng lai” nên không rơi vào nhãn “Khách lẻ”, trừ khi mất join.

**Câu 48.** Báo cáo có lọc theo quầy hoặc nhân viên lập hóa đơn không?  
**Đáp án:** Không. Không có combo nhân viên. Chủ xem số toàn shop. Đây là khác biệt cố ý với dashboard thu ngân.

**Câu 49.** Nếu cần đối soát “tiền thực thu trong két hôm nay”, màn nào gần đúng hơn?  
**Đáp án:** Không màn nào ghi két tiền mặt riêng. Gần nhất là dashboard thu ngân: số hóa đơn tiền mặt đối số chuyển khoản và doanh thu thuần theo `maNV`, đã VAT, đã trừ hoàn tất. Thẻ “TỔNG THANH TOÁN” của thống kê là mọi phương thức, cả shop, chưa trừ hoàn theo cùng đơn vị thuế. Tiền mặt lúc bán còn nằm ở `tienKhachDua` / `tienThua` nhưng báo cáo không đọc hai cột đó.

**Câu 50.** Hãy nêu năm ý phản biện nếu hội đồng nói “báo cáo đã trừ trả hàng đúng bản chất kế toán”.  
**Đáp án:** (1) Chỉ phiếu `Đã hoàn tất` mới bị trừ; phiếu chờ duyệt chưa trừ. (2) Doanh thu trừ theo ngày hoàn tất, không theo ngày bán — kỳ bán và kỳ trả lệch nhau. (3) Thẻ “thực tế” trừ số đã VAT khỏi số chưa VAT. (4) SL trả trừ cả hàng Lỗi, trong khi kho chỉ cộng lại hàng Nguyên vẹn. (5) Doanh thu dịch vụ theo lịch lấy giá danh mục hiện tại và ngày giờ hẹn, không lấy `donGia` đã chốt trên hóa đơn và không trừ hoàn (phiếu trả cũng không đụng dịch vụ). Xuất Excel chưa làm, nên số liệu chỉ xem trên bảng, mỗi lần 10 dòng.
