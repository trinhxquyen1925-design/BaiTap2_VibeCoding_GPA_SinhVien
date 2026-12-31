# GPA Sinh Viên

## Thông tin tác giả
- **Họ và tên:** Trịnh Xuân Quyền
- **Mã sinh viên:** K235480106059
- **Lớp:** K59KTP.K01
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Ứng dụng:** GPA Sinh Viên

---

## 1. Giới thiệu
**GPA Sinh Viên** là ứng dụng Android gốc hoạt động hoàn toàn ngoại tuyến giúp quản lý môn học theo học kỳ, nhập điểm trực tiếp hoặc điểm thành phần, quy đổi điểm theo thang điểm của **Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên (TNUT)**, tính GPA học kỳ và GPA tích lũy, theo dõi lịch sử học lại/cải thiện, xem biểu đồ thống kê, dự báo mục tiêu GPA và mô phỏng học kỳ tới.

Ứng dụng không đăng nhập, không máy chủ, không API, không khóa API, không quảng cáo, không phân tích hành vi, không cần file cấu hình dịch vụ bên ngoài và không khai báo quyền truy cập internet, camera, ghi âm, vị trí hay danh bạ.

---

## 2. Chức năng đã triển khai
1. **Màn hình khởi động (`SplashScreen`):** Hiển thị biểu trưng, tên ứng dụng `GPA Sinh Viên` và nhãn hoạt động ngoại tuyến rồi chuyển vào màn hình chính.
2. **Tổng quan (`OverviewScreen`):**
   - Hiển thị GPA tích lũy hệ 4 (2 chữ số thập phân), điểm trung bình tích lũy hệ 10 (1 chữ số thập phân) và xếp loại học lực.
   - Hiển thị tín chỉ đã học (có điểm), tín chỉ đạt, tín chỉ không đạt và số môn không đạt (`F`).
   - Hiển thị GPA học kỳ gần nhất và mức thay đổi so với học kỳ trước.
   - Cảnh báo khi có môn không đạt (`F`), GPA tích lũy thấp hoặc tổng tín chỉ không đạt ≥ 6.
   - Thanh tiến độ tốt nghiệp theo tổng tín chỉ chương trình đào tạo do người dùng nhập.
   - 4 nút truy cập nhanh: Thêm môn, Thống kê, Mục tiêu, Mô phỏng.
3. **Quản lý học kỳ & môn học (`CoursesScreen`, `CourseFormScreen`, `CourseDetailScreen`, `SemesterManagementScreen`):**
   - Thêm, sửa, xóa học kỳ; khi xóa học kỳ sẽ cảnh báo số lượt môn học bị xóa theo.
   - Thêm, sửa, xóa môn học; tìm kiếm theo tên/mã môn; lọc theo học kỳ, trạng thái (`Đạt`, `Không đạt`, `Chưa có điểm`) và từng mức điểm (`A+`, `A`, `B+`, `B`, `C+`, `C`, `D+`, `D`, `F`); sắp xếp theo học kỳ, tên, tín chỉ, điểm cao nhất/thấp nhất.
   - 2 chế độ nhập điểm khi bật **Đã có điểm tổng kết**:
     - **Nhập trực tiếp:** Nhập điểm học phần hệ 10 (0–10), tự động làm tròn đến 1 chữ số thập phân (`HALF_UP`) trước khi quy đổi.
     - **Thành phần:** Nhập từng đầu điểm (chuyên cần, giữa kỳ, cuối kỳ, ...); kiểm tra tổng trọng số phải bằng đúng 100% (báo rõ thừa/thiếu bao nhiêu %) và mỗi điểm nằm trong [0, 10]; làm tròn từng đầu điểm đến 1 chữ số thập phân, tính tổng theo trọng số, làm tròn điểm học phần đến 1 chữ số thập phân rồi mới quy đổi.
   - Môn chưa có điểm không tính vào GPA và không tính vào tín chỉ đạt.
4. **Học lại & học cải thiện:**
   - Một môn có thể lưu nhiều lần học thuộc các học kỳ khác nhau; xem lịch sử trong màn hình chi tiết môn.
   - GPA học kỳ tính theo lần học trong học kỳ đó.
   - GPA tích lũy chỉ tính môn và tín chỉ **1 lần** theo quy tắc trong Cài đặt: **Điểm cao nhất** (mặc định) hoặc **Lần học gần nhất**.
