# Bộ câu hỏi hội đồng — 50 câu dashboard

**Phạm vi:** `DashboardPanel`, `Dashboard_DAO`.  
**Đáp án bám code hiện tại.** Dashboard là màn `DASHBOARD`, cả ba vai trò đều vào được, nhưng số liệu và nút đổi theo vai trò.

---

**Câu 1.** Dashboard khác trang thống kê ở mục đích sử dụng?  
**Đáp án:** Dashboard là màn hình điều hành ngay sau đăng nhập: chào người dùng, 4 KPI, biểu đồ, khối cơ cấu và danh sách việc cần xử lý. Thống kê là báo cáo chi tiết theo khoảng ngày, không đổi layout theo thu ngân hay chăm sóc.

**Câu 2.** Ba biến thể giao diện tương ứng vai trò nào?  
**Đáp án:** Enum `VaiTroDashboard`: `CHU_CUA_HANG` (“Chủ cửa hàng”), `THU_NGAN` (“Thu ngân”), `CHAM_SOC` (“Chăm sóc”). `xacDinhVaiTroHienTai` đọc `UserSession`: chưa đăng nhập thì coi là chủ (xem trước không qua `LoginFrame`); đã đăng nhập thì lần lượt nhận chủ, thu ngân, chăm sóc. Vai trò đã đăng nhập nhưng không thuộc ba tên trên rơi về nhánh thu ngân. Trong khi đó `coQuyenTruyCap` chỉ cho vai trò lạ mở mỗi màn `DASHBOARD`.

**Câu 3.** Câu chào và dòng mô tả ca của chủ cửa hàng nói gì?  
**Đáp án:** “Xin chào, {họ tên}”. Dòng ca: “Hôm nay {ngày} • Điều hành doanh thu, sản phẩm, nhân sự & kho hàng”.

**Câu 4.** Dòng mô tả ca của thu ngân và của chăm sóc?  
**Đáp án:** Thu ngân: “Nghiệp vụ quầy thu ngân POS & đối soát ca”. Chăm sóc: “Lịch hẹn chăm sóc thú cưng (ẩn dữ liệu tài chính)”.

**Câu 5.** Bộ lọc thời gian trên dashboard có những mốc nào, mốc mặc định là gì?  
**Đáp án:** Combo: “Hôm nay”, “7 ngày gần nhất”, “Tháng này”. Mặc định `mocThoiGianHienTai = "7 ngày gần nhất"`.

**Câu 6.** Kỳ trước dùng để so sánh tăng trưởng được tính thế nào?  
**Đáp án:** Hôm nay → đúng ngày hôm qua. Tháng này → cùng khoảng lùi một tháng (`minusMonths(1)` trên cả ngày đầu và ngày cuối). 7 ngày → từ `tuNgay - 7` đến `tuNgay - 1` (7 ngày liền trước kỳ hiện tại).

**Câu 7.** Công thức chuỗi tăng trưởng khi kỳ trước bằng 0?  
**Đáp án:** Nếu kỳ này > 0: “Mới phát sinh kỳ này”. Nếu kỳ này cũng ≤ 0: “0% so với kỳ trước”. Không chia cho 0.

**Câu 8.** Công thức phần trăm khi kỳ trước dương?  
**Đáp án:** `(kỳ này − kỳ trước) × 100 / kỳ trước`, chia `BigDecimal` scale 1, `HALF_UP`. Số dương có dấu `+`. Ví dụ 150 so với 100 → “+50.0% so với kỳ trước”.

**Câu 9.** Doanh thu thuần định nghĩa trong `getDoanhThuThuan`?  
**Đáp án:** Tổng `HoaDon.tongTien` (đã VAT) trong khoảng ngày, trừ tổng hoàn của phiếu `Đã hoàn tất` có `thoiDiemHoanTat` nằm trong khoảng. Tiền hoàn = `soTienThucTra * (1 + thueSuat)`, `thueSuat` null thì lấy 0.10. `soTienThucTra` gốc là chưa VAT.

