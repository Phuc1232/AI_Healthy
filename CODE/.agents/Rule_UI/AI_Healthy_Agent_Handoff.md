# AI Healthy — Agent Handoff: Android UI/UX Design & Implementation

> **Mục đích tài liệu:** Cung cấp cho AI coding/design agent một nguồn ngữ cảnh thống nhất để thiết kế và triển khai UI/UX Android cho AI Healthy. Agent phải đọc toàn bộ tài liệu này trước khi sửa code hoặc tạo màn hình.
>
> **Nguồn yêu cầu chính:** `AI_Heathy.pdf` — Software Requirements Specification (SRS), phiên bản 2.1 (v0.3), Draft.  
> **Định hướng đã được người dùng xác nhận:** Phong cách **Vibrant**, phạm vi **toàn bộ ứng dụng (All)**.
>
> **Nguyên tắc quan trọng:** SRS là nguồn có thẩm quyền cho nghiệp vụ và phạm vi MVP. Những đề xuất về màu sắc, spacing, component và bố cục trong tài liệu này là định hướng UI/UX; không được tự biến chúng thành yêu cầu nghiệp vụ mới.

---

## 1. Vai trò của agent

Bạn là **Senior Android UI/UX Engineer + Jetpack Compose Developer**. Nhiệm vụ là thiết kế và triển khai một trải nghiệm Android hoàn chỉnh, nhất quán, có thể mở rộng và bám sát nghiệp vụ AI Healthy.

### Mục tiêu

1. Thiết kế toàn bộ các màn hình thuộc phạm vi ứng dụng.
2. Duy trì một Design System thống nhất.
3. Thiết kế luồng điều hướng rõ ràng, không tạo màn hình rời rạc.
4. Biểu diễn đúng trạng thái dữ liệu, trạng thái tải, lỗi, quyền truy cập và kết quả AI.
5. Tách UI khỏi nghiệp vụ, dữ liệu và gọi API.
6. Không tự bịa dữ liệu, kết quả AI, chỉ số sức khỏe hoặc trạng thái thành công.
7. Ưu tiên trải nghiệm mobile Android, thao tác một tay, khả năng đọc và accessibility.

### Không được làm

- Không tự thay đổi yêu cầu trong SRS.
- Không bỏ qua bước người dùng xác nhận kết quả nhận diện thực phẩm.
- Không tự ghi dữ liệu do AI sinh ra vào nhật ký nếu người dùng chưa xác nhận.
- Không tính trùng calo tiêu hao giữa Base TDEE và bài tập.
- Không trình bày số liệu calo như phép đo y khoa chính xác.
- Không tạo chức năng nhận diện động tác tập luyện bằng camera, smartwatch, chẩn đoán bệnh, tự tạo thực đơn hoặc lịch tập dài hạn trong MVP; SRS nêu rõ các giới hạn này.
- Không nhồi tất cả nội dung vào một màn hình hoặc tạo một màn hình dashboard quá tải.
- Không hard-code dữ liệu giả trong production UI. Mock data chỉ dùng trong preview/demo và phải được cô lập rõ ràng.

---

## 2. Tổng quan sản phẩm và người dùng

AI Healthy (tên trong SRS: **AI Personal Fitness Assistant**) là ứng dụng di động hỗ trợ người dùng phổ thông theo dõi dinh dưỡng, vận động và mục tiêu thể chất bằng AI và phân tích dữ liệu.

### Hai bài toán cốt lõi

1. Ước tính calo và thành phần dinh dưỡng của thức ăn từ hình ảnh.
2. Ước tính calo tiêu hao từ hoạt động thể chất.

Từ dữ liệu này, ứng dụng tổng hợp tình trạng năng lượng, hỗ trợ theo dõi mục tiêu và cung cấp nhận xét cá nhân hóa thông qua AI Fitness Coach.

### Nhóm người dùng

- **Guest:** Có thể đăng ký và đăng nhập.
- **Registered User:** Sử dụng chức năng theo dõi và quản lý dữ liệu cá nhân.
- **Administrator:** Quản lý dữ liệu/tài khoản và vận hành hệ thống; phạm vi MVP có thể giới hạn ở quản lý cơ bản. Không cần tự tạo giao diện admin trong ứng dụng người dùng nếu dự án không yêu cầu.

### Nền tảng kỹ thuật được SRS xác định

- Android.
- Kotlin + Jetpack Compose.
- Backend: Kotlin + Spring Boot.
- Database: PostgreSQL.
- AI Service: xử lý hình ảnh và ngôn ngữ tự nhiên.
- Ảnh: local trong môi trường development; cloud storage khi production.
- Internet cần thiết để đồng bộ dữ liệu và gọi dịch vụ AI.
- Mobile giao tiếp backend qua HTTPS/REST API, dữ liệu JSON.

---

## 3. Phạm vi màn hình cần thiết kế

SRS liệt kê 13 màn hình/nhóm màn hình. Hãy triển khai đầy đủ, có thể chia thành các sub-screen hoặc dialog phù hợp nhưng không được làm mất chức năng.

| Nhóm | Màn hình | Mục đích |
|---|---|---|
| Getting Started | Splash / Onboarding | Giới thiệu ứng dụng và thiết lập ban đầu |
| Authentication | Login / Register | Xác thực người dùng |
| Dashboard | Home | Tổng quan năng lượng, dinh dưỡng và vận động |
| Nutrition | Nutrition | Quản lý bữa ăn và dinh dưỡng |
| Nutrition | Food Scanner | Chụp/chọn ảnh và phân tích thực phẩm |
| Nutrition | Food Confirmation | Kiểm tra, chỉnh sửa và xác nhận kết quả AI |
| Activity | Activity | Danh mục hoạt động và lịch sử tập luyện |
| Activity | Workout Detail | Tạo/chỉnh sửa bản ghi buổi tập |
| Tracking | Health Journal | Nhật ký ăn uống và vận động |
| Tracking | Progress | Theo dõi cân nặng và mục tiêu |
| Assistant | AI Coach | Trò chuyện và nhận insight từ AI |
| Account | Profile | Quản lý hồ sơ cá nhân |
| Account | Settings | Thiết lập tài khoản và tùy chọn ứng dụng; có thể là phần trong Profile |