5. **Thống kê (`StatisticsScreen`, `Charts.kt`):**
   - Biểu đồ cột kết hợp đường xu hướng GPA qua các học kỳ (vẽ bằng Jetpack Compose `Canvas`).
   - Biểu đồ phân bố số môn và tín chỉ theo đủ 9 mức `A+`, `A`, `B+`, `B`, `C+`, `C`, `D+`, `D`, `F`.
   - Biểu đồ tín chỉ đã học, đạt và không đạt theo từng học kỳ.
   - Danh sách môn kéo GPA xuống nhiều nhất và danh sách đề xuất học lại/cải thiện kèm mức GPA tăng thêm nếu đạt `B`, `A`, `A+`.
6. **Mục tiêu GPA & Mô phỏng học kỳ tới (`GoalsSimulatorScreen`):**
   - **Dự báo mục tiêu:** Tính GPA học kỳ tối thiểu cần đạt theo số tín chỉ dự kiến; báo rõ nếu vượt 4,00 (kèm số tín chỉ tối thiểu ước tính để đạt nếu toàn A+) hoặc nếu đã đạt mục tiêu (kèm điểm tối thiểu cần giữ); hiển thị công thức với số liệu thật của người dùng.
   - **Mô phỏng kỳ tới:** Thêm/xóa môn dự kiến, điều chỉnh điểm kỳ vọng bằng thanh trượt (bước 0,1) để xem GPA kỳ và GPA tích lũy dự kiến cập nhật ngay lập tức; không tính vào GPA thật cho đến khi người dùng bấm **Chuyển thành môn học thật**.
7. **Cá nhân & Cài đặt (`ProfileSettingsScreen`):**
   - Nhập họ tên hiển thị, mã sinh viên, lớp, trường, tổng tín chỉ CTĐT và GPA mục tiêu mặc định.
   - Chọn quy tắc tính học lại (`Điểm cao nhất` / `Lần học gần nhất`).
   - Xem và chỉnh 8 mốc thang quy đổi điểm (hoặc khôi phục mặc định TNUT); khi lưu, toàn bộ điểm chữ, GPA và thống kê tự động tính lại.
   - Bật/tắt chế độ tối.
   - Tạo lại dữ liệu mẫu, chỉ xóa dữ liệu mẫu (giữ nguyên dữ liệu tự nhập) hoặc xóa toàn bộ dữ liệu sau xác nhận.
   - Chia sẻ báo cáo kết quả học tập dạng văn bản qua trình chia sẻ Android (có hộp thoại nhắc về thông tin cá nhân và điểm số trước khi chia sẻ).
8. **Dữ liệu mẫu tách riêng (`SampleDataProvider.kt`):**
   - 4 học kỳ, 26 môn học (29 lượt học), đánh dấu `isSample = true`.
   - Có đủ cả 9 mức `A+`, `A`, `B+`, `B`, `C+`, `C`, `D+`, `D`, `F` (gồm môn *Pháp luật đại cương* đạt `6,9` – `C+`), 1 môn chưa có điểm (*Lập trình thiết bị di động*), 1 môn F chưa học lại (*Vật lý đại cương 2*), 1 môn F học lại đạt `B+` (*Giải tích 2*), 1 môn cải thiện `D → A` (*Lập trình hướng đối tượng*), 1 môn học lại có lần sau thấp hơn lần đầu `C → D+` (*Toán rời rạc*) để minh họa khác biệt giữa 2 quy tắc học lại, cùng 3 môn mô phỏng kỳ tới.

---

## 3. Công nghệ sử dụng
- **Ngôn ngữ:** Kotlin
- **Giao diện:** Jetpack Compose, Material Design 3, thích ứng `NavigationBar` / `NavigationRail`
- **Kiến trúc:** MVVM + Repository Pattern
- **Điều hướng:** Navigation Compose
- **Lưu trữ cục bộ:** Room Database (phiên bản 3, có `MIGRATION_1_2` và `MIGRATION_2_3`) + KSP
- **Quản lý trạng thái:** Kotlin Coroutines, `Flow`, `StateFlow`, `collectAsStateWithLifecycle`
- **Biểu đồ:** Jetpack Compose `Canvas`
- **Phông chữ cục bộ:** `Be Vietnam Pro` và `Inter` (trong `app/src/main/res/font/`)
- **Kiểm thử:** JUnit 4, Robolectric

---

## 4. Thang quy đổi điểm TNUT mặc định
Theo Sổ tay sinh viên Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên:

| Điểm học phần (hệ 10) | Điểm chữ | Điểm hệ 4 | Trạng thái |
| :--- | :---: | :---: | :---: |
| 9,0 – 10,0 | A+ | 4,0 | Đạt |
| 8,5 – 8,9 | A | 3,7 | Đạt |
| 8,0 – 8,4 | B+ | 3,5 | Đạt |
| 7,0 – 7,9 | B | 3,0 | Đạt |
| 6,5 – 6,9 | C+ | 2,5 | Đạt |
| 5,5 – 6,4 | C | 2,0 | Đạt |
| 5,0 – 5,4 | D+ | 1,5 | Đạt |
| 4,0 – 4,9 | D | 1,0 | Đạt |
| Dưới 4,0 | F | 0,0 | Không đạt |

