
# NHẬT KÝ THỰC HIỆN DỰ ÁN MYTASK

## 1. Thông tin sinh viên

- Họ và tên: Đinh Văn Trường
- Mã sinh viên: K235480106074
- Lớp: 59KMT
- Học phần: Phát triển ứng dụng trên thiết bị di động
- Mã học phần: TEE0419
- Tên dự án: MyTask – Ứng dụng quản lý công việc cá nhân

## 2. Mục tiêu thực hiện

Xây dựng ứng dụng Android Native quản lý công việc cá nhân bằng phương pháp Vibe Coding, sử dụng ChatGPT để phân tích yêu cầu, Google AI Studio để tạo mã nguồn và Android Studio để biên dịch, chạy thử ứng dụng.

Ứng dụng được xây dựng bằng Kotlin, Jetpack Compose, Material 3, kiến trúc MVVM và Room Database.

Ứng dụng hoạt động offline, không yêu cầu đăng nhập và lưu trữ dữ liệu trên thiết bị.

## 3. Quá trình thực hiện

### Bước 1: Phân tích ý tưởng và xây dựng Prompt

**Công cụ:** ChatGPT.

Các công việc đã thực hiện:

- Xác định ý tưởng ứng dụng quản lý công việc cá nhân MyTask.
- Phân tích các chức năng cần thiết.
- Lựa chọn công nghệ Kotlin, Jetpack Compose, MVVM và Room Database.
- Xây dựng MASTER PROMPT để yêu cầu AI tạo ứng dụng Android Native.
- Xây dựng Prompt kiểm tra và sửa lỗi ứng dụng sau khi tạo mã nguồn.

**Kết quả:** Hoàn thành Prompt hướng dẫn Google AI Studio xây dựng MyTask.

**Ảnh minh chứng:**

![Xây dựng Prompt MyTask](images/01-google-ai-studio.png)

### Bước 2: Tạo ứng dụng bằng Google AI Studio

**Công cụ:** Google AI Studio.

Các công việc đã thực hiện:

1. Truy cập Google AI Studio.
2. Chọn chức năng Build an Android app.
3. Nhập MASTER PROMPT đã xây dựng.
4. Yêu cầu AI tạo ứng dụng MyTask.
5. Kiểm tra giao diện ứng dụng trong phần Preview.
6. Sử dụng Prompt kiểm tra lại chức năng và mã nguồn.
7. Yêu cầu AI sửa các lỗi được phát hiện.

**Kết quả:**

- Tạo được dự án Android Native.
- Xây dựng giao diện tiếng Việt.
- Tích hợp các chức năng thêm, sửa, xóa và đánh dấu hoàn thành công việc.
- Tích hợp Room Database.
- Google AI Studio báo cáo biên dịch thành công và vượt qua 11 bài kiểm thử tự động.

**Ảnh minh chứng:**

![Giao diện MyTask trong Google AI Studio](images/02-giao-dien-mytask.png)

### Bước 3: Đưa mã nguồn lên GitHub

**Công cụ:** GitHub và Google AI Studio.

Các công việc đã thực hiện:

1. Tạo repository `MyTask-Android-App`.
2. Kết nối Google AI Studio với tài khoản GitHub.
3. Đồng bộ mã nguồn ứng dụng lên repository.
4. Kiểm tra cấu trúc thư mục và mã nguồn.
5. Tạo file README.md giới thiệu dự án và hướng dẫn sử dụng.

**Kết quả:** Mã nguồn MyTask đã được lưu trữ công khai trên GitHub.

**Repository:**

https://github.com/DINHVANTRUONG-K235480106074/MyTask-Android-App

**Ảnh minh chứng:**

![Mã nguồn MyTask trên GitHub](images/03-github-source.png)

### Bước 4: Cài đặt Android Studio và tải mã nguồn

**Công cụ:** Android Studio.

Các công việc đã thực hiện:

1. Tải Android Studio từ trang Android Developers.
2. Cài đặt Android Studio và Android Virtual Device.
3. Cấu hình Android SDK.
4. Sử dụng chức năng Clone Repository.
5. Nhập địa chỉ repository MyTask.
6. Mở dự án và đồng bộ Gradle.

**Kết quả:** Android Studio nhận diện được module `app` và đồng bộ Gradle thành công.

### Bước 5: Biên dịch ứng dụng và xử lý lỗi

Trong lần biên dịch APK đầu tiên, Android Studio báo lỗi:

```text
Execution failed for task ':app:validateSigningDebug'.
Keystore file 'debug.keystore' not found.
```

**Nguyên nhân:** Cấu hình ký APK Debug tham chiếu đến một file keystore không tồn tại trên máy tính.

**Cách xử lý:**

Mở file `app/build.gradle.kts` và sử dụng cấu hình ký Debug mặc định:

```kotlin
debug {
    signingConfig = signingConfigs.getByName("debug")
}
```

Sau khi sửa cấu hình:

1. Lưu file.
2. Đồng bộ Gradle.
3. Chọn Build → Generate App Bundles or APKs → Generate APKs.
4. Kiểm tra kết quả biên dịch.

**Kết quả:**