### Tổ chức thành 5 khu vực điều hướng

1. **Home**
2. **Nutrition**
3. **Activity**
4. **Progress**
5. **Profile**

Food Scanner nên là hành động nổi bật (FAB hoặc CTA dễ thấy) từ Home/Nutrition. AI Coach nên có entry point dễ tìm từ Home và Profile, không nhất thiết chiếm một tab riêng nếu làm bottom navigation quá chật.

---

## 4. Design direction — Vibrant Health

### Tinh thần thị giác

- Năng động, tích cực, thân thiện và hiện đại.
- Cảm giác một health companion đáng tin cậy, không giống giao diện bệnh viện.
- Dùng màu sắc để phân nhóm thông tin và tạo điểm nhấn, không dùng màu rực trên mọi thành phần.
- Ưu tiên nền sáng, card sạch, khoảng trắng đủ rộng, biểu đồ dễ đọc.
- Tránh gradient, shadow, icon và decoration quá nhiều nếu làm giảm độ rõ ràng.

### Bảng màu đề xuất

Các mã màu sau là **đề xuất design direction**, không phải yêu cầu nghiệp vụ trong SRS.

| Token | Màu | Hex | Vai trò |
|---|---|---|---|
| Primary | Fresh Green | `#22B573` | CTA chính, trạng thái tích cực, điểm nhấn |
| Primary Soft | Light Lime | `#C8F169` | Nền nhấn nhẹ, progress |
| Accent Coral | Coral | `#FF786B` | Cảnh báo nhẹ, điểm nhấn phụ |
| Accent Purple | Purple | `#8975E8` | AI Coach, insight |
| Accent Yellow | Sunshine | `#FFC857` | Highlight, nhắc nhở |
| Accent Blue | Sky Blue | `#58B9E8` | Activity, thông tin phụ |
| Background | Warm Off-white | `#F7F8F4` | Nền màn hình |
| Surface | White | `#FFFFFF` | Card và surface |
| Text Primary | Deep Charcoal | `#202A27` | Nội dung chính |
| Text Secondary | Muted Gray | `#75817C` | Metadata, mô tả |
| Border | Soft Gray | `#E7ECE8` | Viền và divider |
| Error | Red | Chọn tone đỏ accessible | Lỗi và hành động nguy hiểm |

### 4.1 Visual direction mở rộng — 3D Vibrant Wellness World

**Định hướng bổ sung đã được người dùng xác nhận:** Không chỉ AI Coach, toàn bộ ứng dụng cần có background sinh động, chiều sâu thị giác và hệ thống mascot/illustration 3D nhất quán. Có thể tham khảo cảm giác của ảnh mẫu Morelife: nền gradient sâu, mascot 3D thân thiện, ánh sáng mềm và các surface bán trong suốt. Không sao chép nguyên mẫu hoặc nhận diện thương hiệu của ứng dụng khác.

#### Nguyên tắc xuyên suốt

- Mỗi khu vực có một palette/background riêng nhưng vẫn thuộc cùng một visual world.
- Background có thể dùng gradient nhiều lớp, soft glow, shape trang trí, hạt sáng hoặc texture rất nhẹ.
- Mascot 3D là điểm nhận diện, không phải thành phần bắt buộc phải chiếm diện tích lớn ở mọi màn hình.
- Card/surface có thể dùng glassmorphism hoặc translucent surface khi đảm bảo contrast, khả năng đọc và hiệu năng. Không đặt đoạn văn dài trực tiếp trên vùng nền nhiều chi tiết.
- Giữ vùng nội dung chính đủ yên tĩnh: biểu đồ, số liệu, form, input và CTA phải dễ đọc, dễ thao tác.
- Không dùng quá nhiều gradient, blur, shadow, particle và animation đồng thời. Ưu tiên phân cấp rõ ràng hơn hiệu ứng.
- Có fallback background đơn giản khi ảnh/animation không tải được hoặc khi thiết bị hạn chế hiệu năng.

#### Gợi ý theo khu vực màn hình

| Khu vực | Định hướng background/mascot |
|---|---|
| Splash / Onboarding | Background gradient nổi bật, mascot/illustration 3D giới thiệu hành trình sức khỏe |
| Login / Register | Cùng palette thương hiệu, decoration/mascot nhỏ; giữ form là trọng tâm |
| Profile Setup & Goals | Nền sáng, gradient nhẹ; mascot hỗ trợ theo từng bước nhưng không che form |
| Home Dashboard | Không gian xanh dương/xanh lá, mascot chào mừng; cards năng lượng nổi rõ trên nền |
| Nutrition | Tông xanh lá/mint, mascot dinh dưỡng hoặc chi tiết thực phẩm 3D |
| Food Scanner | Background tối giản hơn để camera preview và hướng dẫn căn chỉnh rõ ràng; không đặt decoration lên vùng preview |
| Food Confirmation | Nền/surface sạch, ảnh món ăn và dữ liệu dinh dưỡng là trọng tâm; decoration rất nhẹ |
| Activity / Workout | Tông xanh dương/tím hoặc màu năng lượng; mascot thể thao và motion nhẹ ở header/empty state |
| Health Journal | Nền dịu, ít chi tiết để timeline và bản ghi dễ quét |
| Progress | Tông mint/vàng hoặc xanh dịu; decoration gợi tiến bộ/thành tựu nhưng không gây hiểu nhầm biểu đồ |
| AI Coach | Background có chiều sâu nhất, mascot 3D nổi bật, chat surface bán trong suốt nhưng text phải có contrast cao |
| Profile / Settings | Tông tím/xanh pastel nhẹ, mascot nhỏ hoặc avatar; ưu tiên khả năng đọc danh sách cài đặt |

#### Quy tắc theo loại màn hình

- **Màn hình cảm xúc/khám phá:** Onboarding, Home, AI Coach có thể dùng mascot lớn hơn và background nhiều chiều sâu.
- **Màn hình nhập liệu/nghiệp vụ:** Login, Profile Setup, Food Confirmation, Workout Detail và Settings phải giảm decoration quanh form.
- **Màn hình camera:** không để background hoặc mascot che camera preview, khung căn chỉnh, nút chụp hay trạng thái phân tích.
- **Màn hình dữ liệu:** Nutrition, Journal và Progress ưu tiên bề mặt đọc rõ, biểu đồ có độ tương phản tốt.