### Quy tắc làm tròn & công thức
- **Điểm đánh giá bộ phận và điểm thi kết thúc học phần (hệ 10):** Làm tròn đến **1 chữ số thập phân** (`HALF_UP`).
- **Điểm học phần (hệ 10):** Tổng các điểm thành phần nhân trọng số tương ứng (dùng `BigDecimal`), làm tròn đến **1 chữ số thập phân** (`HALF_UP`), sau đó mới quy đổi sang điểm chữ và điểm hệ 4.
- **GPA học kỳ:** `Σ(Điểm hệ 4 × Số tín chỉ) / Σ(Số tín chỉ có điểm trong kỳ)` — hiển thị **2 chữ số thập phân**.
- **GPA tích lũy:** `Σ(Điểm hệ 4 × Số tín chỉ) / Σ(Số tín chỉ tích lũy duy nhất)` — hiển thị **2 chữ số thập phân**. Không làm tròn trung gian khi chia GPA; khi chưa có môn có điểm sẽ hiển thị `0,00` và không chia cho 0.
- **Dự báo GPA mục tiêu:** `GPA cần đạt = [Mục tiêu × (TC hiện tại + TC kỳ tới) − Tổng điểm quy đổi hiện tại] / TC kỳ tới`.

### Xếp loại học lực theo GPA tích lũy
- Từ **3,60** trở lên: Xuất sắc
- Từ **3,20** đến dưới **3,60**: Giỏi
- Từ **2,50** đến dưới **3,20**: Khá
- Từ **2,00** đến dưới **2,50**: Trung bình
- Dưới **2,00**: Yếu

---

## 5. Cấu trúc thư mục chính
```text
app/src/main/java/com/example/
├── MainActivity.kt
├── data/
│   ├── model/
│   │   ├── Enums.kt
│   │   ├── Entities.kt
│   │   └── DataRelations.kt
│   ├── local/
│   │   ├── GpaDao.kt
│   │   ├── GpaDatabase.kt
│   │   └── SampleDataProvider.kt
│   └── repository/
│       └── GpaRepository.kt
├── domain/
│   ├── GradeScale.kt
│   ├── Formatters.kt
│   ├── GpaCalculator.kt
│   └── ReportFormatter.kt
└── ui/
    ├── AppContainer.kt
    ├── GpaViewModel.kt
    ├── MainAppScaffold.kt
    ├── navigation/AppRoutes.kt
    ├── components/
    │   ├── CommonComponents.kt
    │   └── Charts.kt
    ├── screens/
    │   ├── SplashScreen.kt
    │   ├── OverviewScreen.kt
    │   ├── CoursesScreen.kt
    │   ├── CourseFormScreen.kt
    │   ├── CourseDetailScreen.kt
    │   ├── SemesterManagementScreen.kt
    │   ├── StatisticsScreen.kt
    │   ├── GoalsSimulatorScreen.kt
    │   └── ProfileSettingsScreen.kt
    └── theme/
        ├── Color.kt
        ├── Type.kt
        └── Theme.kt
```

---

## 6. Cơ sở dữ liệu Room (phiên bản 3)
1. `semesters` (`id`, `name`, `academicYear`, `displayOrder`, `isSample`)
2. `courses` (`id`, `courseCode`, `name`, `credits`, `note`, `isSample`)
3. `course_attempts` (`id`, `courseId`, `semesterId`, `attemptNumber`, `gradeEntryMode`, `directScore10`, `finalScore10`, `isGraded`, `note`, `isSample`, `createdAt`)
4. `component_scores` (`id`, `attemptId`, `componentName`, `weightPercent`, `score10`, `displayOrder`)
5. `simulated_courses` (`id`, `name`, `courseCode`, `credits`, `expectedScore10`, `note`, `isSample`)
6. `app_settings` (`id`, `studentName`, `studentId`, `className`, `university`, `totalProgramCredits`, `defaultTargetGpa`, `plannedNextCredits`, `retakePolicy`, `isDarkMode`, `gradeAPlusMin`, `gradeAMin`, `gradeBPlusMin`, `gradeBMin`, `gradeCPlusMin`, `gradeCMin`, `gradeDPlusMin`, `gradeDMin`, `hasInitializedSample`)

Các khóa ngoại dùng `ON DELETE CASCADE`; nâng cấp cơ sở dữ liệu qua `GpaDatabase.MIGRATION_1_2` (v1 → v2) và `GpaDatabase.MIGRATION_2_3` (v2 → v3).