**Câu 10.** Tham số `maNV` null khác với có giá trị?  
**Đáp án:** Null = toàn cửa hàng (KPI chủ). Có mã = chỉ hóa đơn `h.maNV = mã` và phiếu trả gắn hóa đơn của nhân viên đó (KPI “doanh thu ca” của thu ngân).

**Câu 11.** Khoảng ngày không hợp lệ thì doanh thu trả về gì?  
**Đáp án:** `BigDecimal.ZERO`. Mất kết nối cũng trả 0, không ném exception ra giao diện.

**Câu 12.** Bốn KPI của chủ cửa hàng là gì?  
**Đáp án:** (1) Doanh thu thuần kỳ này so với kỳ trước, bấm vào mở `STAT_REVENUE`. (2) Số lịch hẹn theo 4 trạng thái. (3) Cảnh báo tồn kho, bấm mở `STAT_INVENTORY`. (4) Phiếu trả “Chờ xác nhận”, bấm mở `RETURNS`.

**Câu 13.** Ngưỡng tồn thấp là bao nhiêu và đếm sản phẩm nào?  
**Đáp án:** Hằng `NGUONG_TON_THAP = 10`. `demSanPhamTonThap` đếm `SanPham` với `trangThai = 1` và `soLuongTon <= 10`. Hàng ngừng kinh doanh không vào cảnh báo.

**Câu 14.** KPI tồn kho hiển thị màu/câu chữ thế nào khi có và khi không có hàng thấp?  
**Đáp án:** Có hàng: phụ đề “Cần kiểm tra nhập hàng”, cờ tốt = false. Không có: “Tồn kho ổn định”, cờ tốt = true. Dòng meta luôn là “Ngưỡng tồn <= 10”.

**Câu 15.** Thẻ lịch hẹn của chủ đổi chữ khi chọn “Hôm nay” so với kỳ dài?  
**Đáp án:** Hôm nay: tiêu đề “Lịch hẹn hôm nay”, phụ “Chờ | Làm | Xong” và meta “Đã hủy: n lịch”. Kỳ 7 ngày hoặc tháng: tiêu đề “Lượt lịch hẹn (…)”, phụ là tỷ lệ hoàn thành, meta “Xong | Hủy”.

**Câu 16.** Tỷ lệ hoàn thành mẫu số là gì?  
**Đáp án:** Số hoàn thành chia cho (đã đặt + đang thực hiện + hoàn thành), không tính đã hủy. Bằng 0 thì hiển thị “-- %”, ngược lại một số lẻ dạng `%.1f%%`.

**Câu 17.** Ví dụ: 2 đã đặt, 1 đang làm, 5 hoàn thành, 4 đã hủy. Tỷ lệ hiển thị?  
**Đáp án:** Mẫu số = 2+1+5 = 8. Tỷ lệ = 5/8 = 62.5%. 4 lịch hủy chỉ hiện ở dòng mô tả, không kéo tỷ lệ xuống.

**Câu 18.** Thẻ trả hàng của chủ lấy trạng thái nào và tiền ước hoàn tính ra sao?  
**Đáp án:** `PhieuTraHang_DAO.CHUO_XAC_NHAN` (“Chờ xác nhận”), không lọc ngày, không lọc người lập. Tiền = tổng `tongTienDuKien * (1 + thueSuat)` — đây là ước hoàn có VAT, khác với số đã thực trả.

**Câu 19.** Bốn KPI của thu ngân?  
**Đáp án:** (1) Số hóa đơn đã lập trong kỳ, tách tiền mặt và chuyển khoản, mở `INVOICES`. (2) Dịch vụ chờ thanh toán, mở `BANHANG`. (3) Doanh thu ca của tôi so với kỳ trước, mở `INVOICES`. (4) Phiếu trả do chính thu ngân lập trong kỳ, mở `RETURNS`.

**Câu 20.** `getThongKeHoaDonThuNgan` trả mảng nào?  
**Đáp án:** `{tổng số hóa đơn, số hóa đơn tiền mặt, số hóa đơn chuyển khoản, tổng tongTien}`. Đếm bằng `CASE` trên `phuongThucTT`. Giao diện ghi nhãn PayOS cho nhánh chuyển khoản.

