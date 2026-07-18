# CHANGELOG_STUDENT

## Giai đoạn 1: Bảo mật cấu hình và chuẩn bị source sạch để nộp

### 1. Vấn đề cũ

- Project cần file `local.properties` để build trên máy lập trình, trong đó có `sdk.dir` và có thể có `GEMINI_API_KEY`.
- Nếu nộp source không cẩn thận, file cấu hình riêng của máy hoặc API key có thể bị đưa vào file ZIP.
- Chưa có file mẫu và hướng dẫn riêng cho việc cấu hình lại project trên máy mới.

### 2. Nội dung đã sửa

- Thêm file `local.properties.example` chỉ chứa giá trị mẫu.
- Thêm file `docs/SOURCE_SUBMISSION_GUIDE.md` để hướng dẫn nộp source sạch.
- Ghi chú rõ các thư mục build, file APK/AAB, file IDE và file secret cần loại bỏ khi nén ZIP.
- Giữ nguyên cơ chế đọc `GEMINI_API_KEY` từ `local.properties` trong `app/build.gradle.kts`.

### 3. File và method liên quan

- `local.properties.example`: file cấu hình mẫu cho máy mới.
- `docs/SOURCE_SUBMISSION_GUIDE.md`: hướng dẫn nộp source và cấu hình API key.
- `app/build.gradle.kts`: có sẵn logic đọc `GEMINI_API_KEY` từ `local.properties`, không thay đổi.
- `AIService.callGemini(...)`: có sẵn logic lấy API key từ `BuildConfig.GEMINI_API_KEY`, không thay đổi.
- Không thêm hoặc sửa method Java trong giai đoạn này.

### 4. Luồng hoạt động mới

1. Lập trình viên giữ API key thật trong `local.properties` trên máy cá nhân.
2. Khi nộp source, không nộp `local.properties`.
3. Người nhận source tạo lại `local.properties` dựa trên `local.properties.example`.
4. Gradle đọc `GEMINI_API_KEY` từ `local.properties` và tạo `BuildConfig.GEMINI_API_KEY`.
5. `AIService` tiếp tục dùng `BuildConfig.GEMINI_API_KEY` để gọi Gemini như trước.

### 5. Cách demo

1. Mở project trong Android Studio.
2. Kiểm tra file `local.properties` trên máy có `sdk.dir` và `GEMINI_API_KEY`.
3. Chạy app.
4. Mở màn hình AI và thử tính năng gọi Gemini.
5. Giải thích rằng file nộp source chỉ có `local.properties.example`, không có API key thật.

### 6. Câu hỏi giảng viên có thể hỏi

- Vì sao không commit `local.properties`?
- `local.properties.example` dùng để làm gì?
- `BuildConfig.GEMINI_API_KEY` có bảo vệ API key hoàn toàn không?
- Khi chuyển source sang máy mới thì làm sao build được?

### 7. Câu trả lời ngắn gọn

- Không commit `local.properties` vì file này chứa cấu hình riêng của máy và có thể chứa API key.
- `local.properties.example` là file mẫu để người khác biết cần thêm những biến nào.
- `BuildConfig` không bảo vệ hoàn toàn API key trong APK, chỉ giúp source code không chứa key thật.
- Trên máy mới, tạo `local.properties` theo file mẫu, điền `sdk.dir` và `GEMINI_API_KEY`, sau đó build lại project.

## Giai đoạn 2: Mỗi người dùng chỉ có một HealthRecord trong một ngày

### 1. Vấn đề cũ

- Bảng `HealthRecord` chưa có ràng buộc chống trùng theo `user_id` và `date`.
- Khi thêm bản ghi mới, màn hình thêm bản ghi luôn gọi insert.
- Một người dùng có thể có nhiều bản ghi sức khỏe trong cùng một ngày.
- Home, AI và Statistics có thể lấy bản ghi mới nhất nên dữ liệu dễ không nhất quán.

### 2. Nội dung đã sửa

- Tăng version database từ 2 lên 3.
- Thêm unique index `idx_health_record_user_date` cho hai cột `user_id` và `date`.
- Khi nâng cấp database lên version 3, tự xóa bản ghi trùng và giữ bản ghi có `id` lớn nhất.
- Trước khi lưu bản ghi, kiểm tra ngày đó đã có bản ghi khác của cùng người dùng chưa.
- Nếu bị trùng, app hiển thị hộp thoại và cho người dùng mở bản ghi đã có thay vì tạo dòng mới.
- Kiểm tra kết quả insert/update trước khi báo lưu thành công.