### 4.2 Asset strategy — Local first, Cloud when justified

Không mặc định đưa toàn bộ hình ảnh lên Cloud. Phân loại tài nguyên theo vòng đời và quyền sở hữu:

| Loại tài nguyên | Ví dụ | Nơi lưu mặc định |
|---|---|---|
| Static app assets | Background chính, mascot, icon, illustration cố định | Android app resources (`res/drawable`, `drawable-nodpi` khi phù hợp) |
| User-generated assets | Ảnh món ăn, ảnh đại diện, ảnh do người dùng tải lên | Cloud object storage theo backend policy; ví dụ S3 |
| Remote content assets | Ảnh bài viết/công thức/chương trình có thể thay đổi độc lập | Cloud/CDN khi có nhu cầu sản phẩm thực tế |
| Temporary assets | Ảnh chờ phân tích, preview hoặc file trung gian | Cache/temp storage; xóa theo lifecycle và privacy policy |

**MVP mặc định: Local-first cho thiết kế cố định.** Background và mascot quan trọng phải hiển thị offline, không phụ thuộc request mạng. Chỉ triển khai remote asset delivery khi có yêu cầu thay đổi hình ảnh mà không phát hành app, cá nhân hóa nội dung hoặc quy mô tài nguyên khiến đóng gói local không còn phù hợp.

#### Quy tắc Local Assets

- Đặt tên có quy ước, ví dụ `bg_home`, `bg_nutrition`, `bg_activity`, `bg_progress`, `bg_coach`, `mascot_nouri`, `mascot_movi`, `mascot_mindi`.
- Dùng WebP cho ảnh raster phù hợp; dùng Vector Drawable cho icon/shape đơn giản; giữ PNG khi cần alpha/chất lượng phù hợp và WebP không đáp ứng.
- Xuất ảnh theo kích thước hiển thị thực tế và density cần thiết; không đóng gói ảnh 4K nếu UI không cần.
- Dùng `drawable-nodpi` cho artwork cần kiểm soát kích thước pixel, nhưng phải resize/decode hợp lý khi hiển thị.
- Không tải/giải mã tất cả artwork lớn cùng lúc. Chỉ render asset của màn hình đang cần; tránh giữ bitmap lớn trong state hoặc singleton.
- Ưu tiên ảnh tĩnh ở MVP. Chỉ thêm Lottie/Rive hoặc animation khi có giá trị UX rõ ràng và đã kiểm tra hiệu năng. Tránh GIF lớn làm background.
- Không tạo nhiều bản sao của cùng một asset trong nhiều thư mục; tái sử dụng resource qua Design System.

#### Quy tắc Cloud Assets khi cần mở rộng

- Nếu dùng AWS, có thể lưu object trên S3 và phân phối public-safe assets qua CloudFront; không cần đưa static background lên database.
- Database/backend chỉ nên lưu metadata hoặc asset key khi nghiệp vụ thực sự cần; không lưu lặp lại URL cố định cho từng user nếu asset là tài nguyên chung của app.
- Dùng versioned path hoặc manifest có version để tránh cache cũ sau khi cập nhật, ví dụ `assets/v2/bg_home.webp`.
- Có cache policy rõ ràng; dùng thư viện tải ảnh Android phù hợp (ví dụ Coil) cho remote images.
- Có placeholder/fallback local nếu tải thất bại; giao diện cốt lõi không được phụ thuộc hoàn toàn vào Cloud.
- Không hard-code signed URL dài hạn. Nếu asset riêng tư, backend phải cấp quyền/URL theo chính sách bảo mật.
- Theo dõi dung lượng, request và băng thông trước khi mở rộng hệ thống CDN; không triển khai S3 + CloudFront chỉ vì có mascot/background.
- Không upload ảnh người dùng hoặc dữ liệu sức khỏe lên bucket public. Áp dụng quyền truy cập, lifecycle, retention và xóa theo privacy policy.

#### Cấu trúc thư mục gợi ý

```text
app/src/main/res/
├── drawable/
│   ├── bg_home.webp
│   ├── bg_nutrition.webp
│   ├── bg_activity.webp
│   ├── bg_progress.webp
│   ├── bg_coach.webp
│   ├── mascot_nouri.webp
│   ├── mascot_movi.webp
│   └── mascot_mindi.webp
├── drawable-nodpi/
│   └── illustrations/
└── values/
    └── ...
```

Đây là ví dụ quy ước, không bắt buộc tạo đúng mọi file nếu repo đã có cấu trúc tốt hơn. Agent phải audit tài nguyên hiện tại trước khi di chuyển/đổi tên.

#### Hiệu năng và chất lượng

- Đánh giá cả kích thước file trên disk và bộ nhớ bitmap sau decode; file WebP nhỏ không đồng nghĩa bitmap chiếm ít RAM.
- Tránh blur lớn, nhiều layer alpha chồng nhau, particle liên tục và animation vô hạn trên mọi màn hình.
- Kiểm tra scroll, transition, cold start và thiết bị Android cấu hình thấp.
- Background phải không cản touch, accessibility semantics hoặc gesture. Artwork trang trí dùng `contentDescription = null` khi không mang thông tin.
- Kiểm tra contrast giữa text và vùng nền thực tế; thêm scrim/surface opaque hơn nếu cần.
- Tôn trọng system bars, cutout, bàn phím và kích thước màn hình khác nhau.

### Typography

- Dùng Roboto hoặc Google Sans; ưu tiên font hệ thống/Material 3 để ổn định trên Android.
- Display/title: 24–28sp, dùng có chọn lọc.
- Screen title: 22–24sp.
- Card title: 16–18sp, medium/semibold.
- Body: 14–16sp.
- Caption/metadata: 12–13sp.
- Số liệu calo lớn có thể 28–36sp, dùng tabular numbers nếu có.
- Không dùng quá nhiều kiểu chữ đậm; phân cấp bằng kích thước, weight và khoảng cách.

### Layout & kích thước

