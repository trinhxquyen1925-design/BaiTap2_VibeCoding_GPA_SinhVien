# GPA Sinh Viên

**Khẩu hiệu:** *"Hiểu điểm của mình, chủ động tương lai"*

## Thông tin tác giả
- **Họ và tên:** Trịnh Xuân Quyền
- **Mã sinh viên:** K235480106059
- **Lớp:** K59KTP.K01
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Ứng dụng:** GPA Sinh Viên (Quản lý môn học, tính GPA, dự báo mục tiêu và mô phỏng học kỳ tới)

---

## 1. Ý tưởng dự án
Ứng dụng Android **GPA Sinh Viên** giúp sinh viên chủ động quản lý kết quả học tập hoàn toàn ngoại tuyến ngay trên điện thoại: theo dõi môn học theo học kỳ, nhập điểm trực tiếp hoặc điểm thành phần có kiểm tra tổng trọng số, quản lý học lại/cải thiện, trực quan hóa xu hướng GPA, phân tích môn kéo điểm xuống, dự báo điểm cần đạt để chạm mục tiêu GPA và mô phỏng kế hoạch học kỳ tới trước khi đăng ký tín chỉ.

Ứng dụng **không yêu cầu đăng nhập, không kết nối máy chủ, không dùng Firebase, không API, không quảng cáo, không theo dõi hành vi** và **không xin quyền truy cập internet, camera, vị trí, ghi âm hay danh bạ**.

---

## 2. Chức năng chính
1. **Màn hình khởi động (Splash Screen):** Hiển thị thương hiệu "GPA Sinh Viên", khẩu hiệu và chuyển mượt vào màn hình Tổng quan.
2. **Tổng quan:**
   - GPA tích lũy hệ 4, điểm trung bình tích lũy hệ 10 và xếp loại học lực.
   - Tổng tín chỉ đã học (có điểm), tín chỉ đạt, tín chỉ chưa đạt và số môn điểm F.
   - GPA học kỳ gần nhất và mức tăng/giảm so với kỳ trước.
   - Cảnh báo học vụ tự động nếu có môn F, GPA thấp hoặc nhiều tín chỉ nợ.
   - Tiến độ tốt nghiệp dựa trên tổng tín chỉ chương trình đào tạo.
   - 4 nút truy cập nhanh: Thêm môn, Thống kê, Mục tiêu, Mô phỏng.
3. **Quản lý học kỳ & môn học:**
   - Thêm, sửa, xóa học kỳ (có cảnh báo số môn bị xóa theo khi xóa học kỳ).
   - Thêm, sửa, xóa môn học, tìm kiếm theo tên/mã môn, lọc theo học kỳ/điểm chữ/trạng thái, sắp xếp theo học kỳ/tên/tín chỉ/điểm.
   - Môn chưa có điểm không tính vào GPA và không tính vào tín chỉ đạt.
4. **Điểm thành phần:**
   - Hỗ trợ nhập trực tiếp điểm tổng kết hệ 10 hoặc nhập từng đầu điểm thành phần (chuyên cần, giữa kỳ, cuối kỳ, thực hành...).
   - Kiểm tra nghiêm ngặt tổng trọng số phải bằng đúng **100%** (báo rõ thừa/thiếu bao nhiêu %) và mỗi điểm nằm trong **[0, 10]**.
   - Hiển thị công thức và kết quả quy đổi trực tiếp trước khi lưu.
5. **Học lại & học cải thiện:**
   - Một môn có thể có nhiều lần học qua các học kỳ, hiển thị đầy đủ lịch sử ở màn hình chi tiết.
   - GPA học kỳ tính theo lần học trong kỳ đó.
   - GPA tích lũy chỉ tính môn và tín chỉ **một lần** theo quy tắc đang chọn trong Cài đặt: **Điểm cao nhất** (mặc định) hoặc **Lần học gần nhất**.
6. **Thống kê (biểu đồ Compose Canvas):**
   - Biểu đồ cột kết hợp đường xu hướng GPA qua các học kỳ cùng đường mục tiêu.
   - Phân bố số môn và tín chỉ theo điểm chữ A, B, C, D, F.
   - Biểu đồ tín chỉ đã học, đạt và chưa đạt theo từng học kỳ.
   - Danh sách các môn kéo GPA xuống nhiều nhất và đề xuất môn nên học lại/cải thiện kèm mức GPA tăng thêm dự kiến.