### 3. File và method liên quan

- `Constants.DATABASE_VERSION`: đổi từ 2 lên 3.
- `DatabaseHelper.onCreate(...)`: tạo unique index khi cài mới app.
- `DatabaseHelper.onUpgrade(...)`: xử lý nâng cấp từ version cũ lên version 3.
- `DatabaseHelper.removeDuplicateHealthRecords(...)`: xóa bản ghi trùng, giữ bản ghi mới nhất.
- `DatabaseHelper.createHealthRecordUserDateIndex(...)`: tạo unique index cho `HealthRecord`.
- `HealthRecordDao.getRecordByDateExcludingId(...)`: tìm bản ghi trùng ngày nhưng bỏ qua bản ghi đang sửa.
- `HealthRecordDao.insert(...)`: trả về `-1` nếu lưu thất bại.
- `HealthRecordDao.update(...)`: trả về `false` nếu cập nhật thất bại.
- `AddHealthRecordActivity.saveRecord(...)`: kiểm tra trùng ngày và kết quả lưu.
- `AddHealthRecordActivity.validateRecordInput(...)`: kiểm tra dữ liệu nhập.
- `AddHealthRecordActivity.getRecordForSaving(...)`: lấy bản ghi đang sửa hoặc tạo bản ghi mới.
- `AddHealthRecordActivity.fillRecord(...)`: đưa dữ liệu từ form vào model.
- `AddHealthRecordActivity.saveValidatedRecord(...)`: insert/update và chỉ báo thành công khi DAO lưu được.
- `AddHealthRecordActivity.showDuplicateRecordDialog(...)`: hiển thị cảnh báo khi ngày đã có bản ghi.
- `AddHealthRecordActivity.openExistingRecord(...)`: mở bản ghi đã có trong cùng màn hình.

### 4. Luồng hoạt động mới

1. Người dùng nhập dữ liệu sức khỏe và bấm lưu.
2. App kiểm tra định dạng ngày, cân nặng, nước, giờ ngủ và calo.
3. App tìm bản ghi khác có cùng `user_id` và `date`.
4. Nếu không trùng, app insert hoặc update như bình thường.
5. Nếu trùng, app không ghi đè âm thầm mà hiện hộp thoại.
6. Nếu chọn `Mở bản ghi`, app tải bản ghi đã có lên form và chuyển sang chế độ chỉnh sửa.
7. Nếu chọn `Hủy`, app giữ nguyên form hiện tại.

### 5. Cách demo

1. Đăng nhập bằng User A.
2. Thêm bản ghi cho ngày hôm nay, kết quả lưu thành công.
3. Thêm tiếp bản ghi cho cùng ngày, app báo `Ngày này đã có bản ghi sức khỏe.` và không tạo dòng mới.
4. Chọn `Mở bản ghi`, sửa dữ liệu rồi lưu, kết quả cập nhật thành công.
5. Tạo thêm một ngày khác, sau đó sửa ngày về ngày đã có, app chặn trùng.
6. Đăng nhập bằng User B và tạo bản ghi cùng ngày với User A, kết quả vẫn thành công.

### 6. Câu hỏi giảng viên có thể hỏi

- Vì sao cần unique index thay vì chỉ kiểm tra trên giao diện?
- Khi database cũ đã có dữ liệu trùng thì xử lý thế nào?
- Vì sao giữ bản ghi có `id` lớn nhất?
- User khác có bị chặn khi tạo bản ghi cùng ngày không?

### 7. Câu trả lời ngắn gọn

- Kiểm tra trên giao diện giúp trải nghiệm tốt hơn, còn unique index bảo vệ dữ liệu ở tầng database.
- Khi nâng cấp lên version 3, app xóa các dòng trùng trước rồi mới tạo unique index.
- `id` lớn nhất thường là bản ghi được tạo sau cùng, nên được xem là bản mới nhất.
- Không. Ràng buộc là theo cặp `user_id` và `date`, nên mỗi user có dữ liệu riêng.

## Giai đoạn 3: Làm rõ và đồng bộ luồng nước uống

### 1. Vấn đề cũ

