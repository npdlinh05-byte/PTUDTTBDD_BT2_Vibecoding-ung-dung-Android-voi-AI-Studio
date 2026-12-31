# Đăng ký GCN TNUT

Ứng dụng Android native được viết bằng **Kotlin** và **Jetpack Compose (Material 3)**, nâng cấp từ phiên bản **Bài 1 (MIT App Inventor)**. Ứng dụng hỗ trợ sinh viên Trường Đại học Kỹ thuật Công nghiệp - ĐH Thái Nguyên (TNUT) gửi yêu cầu đăng ký Giấy chứng nhận (GCN) tại `portal.tnut` thông qua luồng tự động hóa **n8n Webhook**.

## Thông tin về tác giả

- **Họ và tên:** Nguyễn Phạm Đan Linh
- **MSSV:** K235480106095
- **Lớp:** K59KTP.K01
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) - TEE0419

## Ý tưởng & Mục tiêu

Ở phiên bản Bài 1, sinh viên thao tác đăng ký bằng giao diện kéo thả trên MIT App Inventor. Phiên bản Android native này chuyển đổi toàn bộ quy trình sang kiến trúc chuẩn Kotlin + Jetpack Compose với Material 3, giúp:

1. Tối ưu tốc độ phản hồi, trải nghiệm biểu mẫu, kiểm tra dữ liệu đầu vào rõ ràng ngay trên thiết bị.
2. Kết nối trực tiếp tới **n8n Webhook** qua HTTP POST JSON bằng Coroutines + `HttpURLConnection` (gọn nhẹ, không phụ thuộc thư viện nặng).
3. Đảm bảo tính ổn định khi demo nhờ cơ chế **Mô phỏng Offline & Fallback thông minh** tự động sinh mã phiếu dạng `GCN-TNUT-XXXX` nếu chưa cấu hình server hoặc mất kết nối mạng.

## Chức năng chính (3 màn hình + Navigation Compose)

1. **Màn hình 1 — Trang chủ (`HomeScreen`)**
   - Tiêu đề hệ thống nổi bật: **HỆ THỐNG ĐĂNG KÝ GCN - TNUT**.
   - Giới thiệu ngắn về quy trình gửi yêu cầu qua n8n Webhook.
   - Thẻ trạng thái chế độ hoạt động hiện tại (**Webhook n8n** hoặc **Mô phỏng Offline**).
   - Hai nút điều hướng chính: **Vào đăng ký GCN** và **Thông tin tác giả**.

2. **Màn hình 2 — Thông tin tác giả (`AuthorScreen`)**
   - Hiển thị đầy đủ thông tin sinh viên thực hiện, MSSV, lớp và học phần TEE0419.
   - Nút **Quay lại trang chủ** rõ ràng.

3. **Màn hình 3 — Phiếu đăng ký GCN & Kết quả (`RegisterScreen`)**
   - Form nhập liệu: MSSV, Họ và tên, Dropdown chọn Loại GCN (`ExposedDropdownMenuBox`: *GCN Sinh viên*, *GCN Bảng điểm*, *GCN Hoàn thành CT*, *GCN Tốt nghiệp tạm thời*), Email nhận thông báo.
   - Khu vực cấu hình kết nối n8n: Switch bật/tắt **Chế độ mô phỏng (Offline)** và ô nhập URL Webhook n8n (mặc định gợi ý `https://example-n8n.domain/webhook/dang-ky-gcn`).
   - Kiểm tra hợp lệ (Validation): chặn gửi nếu MSSV/Họ tên trống hoặc Email sai định dạng.
   - Hiển thị loading indicator khi gửi yêu cầu.
   - Thẻ kết quả (**Result Card**) rõ ràng: Trạng thái, Mã phiếu, Sinh viên, Loại GCN, Email, Thời gian (và lý do fallback nếu có).
   - Lưu danh sách phiếu đã đăng ký thành công vào `SharedPreferences` để hiển thị mục **Lịch sử đăng ký gần đây**.