---

## 7. Mở, biên dịch và chạy bằng Android Studio
1. Chọn **File → Open...** và chọn thư mục gốc dự án (chứa `settings.gradle.kts`).
2. Chạy **File → Sync Project with Gradle Files**.
3. Biên dịch APK Debug:
   ```bash
   ./gradlew :app:assembleDebug
   ```
4. Chạy trên máy ảo (API 24+) hoặc điện thoại thật (bật **Gỡ lỗi USB**) bằng nút **Run**.
5. Chạy kiểm thử đơn vị và Robolectric:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

### Xử lý lỗi thường gặp
- **Lỗi phiên bản JDK:** Chọn JDK 17 trở lên tại **Settings → Build, Execution, Deployment → Build Tools → Gradle**.
- **Lỗi mã sinh bởi KSP/Room:** Chạy **Build → Rebuild Project** sau khi đồng bộ Gradle.
- **Không lưu được điểm thành phần:** Đảm bảo tổng trọng số đúng bằng `100%` và mỗi điểm nằm trong `[0, 10]`.

---

## 8. Kiểm thử tự động trong dự án
- `app/src/test/java/com/example/GpaCalculatorTest.kt`:
  - Quy đổi đủ 9 mức điểm TNUT (`A+` đến `F`) và các mốc biên (`8,9`/`9,0`; `8,4`/`8,5`; `6,4`/`6,5`; `4,9`/`5,0`; `3,9`/`4,0`).
  - Làm tròn `HALF_UP` đến 1 chữ số thập phân trước khi quy đổi (`8,94`/`8,95`; `8,44`/`8,45`; `6,44`/`6,45`; `4,94`/`4,95`; `3,94`/`3,95`).
  - Thang điểm tùy chỉnh và phát hiện thứ tự mốc sai.
  - Tính điểm thành phần (làm tròn 1 chữ số thập phân), từ chối thừa/thiếu trọng số và điểm ngoài `[0, 10]`.
  - Trường hợp chưa có dữ liệu (`0,00`, không chia cho 0), môn chưa có điểm và môn `F`.
  - Học lại/cải thiện: quy tắc `Điểm cao nhất` vs `Lần học gần nhất` và xóa nợ khi học lại đạt.
  - Dự báo mục tiêu GPA và mô phỏng học kỳ tới (áp dụng thang TNUT và làm tròn 1 chữ số thập phân).
- `app/src/test/java/com/example/ExampleRobolectricTest.kt`:
  - Kiểm tra `app_name` là `GPA Sinh Viên`.
  - Kiểm tra nạp dữ liệu mẫu vào Room in-memory: có đủ 4 học kỳ, 26 môn, đủ 9 mức `A+` đến `F` (gồm `LAW101` đạt `C+`), khác biệt GPA giữa `HIGHEST` và `LATEST`, và xóa dữ liệu mẫu.

---

## 9. Nhật ký thực hiện & Ảnh chụp màn hình
Xem chi tiết quá trình thực hiện đầy đủ tại [nhatky.md](nhatky.md).

### Giao diện ứng dụng (dữ liệu mẫu)
| Tổng quan | Môn học & Học kỳ | Thống kê kết quả | Mục tiêu & Mô phỏng | Cá nhân & Cài đặt |
| :---: | :---: | :---: | :---: | :---: |
| <img src="images/06-app-tong-quan.jpg" alt="Tổng quan" width="180" /> | <img src="images/07-app-mon-hoc.jpg" alt="Môn học" width="180" /> | <img src="images/08-app-thong-ke.jpg" alt="Thống kê" width="180" /> | <img src="images/09-app-muc-tieu-mo-phong.jpg" alt="Mục tiêu và Mô phỏng" width="180" /> | <img src="images/10-app-ca-nhan-cai-dat.jpg" alt="Cá nhân và Cài đặt" width="180" /> |

### Quá trình thực hiện
1. **Bước 1. Xây dựng prompt**

   <img src="images/01-y-tuong-prompt.png" alt="Ý tưởng và prompt ban đầu" width="600">

   <img src="images/02-aistudio-prompt.png" alt="Nhập prompt vào Google AI Studio Build" width="600">

2. **Bước 2. Sinh mã nguồn bằng Google AI Studio & push lên GitHub**

   <img src="images/03-aistudio-sinh-code.png" alt="Google AI Studio sinh mã nguồn dự án" width="600">

   <img src="images/04-push-github.png" alt="Đồng bộ mã nguồn lên GitHub" width="600">

3. **Bước 3. Biên dịch bằng Android Studio**

   <img src="images/05-android-studio-apk.png" alt="Android Studio và file app-debug.apk" width="600">