**Câu 21.** Nếu thu ngân không có `maNV` trên session thì các KPI tiền của họ ra sao?  
**Đáp án:** Không gọi DAO doanh thu/hóa đơn/phiếu. Mảng mặc định toàn 0 và dòng “Chưa xác định NV”. Tránh cộng nhầm doanh thu cả shop vào ca cá nhân.

**Câu 22.** “Dịch vụ chờ thanh toán” truy vấn điều kiện gì? Có lọc theo thu ngân không?  
**Đáp án:** `LichHen.trangThai = Hoàn thành` và `ChiTietLichHen.trangThaiThanhToan = 0`. Đếm `COUNT(DISTINCT maLichHen)`, cộng `giaDichVu` hiện tại của danh mục. Không lọc `maNV` — mọi thu ngân thấy chung backlog cả cửa hàng. Tiền là giá danh mục, chưa nhân VAT.

**Câu 23.** Phiếu trả trên KPI thu ngân khác KPI chủ thế nào?  
**Đáp án:** Thu ngân: mọi trạng thái, lọc `ngayLap` trong kỳ và `nguoiLap = maNV` của mình. Chủ: chỉ “Chờ xác nhận”, không lọc ngày, toàn shop, để duyệt.

**Câu 24.** Bốn KPI chăm sóc có số tiền không?  
**Đáp án:** Không. (1) Số lịch được giao trong kỳ, mở lịch hẹn. (2) Lịch sắp tới giờ. (3) Số hồ sơ hoàn thành chưa có `LichSuChamSoc`, mở `HISTORY`. (4) Tỷ lệ hoàn thành của chính nhân viên.

**Câu 25.** “Lịch được giao” lọc dữ liệu nào?  
**Đáp án:** `getThongKeLichHenTheoTrangThai(tu, den, maNV)` đếm theo `ngayGioHen` và `lh.maNV`. Không dùng ngày hoàn thành. Map luôn đủ 4 key, thiếu trạng thái thì giá trị 0.

**Câu 26.** “Lịch sắp tới giờ” chọn bản ghi nào?  
**Đáp án:** `TOP 1` lịch `Đã đặt`, `ngayGioHen >= GETDATE()`, đúng `maNV`, `ORDER BY ngayGioHen ASC`. Chuỗi hiển thị: thời gian `dd/MM HH:mm`, tên thú, tên khách. Không có thì “Không có lịch chờ”.

**Câu 27.** Hồ sơ chưa ghi chăm sóc đếm thế nào?  
**Đáp án:** Lịch `Hoàn thành` của nhân viên, `LEFT JOIN LichSuChamSoc`, `maLS IS NULL`. Không giới hạn khoảng ngày của combo — là tồn đọng mọi thời điểm.

**Câu 28.** Nút tác vụ nhanh của từng vai trò?  
**Đáp án:** Chủ: “Duyệt trả hàng” → `RETURNS`. Thu ngân: “+ Lập hóa đơn mới” → `BANHANG`, “+ Tạo phiếu trả hàng” → `RETURNS`, “Tra cứu hóa đơn” → `INVOICES`. Chăm sóc: “+ Tiếp nhận lịch hẹn” → `APPOINTMENTS`, “Ghi lịch sử chăm sóc” → `HISTORY`, “Danh sách thú cưng” → `PETS`. Cả ba có “Làm mới”.

**Câu 29.** Bấm KPI hoặc nút nhanh khi không đủ quyền thì sao?  
**Đáp án:** `moManHinh` kiểm tra trước. Chăm sóc bị chặn khỏi bán hàng, hóa đơn, trả hàng với thông báo không có quyền. `STAT_INVENTORY` chỉ đi tiếp nếu vai trò dashboard là chủ. Mã null (nút Làm mới) không chuyển màn mà nạp lại số.

**Câu 30.** Biểu đồ tầng 2 của chủ và thu ngân vẽ gì?  
**Đáp án:** Cột doanh thu tách sản phẩm và dịch vụ, đơn vị hiển thị triệu VNĐ. Chú thích hai màu: Sản phẩm và Dịch vụ. Tiêu đề chủ: “Doanh thu thuần (Sản phẩm vs Dịch vụ)”, đã trừ phiếu hoàn tất. Tiêu đề thu ngân: “Lưu lượng giao dịch theo mốc”.