7. **Mục tiêu GPA & Dự báo:**
   - Tính điểm GPA học kỳ tối thiểu cần đạt trong kỳ tới để đạt GPA mục tiêu.
   - Cảnh báo nếu điểm cần đạt > 4,0 và gợi ý tăng số tín chỉ hoặc chia nhỏ mục tiêu qua nhiều kỳ.
   - Nếu đã đạt mục tiêu, hiển thị mức điểm tối thiểu cần giữ để không tụt xuống dưới mục tiêu.
   - Hiển thị công thức chi tiết bằng chính số liệu thật của người dùng.
8. **Mô phỏng học kỳ tới:**
   - Thêm/sửa/xóa các môn dự kiến, kéo thanh trượt điểm hệ 10 kỳ vọng để xem GPA thay đổi tức thì.
   - Không ảnh hưởng đến GPA thật cho tới khi người dùng nhấn **Chuyển thành môn học thật** vào một học kỳ cụ thể.
9. **Cá nhân & Cài đặt:**
   - Lưu thông tin sinh viên, tổng tín chỉ CTĐT, GPA mục tiêu mặc định.
   - Tùy chỉnh thang quy đổi điểm (tự động tính lại toàn bộ GPA và thống kê).
   - Chọn quy tắc tính học lại (`Điểm cao nhất` / `Lần học gần nhất`).
   - Bật/tắt chế độ tối.
   - Tạo lại dữ liệu mẫu, chỉ xóa dữ liệu mẫu (không ảnh hưởng dữ liệu người dùng tự nhập) hoặc xóa toàn bộ dữ liệu sau xác nhận.
   - Chia sẻ báo cáo học tập dạng văn bản qua trình chia sẻ Android (có hộp thoại nhắc về thông tin cá nhân trước khi chia sẻ).
10. **Dữ liệu mẫu tách riêng:** Có sẵn 4 học kỳ, 26 môn học (29 lượt học) bao gồm đủ A/B/C/D/F, 1 môn F chưa học lại (*Vật lý đại cương 2*), 1 môn F đã học lại đạt B (*Giải tích 2*), 1 môn học cải thiện D → A (*Lập trình hướng đối tượng*), 1 môn học lại có điểm mới thấp hơn điểm cũ C → D (*Toán rời rạc*) để minh họa rõ sự khác biệt của 2 quy tắc học lại, 1 môn chưa có điểm (*Lập trình thiết bị di động*) và 3 môn mô phỏng kỳ tới.

---

## 3. Công nghệ sử dụng
- **Ngôn ngữ:** Kotlin
- **Giao diện:** Jetpack Compose, Material Design 3 (hỗ trợ chế độ sáng/tối & bố cục thích ứng `NavigationBar` / `NavigationRail`)
- **Kiến trúc:** MVVM + Repository Pattern
- **Điều hướng:** Navigation Compose
- **Cơ sở dữ liệu cục bộ:** Room Database + KSP
- **Bất đồng bộ & trạng thái:** Kotlin Coroutines, `Flow`, `StateFlow`, `collectAsStateWithLifecycle`
- **Biểu đồ:** Vẽ trực tiếp bằng Jetpack Compose `Canvas` (không phụ thuộc thư viện biểu đồ ngoài)
- **Phông chữ cục bộ:** Be Vietnam Pro & Inter (đóng gói sẵn `.ttf` trong `res/font/`)
- **Kiểm thử:** JUnit 4, Robolectric

---