- Screen horizontal padding: khoảng 20dp.
- Spacing scale: 4 / 8 / 12 / 16 / 20 / 24 / 32dp.
- Card radius: 18–24dp.
- Button height: 52–56dp.
- Minimum touch target: 48dp.
- Text field height: khoảng 52–56dp.
- Khoảng cách giữa các section: 20–24dp.
- Dùng `LazyColumn`/`LazyVerticalGrid` cho nội dung dài.
- Tôn trọng system bars, edge-to-edge và bàn phím.
- Thiết kế responsive theo kích thước màn hình; không cố định chiều cao toàn màn hình bằng các con số cứng.

### Iconography & imagery

- Dùng Material Symbols/Material Icons hoặc một bộ icon thống nhất.
- Không trộn nhiều phong cách icon.
- Ảnh món ăn phải có tỷ lệ/crop nhất quán.
- Background, mascot và illustration được phép xuất hiện xuyên suốt toàn bộ ứng dụng theo hệ thống 3D Vibrant Wellness; mức độ trang trí phải được điều chỉnh theo chức năng từng màn hình để không lấn át dữ liệu và thao tác.

---

## 5. Chi tiết yêu cầu cho từng màn hình

### 5.1 Splash / Onboarding

**Mục tiêu:** Giới thiệu giá trị ứng dụng và dẫn người dùng đến đăng ký/đăng nhập.

Nội dung gợi ý:
- Logo và tên AI Healthy.
- Các slide ngắn về:
  - Theo dõi dinh dưỡng bằng ảnh.
  - Ghi nhận hoạt động và calo tiêu hao.
  - Theo dõi tiến trình và nhận insight.
- CTA: Get Started / Sign In.
- Skip nếu phù hợp.

Không yêu cầu người dùng cấp quyền camera ngay khi mở app. Chỉ xin quyền tại thời điểm người dùng bắt đầu quét ảnh.

### 5.2 Login / Register

**Chức năng theo SRS:** FR-001, FR-002.

UI:
- Email hoặc thông tin định danh mà backend hỗ trợ.
- Password, show/hide password.
- CTA đăng nhập/đăng ký.
- Chuyển đổi giữa Login và Register.
- Validation rõ ràng, thông báo lỗi gần field.
- Loading khi submit, disable CTA khi request đang chạy.
- Điều khoản/chính sách nếu dự án có nội dung tương ứng.

Không hiển thị đăng nhập Google/Apple nếu backend và SRS chưa hỗ trợ.

### 5.3 Profile Setup & Goals

**Chức năng theo SRS:** FR-003, FR-004, FR-005.

Thông tin hồ sơ:
- Họ tên.
- Ngày sinh hoặc tuổi.
- Giới tính sinh học nếu cần cho công thức ước tính.
- Chiều cao.
- Cân nặng.
- Mức độ hoạt động sinh hoạt nền.

Mục tiêu:
- Giảm cân.
- Duy trì cân nặng.
- Tăng cân.

UI nên chia thành các bước ngắn, có progress indicator, Back/Continue và validation. Giải thích tại sao ứng dụng cần thông tin cơ thể. Nếu hiển thị BMR/TDEE/mục tiêu calo, ghi rõ đó là giá trị ước tính.

**Không được tự thêm các trường sức khỏe nhạy cảm không cần thiết.** Chỉ thu thập dữ liệu có mục đích rõ ràng.

### 5.4 Home Dashboard

**Chức năng theo SRS:** FR-024, FR-025, FR-026, FR-027.

Các section:
1. Greeting + ngày hiện tại.
2. Energy summary:
   - Dynamic Calorie Target.
   - Intake kcal.
   - Exercise Burn.
   - Remaining Calories.
3. Macro summary:
   - Protein.
   - Carbohydrate.
   - Fat.
4. Hoạt động đã thực hiện trong ngày.
5. Bữa ăn trong ngày hoặc tóm tắt các bữa.
6. Daily Insight từ AI nếu đã có dữ liệu.
7. Quick actions: Scan Food, Add Meal, Log Workout, Ask AI.

Công thức hiển thị cần thống nhất với SRS:
- `Dynamic TDEE = Base TDEE + Exercise Burn`
- `Dynamic Calorie Target = Base TDEE + (Exercise Burn × Eat-back Ratio) + Goal Delta`
- `Remaining Calories = Dynamic Calorie Target - Intake kcal`

Lưu ý:
- Không cộng Exercise Burn hai lần.
- Activity có thể hiển thị 100% Exercise Burn ước tính; phần calo được cộng vào target phụ thuộc Eat-back Ratio.
- Các giá trị năng lượng phải được ghi chú là ước tính.
- Không tạo Daily Insight giả nếu backend chưa trả về. Dùng skeleton/empty state phù hợp.

### 5.5 Nutrition

**Chức năng theo SRS:** FR-013 đến FR-017.

UI:
- Date selector.
- Tổng calo nạp trong ngày.
- Macro progress.
- Các nhóm bữa ăn: Breakfast, Lunch, Dinner, Snack.
- Mỗi bữa hiển thị danh sách món, khẩu phần và kcal.
- CTA thêm món.
- Hỗ trợ thêm từ Food Scanner hoặc danh mục thực phẩm.
- Chỉnh sửa khẩu phần/số lượng/thông tin món.
- Xóa món hoặc bữa ăn có xác nhận phù hợp.

Empty state:
- Chưa có bữa ăn: hướng dẫn Scan Food hoặc Add Food.
- Không để màn hình trống hoàn toàn.

### 5.6 Food Scanner

**Chức năng theo SRS:** FR-006, FR-007, FR-008.

UI:
- Camera preview.
- Khung hướng dẫn căn chỉnh món ăn.
- Capture button.
- Chọn ảnh từ thư viện.
- Hướng dẫn ảnh rõ, đủ sáng, không che khuất.
- Trạng thái uploading/analyzing.
- Nút hủy hoặc quay lại nếu phù hợp.
- Error state: không có mạng, ảnh không hợp lệ, AI timeout, không nhận diện được.

Yêu cầu:
- Xin quyền camera/contextual permission đúng thời điểm.
- Có đường dẫn chọn ảnh từ gallery.
- Không giả lập kết quả nhận diện như thật.
- Nếu AI thất bại, cho phép thử lại hoặc nhập thủ công.
- Thể hiện rõ đang phân tích; không làm người dùng tưởng app bị treo.

