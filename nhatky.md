# Nhật ký thực hiện – Bài tập số 2: Vibe coding ứng dụng Android với AI Studio

- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) · Mã TEE0419 · Lớp 59KMT
- **Họ và tên:** Trịnh Xuân Quyền
- **Mã sinh viên:** K235480106059
- **Lớp:** K59KTP.K01
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Tên ứng dụng:** GPA Sinh Viên
- **Repository GitHub:** `trinhxquyen1925-design/BaiTap2_VibeCoding_GPA_SinhVien`

---

## Bước 1. Xây dựng prompt

Ý tưởng ban đầu là xây dựng ứng dụng Android gốc **GPA Sinh Viên** hoạt động hoàn toàn ngoại tuyến để sinh viên quản lý môn học theo học kỳ, nhập điểm trực tiếp hoặc điểm thành phần, quy đổi điểm chữ và điểm hệ 4 theo thang điểm **Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên (TNUT)**, tính GPA học kỳ và GPA tích lũy, theo dõi học lại/cải thiện, xem biểu đồ thống kê, đặt mục tiêu GPA và mô phỏng học kỳ tới.

Các yêu cầu chính đặt ra khi soạn thảo prompt:
- Phát triển ứng dụng Android gốc bằng Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, StateFlow, Room Database theo kiến trúc MVVM.
- Hoạt động hoàn toàn ngoại tuyến: không đăng nhập, không máy chủ, không API, không khóa API, không quảng cáo và không dùng quyền nhạy cảm (internet, camera, ghi âm, vị trí, danh bạ).
- Sinh kèm `README.md` ghi đúng thông tin tác giả, cấu trúc dự án, cơ sở dữ liệu, công thức tính GPA, thang điểm quy đổi và hướng dẫn biên dịch trên Android Studio.
- Không để nút bấm giả, không bịa nhật ký hay kết quả kiểm thử.

### Soạn thảo và tinh chỉnh prompt cùng công cụ AI
<img src="images/01-y-tuong-prompt.png" alt="Soạn thảo ý tưởng và prompt ban đầu" width="600">

### Đưa prompt đã hoàn thiện vào Google AI Studio Build
<img src="images/02-aistudio-prompt.png" alt="Nhập prompt vào Google AI Studio Build" width="600">

---

## Bước 2. Sinh mã nguồn bằng Google AI Studio

Dán prompt đã tinh chỉnh vào Google AI Studio Build để sinh toàn bộ mã nguồn dự án Android (`data/`, `domain/`, `ui/`, `res/`, `test/`) cùng file `README.md`.

### Google AI Studio hoàn thành sinh mã nguồn
<img src="images/03-aistudio-sinh-code.png" alt="Google AI Studio sinh mã nguồn ứng dụng GPA Sinh Viên" width="600">

### Đồng bộ (push) mã nguồn lên GitHub
Kết nối và đồng bộ mã nguồn lên repository `trinhxquyen1925-design/BaiTap2_VibeCoding_GPA_SinhVien` (nhánh `main`).

<img src="images/04-push-github.png" alt="Đồng bộ mã nguồn lên GitHub" width="600">

---

## Bước 3. Biên dịch bằng Android Studio

Mở dự án trong Android Studio, kiểm tra cấu trúc mã nguồn Kotlin/Compose và Gradle, sau đó biên dịch ra file APK debug (`app/build/outputs/apk/debug/app-debug.apk`, dung lượng hiển thị `19.0 MB`).

<img src="images/05-android-studio-apk.png" alt="Android Studio và file app-debug.apk" width="600">

---

## Bước 4. Chạy thử ứng dụng

Ảnh chụp màn hình 5 khu vực chức năng chính khi chạy ứng dụng với dữ liệu mẫu tích hợp sẵn:

### 4.1. Tổng quan
Hiển thị GPA tích lũy hệ 4 (`2,97 / 4,00` – Khá), trung bình hệ 10 (`7,5`), GPA học kỳ gần nhất (`HK2 2024–2025: 3,24`, `+0,55`), cảnh báo học vụ (`1 môn không đạt`, `3 tín chỉ không đạt`), truy cập nhanh và tổng hợp tín chỉ (`69 TC` đã học, `66 TC` đạt, `1 môn chưa điểm`).

<img src="images/06-app-tong-quan.jpg" alt="Màn hình Tổng quan" width="260">

### 4.2. Môn học & Học kỳ
Hiển thị `29 lượt học • 4 học kỳ`, thanh tìm kiếm, bộ lọc theo học kỳ và trạng thái (`Tất cả`, `Đạt`, `Không đạt`, `Chưa có điểm`), danh sách môn học kèm điểm chữ, điểm hệ 10, điểm hệ 4 và nhãn lượt học lại (`Lần 2/2`).

<img src="images/07-app-mon-hoc.jpg" alt="Màn hình Môn học và Học kỳ" width="260">

### 4.3. Thống kê kết quả
Hiển thị biểu đồ cột kết hợp đường xu hướng GPA qua 4 học kỳ (`3,37`, `1,68`, `2,69`, `3,24`) cùng đường mục tiêu (`3,20`) và biểu đồ phân bố điểm chữ theo `69 tín chỉ` đã có điểm.

<img src="images/08-app-thong-ke.jpg" alt="Màn hình Thống kê kết quả" width="260">

### 4.4. Mục tiêu & Mô phỏng
Tab **Dự báo mục tiêu** với mục tiêu `3,20` và `18 TC` kỳ tới: hiển thị thông báo cần `4,09` (vượt `4,00`, không thể đạt trong 1 học kỳ, ước tính cần tối thiểu khoảng `21 TC` đạt toàn `A+`) kèm công thức tính với số liệu thực tế (`2,97 × 69 TC = 204,70`).

<img src="images/09-app-muc-tieu-mo-phong.jpg" alt="Màn hình Mục tiêu và Mô phỏng" width="260">

### 4.5. Cá nhân & Cài đặt
Hiển thị biểu mẫu thông tin sinh viên, `Tổng TC CTĐT` (`150`), `GPA mục tiêu` (`3,20`), công tắc chế độ tối và lựa chọn quy tắc tính tích lũy khi học lại / cải thiện.

<img src="images/10-app-ca-nhan-cai-dat.jpg" alt="Màn hình Cá nhân và Cài đặt" width="260">
