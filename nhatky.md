
# NHẬT KÝ THỰC HIỆN DỰ ÁN MYTASK

## 1. Thông tin sinh viên

- **Họ và tên:** Đinh Văn Trường
- **Mã sinh viên:** K235480106074
- **Lớp:** 59KMT
- **Học phần:** Phát triển ứng dụng trên thiết bị di động
- **Mã học phần:** TEE0419
- **Tên dự án:** MyTask – Ứng dụng quản lý công việc cá nhân

## 2. Giới thiệu dự án

MyTask là ứng dụng Android Native hỗ trợ người dùng quản lý công việc cá nhân hằng ngày.

Dự án được xây dựng bằng phương pháp Vibe Coding, sử dụng ChatGPT để phân tích yêu cầu và xây dựng Prompt, Google AI Studio để tạo mã nguồn, Android Studio để biên dịch và kiểm thử, GitHub để lưu trữ và quản lý mã nguồn.

Ứng dụng sử dụng các công nghệ:

- Kotlin
- Jetpack Compose
- Material Design 3
- Kiến trúc MVVM
- Room Database
- Gradle

Ứng dụng hoạt động offline, không yêu cầu đăng nhập và lưu trữ dữ liệu cục bộ trên thiết bị.

## 3. Nhật ký quá trình thực hiện

### Bước 1: Xây dựng ý tưởng và Prompt

**Công cụ sử dụng:** ChatGPT

**Nội dung thực hiện:**

1. Lựa chọn đề tài ứng dụng quản lý công việc cá nhân.
2. Xác định các chức năng cần xây dựng.
3. Lựa chọn công nghệ Android Native.
4. Xây dựng MASTER PROMPT yêu cầu AI tạo ứng dụng.
5. Chuẩn bị Prompt kiểm tra và sửa lỗi sau khi tạo ứng dụng.

Các chức năng được xác định gồm:

- Thêm công việc mới.
- Hiển thị danh sách công việc.
- Chỉnh sửa công việc.
- Xóa công việc.
- Đánh dấu hoàn thành.
- Tìm kiếm và lọc công việc.
- Hiển thị thống kê tiến độ.
- Lưu dữ liệu bằng Room Database.

**Kết quả:** Hoàn thành ý tưởng và Prompt phục vụ quá trình xây dựng ứng dụng MyTask.

**Hình 1. Ý tưởng và xây dựng Prompt**

![Hình 1 - Ý tưởng và Prompt MyTask](images/01-y-tuong-prompt.png)

### Bước 2: Tạo mã nguồn bằng Google AI Studio

**Công cụ sử dụng:** Google AI Studio

**Nội dung thực hiện:**

1. Truy cập Google AI Studio.
2. Chọn chức năng Build an Android app.
3. Nhập MASTER PROMPT đã chuẩn bị.
4. Yêu cầu AI xây dựng ứng dụng MyTask.
5. Xem giao diện ứng dụng trong phần Preview.
6. Kiểm tra mã nguồn và các chức năng được tạo.
7. Gửi Prompt kiểm tra để AI rà soát và sửa lỗi.

**Kết quả:**

Google AI Studio đã tạo ứng dụng Android Native sử dụng Kotlin, Jetpack Compose, Material 3, MVVM và Room Database.

Google AI Studio báo cáo đã biên dịch thành công và vượt qua 11 bài kiểm thử tự động.

**Hình 2. Google AI Studio tạo ứng dụng MyTask**

![Hình 2 - Google AI Studio sinh mã nguồn MyTask](images/02-aistudio-sinh-code.png)

### Bước 3: Đưa mã nguồn lên GitHub

**Công cụ sử dụng:** Google AI Studio và GitHub

**Nội dung thực hiện:**

1. Đăng nhập GitHub.
2. Tạo repository MyTask-Android-App.
3. Kết nối Google AI Studio với GitHub.
4. Đồng bộ mã nguồn từ Google AI Studio lên repository.
5. Kiểm tra cấu trúc thư mục dự án.
6. Tạo file README.md giới thiệu ứng dụng.