- Gradle Sync thành công.
- APK Debug được tạo thành công.
- Android Studio thông báo `BUILD SUCCESSFUL`.

**Ảnh minh chứng:**

![Kết quả Build APK thành công](images/04-android-studio-build.png)

### Bước 6: Chạy ứng dụng trên Android Emulator

**Thiết bị kiểm thử:** Medium Phone API 37.0.

Các công việc đã thực hiện:

1. Chọn máy ảo Android trong Android Studio.
2. Chọn cấu hình chạy `app`.
3. Nhấn Run.
4. Android Studio cài đặt ứng dụng lên máy ảo.
5. Kiểm tra giao diện chính của MyTask.

**Kết quả:** Ứng dụng được cài đặt và khởi chạy thành công trên Android Emulator.

**Ảnh minh chứng:**

![MyTask chạy trên Android Emulator](images/05-app-chay-tren-dien-thoai.png)

### Bước 7: Kiểm thử chức năng ứng dụng

Tiến hành kiểm thử trực tiếp trên Android Emulator.

| STT | Chức năng | Kết quả |
|---|---|---|
| 1 | Thêm công việc | Thành công |
| 2 | Hiển thị danh sách | Thành công |
| 3 | Chỉnh sửa công việc | Thành công |
| 4 | Đánh dấu hoàn thành | Thành công |
| 5 | Cập nhật tiến độ | Thành công |
| 6 | Lọc công việc | Thành công |
| 7 | Tìm kiếm công việc | Đã thực hiện kiểm thử |
| 8 | Xóa công việc | Thành công |
| 9 | Giữ dữ liệu sau khi mở lại ứng dụng | Thành công |

**Kết quả kiểm thử:**

Sau khi thêm một công việc, ứng dụng hiển thị tiến độ 0%.

Sau khi đánh dấu hoàn thành, tiến độ được cập nhật thành 100%.

Khi đóng và mở lại ứng dụng, công việc và trạng thái hoàn thành vẫn được giữ lại.

Sau khi xóa công việc, danh sách trở về trạng thái trống và tiến độ là 0%.

**Ảnh minh chứng:**

![Kiểm thử thêm công việc](images/06-kiem-thu-them-cong-viec.png)

![Kiểm thử hoàn thành công việc](images/07-kiem-thu-hoan-thanh.png)

![Kiểm thử lưu dữ liệu](images/08-kiem-tra-luu-du-lieu.png)

![Kiểm thử xóa công việc](images/09-kiem-thu-xoa-cong-viec.png)

### Bước 8: Cập nhật mã nguồn lên GitHub

Sau khi sửa lỗi ký APK, tiến hành Commit và Push bản sửa lên GitHub.

**Commit message:**

```text
Fix debug signing configuration for Android Studio
```

Trong quá trình Push, GitHub từ chối do cấu hình bảo mật email.

**Cách xử lý:**

- Kiểm tra GitHub Email Settings.
- Sử dụng địa chỉ email GitHub dạng `@users.noreply.github.com`.
- Cập nhật thông tin tác giả của Commit.
- Push lại thay đổi lên nhánh `main`.

**Kết quả:** Android Studio hiển thị `Pushed 1 commit to origin/main`, xác nhận cập nhật mã nguồn thành công.

## 4. Kết quả đạt được

Sau quá trình thực hiện, dự án MyTask đạt được các kết quả:

- Xây dựng được ứng dụng Android Native bằng phương pháp Vibe Coding.
- Có giao diện quản lý công việc bằng tiếng Việt.
- Thực hiện được các thao tác quản lý công việc cơ bản.
- Sử dụng Room Database để lưu dữ liệu cục bộ.
- Biên dịch APK Debug thành công bằng Android Studio.
- Chạy và kiểm thử ứng dụng trên Android Emulator.
- Quản lý mã nguồn và lịch sử thay đổi bằng GitHub.

## 5. Khó khăn và cách khắc phục

| Khó khăn | Cách khắc phục |
|---|---|
| Cần mô tả đầy đủ yêu cầu cho AI | Xây dựng MASTER PROMPT chi tiết |
| Gradle tải nhiều thư viện trong lần chạy đầu | Hoàn tất đồng bộ và kiểm tra Build Output |
| Thiếu file debug.keystore | Chuyển sang cấu hình ký Debug mặc định |
| Android Studio yêu cầu xác thực GitHub | Đăng nhập qua JetBrains IDE Integration |
| GitHub từ chối Push do bảo mật email | Sử dụng email GitHub riêng tư và cập nhật Commit |

## 6. Kết luận

Thông qua bài tập, sinh viên đã thực hành quy trình phát triển ứng dụng Android từ ý tưởng đến sản phẩm thực tế với sự hỗ trợ của AI.

Quá trình thực hiện giúp củng cố kiến thức về Kotlin, Jetpack Compose, Room Database, Gradle, Android Studio và GitHub.

Ứng dụng MyTask đã được biên dịch, cài đặt và kiểm thử trên máy ảo Android. Mã nguồn được quản lý trên GitHub để phục vụ kiểm tra, đánh giá và tiếp tục phát triển.

**Liên kết mã nguồn:**

https://github.com/DINHVANTRUONG-K235480106074/MyTask-Android-App