**Câu 31.** Dữ liệu biểu đồ lấy từ hàm nào và đơn vị trong DAO là gì?  
**Đáp án:** `getDoanhThuTachSPVaDV`. Value là `double[]{tiền sản phẩm, tiền dịch vụ}` theo VNĐ đã gồm VAT. Panel quy đổi sang triệu lúc vẽ. Nhánh sản phẩm đã trừ hoàn trả; DAO ghi chú phiếu trả chỉ áp cho sản phẩm nên tiền trừ nằm ở series sản phẩm.

**Câu 32.** “Hôm nay” vẽ theo giờ hay theo ngày?  
**Đáp án:** `theoGio = true` khi mốc là Hôm nay: `DATEPART(HOUR, ...)`. Các mốc khác group theo ngày. Riêng trục “Hôm nay” còn được gom 6 khung: trước 10h, 10–12, 12–14, 14–16, 16–18, từ 18h trở đi (`xacDinhChiSoKhungGio`).

**Câu 33.** Biểu đồ chăm sóc vẽ gì?  
**Đáp án:** “Số ca chăm sóc theo ngày”, đơn vị lượt, một series. Nguồn `getSoCaChamSocTheoNgay` lọc đúng `maNV`. Không có điểm nào > 0 thì xóa nhãn (biểu đồ trống) thay vì vẽ toàn số 0.

**Câu 34.** Thu ngân vẽ biểu đồ doanh thu của ai?  
**Đáp án:** Chỉ `maNV` của session. Chủ truyền `maNV = null` để lấy cả cửa hàng. Không có mã nhân viên thì thu ngân nhận list rỗng, không fallback sang số cả shop.

**Câu 35.** Ba truy vấn bên trong `getDoanhThuTachSPVaDV` là gì?  
**Đáp án:** (1) Tổng `thanhTien` chi tiết sản phẩm nhân `(1+thueSuat)` theo ngày lập hóa đơn. (2) Tương tự với chi tiết dịch vụ. (3) Trừ `soTienThucTra *(1+thueSuat)` của phiếu hoàn tất theo `thoiDiemHoanTat`. Có lọc nhân viên thì thêm `h.maNV = ?`.

**Câu 36.** Khối “Cơ cấu & Top nổi bật” của chủ thể hiện gì?  
**Đáp án:** Tỷ trọng nguồn thu sản phẩm so với dịch vụ và danh sách mặt hàng/dịch vụ dẫn đầu trong kỳ (`getTopSanPhamVaDichVu`). Phụ đề: “Tỷ trọng nguồn thu và mặt hàng/dịch vụ dẫn đầu”.

**Câu 37.** Tỷ lệ hai phần làm tròn thế nào để tổng 100%?  
**Đáp án:** `tinhPhanTramHaiPhan`: phần 1 = `round(phan1 * 100 / tổng)`, phần 2 = `100 - phần 1`. Cả hai bằng 0 thì trả `[0, 0]`. Cách này tránh 33% + 66% = 99%.

**Câu 38.** Khối cơ cấu của thu ngân nói về điều gì?  
**Đáp án:** “Phương thức thanh toán & Đơn gần nhất”: đối soát số hóa đơn tiền mặt và chuyển khoản, kèm hóa đơn mới của chính thu ngân.

**Câu 39.** Khối cơ cấu của chăm sóc nói về điều gì?  
**Đáp án:** “Phân loại thú cưng & Dịch vụ nổi bật”: tỷ lệ chó/mèo (`getTyLeLoaiThuCung`) và top dịch vụ (`getTopDichVuChamSoc`) trong các ca của nhân viên. Không hiện tiền.

**Câu 40.** Bảng giữa màn hình của từng vai trò là danh sách gì?  
**Đáp án:** Chủ: lịch hẹn trong kỳ (`getLichHenBangChinh`). Thu ngân: lịch đã hoàn thành nhưng còn dịch vụ chưa thu (`getLichHenChoThuTien`). Chăm sóc: lịch được phân công cho mình, có giờ và ghi chú thú.