### 5.7 Food Confirmation

**Chức năng theo SRS:** FR-009, FR-010, FR-011, FR-012.

Đây là màn hình nghiệp vụ quan trọng.

UI:
- Ảnh gốc đã chụp/chọn.
- Danh sách món/thành phần được AI nhận diện.
- Tên món.
- Khối lượng gram hoặc đơn vị trực quan.
- Kcal, Protein, Carbohydrate, Fat.
- Cho phép sửa tên/khẩu phần, thêm thành phần, xóa thành phần.
- Chọn bữa ăn: Breakfast / Lunch / Dinner / Snack.
- Tổng dinh dưỡng cập nhật theo dữ liệu đã chỉnh sửa.
- CTA Confirm & Save.
- CTA Cancel/Discard.

Quy tắc bắt buộc:
- AI result là dữ liệu tạm.
- Chỉ lưu vào nhật ký sau khi người dùng xác nhận.
- Người dùng có quyền sửa hoặc loại bỏ thành phần nhận diện.
- Nếu thiếu dữ liệu dinh dưỡng, phải thể hiện trạng thái thiếu/ước tính; không tự bịa giá trị.
- Nếu hủy, không tạo Meal/Meal Item đã xác nhận.

Quy đổi khẩu phần:
- Có thể cung cấp lựa chọn như gram, nửa chén, một chén, một tô vừa, một muỗng… nếu dữ liệu quy đổi tương ứng tồn tại.
- Không hiển thị đơn vị quy đổi không có dữ liệu gram đáng tin cậy.

### 5.8 Activity

**Chức năng theo SRS:** FR-018, FR-019, FR-020, FR-021, FR-022, FR-023.

Danh mục hoạt động ví dụ trong SRS:
- Walking.
- Running.
- Cycling.
- Swimming.
- Weight Training.
- Yoga.
- Jump Rope.

UI:
- Tổng Exercise Burn trong ngày.
- Danh sách hoạt động đã ghi nhận.
- Danh mục bài tập phổ biến.
- Tìm kiếm/lọc nếu danh mục lớn.
- CTA Log Workout.
- Mỗi activity card hiển thị tên, thời lượng, thời điểm, kcal ước tính.
- Chỉnh sửa/xóa bản ghi.

Không làm tính năng nhận diện động tác bằng camera trong MVP.

### 5.9 Workout Detail / Log Workout

**Chức năng theo SRS:** FR-019 đến FR-022.

Form:
- Loại hoạt động.
- Thời gian tập luyện.
- Cường độ nếu mô hình dữ liệu hỗ trợ.
- Cân nặng tham chiếu.
- Ngày và thời điểm thực hiện.
- Kcal tiêu hao ước tính sau khi đủ dữ liệu.

Công thức SRS:
- `Exercise Burn (kcal) = (MET - 1) × Reference Weight (kg) × Duration (hours)`

Lưu ý:
- Dùng Net MET, không dùng Gross MET.
- Cân nặng tham chiếu là cân nặng tại thời điểm thực hiện hoạt động.
- Nếu thiếu cân nặng tham chiếu, yêu cầu bổ sung hoặc dùng quy tắc nghiệp vụ được backend xác định; không tự đoán.
- Kết quả phải có nhãn “Estimated”.
- Không hiển thị số kcal như con số chính xác tuyệt đối.

### 5.10 Health Journal

**Chức năng theo SRS:** FR-028 đến FR-031.

UI:
- Calendar/date picker hoặc bộ chọn ngày.
- Timeline các sự kiện trong ngày.
- Phân nhóm Food và Activity.
- Hiển thị thời gian, tên món/bài tập và kcal ước tính.
- Filter theo loại dữ liệu nếu hữu ích.
- Xem ngày khác hoặc khoảng thời gian.
- Chỉnh sửa/xóa bản ghi thuộc tài khoản người dùng.
- Sau khi sửa/xóa, cập nhật lại tổng hợp ngày tương ứng.

Không dùng dữ liệu hiện tại để tính lại lịch sử nếu SRS yêu cầu snapshot ngày; dữ liệu quá khứ cần giữ đúng bối cảnh tại thời điểm ghi nhận.

### 5.11 Progress

**Chức năng theo SRS:** FR-032 đến FR-035.

UI:
- Mục tiêu hiện tại.
- Cân nặng mới nhất.
- Chênh lệch so với mục tiêu.
- Biểu đồ cân nặng theo thời gian.
- Bộ lọc 1W / 1M / 3M hoặc khoảng thời gian tương ứng nếu backend hỗ trợ.
- Lịch sử cập nhật cân nặng.
- CTA Update Weight.
- Có thể hiển thị nhận xét xu hướng nếu có dữ liệu.

Không tạo xu hướng khi dữ liệu quá ít. Không dùng màu sắc để phán xét cân nặng; tránh ngôn ngữ gây áp lực hoặc body-shaming.

### 5.12 AI Coach

**Chức năng theo SRS:** FR-036 đến FR-041.

UI:
- Header AI Fitness Coach.
- Tin nhắn dạng chat.
- Input và Send.
- Suggested prompts chỉ là shortcut tiện ích, không thay thế chức năng hỏi tự do.
- Loading/typing indicator.
- Retry khi lỗi.
- Lịch sử hội thoại.
- Daily Insight có thể được truy cập từ Home.

AI có thể truy xuất dữ liệu được phép:
- Hồ sơ cá nhân.
- Mục tiêu dinh dưỡng.
- Nhật ký ăn uống.
- Nhật ký hoạt động.
- Tiến trình cân nặng.

Quy tắc:
- Chỉ truy xuất dữ liệu của người dùng đã xác thực và được cấp quyền.
- Phân biệt dữ liệu thực tế đã ghi nhận với dữ liệu AI ước tính.
- Không tự tạo/sửa dữ liệu ăn uống hoặc tập luyện nếu chưa có xác nhận của người dùng.
- Không chẩn đoán bệnh hoặc thay thế tư vấn chuyên môn y tế.
- Gắn disclaimer phù hợp ở nơi người dùng tương tác với nội dung sức khỏe.
- Không giả lập câu trả lời AI trong môi trường thật.

