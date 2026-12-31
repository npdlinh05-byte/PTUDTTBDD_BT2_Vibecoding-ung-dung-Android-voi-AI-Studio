# Nhật ký thực hiện Bài tập số 2: Vibe coding ứng dụng Android với AI Studio

- **Tên sản phẩm:** Đăng ký GCN TNUT
- **Sinh viên thực hiện:** Nguyễn Phạm Đan Linh
- **MSSV:** `K235480106095`
- **Lớp:** `K59KTP.K01`
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) — Mã `TEE0419`
- **Repository GitHub:** [npdlinh05-byte/PTUDTTBDD_BT2_Vibecoding-ung-dung-Android-voi-AI-Studio](https://github.com/npdlinh05-byte/PTUDTTBDD_BT2_Vibecoding-ung-dung-Android-voi-AI-Studio)

---

## 1. Ý tưởng ban đầu và các yêu cầu đặt ra

### Ý tưởng ban đầu
Tiếp nối và nâng cấp từ sản phẩm **Bài tập số 1** (ứng dụng 3 màn hình *Đăng ký Giấy chứng nhận tại `portal.tnut` kết hợp n8n Webhook* viết bằng MIT App Inventor), ở Bài tập số 2 em nâng cấp toàn bộ ứng dụng thành **ứng dụng Android native** hiện đại sử dụng **Kotlin** và **Jetpack Compose (Material 3)**.

*(Hình ảnh nền tảng Bài 1 thực hiện trên MIT App Inventor — giao diện Designer & Blocks của `Screen3` gửi dữ liệu tới `https://dan-linh25.app.n8n.cloud/webhook/dang-ky-gcn`):*

<img src="images/00-bai1-mit-designer.jpg" width="600">

*Hình 1: Giao diện thiết kế (Designer) màn hình Screen3 — Phiếu đăng ký Giấy chứng nhận của ứng dụng Bài 1 trên MIT App Inventor.*

<img src="images/00-bai1-mit-blocks.jpg" width="600">

*Hình 2: Các khối lệnh (Blocks) xử lý gửi dữ liệu HTTP POST JSON tới Webhook n8n và nhận kết quả trên MIT App Inventor (Bài 1).*

### Các yêu cầu đặt ra
- **Ngôn ngữ & Giao diện:** Kotlin + Jetpack Compose Material 3, Navigation Compose 3 màn hình (`Trang chủ`, `Thông tin tác giả`, `Phiếu đăng ký GCN`), `minSdk = 24`, `targetSdk = 35`.
- **Chức năng chính:**
  - Form nhập liệu: `MSSV`, `Họ và tên`, `Loại GCN` (Dropdown), `Email nhận thông báo` kèm kiểm tra hợp lệ (validation).
  - Kết nối **n8n Webhook** qua HTTP `POST` JSON (`mssv`, `ho_ten`, `loai_gcn`, `email`) và đọc kết quả JSON trả về (`status`, `ma_phieu`, `sinh_vien`, `loai_gcn`, `email`, `thoi_gian`).
  - **Cơ chế Mô phỏng Offline & Fallback thông minh:** Tự động sinh mã phiếu dạng `GCN-TNUT-XXXX` khi bật chế độ mô phỏng hoặc khi chưa có server n8n / mất kết nối mạng, đảm bảo demo luôn hoạt động ổn định.
  - Lưu lịch sử các phiếu đã đăng ký gần đây ngay trên thiết bị bằng `SharedPreferences`.

---

## 2. Quá trình trao đổi với AI và Prompt cuối cùng

Em đã trao đổi với trợ lý AI (Antigravity / Gemini) để phân tích yêu cầu đề bài, đối chiếu cấu trúc JSON Webhook từ Bài 1 và tinh chỉnh thành một prompt hoàn chỉnh cho Google AI Studio.

<img src="images/01-y-tuong-prompt.jpg" width="600">

*Hình 3: Quá trình trao đổi với AI để phân tích đề bài Bài tập số 2 và xây dựng prompt hoàn chỉnh.*

### Prompt cuối cùng sử dụng trong Google AI Studio

```text
Hãy đóng vai một kỹ sư Android cao cấp. Hãy tạo cho tôi một dự án ứng dụng Android hoàn chỉnh, biên dịch được ngay bằng Android Studio phiên bản mới nhất, sử dụng ngôn ngữ Kotlin và giao diện Jetpack Compose (Material 3).

1. THÔNG TIN DỰ ÁN & TÁC GIẢ
- Tên ứng dụng (App Name): Đăng ký GCN TNUT
- Package name: com.tnut.dangkygcn
- Ngôn ngữ & UI: Kotlin + Jetpack Compose + Material 3 (minSdk = 24, targetSdk = 35, compileSdk = 35).
- Tác giả: Nguyễn Phạm Đan Linh | MSSV: K235480106095 | Lớp: K59KTP.K01
- Mô tả: Nâng cấp từ ứng dụng Bài 1 (MIT App Inventor) thành ứng dụng Android native hỗ trợ sinh viên đăng ký Giấy chứng nhận (GCN) tại portal.tnut kết hợp xử lý tự động qua n8n Webhook.

2. YÊU CẦU KIẾN TRÚC & GIAO DIỆN (3 MÀN HÌNH + NAVIGATION)
Sử dụng Navigation Compose:
- Màn hình 1: Trang chủ (HomeScreen) — Giới thiệu hệ thống, thẻ trạng thái chế độ hiện tại, 2 nút "Vào đăng ký GCN" và "Thông tin tác giả".
- Màn hình 2: Thông tin tác giả (AuthorScreen) — Hiển thị Họ tên, MSSV, Lớp, Học phần TEE0419 và nút quay lại.
- Màn hình 3: Phiếu đăng ký GCN & Kết quả (RegisterScreen) — Form MSSV, Họ tên, Dropdown Loại GCN (ExposedDropdownMenuBox), Email; cấu hình Switch Chế độ mô phỏng (Offline) + URL Webhook n8n; Validation; Loading; Result Card; lưu Lịch sử đăng ký gần đây.

3. LOGIC KẾT NỐI n8n WEBHOOK & FALLBACK MÔ PHỎNG
- Khai báo quyền INTERNET trong AndroidManifest.xml.
- Dùng Coroutines + HttpURLConnection gửi HTTP POST JSON (mssv, ho_ten, loai_gcn, email) và parse JSON response (status, ma_phieu, sinh_vien, loai_gcn, email, thoi_gian).
- Tự động fallback sang chế độ mô phỏng sinh mã GCN-TNUT-XXXX nếu bật chế độ mô phỏng hoặc kết nối thất bại.

4. ĐẦU RA YÊU CẦU
- Cấu trúc thư mục chuẩn Android Studio Project (settings.gradle.kts, build.gradle.kts, app/build.gradle.kts, AndroidManifest.xml, mã nguồn Kotlin).
- File README.md giới thiệu dự án và tác giả.
```

---

## 3. Các bước sinh code, đưa lên GitHub và biên dịch trong Android Studio

### Bước 3.1. Sinh mã nguồn bằng Google AI Studio
Dán prompt đã tinh chỉnh vào **Google AI Studio** (`aistudio.google.com`). AI Studio sinh đầy đủ dự án Android Kotlin + Jetpack Compose, file `README.md` và phần xem trước giao diện, sau đó tải dự án `.zip` về máy.

<img src="images/02-aistudio-sinh-code.jpg" width="600">

*Hình 4: Google AI Studio sinh toàn bộ mã nguồn Android (Kotlin + Jetpack Compose), README.md và giao diện xem trước cho dự án Đăng ký GCN TNUT.*

### Bước 3.2. Đưa mã nguồn lên GitHub (Public)
Bổ sung file `.gitignore` chuẩn cho Android, khởi tạo Git và đẩy mã nguồn lên repository Public `PTUDTTBDD_BT2_Vibecoding-ung-dung-Android-voi-AI-Studio`.

<img src="images/03-push-github.jpg" width="600">

*Hình 5: Mã nguồn dự án và file README.md sau khi được đưa lên repository GitHub ở chế độ Public.*

### Bước 3.3. Mở dự án và biên dịch APK bằng Android Studio
Mở dự án trong **Android Studio**, tiến hành Gradle Sync và biên dịch APK (`Build -> Generate App Bundles or APKs -> Generate APKs`).

> **Khó khăn thực tế & cách khắc phục:**
> - Khi Sync Gradle lần đầu, Android Gradle Plugin báo lỗi đường dẫn chứa ký tự không phải ASCII (`OneDrive\ドキュメント\...` trên Windows). Đã khắc phục bằng cách bổ sung `android.overridePathCheck=true` vào file `gradle.properties`.
> - Sau khi khắc phục, dự án Sync thành công và build APK hoàn tất không có lỗi (`Build DangKyGCN-TNUT: finished`).

<img src="images/04-android-studio-build.jpg" width="600">

*Hình 6: Android Studio Sync Gradle và biên dịch thành công APK (`Build DangKyGCN-TNUT: finished`) sau khi bổ sung `android.overridePathCheck=true`.*

---

## 4. Chạy thử ứng dụng trên máy ảo Android

Khởi chạy ứng dụng trên máy ảo **Pixel 6 (API 34)** trong Android Studio *(đã chuyển cấu hình `Graphics acceleration` của máy ảo sang `Software` để tránh crash đồ họa trên Windows)*.

Kết quả chạy thử thực tế:
- Giao diện Material 3 hiển thị rõ ràng, chuyển đổi mượt mà giữa 3 tab **Trang chủ**, **Đăng ký**, **Tác giả**.
- Thử nghiệm gửi phiếu đăng ký GCN (loại *GCN Hoàn thành CT*), ứng dụng sinh mã phiếu `GCN-TNUT-4633` kèm thời gian, lý do fallback và tự động lưu vào danh sách **Lịch sử đăng ký gần đây**.

<img src="images/05-app-chay-tren-dien-thoai.jpg" width="600">

*Hình 7: Ứng dụng Đăng ký GCN TNUT chạy trên máy ảo Pixel 6 (API 34), sinh mã phiếu `GCN-TNUT-4633` ở chế độ mô phỏng Offline và lưu lịch sử.*

---

## 5. Chạy thử thực tế trên điện thoại Samsung S23 Ultra & kết nối n8n Cloud

Sau khi kiểm thử trên máy ảo, em cài đặt trực tiếp ứng dụng lên thiết bị thật **Samsung Galaxy S23 Ultra (`SM-S918B`)** qua USB Debugging (`adb install`) và kết nối tới workflow n8n Cloud (`https://dan-linh25.app.n8n.cloud/webhook/dang-ky-gcn`).

- **Màn hình Trang chủ & Thông tin tác giả trên Samsung S23 Ultra:**
  - Trạng thái hiển thị rõ chế độ **Webhook n8n** đang hoạt động và đầy đủ thông tin sinh viên.

<img src="images/06-s23-trang-chu.jpg" width="320">

*Hình 8: Màn hình Trang chủ (`HomeScreen`) trên Samsung S23 Ultra hiển thị trạng thái kết nối Webhook n8n sẵn sàng.*

<img src="images/07-s23-tac-gia.jpg" width="320">

*Hình 9: Màn hình Thông tin tác giả (`AuthorScreen`) trên Samsung S23 Ultra hiển thị đầy đủ thông tin sinh viên Nguyễn Phạm Đan Linh — MSSV `K235480106095` — Lớp `K59KTP.K01`.*

- **Gửi phiếu đăng ký thực tế từ S23 Ultra tới n8n Cloud:**
  - Ứng dụng gửi HTTP `POST` JSON lên n8n Cloud thành công; trong nhật ký thực thi (`Executions`) của n8n ghi nhận đầy đủ dữ liệu gửi từ `SM-S918B` (`Nguyễn Văn Tùng - K12345678910 - GCN Tốt nghiệp tạm thời`) và sinh mã phiếu `GCN-TNUT-4806`.
  - Đồng thời kiểm chứng luôn cơ chế **Fallback thông minh** trên app khi node `Tra Ket Qua Ve App` trên n8n đang trả về định dạng `Text` thay vì `JSON`: app tự động bắt lỗi parse và sinh mã dự phòng `GCN-TNUT-7384`, không bị crash.

<img src="images/08-s23-dang-ky-ket-qua.jpg" width="320">

*Hình 10: Màn hình Phiếu đăng ký GCN trên Samsung S23 Ultra khi gửi tới n8n Cloud và kích hoạt cơ chế fallback sinh mã `GCN-TNUT-7384` do phản hồi dạng Text.*

- **Kết quả ghi nhận trên n8n Cloud (Webhook nhận → Xử lý sinh mã phiếu → Trả kết quả):**

<img src="images/09-n8n-webhook-nhan.jpg" width="600">

*Hình 11: Node `Webhook Nhan Yeu Cau` trên n8n Cloud (Execution #48) nhận thành công dữ liệu JSON từ thiết bị Samsung `SM-S918B`.*

<img src="images/10-n8n-xu-ly-ma-phieu.jpg" width="600">

*Hình 12: Node `Xu Ly & Sinh Ma Phieu` trên n8n Cloud xử lý thông tin sinh viên `Nguyễn Văn Tùng (K12345678910)` và sinh mã phiếu `GCN-TNUT-4806`.*

<img src="images/11-n8n-tra-ket-qua.jpg" width="600">

*Hình 13: Node `Tra Ket Qua Ve App` trên n8n Cloud trả kết quả phản hồi sau khi xử lý.*

- **Kiểm thử bổ sung kết nối n8n Cloud từ máy ảo Pixel 6 trên laptop (Execution #53):**
  - Gửi yêu cầu từ máy ảo `Pixel 6 API 34` (`Nguyen Can Be - K1234565432 - GCN Bảng điểm`) lên `https://dan-linh25.app.n8n.cloud/webhook/dang-ky-gcn`; n8n ghi nhận thành công và sinh mã phiếu `GCN-TNUT-9888`, đồng thời app hiển thị kết quả fallback `GCN-TNUT-4924` và lưu vào lịch sử.

<img src="images/12-emulator-n8n-ket-qua.jpg" width="600">

*Hình 14: Ứng dụng trên máy ảo Pixel 6 (API 34) hiển thị kết quả đăng ký `GCN-TNUT-4924` và cập nhật danh sách Lịch sử đăng ký gần đây.*

<img src="images/13-emulator-n8n-webhook.jpg" width="600">

*Hình 15: Node `Webhook Nhan Yeu Cau` trên n8n Cloud (Execution #53) ghi nhận yêu cầu gửi từ máy ảo `Android 14; sdk_gphone64_x86_64`.*

<img src="images/14-emulator-n8n-tra-ket-qua.jpg" width="600">

*Hình 16: Node `Tra Ket Qua Ve App` trên n8n Cloud (Execution #53) xử lý dữ liệu của sinh viên `Nguyen Can Be` và sinh mã phiếu `GCN-TNUT-9888`.*