- App vừa lưu tổng nước trong `HealthRecord.water_ml`, vừa cộng lịch sử trong `WaterLog`.
- Water Tracker, Home và AI dùng `Math.max(logWater, recordWater)` nên có thể che lỗi lệch dữ liệu.
- Nếu chưa có bản ghi sức khỏe hôm nay, người dùng vẫn có thể bấm cộng nước và tạo `WaterLog`.
- Khi sửa thủ công lượng nước trong bản ghi, một số màn hình có thể vẫn hiển thị theo tổng log cũ.

### 2. Nội dung đã sửa

- Quy định `HealthRecord.water_ml` là tổng lượng nước chính thức của một ngày.
- `WaterLog` chỉ lưu lịch sử mỗi lần bấm cộng nước.
- Water Tracker chỉ cho cộng nước khi đã có bản ghi sức khỏe hôm nay.
- Khi bấm cộng nước, app cập nhật `HealthRecord.water_ml` trước, sau đó mới insert `WaterLog`.
- Home và AI đọc nước trực tiếp từ `HealthRecord.water_ml`.
- Giữ nguyên Statistics vì biểu đồ đã dùng `HealthRecord.water_ml`.

### 3. File và method liên quan

- `WaterTrackerActivity.addWater(...)`: kiểm tra bản ghi hôm nay, cập nhật tổng nước rồi mới ghi log.
- `WaterTrackerActivity.refresh(...)`: hiển thị nước từ `HealthRecord.water_ml`, không dùng `Math.max`.
- `WaterTrackerActivity.showMissingTodayRecordDialog(...)`: hướng dẫn người dùng tạo bản ghi hôm nay.
- `WaterTrackerActivity.onResume(...)`: làm mới màn hình khi quay lại từ màn hình thêm bản ghi.
- `HomeActivity.refreshDashboard(...)`: lấy nước hôm nay từ `HealthRecord.water_ml`.
- `AIInsightActivity.getWaterForDate(...)`: trả về `record.getWaterMl()`.
- `WaterLogDao.insert(...)`: trả về `-1` nếu ghi log thất bại.
- `StatisticsActivity.renderWaterChart(...)`: đã dùng `HealthRecord.water_ml`, không thay đổi.

### 4. Luồng hoạt động mới

1. Người dùng mở Water Tracker.
2. App đọc tổng nước hôm nay từ `HealthRecord.water_ml`.
3. Nếu chưa có bản ghi hôm nay và người dùng bấm cộng nước, app không ghi log và yêu cầu tạo bản ghi trước.
4. Nếu đã có bản ghi hôm nay, app cộng lượng nước mới vào `HealthRecord.water_ml`.
5. Chỉ khi cập nhật tổng nước thành công, app mới thêm một dòng `WaterLog` để lưu lịch sử bấm nút.
6. Home, AI và Statistics đều đọc cùng một tổng nước từ `HealthRecord.water_ml`.

### 5. Cách demo

1. Đăng nhập và chưa tạo bản ghi hôm nay.
2. Vào Water Tracker, bấm `+250ml`, app báo cần tạo bản ghi hôm nay trước.
3. Chọn tạo bản ghi, lưu bản ghi hôm nay với nước ban đầu 500ml.
4. Quay lại Water Tracker, bấm `+250ml`, tổng nước thành 750ml.
5. Về Home, kiểm tra nước hôm nay hiển thị 750ml.
6. Mở AI Insight, kiểm tra dữ liệu đầu vào AI là 750ml.
7. Mở Statistics, biểu đồ nước hiển thị theo `HealthRecord.water_ml`.
8. Sửa thủ công bản ghi hôm nay thành 900ml, Home và AI hiển thị 900ml.

### 6. Câu hỏi giảng viên có thể hỏi

- Vì sao chọn `HealthRecord.water_ml` làm nguồn dữ liệu chính?
- `WaterLog` còn dùng để làm gì?
- Vì sao không tự tạo HealthRecord rỗng khi cộng nước?
- Vì sao bỏ `Math.max(logWater, recordWater)`?

### 7. Câu trả lời ngắn gọn

- Vì mỗi ngày chỉ có một `HealthRecord`, nên tổng nước chính thức nên nằm trong bản ghi ngày đó.
- `WaterLog` chỉ lưu lịch sử từng lần bấm cộng nước để có thể xem lại hành vi uống nước.
- Không tự tạo record rỗng vì bản ghi sức khỏe cần đủ dữ liệu cân nặng, ngủ, calo để Home, AI và Statistics nhất quán.
- Bỏ `Math.max` để không che lỗi lệch dữ liệu; các màn hình phải đọc cùng một nguồn chính thức.