**Câu 41.** Khối cảnh báo của chủ gồm những danh sách nào?  
**Đáp án:** Sản phẩm tồn ≤ 10 (tối đa 8 dòng, `getDanhSachSanPhamTonThap`), phiếu trả cần xử lý, hóa đơn mới. Hết hàng thấp thì dòng “Không có sản phẩm sắp hết hàng (tồn <= 10)”.

**Câu 42.** Khối cảnh báo thu ngân và chăm sóc?  
**Đáp án:** Thu ngân: hóa đơn mới mình lập và phiếu trả cần theo dõi (kể cả phiếu đã duyệt chờ hoàn tiền tùy cờ `gomDaDuyetChoHoan`). Chăm sóc: lịch hoàn thành chưa ghi hồ sơ và lịch sắp tới (`getDanhSachLichHenChuaGhiHoSo`, `getDanhSachLichSapToi`).

**Câu 43.** Vì sao DAO dashboard không trả chuỗi đã format tiền?  
**Đáp án:** Comment kiến trúc: DAO chỉ trả `BigDecimal`, `Map`, `List<Object[]>`. Format VNĐ, phần trăm và việc ẩn tiền với chăm sóc nằm ở `DashboardPanel`.

**Câu 44.** `formatTien` in ra dạng nào?  
**Đáp án:** Số có phân cách hàng nghìn kiểu Việt (ví dụ `1.250.000`) cộng hậu tố ` đ`. Null được coi là 0.

**Câu 45.** Connection trong Dashboard_DAO có được đóng không?  
**Đáp án:** Không đóng connection dùng chung của `ConnectDB`. Chỉ đóng `PreparedStatement` và `ResultSet` bằng try-with-resources.

**Câu 46.** Làm mới dashboard có tạo lại session không?  
**Đáp án:** Không. Nút “Làm mới” gọi lại chuỗi nạp KPI, biểu đồ, bảng và cảnh báo với cùng `UserSession` và mốc thời gian đang chọn.

**Câu 47.** Đổi combo thời gian có ảnh hưởng ngưỡng tồn kho không?  
**Đáp án:** Không. Đếm tồn thấp và danh sách tồn thấp không nhận `tuNgay/denNgay`. Đổi mốc chỉ đổi doanh thu, lịch hẹn và hóa đơn trong kỳ.

**Câu 48.** Ngày hoàn tất trả hàng nằm trong kỳ nhưng hóa đơn bán nằm ngoài kỳ thì doanh thu thuần đổi thế nào?  
**Đáp án:** Phần bán không cộng (vì `ngayLap` ngoài kỳ) nhưng phần hoàn vẫn bị trừ (vì lọc `thoiDiemHoanTat`). Doanh thu thuần kỳ này có thể giảm dù trong kỳ không bán gì. Đây là quy tắc “ghi nhận theo ngày hoàn tiền”, cần nói rõ với hội đồng.

**Câu 49.** Chăm sóc có nhìn thấy doanh thu sản phẩm trên cùng dashboard không?  
**Đáp án:** Không. Nhánh `CHAM_SOC` không gọi `getDoanhThuThuan` hay `getDoanhThuTachSPVaDV`. Biểu đồ chỉ là số ca. Quyền menu cũng không có `STAT_*` hay `BANHANG`.

**Câu 50.** Hãy nêu một tình huống số dashboard và số báo cáo doanh thu không trùng tuyệt đối.  
**Đáp án:** Dashboard chủ lấy `tongTien` đã VAT trừ hoàn đã nhân VAT. Thẻ “DOANH THU THỰC TẾ” ở `ThongKePanel` lại lấy tổng `tongTienHang` (chưa VAT) của dòng bán trừ trị tuyệt đối thành tiền trả (thành tiền trả trong SQL đã gồm VAT). Cùng một kỳ, hai màn cố ý khác căn cứ. Ngoài ra dashboard thu ngân lọc `maNV`, báo cáo thống kê không lọc nhân viên.