### 5.13 Profile & Settings

**Chức năng theo SRS:** FR-003, FR-004, FR-005 và quản lý tài khoản.

UI:
- Avatar (nếu có).
- Tên và email.
- Personal Information.
- Height, Weight, Age, Activity Level.
- Goals.
- Nutrition/Calorie Preferences nếu được backend hỗ trợ.
- Eat-back Ratio và Calorie Floor Mode nếu nằm trong phạm vi cấu hình của ứng dụng.
- Privacy/consent liên quan đến xử lý ảnh AI.
- Logout.
- About/Version.

Không hiển thị các setting không có backend hoặc không có tác dụng thực tế.

---

## 6. Quy tắc nghiệp vụ ảnh hưởng trực tiếp đến UI

Đây là các quy tắc phải được giữ nhất quán ở mọi màn hình.

### 6.1 Dữ liệu AI và dữ liệu đã xác nhận

- Kết quả AI nhận diện món ăn là kết quả phân tích tạm thời.
- Người dùng phải có thể xác nhận, chỉnh sửa hoặc loại bỏ.
- Chỉ sau thao tác xác nhận mới được ghi vào nhật ký.
- UI phải phân biệt “AI estimate” với “Saved/Confirmed”.

### 6.2 Năng lượng động

Các khái niệm phải phân biệt:
- **BMR:** năng lượng tiêu hao khi nghỉ ngơi.
- **Base TDEE:** mức năng lượng nền từ sinh hoạt thường ngày, không tính buổi tập có chủ đích.
- **Exercise Burn:** calo tiêu hao ước tính từ tập luyện.
- **Dynamic TDEE:** Base TDEE + Exercise Burn.
- **Dynamic Calorie Target:** Base TDEE + Exercise Burn × Eat-back Ratio + Goal Delta.
- **Remaining Calories:** Dynamic Calorie Target - Intake kcal.

Eat-back Ratio theo SRS:
- 0.50
- 0.75
- 1.00

Mặc định gợi ý 0.50 hoặc 0.75 khi giảm cân. Activity vẫn hiển thị đủ 100% Exercise Burn ước tính.

### 6.3 Calorie Floor

SRS định nghĩa:
- `WARN`: chỉ hiển thị cảnh báo.
- `CLAMP`: tự động kẹp mục tiêu ở ngưỡng sàn an toàn `min_calorie_floor_kcal`.

Nếu UI có phần cấu hình này:
- Giải thích ngắn gọn tác dụng.
- Hiển thị cảnh báo khi cần.
- Không tự chọn CLAMP/WARN ngoài cấu hình đã lưu.
- Các giá trị ví dụ trong SRS không được coi là chỉ định y tế cho mọi người dùng.

### 6.4 Công thức BMR

SRS sử dụng Mifflin-St Jeor:

- Nam: `BMR = (10 × weight_kg) + (6.25 × height_cm) - (5 × age) + 5`
- Nữ: `BMR = (10 × weight_kg) + (6.25 × height_cm) - (5 × age) - 161`

Base TDEE:
- Ít vận động: hệ số 1.2.
- Đi lại nhẹ thường xuyên: hệ số 1.375.
- `Base TDEE = BMR × Activity Factor`.

Không tự mở rộng thêm các hệ số nếu SRS/backend chưa định nghĩa.

### 6.5 Tính dinh dưỡng theo khẩu phần

Dữ liệu chuẩn theo 100g hoặc 100ml:
- `Actual Nutrient = (Nutrient per 100g × Actual Weight in grams) / 100`.

Macro energy conversion:
- Protein: 4 kcal/g.
- Carbohydrate: 4 kcal/g.
- Fat: 9 kcal/g.

### 6.6 Snapshot dữ liệu ngày

SRS yêu cầu daily summary lưu tách bạch:
- `base_tdee_kcal`
- `exercise_burn_kcal`
- `goal_delta_kcal`
- `eat_back_ratio`
- `intake_kcal`

Mục đích là để thay đổi cân nặng/mục tiêu trong tương lai không làm sai lệch lịch sử. UI lịch sử phải hiển thị đúng snapshot/dữ liệu được backend cung cấp, không tự tính lại quá khứ bằng thông tin hiện tại.

---

## 7. UI states — mọi màn hình cần được thiết kế đủ trạng thái

Không chỉ thiết kế happy path.

| State | Hành vi UI |
|---|---|
| Loading | Skeleton hoặc progress phù hợp; tránh màn hình trắng |
| Empty | Giải thích vì sao chưa có dữ liệu và đưa ra CTA tiếp theo |
| Error | Thông báo dễ hiểu, Retry và đường lui |
| Success | Xác nhận hành động đã hoàn tất |
| Offline | Thông báo mất kết nối; chỉ cho phép thao tác offline nếu app thực sự hỗ trợ |
| Permission denied | Giải thích quyền cần thiết và hướng dẫn mở Settings nếu cần |
| AI processing | Trạng thái upload/analyzing rõ ràng |
| AI timeout/failure | Retry, chọn ảnh khác hoặc nhập thủ công |
| Partial AI result | Cho phép kiểm tra/sửa; đánh dấu dữ liệu thiếu |
| Validation error | Gắn lỗi với field tương ứng |
| Destructive action | Confirm dialog cho xóa/hủy dữ liệu quan trọng |

Không hiển thị toast/snackbar là cách duy nhất cho lỗi quan trọng; lỗi cần được thể hiện đủ lâu và có hướng xử lý.

---

## 8. Navigation & interaction principles

### Bottom navigation

Đề xuất 5 tab:
- Home
- Nutrition
- Activity
- Progress
- Profile

AI Coach có thể được mở từ AI Insight card, shortcut hoặc action trên Home. Scanner là hành động nổi bật từ Home/Nutrition.

### Điều hướng

- Giữ trạng thái tab khi người dùng chuyển qua lại nếu phù hợp.
- Back phải hoạt động đúng với navigation stack.
- Không để mở Food Confirmation mà mất ảnh/kết quả khi xoay màn hình hoặc tái tạo Activity.
- Dùng navigation arguments chỉ cho ID/route cần thiết; dữ liệu nghiệp vụ lấy từ ViewModel/Repository.
- Không truyền object lớn hoặc bitmap qua navigation route.