## Giai đoạn 4: Sửa vòng đời Reminder với AlarmManager

### 1. Vấn đề cũ

- Khi logout, app hủy alarm của user hiện tại.
- Khi login lại, các reminder đang bật trong database chưa được lập lịch lại.
- Khi khởi động lại điện thoại, alarm có thể bị mất vì `AlarmManager` không tự giữ lịch sau reboot.
- Reminder loại một lần sau khi chạy xong vẫn còn `is_active = 1`.
- Reminder gần nhất trên Home chỉ sắp xếp theo chuỗi giờ, chưa tính thời điểm sắp chạy so với hiện tại.

### 2. Nội dung đã sửa

- Thêm hàm lấy tất cả reminder đang bật theo user.
- Thêm hàm bật/tắt reminder theo đúng `id` và `user_id`.
- Sửa `getNextActive` để chọn reminder có thời điểm chạy gần nhất bằng `DateUtils.nextTriggerMillis(...)`.
- Thêm `ReminderScheduler.rescheduleAll(...)` để lập lịch lại tất cả reminder đang bật.
- Login và Splash lập lịch lại reminder sau khi xác nhận session hợp lệ.
- Thêm `BootReceiver` để lập lịch lại reminder sau khi thiết bị khởi động lại.
- `ReminderReceiver` tự tắt reminder loại một lần sau khi nhận broadcast.

### 3. File và method liên quan

- `ReminderDao.getAllActive(...)`: lấy danh sách reminder đang bật của user.
- `ReminderDao.setActive(...)`: cập nhật trạng thái bật/tắt theo `id` và `user_id`.
- `ReminderDao.getNextActive(...)`: chọn reminder gần nhất bằng Java loop.
- `ReminderDao.nextTriggerMillis(...)`: tính thời điểm chạy và bỏ qua dữ liệu giờ không hợp lệ.
- `ReminderScheduler.rescheduleAll(...)`: lập lịch lại tất cả reminder đang bật.
- `ReminderScheduler.getTriggerAtMillis(...)`: tính thời điểm đặt alarm và bỏ qua giờ nhắc không hợp lệ.
- `ReminderScheduler.buildPendingIntent(...)`: truyền thêm `reminder_id`, `user_id`, `repeat_type`, `title`, `type`.
- `ReminderReceiver.onReceive(...)`: hiển thị notification và xử lý one-time reminder.
- `ReminderReceiver.markOneTimeReminderInactive(...)`: tắt one-time reminder sau khi chạy.
- `BootReceiver.onReceive(...)`: nhận `BOOT_COMPLETED` và lập lịch lại reminder nếu đang đăng nhập.
- `LoginActivity.login(...)`: lập lịch lại reminder sau khi lưu session.
- `SplashActivity.onCreate(...)`: lập lịch lại reminder sau khi xác nhận user còn tồn tại.
- `ProfileActivity.logout(...)`: hủy alarm khi đăng xuất từ màn hình hồ sơ.
- `ProfileActivity.cancelCurrentUserReminders(...)`: hủy alarm của user hiện tại.
- `AndroidManifest.xml`: thêm quyền boot và đăng ký `BootReceiver`.

### 4. Luồng hoạt động mới

1. Người dùng tạo reminder trong màn hình Reminder như trước.
2. Khi reminder đang bật, app dùng `AlarmManager` để lập lịch.
3. Khi logout từ Home hoặc Profile, app hủy alarm của user đang đăng xuất.
4. Khi login lại, app đọc reminder đang bật của đúng user và schedule lại.
5. Khi mở app qua Splash, nếu session hợp lệ và user còn tồn tại, app schedule lại reminder.
6. Khi thiết bị reboot, `BootReceiver` kiểm tra session và schedule lại reminder của user đang đăng nhập.
7. Khi one-time reminder chạy xong, `ReminderReceiver` cập nhật `is_active = 0`.
8. Daily reminder vẫn giữ `is_active = 1` và tiếp tục chạy hằng ngày.

### 5. Cách demo