## Giao thức dữ liệu n8n Webhook

### Request (`POST`, `Content-Type: application/json; charset=UTF-8`)

```json
{
  "mssv": "K235480106095",
  "ho_ten": "Nguyễn Phạm Đan Linh",
  "loai_gcn": "GCN Sinh viên",
  "email": "k235480106095@tnut.edu.vn"
}
```

### Response (JSON)

```json
{
  "status": "Đăng ký thành công",
  "ma_phieu": "GCN-TNUT-4821",
  "sinh_vien": "Nguyễn Phạm Đan Linh (K235480106095)",
  "loai_gcn": "GCN Sinh viên",
  "email": "k235480106095@tnut.edu.vn",
  "thoi_gian": "14:25:10 30/12/2026"
}
```

### Cơ chế Fallback thông minh

Ứng dụng tự động chuyển sang chế độ mô phỏng và sinh mã phiếu `GCN-TNUT-XXXX` (4 chữ số ngẫu nhiên) với trạng thái `"Đăng ký thành công (Mô phỏng fallback)"` khi:
- Người dùng bật **Chế độ mô phỏng (Offline)**.
- URL Webhook để trống hoặc vẫn là URL mẫu.
- Lỗi mạng, không phân giải được tên miền, timeout, mã HTTP không phải 2xx hoặc phản hồi JSON không hợp lệ.

## Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin `2.0.21`
- **Giao diện:** Jetpack Compose (`BOM 2024.12.01`) + Material 3
- **Điều hướng:** Navigation Compose `2.8.5`
- **Quản lý trạng thái:** `ViewModel` + `StateFlow` (`lifecycle-viewmodel-compose 2.8.7`)
- **Xử lý bất đồng bộ:** Kotlin Coroutines (`1.9.0`)
- **Mạng & JSON:** `HttpURLConnection` + `org.json` chuẩn của Android SDK
- **Lưu trữ cục bộ:** `SharedPreferences`
- **Cấu hình SDK:** `minSdk = 24`, `targetSdk = 35`, `compileSdk = 35`, Java `17`

## Cấu trúc thư mục dự án

```text
DangKyGCN-TNUT/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│       └── gradle-wrapper.properties
├── README.md
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── drawable/ic_launcher_foreground.xml
        │   ├── mipmap-anydpi-v26/ic_launcher.xml
        │   ├── mipmap-anydpi-v26/ic_launcher_round.xml
        │   └── values/
        │       ├── colors.xml
        │       ├── strings.xml
        │       └── themes.xml
        └── java/com/tnut/dangkygcn/
            ├── MainActivity.kt
            ├── model/
            │   └── GcnModels.kt
            ├── data/
            │   ├── GcnRepository.kt
            │   └── HistoryStorage.kt
            ├── viewmodel/
            │   └── GcnViewModel.kt
            └── ui/
                ├── theme/
                │   ├── Color.kt
                │   ├── Type.kt
                │   └── Theme.kt
                ├── navigation/
                │   └── AppNavigation.kt
                └── screens/
                    ├── HomeScreen.kt
                    ├── AuthorScreen.kt
                    └── RegisterScreen.kt
```

## Hướng dẫn mở & chạy bằng Android Studio

1. Mở **Android Studio** phiên bản mới nhất (Ladybug / Meerkat trở lên).
2. Chọn **Open** và trỏ tới thư mục gốc chứa `settings.gradle.kts`.
3. Chờ Gradle Sync hoàn tất (tất cả phụ thuộc đều tải từ Google Maven và Maven Central).
4. Chọn máy ảo Emulator (API 24+) hoặc thiết bị Android thật và nhấn **Run (Shift + F10)**.
5. Để kết nối máy chủ n8n thật trên Emulator cục bộ, dùng URL dạng `http://10.0.2.2:5678/webhook/dang-ky-gcn` và tắt công tắc **Chế độ mô phỏng (Offline)**.