**Kết quả:** Mã nguồn đã được lưu trữ thành công trên GitHub.

**Đường dẫn repository:**

https://github.com/DINHVANTRUONG-K235480106074/MyTask-Android-App

**Hình 3. Đồng bộ mã nguồn MyTask lên GitHub**

![Hình 3 - Mã nguồn MyTask trên GitHub](images/03-push-github.png)

### Bước 4: Cài đặt Android Studio và mở dự án

**Công cụ sử dụng:** Android Studio

**Nội dung thực hiện:**

1. Truy cập trang Android Developers.
2. Tải và cài đặt Android Studio.
3. Cài đặt các thành phần Android SDK và Android Virtual Device.
4. Khởi động Android Studio.
5. Chọn chức năng Clone Repository.
6. Nhập đường dẫn repository MyTask-Android-App.
7. Tải mã nguồn về máy tính.
8. Mở dự án và đồng bộ Gradle.

**Kết quả:** Android Studio nhận diện được cấu trúc dự án và các thư viện cần thiết.

### Bước 5: Biên dịch APK và sửa lỗi Gradle

**Công cụ sử dụng:** Android Studio và Gradle

Trong lần biên dịch APK đầu tiên, Android Studio xuất hiện lỗi liên quan đến cấu hình ký APK Debug.

**Thông báo lỗi:**

```text
Execution failed for task ':app:validateSigningDebug'.

Keystore file 'debug.keystore' not found.
```

**Nguyên nhân:**

Cấu hình ký APK tham chiếu đến file keystore không tồn tại tại đường dẫn được khai báo.

**Phương pháp xử lý:**

Kiểm tra và chỉnh sửa file `app/build.gradle.kts`, sử dụng cấu hình ký Debug mặc định của Android.

```kotlin
debug {
    signingConfig = signingConfigs.getByName("debug")
}
```

Sau khi chỉnh sửa:

1. Lưu file Gradle.
2. Đồng bộ lại dự án.
3. Thực hiện Generate APKs trong Android Studio.
4. Kiểm tra kết quả Build.

**Kết quả:**

- Gradle Sync thành công.
- Không còn lỗi thiếu debug.keystore.
- Android Studio hiển thị BUILD SUCCESSFUL.
- APK Debug được tạo thành công.

**Hình 4. Biên dịch APK thành công trong Android Studio**

![Hình 4 - Android Studio Build APK thành công](images/04-android-studio-build.png)

### Bước 6: Chạy ứng dụng trên Android Emulator

**Thiết bị kiểm thử:** Medium Phone API 37.0

**Nội dung thực hiện:**

1. Mở dự án MyTask trong Android Studio.
2. Chọn máy ảo Android Emulator.
3. Chọn cấu hình chạy app.
4. Nhấn Run.
5. Android Studio cài đặt ứng dụng vào máy ảo.
6. Kiểm tra giao diện và hoạt động của ứng dụng.

**Kết quả:**

Ứng dụng MyTask đã được cài đặt và khởi chạy trên Android Emulator.

Giao diện hiển thị các thành phần:

- Tên ứng dụng MyTask.
- Thanh thống kê tiến độ.
- Thanh tìm kiếm.
- Bộ lọc trạng thái công việc.
- Danh sách công việc.
- Nút thêm công việc.

**Hình 5. Ứng dụng MyTask chạy trên Android Emulator**

![Hình 5 - MyTask chạy trên máy ảo Android](images/05-app-chay-tren-dien-thoai.png)

### Bước 7: Kiểm thử chức năng thêm công việc

**Mục tiêu:** Kiểm tra khả năng tạo và hiển thị công việc mới.

**Các bước thực hiện:**