1. Đăng nhập User A.
2. Tạo một reminder daily sau thời điểm hiện tại 2-3 phút.
3. Tạo một reminder one-time sau thời điểm hiện tại 2-3 phút.
4. Chờ notification xuất hiện.
5. Mở lại danh sách reminder, kiểm tra one-time đã tắt còn daily vẫn bật.
6. Logout, xác nhận không còn nhận alarm của User A.
7. Login lại User A, active reminder được schedule lại.
8. Khởi động lại emulator hoặc thiết bị, mở app hoặc chờ đến giờ nhắc để kiểm tra reminder active được lập lịch lại.
9. Đăng nhập User B, xác nhận reminder của User A không được schedule cho User B.

### 6. Câu hỏi giảng viên có thể hỏi

- Vì sao cần schedule lại reminder sau login?
- Vì sao cần `BootReceiver`?
- Vì sao one-time reminder phải tự chuyển `is_active = false`?
- App có dùng WorkManager không?
- Reminder của user khác có bị schedule nhầm không?

### 7. Câu trả lời ngắn gọn

- Vì logout đã hủy alarm, nên khi login lại phải đọc reminder active trong SQLite và đặt alarm lại.
- Vì sau khi thiết bị reboot, alarm cũ có thể mất, nên cần nhận `BOOT_COMPLETED` để lập lịch lại.
- One-time chỉ chạy một lần, nếu không tắt thì Home vẫn xem nó là reminder đang bật.
- Không. Project giữ cơ chế `AlarmManager` đơn giản, dùng `setInexactRepeating` cho daily và `set` cho one-time.
- Không. Mọi truy vấn reminder đều lọc theo `user_id` của session hiện tại.

## Giai đoạn 5: Cải thiện độ tin cậy và quyền riêng tư của AI

### 1. Vấn đề cũ

- Khi Gemini lỗi trong phần ước tính calo, app tự điền `400 kcal` vào ô calo.
- Kết quả calo AI chưa được chặn theo khoảng hợp lý.
- Người dùng chưa được hỏi đồng ý trước khi gửi mô tả bữa ăn hoặc dữ liệu sức khỏe trong ngày đến Gemini.
- Fallback lời khuyên trong AI Insight có thể chưa đủ rõ rằng đó là logic local, không phải kết quả Gemini.

### 2. Nội dung đã sửa

- Không còn tự điền calo giả khi API thất bại.
- Nếu Gemini lỗi, app giữ nguyên lượng calo người dùng đang nhập và yêu cầu nhập thủ công hoặc thử lại sau.
- Chỉ nhận kết quả calo AI trong khoảng 1 đến 10000.
- Nếu AI trả calo ngoài khoảng này, app không cập nhật ô calo.
- Thêm trạng thái đồng ý gửi dữ liệu AI trong `PreferenceManager`.
- Thêm `AIConsentHelper` để dùng chung dialog đồng ý ở màn hình ước tính calo và phân tích AI.
- AI Insight vẫn có fallback local, nhưng hiển thị rõ đó không phải kết quả Gemini.
- Xóa `Constants.DEFAULT_FALLBACK_CALORIES` vì không còn dùng.

### 3. File và method liên quan

- `PreferenceManager.hasAcceptedAiDataSharing(...)`: kiểm tra người dùng đã đồng ý gửi dữ liệu AI chưa.
- `PreferenceManager.setAiDataSharingAccepted(...)`: lưu trạng thái đồng ý.
- `AIConsentHelper.runWithConsent(...)`: nếu đã đồng ý thì chạy tác vụ AI, nếu chưa thì hiện dialog.
- `AddHealthRecordActivity.setupListeners(...)`: gọi helper đồng ý trước khi ước tính calo.
- `AddHealthRecordActivity.estimateCalories(...)`: không tự điền calo giả và kiểm tra khoảng calo hợp lệ.
- `AddHealthRecordActivity.isValidAiCalories(...)`: kiểm tra calo AI nằm trong 1 đến 10000.
- `AddHealthRecordActivity.showInvalidAiCalories(...)`: báo kết quả AI không hợp lệ.
- `AddHealthRecordActivity.showCalorieEstimateError(...)`: báo lỗi ước tính calo nhưng giữ nguyên ô nhập.
- `AIInsightActivity.onCreate(...)`: gọi helper đồng ý trước khi phân tích AI.
- `AIInsightActivity.generateFallbackInsight(...)`: ghi rõ fallback là logic local, không phải Gemini.
- `Constants.DEFAULT_FALLBACK_CALORIES`: đã xóa.