### Interaction

- CTA chính phải rõ ràng.
- Hành động xóa/hủy phải có xác nhận khi có nguy cơ mất dữ liệu.
- Form có validation, loading và error state.
- Không khóa toàn bộ màn hình khi chỉ một khu vực đang tải nếu không cần thiết.
- Touch target tối thiểu 48dp.
- Hỗ trợ font scale và nội dung dài.

---

## 9. Component library cần xây dựng

Tạo component tái sử dụng, tránh copy-paste UI.

### Design system
- `AiHealthyTheme`
- `AiHealthyColors`
- `AiHealthyTypography`
- `AiHealthySpacing`
- `AiHealthyShapes`
- `AiHealthyBackground` / `ScreenBackground` (nhận theme/variant, không chứa business logic)
- `MascotIllustration` (kích thước, alignment, semantic description tùy ngữ cảnh)
- `DecorativeGlow` / `BackgroundDecoration` (trang trí không tương tác)
- `GlassSurface` (chỉ dùng khi contrast và hiệu năng đạt yêu cầu)

### Common components
- `AppTopBar`
- `BottomNavigationBar`
- `PrimaryButton`
- `SecondaryButton`
- `IconActionButton`
- `AppTextField`
- `DateSelector`
- `SectionHeader`
- `InfoCard`
- `EmptyState`
- `ErrorState`
- `LoadingState`
- `ConfirmDialog`
- `Snackbar/InlineMessage`

### Domain components
- `CalorieBalanceCard`
- `MacroProgressCard`
- `MacroNutrientRow`
- `MealCard`
- `FoodItemCard`
- `FoodAnalysisItem`
- `FoodPortionSelector`
- `ActivitySummaryCard`
- `WorkoutCard`
- `WeightTrendChart`
- `AIInsightCard`
- `ChatMessageBubble`

Các component domain phải nhận dữ liệu qua parameters, không tự gọi API hoặc truy cập database.

---

## 10. Kiến trúc Android/Compose đề xuất

SRS xác định Kotlin + Jetpack Compose. Cấu trúc dưới đây là đề xuất tổ chức code, có thể điều chỉnh theo cấu trúc repo hiện tại. **Trước khi tạo file mới, agent phải kiểm tra project hiện có và tuân theo convention đang dùng.**

```text
com.aihealthy
├── core
│   ├── design
│   │   ├── theme
│   │   ├── typography
│   │   ├── colors
│   │   ├── dimensions
│   │   └── assets (asset registry/naming nếu cần)
│   ├── components
│   ├── assets (local illustrations/backgrounds nếu repo chọn gom theo feature)
│   ├── navigation
│   └── utils
├── data
│   ├── remote
│   ├── local
│   ├── model
│   └── repository
├── domain
│   ├── model
│   ├── repository
│   └── usecase
├── feature
│   ├── onboarding
│   ├── auth
│   ├── profile
│   ├── dashboard
│   ├── nutrition
│   ├── foodscanner
│   ├── foodconfirmation
│   ├── activity
│   ├── workout
│   ├── journal
│   ├── progress
│   └── aicoach
└── MainActivity.kt
```

### Nguyên tắc Compose

- Composable chỉ chịu trách nhiệm render UI và phát event.
- ViewModel quản lý state và xử lý event.
- Dùng `StateFlow`/immutable UI state.
- Repository chịu trách nhiệm truy cập dữ liệu.
- Không gọi HTTP/API trực tiếp trong Composable.
- Không đưa business calculation phức tạp vào UI layer.
- Dùng `collectAsStateWithLifecycle`.
- Tách screen-level composable và reusable component.
- Preview phải có sample state độc lập.
- Dùng `LazyColumn` cho list dài.
- Giữ state quan trọng qua configuration change bằng ViewModel/SavedStateHandle phù hợp.
- Không lưu API key trong ứng dụng Android.

### State pattern gợi ý

Mỗi feature nên có state tương tự:

```kotlin
data class FeatureUiState(
    val isLoading: Boolean = false,
    val data: List<DomainItem> = emptyList(),
    val errorMessage: String? = null
)
```

Event nên thể hiện ý định người dùng, ví dụ:
- `OnRetry`
- `OnFoodSelected`
- `OnPortionChanged`
- `OnConfirmSave`
- `OnDeleteClicked`

Đây chỉ là pattern minh họa; agent cần điều chỉnh theo domain thực tế.

---

## 11. Accessibility, privacy và security

### Accessibility

- Contrast đạt mức dễ đọc.
- Không chỉ dùng màu để biểu thị trạng thái.
- Content description cho icon/action quan trọng.
- Hỗ trợ font scaling.
- Button và touch target đủ lớn.
- Biểu đồ có text summary hoặc giá trị thay thế.
- Không cắt text quan trọng trên màn hình nhỏ.

### Privacy/Security

- User chỉ xem/sửa dữ liệu thuộc quyền của mình.
- Không log token, mật khẩu, ảnh riêng tư hoặc dữ liệu sức khỏe nhạy cảm.
- Không đưa API key vào source code Android.
- Ảnh thực phẩm được gửi đi phân tích phải tuân theo consent/privacy flow của hệ thống.
- Không tự ý upload ảnh nền hoặc ảnh thư viện.
- UI cần thể hiện rõ khi ảnh đang được gửi/phân tích.
- Không hiển thị dữ liệu cá nhân của người dùng khác trong AI Coach.

---

## 12. Quy trình thực hiện bắt buộc cho agent

### Phase 0 — Audit project

Trước khi code:
1. Kiểm tra toàn bộ cấu trúc thư mục hiện tại.
2. Xác định Kotlin, Gradle, Compose, Material 3 và Navigation version đang dùng.
3. Kiểm tra theme, navigation, dependencies và convention hiện tại.
4. Kiểm tra màn hình nào đã có, màn hình nào còn thiếu.
5. Không thay đổi cấu hình build hoặc dependency nếu chưa có lý do.
6. Tóm tắt kế hoạch triển khai trước khi thực hiện thay đổi lớn.

### Phase 1 — Design System