## 4. Cấu trúc thư mục chính
```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Điểm khởi chạy ứng dụng, edge-to-edge & Splash
├── data/
│   ├── model/
│   │   ├── Enums.kt                 # LetterGrade, RetakePolicy, GradeEntryMode, AcademicStanding...
│   │   ├── Entities.kt              # Các bảng Room
│   │   └── DataRelations.kt         # AttemptWithComponents, ComponentInput
│   ├── local/
│   │   ├── GpaDao.kt                # Truy vấn Flow và suspend CRUD
│   │   ├── GpaDatabase.kt           # Singleton RoomDatabase
│   │   └── SampleDataProvider.kt    # Bộ dữ liệu mẫu (4 học kỳ, 26 môn)
│   └── repository/
│       └── GpaRepository.kt         # Quản lý giao dịch dữ liệu nguyên tử
├── domain/
│   ├── GradeScale.kt                # Thang quy đổi điểm tùy chỉnh & xếp loại học lực
│   ├── Formatters.kt                # Định dạng số theo chuẩn tiếng Việt
│   ├── GpaCalculator.kt             # Bộ máy tính GPA, học lại, điểm thành phần, dự báo & mô phỏng
│   └── ReportFormatter.kt           # Xuất báo cáo kết quả học tập dạng văn bản
└── ui/
    ├── AppContainer.kt              # Dependency injection thủ công
    ├── GpaViewModel.kt              # Quản lý trạng thái reactive StateFlow
    ├── MainAppScaffold.kt           # Khung điều hướng thích ứng + NavHost
    ├── navigation/AppRoutes.kt      # Định tuyến & 5 tab điều hướng dưới
    ├── components/
    │   ├── CommonComponents.kt      # GradeBadge, MetricTile, WarningBanner, ConfirmDialog...
    │   └── Charts.kt                # Biểu đồ GPA, phân bố điểm, tín chỉ bằng Canvas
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

## 5. Cơ sở dữ liệu Room
1. `semesters`: Lưu học kỳ (`id`, `name`, `academicYear`, `displayOrder`, `isSample`).
2. `courses`: Lưu môn học gốc (`id`, `courseCode`, `name`, `credits`, `note`, `isSample`).
3. `course_attempts`: Lưu từng lần học của môn (`id`, `courseId`, `semesterId`, `attemptNumber`, `gradeEntryMode`, `directScore10`, `finalScore10`, `isGraded`, `note`, `isSample`, `createdAt`).
4. `component_scores`: Lưu các đầu điểm thành phần (`id`, `attemptId`, `componentName`, `weightPercent`, `score10`, `displayOrder`).
5. `simulated_courses`: Lưu môn mô phỏng học kỳ tới (`id`, `name`, `courseCode`, `credits`, `expectedScore10`, `note`, `isSample`).
6. `app_settings`: Lưu hồ sơ sinh viên, tổng tín chỉ CTĐT, mục tiêu mặc định, chế độ tối, quy tắc học lại và các mốc thang quy đổi điểm (`id = 1`).

Các khóa ngoại được thiết lập `ON DELETE CASCADE` để khi xóa học kỳ hoặc môn học, các lần học và điểm thành phần liên quan được dọn dẹp sạch sẽ.

---

## 6. Công thức tính GPA & Thang quy đổi điểm

### Thang quy đổi mặc định (có thể chỉnh trong Cài đặt)
| Điểm hệ 10 | Điểm chữ | Điểm hệ 4 | Trạng thái |
| :--- | :---: | :---: | :---: |
| 8,5 – 10,0 | A | 4,0 | Đạt |
| 7,0 – dưới 8,5 | B | 3,0 | Đạt |
| 5,5 – dưới 7,0 | C | 2,0 | Đạt |
| 4,0 – dưới 5,5 | D | 1,0 | Đạt |
| Dưới 4,0 | F | 0,0 | Chưa đạt |

### Xếp loại học lực theo GPA tích lũy
- Từ **3,60** trở lên: Xuất sắc
- Từ **3,20** đến dưới **3,60**: Giỏi
- Từ **2,50** đến dưới **3,20**: Khá
- Từ **2,00** đến dưới **2,50**: Trung bình
- Dưới **2,00**: Yếu

### Công thức tính toán (không làm tròn trung gian)
- **Điểm tổng kết từ thành phần:**
  `Điểm hệ 10 = Σ(Điểm thành phần × Trọng số% / 100)` với điều kiện `Σ(Trọng số%) = 100%`.
- **GPA học kỳ (hệ 4):**
  `GPA kỳ = Σ(Điểm hệ 4 × Số tín chỉ) / Σ(Số tín chỉ có điểm trong kỳ)`
- **GPA tích lũy (hệ 4):**
  `GPA tích lũy = Σ(Điểm hệ 4 × Số tín chỉ) / Σ(Số tín chỉ tích lũy duy nhất)`
  *(Mỗi môn chỉ tính 1 lần theo quy tắc **Điểm cao nhất** hoặc **Lần học gần nhất**).*
- **Dự báo GPA mục tiêu:**
  `GPA cần đạt kỳ tới = [Mục tiêu × (TC hiện tại + TC kỳ tới) − Tổng điểm quy đổi hiện tại] / TC kỳ tới`

Hiển thị kết quả làm tròn **2 chữ số thập phân**; nếu chưa có môn có điểm thì trả về **0,00** và trạng thái *Chưa có dữ liệu* (không bao giờ chia cho 0).

---

## 7. Hướng dẫn mở và chạy bằng Android Studio
1. **Mở dự án:** Chọn **File → Open...** trong Android Studio và trỏ tới thư mục gốc của dự án (nơi có `settings.gradle.kts`).
2. **Đồng bộ Gradle:** Chờ Android Studio tự tải thư viện hoặc nhấn **File → Sync Project with Gradle Files**.
3. **Biên dịch APK Debug:** Chọn **Build → Build Bundle(s) / APK(s) → Build APK(s)** hoặc chạy lệnh:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   File APK được tạo tại `app/build/outputs/apk/debug/app-debug.apk`.
4. **Chạy trên máy ảo (Emulator):** Mở **Device Manager**, khởi động thiết bị ảo (Android 7.0 / API 24 trở lên) rồi nhấn **Run (Shift + F10)**.
5. **Chạy trên điện thoại thật:** Bật **Tùy chọn nhà phát triển → Gỡ lỗi USB** trên điện thoại, kết nối cáp USB, chọn thiết bị trong Android Studio và nhấn **Run**.
6. **Chạy kiểm thử đơn vị & Robolectric:**
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

---

## 8. Xử lý lỗi thường gặp
- **Lỗi Gradle Sync do phiên bản JDK:** Vào **Settings → Build, Execution, Deployment → Build Tools → Gradle** và chọn JDK 17 trở lên.
- **Lỗi thiếu KSP / Room không sinh mã:** Thực hiện **Build → Rebuild Project** sau khi đồng bộ Gradle thành công.
- **Lỗi SDK chưa cài đặt:** Mở **SDK Manager** và cài đặt đúng `compileSdk` được khai báo trong `app/build.gradle.kts`.
- **Lỗi lưu điểm thành phần:** Kiểm tra tổng trọng số phải đúng bằng `100%` và từng đầu điểm nằm trong khoảng `0` đến `10`.

---

## 9. Các trường hợp kiểm thử chính
Dự án đã kèm bộ kiểm thử tự động trong `app/src/test/java/com/example/`:
- `GpaCalculatorTest.kt`:
  - Quy đổi điểm chữ theo thang mặc định và thang tùy chỉnh (bao gồm các biên 8,5 / 7,0 / 5,5 / 4,0 / 3,99).
  - Kiểm tra thứ tự mốc thang điểm không hợp lệ.
  - Tính điểm thành phần hợp lệ (100%), thừa trọng số, thiếu trọng số và điểm ngoài khoảng [0, 10].
  - Xử lý trường hợp chưa có dữ liệu (0,00, không chia cho 0).
  - Tính GPA học kỳ và tích lũy có môn chưa điểm (bỏ qua) và môn F (tính vào tín chỉ học & nợ).
  - Học lại/cải thiện: so sánh quy tắc **Điểm cao nhất** và **Lần học gần nhất**, đảm bảo tín chỉ tích lũy chỉ tính 1 lần và môn F đã học lại đạt sẽ hết trạng thái nợ tích lũy.
  - Dự báo mục tiêu GPA: khả thi, vượt 4,0 trong 1 kỳ (có gợi ý tín chỉ), đã đạt mục tiêu (hiển thị điểm tối thiểu cần giữ), chưa có dữ liệu và đầu vào không hợp lệ.
  - Mô phỏng học kỳ tới tính đúng GPA kỳ dự kiến và GPA tích lũy dự kiến.
- `ExampleRobolectricTest.kt`:
  - Kiểm tra `app_name` hiển thị đúng `"GPA Sinh Viên"`.
  - Kiểm tra nạp dữ liệu mẫu vào Room Database in-memory (4 học kỳ, 26 môn), tính khác biệt GPA giữa `HIGHEST` và `LATEST`, và xóa sạch dữ liệu mẫu.