### 4. Luồng hoạt động mới

1. Người dùng bấm ước tính calo hoặc phân tích AI.
2. Nếu chưa đồng ý gửi dữ liệu AI, app hiển thị dialog giải thích dữ liệu sẽ gửi đến Gemini.
3. Nếu người dùng bấm `Hủy`, app không gọi Gemini.
4. Nếu người dùng bấm `Đồng ý và tiếp tục`, app lưu trạng thái đồng ý và thực hiện tác vụ AI.
5. Những lần sau app không hỏi lại.
6. Khi ước tính calo thành công, app chỉ nhận kết quả từ 1 đến 10000 kcal.
7. Khi API lỗi hoặc kết quả không hợp lệ, app không thay đổi ô calo.
8. Khi AI Insight lỗi, app hiển thị gợi ý local và ghi rõ không phải kết quả Gemini.

### 5. Cách demo

1. Cài mới app hoặc xóa dữ liệu app để reset consent.
2. Vào màn hình thêm bản ghi, nhập mô tả bữa ăn và bấm ước tính calo.
3. Lần đầu app hiện dialog `Sử dụng dữ liệu với AI`.
4. Bấm `Hủy`, xác nhận app không gọi AI và không đổi ô calo.
5. Bấm lại, chọn `Đồng ý và tiếp tục`, app mới gọi AI.
6. Tắt hoặc để trống `GEMINI_API_KEY`, thử ước tính calo, app báo lỗi dễ hiểu và không tự điền 400 kcal.
7. Nếu AI trả calo quá lớn như 15000, app báo kết quả không hợp lệ và không cập nhật ô calo.
8. Vào AI Insight, bấm phân tích; nếu Gemini lỗi, kết quả hiển thị rõ là gợi ý local, không phải Gemini.

### 6. Câu hỏi giảng viên có thể hỏi

- Vì sao không tự điền 400 kcal khi API lỗi?
- Vì sao cần kiểm tra khoảng 1 đến 10000 kcal?
- Vì sao cần hỏi đồng ý trước khi gọi AI?
- Dữ liệu nào được gửi đến Gemini?
- Fallback local có phải kết quả Gemini không?

### 7. Câu trả lời ngắn gọn

- Vì 400 kcal là dữ liệu giả, có thể làm sai thống kê và lời khuyên sức khỏe.
- Khoảng 1 đến 10000 giúp chặn phản hồi AI bất thường trước khi đưa vào dữ liệu người dùng.
- Vì mô tả bữa ăn và dữ liệu sức khỏe trong ngày được gửi ra dịch vụ AI bên ngoài.
- App chỉ gửi mô tả bữa ăn và dữ liệu sức khỏe trong ngày, không gửi email, tên hoặc user ID.
- Không. Fallback local là logic trong app để hiển thị gợi ý tạm thời khi Gemini không khả dụng.

## Giai đoạn 6: Thay test mặc định bằng unit test có ý nghĩa

### 1. Vấn đề cũ

- Project còn test mặc định `addition_isCorrect`, chỉ kiểm tra `2 + 2 = 4`.
- Test này không liên quan đến chức năng của HealthCare Mini.
- Chưa có test cho các hàm tiện ích quan trọng như BMI, ngày tháng và mật khẩu.

### 2. Nội dung đã sửa

- Xóa `ExampleUnitTest`.
- Thêm test cho `BmiUtils`.
- Thêm test cho `DateUtils`.
- Thêm test cho `PasswordUtils`.
- Không thêm Mockito, Robolectric hoặc thư viện test mới.
- Không test Gemini API vì phụ thuộc mạng, quota và API key.

### 3. File và method liên quan