1. Mở ứng dụng MyTask.
2. Nhấn nút Thêm công việc.
3. Nhập thông tin công việc.
4. Lưu công việc.
5. Kiểm tra danh sách công việc trên màn hình chính.

**Kết quả:**

Công việc mới được hiển thị trên danh sách. Khi chưa đánh dấu hoàn thành, tiến độ hiển thị 0%.

**Hình 6. Kiểm thử chức năng thêm công việc**

![Hình 6 - Kiểm thử thêm công việc MyTask](images/06-kiem-thu-them-cong-viec.png)

### Bước 8: Kiểm thử đánh dấu hoàn thành

**Mục tiêu:** Kiểm tra khả năng cập nhật trạng thái công việc và thống kê tiến độ.

**Các bước thực hiện:**

1. Mở danh sách công việc.
2. Chọn công việc đã thêm.
3. Đánh dấu công việc hoàn thành.
4. Kiểm tra trạng thái công việc.
5. Kiểm tra phần thống kê tiến độ.
6. Chọn bộ lọc Hoàn thành.

**Kết quả:**

- Công việc chuyển sang trạng thái hoàn thành.
- Tiến độ cập nhật từ 0% lên 100% khi toàn bộ công việc trong danh sách đã hoàn thành.
- Công việc được hiển thị trong danh sách Hoàn thành.

**Hình 7. Kiểm thử chức năng hoàn thành công việc**

![Hình 7 - Kiểm thử hoàn thành công việc MyTask](images/07-kiem-thu-hoan-thanh.png)

### Bước 9: Kiểm thử chức năng xóa công việc

**Mục tiêu:** Kiểm tra khả năng xóa công việc và cập nhật danh sách.

**Các bước thực hiện:**

1. Mở ứng dụng MyTask.
2. Chọn công việc cần xóa.
3. Thực hiện thao tác xóa.
4. Xác nhận xóa khi ứng dụng yêu cầu.
5. Kiểm tra danh sách công việc.

**Kết quả:**

Công việc được xóa khỏi danh sách. Khi không còn công việc, ứng dụng hiển thị trạng thái danh sách trống và tiến độ 0%.

**Hình 8. Kiểm thử chức năng xóa công việc**

![Hình 8 - Kiểm thử xóa công việc MyTask](images/08-kiem-thu-xoa-cong-viec.png)

### Bước 10: Kiểm tra lưu trữ dữ liệu

**Công nghệ sử dụng:** Room Database

Ứng dụng sử dụng Room Database để lưu trữ dữ liệu công việc trực tiếp trên thiết bị.

Các nội dung cần kiểm tra gồm:

- Lưu công việc sau khi thêm mới.
- Cập nhật trạng thái hoàn thành.
- Giữ dữ liệu sau khi đóng và mở lại ứng dụng.
- Đồng bộ danh sách với các thao tác chỉnh sửa và xóa.

Google AI Studio báo cáo đã kiểm thử tầng dữ liệu Room. Việc kiểm tra khả năng lưu dữ liệu trên thiết bị được thực hiện trong quá trình chạy thử ứng dụng.

### Bước 11: Đồng bộ bản sửa lỗi lên GitHub

**Công cụ sử dụng:** Android Studio và GitHub

Sau khi biên dịch ứng dụng thành công, tiến hành lưu bản sửa lỗi Gradle lên GitHub.

**Commit message:**

```text
Fix debug signing configuration for Android Studio
```

Trong lần Push đầu tiên, GitHub từ chối do chính sách bảo vệ địa chỉ email của tài khoản.

**Thông báo lỗi:**

```text
Push declined due to email privacy restrictions.
```

**Cách xử lý:**

1. Truy cập GitHub Email Settings.
2. Sử dụng địa chỉ email GitHub riêng tư có đuôi `@users.noreply.github.com`.
3. Cấu hình lại tên và email tác giả Git.
4. Cập nhật thông tin tác giả của Commit.
5. Thực hiện Push lại.

**Kết quả:**

Android Studio hiển thị thông báo:

```text
Pushed 1 commit to origin/main
```

Bản sửa lỗi Gradle đã được đồng bộ thành công lên GitHub.

### Bước 12: Hoàn thiện tài liệu và ảnh minh chứng

**Công cụ sử dụng:** GitHub

**Nội dung thực hiện:**

1. Hoàn thiện README.md.
2. Tạo file nhatky.md.
3. Chuẩn bị các ảnh chụp màn hình thực tế.
4. Tạo thư mục images trong repository.
5. Tải ảnh minh chứng lên GitHub.
6. Liên kết ảnh vào nhật ký bằng Markdown.

**Kết quả:**

Repository chứa mã nguồn, tài liệu giới thiệu, nhật ký thực hiện và các ảnh minh chứng của dự án MyTask.

## 4. Tổng hợp kết quả

| STT | Nội dung | Kết quả |
|---|---|---|
| 1 | Phân tích ý tưởng và Prompt | Hoàn thành |
| 2 | Tạo ứng dụng bằng Google AI Studio | Hoàn thành |
| 3 | Đưa mã nguồn lên GitHub | Hoàn thành |
| 4 | Cài đặt Android Studio | Hoàn thành |
| 5 | Đồng bộ Gradle | Thành công |
| 6 | Biên dịch APK Debug | Thành công |
| 7 | Chạy ứng dụng trên Emulator | Thành công |
| 8 | Thêm công việc | Đã kiểm thử |
| 9 | Đánh dấu hoàn thành | Đã kiểm thử |
| 10 | Xóa công việc | Đã kiểm thử |
| 11 | Cập nhật bản sửa Gradle lên GitHub | Thành công |
| 12 | Tạo tài liệu và ảnh minh chứng | Hoàn thành |

## 5. Khó khăn gặp phải

Trong quá trình thực hiện có một số khó khăn:

**Khó khăn 1: Xây dựng yêu cầu cho AI**

Cần mô tả đầy đủ các chức năng, công nghệ và yêu cầu giao diện để AI tạo đúng ứng dụng mong muốn.

Giải pháp: Sử dụng ChatGPT phân tích yêu cầu và xây dựng MASTER PROMPT.

**Khó khăn 2: Đồng bộ thư viện Gradle**

Khi mở dự án lần đầu, Android Studio cần tải các thư viện và thành phần phụ thuộc.

Giải pháp: Hoàn tất cấu hình Android SDK và đồng bộ Gradle.

**Khó khăn 3: Lỗi ký APK Debug**

Dự án gặp lỗi do thiếu file debug.keystore.

Giải pháp: Chỉnh sửa cấu hình ký Debug trong file build.gradle.kts.

**Khó khăn 4: Không thể Push lên GitHub**

GitHub từ chối Commit do chính sách bảo mật email.

Giải pháp: Sử dụng email GitHub riêng tư, cập nhật Commit và Push lại thành công.

## 6. Kết luận

Dự án MyTask đã hoàn thành các bước cơ bản của quy trình phát triển ứng dụng Android bằng phương pháp Vibe Coding.

Thông qua bài tập, sinh viên đã thực hành:

- Phân tích yêu cầu phần mềm.
- Xây dựng Prompt để làm việc với AI.
- Sử dụng Google AI Studio tạo mã nguồn.
- Làm việc với Kotlin, Jetpack Compose và Room Database.
- Sử dụng Android Studio để biên dịch và chạy ứng dụng.
- Kiểm thử chức năng trên Android Emulator.
- Quản lý và đồng bộ mã nguồn bằng GitHub.
- Ghi lại quá trình thực hiện bằng nhật ký và ảnh minh chứng.

Ứng dụng có thể tiếp tục được phát triển thêm trong tương lai.

**Repository GitHub:**

https://github.com/DINHVANTRUONG-K235480106074/MyTask-Android-App

**Sinh viên thực hiện:** Đinh Văn Trường – K235480106074