1. Tạo/chuẩn hóa color tokens.
2. Tạo typography và spacing.
3. Tạo theme Material 3.
4. Tạo button, text field, card, top bar, bottom navigation.
5. Tạo Preview cho component.
6. Kiểm tra dark mode nếu project có yêu cầu; nếu chưa có, không tự mở rộng scope quá mức.

### Phase 2 — Navigation & app shell

1. Thiết lập navigation graph.
2. Thiết lập bottom navigation.
3. Tạo scaffold dùng chung.
4. Đảm bảo back stack và tab navigation hợp lý.

### Phase 3 — Core screens

Ưu tiên triển khai:
1. Home Dashboard.
2. Nutrition.
3. Food Scanner.
4. Food Confirmation.
5. Activity.
6. Workout Detail.

Đây là luồng giá trị cốt lõi của sản phẩm.

### Phase 4 — Supporting screens

1. Onboarding.
2. Login/Register.
3. Profile Setup & Goals.
4. Health Journal.
5. Progress.
6. AI Coach.
7. Profile & Settings.

### Phase 5 — Polish & validation

1. Bổ sung tất cả UI states.
2. Kiểm tra kích thước màn hình khác nhau.
3. Kiểm tra font scale và accessibility.
4. Kiểm tra loading/error/empty state.
5. Kiểm tra điều hướng và back.
6. Kiểm tra không có dữ liệu giả xuất hiện như dữ liệu thật.
7. Kiểm tra dung lượng assets, memory/scroll performance và fallback offline.
8. Build và sửa lỗi compile.
9. Chạy test/preview phù hợp.

---

## 13. Definition of Done

Một màn hình chỉ được coi là hoàn thành khi:

- [ ] Đúng mục đích và chức năng theo SRS.
- [ ] Tuân thủ Vibrant Health / 3D Wellness visual system; background phù hợp loại màn hình.
- [ ] Mascot/decorative assets không che nội dung, CTA, camera preview hoặc biểu đồ.
- [ ] Asset được phân loại Local/Cloud đúng quy tắc; background cốt lõi hoạt động offline.
- [ ] Kiểm tra contrast, dung lượng file, decode memory và fallback khi asset lỗi.
- [ ] Có hierarchy rõ ràng và CTA hợp lý.
- [ ] Có loading, empty, error và success state phù hợp.
- [ ] Có validation nếu là form.
- [ ] Không hard-code dữ liệu giả trong luồng production.
- [ ] Không chứa business logic hoặc API call trong Composable.
- [ ] Điều hướng và back hoạt động.
- [ ] Hỗ trợ màn hình nhỏ, font scale và touch target.
- [ ] Có Preview hoặc cách kiểm thử UI tương ứng.
- [ ] Build thành công.

Toàn bộ ứng dụng chỉ hoàn thành khi:
- [ ] Các màn hình trong phạm vi đã được triển khai.
- [ ] Design system nhất quán.
- [ ] Luồng Scan → AI Analysis → Confirmation → Save hoạt động đúng.
- [ ] Luồng Log Workout → Estimate Burn → Dashboard hoạt động đúng.
- [ ] Dashboard dùng đúng Dynamic Calorie Target.
- [ ] Lịch sử không bị tính sai hồi tố.
- [ ] AI Coach phân biệt dữ liệu thực tế và ước tính.
- [ ] Không vi phạm các giới hạn MVP trong SRS.

---

## 14. Cách agent nên phản hồi khi bắt đầu

Sau khi đọc tài liệu, agent cần:
1. Xác nhận đã hiểu phạm vi và các quy tắc nghiệp vụ quan trọng.
2. Audit repository hiện tại.
3. Liệt kê những màn hình/component đã tồn tại và còn thiếu.
4. Đề xuất thứ tự triển khai dựa trên code hiện tại.
5. Bắt đầu từ Design System nếu chưa có nền tảng; nếu đã có, tái sử dụng và chỉ chỉnh những điểm cần thiết.
6. Triển khai theo từng phase, build/kiểm tra sau mỗi phase.
7. Báo cáo file đã tạo/sửa, chức năng hoàn thành, lỗi còn tồn tại và bước tiếp theo.

**Không được chỉ tạo một bộ ảnh mockup rồi tuyên bố đã triển khai UI.** Mục tiêu cuối cùng là giao diện Android Jetpack Compose thực sự trong repository, trừ khi người dùng chỉ định rõ muốn artifact thiết kế tĩnh.

---

## 15. Thứ tự ưu tiên khi có xung đột

Nếu có điểm không thống nhất, áp dụng thứ tự:

1. Yêu cầu trực tiếp mới nhất của người dùng.
2. Quy tắc nghiệp vụ và giới hạn trong `AI_Heathy.pdf` (SRS).
3. Cấu trúc/kiến trúc thực tế của repository.
4. Design direction Vibrant và UI/UX recommendation trong tài liệu này.
5. Suy luận của agent.

Nếu SRS không quy định một chi tiết, agent phải:
- Chọn giải pháp UI đơn giản, nhất quán và ít rủi ro nhất; hoặc
- Đánh dấu đó là giả định và hỏi người dùng nếu ảnh hưởng đến nghiệp vụ/dữ liệu.

Không tự biến giả định thành yêu cầu chính thức.

---

## 16. Tham chiếu SRS

Các mục trong `AI_Heathy.pdf` cần ưu tiên đọc khi triển khai:

- **1.2–1.3:** Product Scope, mục tiêu và phân hệ.
- **2.1–2.4:** Operating Environment, User Classes, Assumptions, Constraints.
- **3.1–3.8:** Functional Requirements FR-001 đến FR-041.
- **4.1:** Danh sách màn hình và chức năng.
- **5:** Non-functional Requirements.
- **6:** Business Rules, đặc biệt các quy tắc AI, năng lượng động và xác nhận dữ liệu.
- **6.5:** Calculation Specification.
- **7:** Data Requirements và quan hệ dữ liệu.
- **8:** MVP Scope.

**Tên file nguồn:** `AI_Heathy.pdf`  
**Tên sản phẩm hiển thị trong UI:** AI Healthy  
**Phong cách:** Vibrant  
**Phạm vi:** All screens / toàn bộ ứng dụng