- `BmiUtilsTest.calculateBmi_withValidWeightAndHeight_returnsExpectedValue(...)`: kiểm tra BMI của 70kg và 175cm.
- `BmiUtilsTest.calculateBmi_withInvalidWeight_returnsZero(...)`: cân nặng không hợp lệ trả về 0.
- `BmiUtilsTest.calculateBmi_withInvalidHeight_returnsZero(...)`: chiều cao không hợp lệ trả về 0.
- `BmiUtilsTest.classifyBmi_below18Point5_returnsThin(...)`: BMI dưới 18.5 là `Gầy`.
- `BmiUtilsTest.classifyBmi_from18Point5ToBelow25_returnsNormal(...)`: BMI từ 18.5 đến dưới 25 là `Bình thường`.
- `BmiUtilsTest.classifyBmi_from25ToBelow30_returnsOverweight(...)`: BMI từ 25 đến dưới 30 là `Thừa cân`.
- `BmiUtilsTest.classifyBmi_from30AndAbove_returnsObese(...)`: BMI từ 30 trở lên là `Béo phì`.
- `DateUtilsTest.isValidDate_withRealDate_returnsTrue(...)`: ngày `2026-07-18` hợp lệ.
- `DateUtilsTest.isValidDate_withInvalidCalendarDate_returnsFalse(...)`: ngày `2026-02-30` không hợp lệ.
- `DateUtilsTest.isValidDate_withEmptyText_returnsFalse(...)`: chuỗi rỗng không hợp lệ.
- `DateUtilsTest.isValidDate_withNull_returnsFalse(...)`: `null` không hợp lệ.
- `DateUtilsTest.isValidDate_withLeapDay_returnsTrue(...)`: ngày nhuận `2024-02-29` hợp lệ.
- `PasswordUtilsTest.hashPassword_withSamePassword_returnsSameHash(...)`: cùng mật khẩu tạo cùng hash.
- `PasswordUtilsTest.verifyPassword_withCorrectPassword_returnsTrue(...)`: đúng mật khẩu verify thành công.
- `PasswordUtilsTest.verifyPassword_withWrongPassword_returnsFalse(...)`: sai mật khẩu verify thất bại.
- `PasswordUtilsTest.verifyPassword_withEmptyPasswordHash_returnsFalse(...)`: hash rỗng verify thất bại.

### 4. Luồng hoạt động mới

1. Khi chạy `testDebugUnitTest`, Gradle chạy các test trong thư mục `app/src/test`.
2. Bộ test kiểm tra trực tiếp các utility Java thuần.
3. Nếu logic BMI, kiểm tra ngày hoặc verify mật khẩu bị sửa sai, unit test sẽ báo lỗi.
4. Build debug vẫn chạy như trước, không phụ thuộc vào test Gemini thật.

### 5. Cách demo

1. Mở terminal ở thư mục gốc project.
2. Chạy lệnh:

```powershell
.\gradlew.bat testDebugUnitTest
```

3. Mở file test trong `app/src/test/java/com/example/healthcare_app`.
4. Giải thích rằng mỗi test kiểm tra một hành vi nhỏ, rõ ràng và không phụ thuộc mạng.
5. Chạy tiếp:

```powershell
.\gradlew.bat assembleDebug
```

### 6. Câu hỏi giảng viên có thể hỏi

- Vì sao xóa `addition_isCorrect`?
- Vì sao không test Gemini API thật?
- Vì sao test các utility trước?
- Test này có phụ thuộc thời gian hiện tại không?
- Nếu BMI phân loại sai thì test nào bắt được?

### 7. Câu trả lời ngắn gọn

- Vì `addition_isCorrect` là test mẫu, không liên quan đến app.
- Không test Gemini thật vì cần mạng, API key và quota nên dễ flaky.
- Utility là logic dễ test, ít phụ thuộc Android framework và ảnh hưởng nhiều màn hình.
- Không. Các test ngày tháng dùng ngày cố định.
- Các test `classifyBmi...` sẽ bắt lỗi phân loại BMI.

### Cách trình bày unit test với giảng viên

- Em thay test mẫu bằng test đúng với chức năng của app.
- `BmiUtilsTest` kiểm tra tính BMI và phân loại BMI.
- `DateUtilsTest` kiểm tra ngày hợp lệ, ngày sai và ngày nhuận.
- `PasswordUtilsTest` kiểm tra hash mật khẩu và verify mật khẩu.
- Bộ test không gọi API thật nên chạy ổn định khi không có mạng.
- Khi chạy `testDebugUnitTest`, toàn bộ test pass thì chứng minh các hàm nền tảng vẫn hoạt động đúng sau khi sửa code.

## Giai đoạn 7: Hoàn thiện nhẹ trải nghiệm sử dụng

### 1. Vấn đề cũ

- Một số chuỗi mới thêm ở các giai đoạn trước vẫn nằm trực tiếp trong Java.
- Trường ngày trong màn hình thêm bản ghi chỉ nhập tay, dễ sai định dạng.
- Water Tracker khi chưa có bản ghi hôm nay chỉ hiển thị 0ml, chưa giải thích rõ vì sao chưa cộng nước được.
- Project chưa có README ngắn để người khác biết cách cấu hình và demo.

