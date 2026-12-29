
# MyTask - Ứng dụng quản lý công việc cá nhân

## 1. Thông tin sinh viên

- Họ và tên: Đinh Văn Trường
- Mã sinh viên: K235480106074
- Lớp: 59KMT
- Học phần: Phát triển ứng dụng trên thiết bị di động
- Mã học phần: TEE0419

## 2. Giới thiệu dự án

MyTask là ứng dụng Android giúp người dùng quản lý
các công việc cá nhân hằng ngày một cách đơn giản,
khoa học và hiệu quả.

Ứng dụng được xây dựng bằng phương pháp Vibe Coding,
sử dụng ChatGPT để phân tích ý tưởng, xây dựng prompt
và Google AI Studio để tạo mã nguồn Android.

Ứng dụng hoạt động offline, không yêu cầu đăng nhập
và lưu trữ dữ liệu trực tiếp trên thiết bị.

## 3. Các chức năng chính

- Thêm công việc mới.
- Hiển thị danh sách công việc.
- Chỉnh sửa thông tin công việc.
- Xóa công việc có xác nhận.
- Đánh dấu công việc đã hoàn thành.
- Lọc công việc theo trạng thái.
- Tìm kiếm công việc.
- Hiển thị thống kê tiến độ hoàn thành.
- Lưu dữ liệu bằng Room Database.
- Giao diện tiếng Việt.

## 4. Công nghệ sử dụng

| Công nghệ | Mục đích |
|-----------|----------|
| Kotlin | Ngôn ngữ lập trình Android |
| Jetpack Compose | Xây dựng giao diện |
| Material 3 | Thiết kế giao diện |
| MVVM | Tổ chức kiến trúc ứng dụng |
| Room Database | Lưu trữ dữ liệu |
| Gradle | Quản lý và biên dịch dự án |
| Google AI Studio | Sinh mã nguồn bằng AI |
| Android Studio | Biên dịch và chạy ứng dụng |
| GitHub | Quản lý mã nguồn |

## 5. Cấu trúc dự án

- `app/src/main/java/com/example/mytask/`
  - `MainActivity.kt`: Điểm khởi chạy ứng dụng.
  - `MyTaskApplication.kt`: Lớp Application.
  - `data/local/`: Cơ sở dữ liệu Room.
  - `data/repository/`: Tầng truy cập dữ liệu.
  - `viewmodel/`: Xử lý logic và trạng thái.
  - `ui/screens/`: Các màn hình ứng dụng.
  - `ui/components/`: Các thành phần giao diện.
  - `ui/theme/`: Màu sắc và chủ đề giao diện.
- `app/src/main/AndroidManifest.xml`: Cấu hình Android.
- `app/build.gradle.kts`: Cấu hình module ứng dụng.
- `settings.gradle.kts`: Cấu hình dự án.

## 6. Hướng dẫn cài đặt và chạy

### Bước 1: Clone dự án

Mở Terminal và chạy:

git clone https://github.com/DINHVANTRUONG-K235480106074/MyTask-Android-App.git

### Bước 2: Mở bằng Android Studio

- Khởi động Android Studio.
- Chọn Open.
- Chọn thư mục MyTask-Android-App.
- Đồng bộ Gradle.

### Bước 3: Biên dịch APK

Trong Android Studio chọn:

Build → Build Bundle(s) / APK(s) → Build APK(s)

APK Debug được tạo tại:

app/build/outputs/apk/debug/app-debug.apk

### Bước 4: Chạy ứng dụng

- Kết nối điện thoại Android qua USB.
- Bật USB Debugging.
- Hoặc sử dụng Android Emulator.
- Chọn thiết bị trong Android Studio.
- Nhấn Run để cài đặt và chạy ứng dụng.

## 7. Kiểm thử ứng dụng

Google AI Studio đã báo cáo:
- Biên dịch APK Debug thành công.
- Vượt qua 11 bài kiểm thử tự động.
- Kiểm tra các chức năng CRUD và Room Database.

Kết quả chạy thực tế trên điện thoại hoặc máy ảo
sẽ được ghi lại trong nhật ký thực hiện.

## 8. Nhật ký thực hiện

Quá trình xây dựng ứng dụng từ ý tưởng đến sản phẩm
được trình bày trong file:

[Nhật ký thực hiện](nhatky.md)

Nhật ký bao gồm:
- Xây dựng ý tưởng và prompt.
- Sinh mã nguồn bằng Google AI Studio.
- Đưa mã nguồn lên GitHub.
- Biên dịch bằng Android Studio.
- Chạy thử ứng dụng.
- Ảnh chụp màn hình minh chứng.

## 9. Kết luận

MyTask là sản phẩm thực hành phát triển ứng dụng
Android với sự hỗ trợ của trí tuệ nhân tạo.

Dự án giúp sinh viên thực hành việc xây dựng prompt,
sinh mã nguồn, quản lý mã nguồn và biên dịch
ứng dụng Android.