### 2. Nội dung đã sửa

- Chuyển các chuỗi mới từ các giai đoạn trước vào `strings.xml`.
- Thêm `DatePickerDialog` cho trường ngày trong `AddHealthRecordActivity`.
- Sau khi chọn ngày, app vẫn ghi vào `EditText` theo định dạng `yyyy-MM-dd`.
- Giữ nguyên validation `DateUtils.isValidDate(...)`.
- Water Tracker hiển thị rõ trạng thái chưa có bản ghi hôm nay.
- Thêm `README.md` ngắn mô tả project, công nghệ, cách cấu hình Gemini API key, cách build và cách demo.
- Không đổi màu chủ đạo, không đổi cấu trúc màn hình, không thêm thư viện mới.

### 3. File và method liên quan

- `strings.xml`: thêm các chuỗi mới dùng cho consent AI, lỗi AI, trùng HealthRecord, trạng thái nước uống và fallback local.
- `AddHealthRecordActivity.setupListeners(...)`: mở DatePicker khi bấm vào ô ngày.
- `AddHealthRecordActivity.showDatePicker(...)`: hiển thị DatePicker.
- `AddHealthRecordActivity.getDatePickerCalendar(...)`: lấy ngày hiện tại trong ô nhập hoặc ngày hôm nay nếu ô nhập chưa hợp lệ.
- `WaterTrackerActivity.refresh(...)`: hiển thị trạng thái chưa có bản ghi hôm nay.
- `WaterTrackerActivity.showNoTodayRecordState(...)`: đặt text hướng dẫn khi chưa có bản ghi hôm nay.
- `WaterTrackerActivity.showMissingTodayRecordDialog(...)`: dùng chuỗi trong `strings.xml`.
- `AIConsentHelper.runWithConsent(...)`: dùng chuỗi trong `strings.xml`.
- `AIInsightActivity.generateFallbackInsight(...)`: dùng chuỗi tiêu đề fallback local trong `strings.xml`.
- `README.md`: hướng dẫn nhanh về project.

### 4. Luồng hoạt động mới

1. Người dùng mở màn hình thêm bản ghi.
2. Khi bấm vào ô ngày, app mở DatePicker.
3. Sau khi chọn, ngày được ghi lại theo `yyyy-MM-dd`.
4. Khi lưu, app vẫn kiểm tra ngày bằng `DateUtils.isValidDate(...)`.
5. Người dùng mở Water Tracker khi chưa có record hôm nay.
6. App hiển thị rõ cần tạo bản ghi hôm nay trước khi cộng nước.
7. Nếu bấm nút cộng nước, app vẫn hiện dialog hướng dẫn tạo bản ghi.

### 5. Cách demo

1. Mở màn hình thêm bản ghi sức khỏe.
2. Bấm vào ô ngày, chọn một ngày bằng DatePicker.
3. Kiểm tra ô ngày hiển thị dạng `yyyy-MM-dd`.
4. Vào Water Tracker khi chưa tạo bản ghi hôm nay.
5. Kiểm tra màn hình hiển thị `Chưa có bản ghi hôm nay`.
6. Bấm `+250ml`, app hiển thị hướng dẫn tạo bản ghi hôm nay.
7. Mở `README.md` và trình bày cách cấu hình, build, demo.

### 6. Câu hỏi giảng viên có thể hỏi

- Vì sao không chuyển toàn bộ text sang `strings.xml`?
- Vì sao vẫn giữ validation ngày khi đã có DatePicker?
- Vì sao Water Tracker không tự tạo bản ghi hôm nay?
- README dùng để làm gì?

### 7. Câu trả lời ngắn gọn

- Em chỉ chuyển các chuỗi mới để giảm rủi ro thay đổi nhiều UI cũ.
- DatePicker giúp chọn ngày dễ hơn, còn validation vẫn cần để bảo vệ dữ liệu nếu người dùng nhập tay.
- Không tự tạo bản ghi rỗng vì HealthRecord cần đủ cân nặng, ngủ, calo để dữ liệu thống nhất.
- README giúp người nhận source biết chức năng, công nghệ, cách cấu hình Gemini key và cách build.
