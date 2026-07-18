# HealthCare Mini

HealthCare Mini là đồ án Android môn Mobile Programming, hỗ trợ theo dõi sức khỏe cá nhân cơ bản trên thiết bị.

## Chức năng chính

- Đăng ký, đăng nhập và lưu phiên bằng `SharedPreferences`.
- Quản lý hồ sơ cá nhân.
- Thêm, sửa, xóa bản ghi sức khỏe theo ngày.
- Theo dõi cân nặng, BMI, nước uống, giấc ngủ, bữa ăn và calo.
- Ước tính calo và tạo lời khuyên tham khảo bằng Gemini.
- Nhắc nhở sức khỏe bằng `AlarmManager`, `BroadcastReceiver` và Notification.
- Xem lịch sử và biểu đồ thống kê.

## Công nghệ

- Java 11.
- Android Activity truyền thống.
- SQLite với `SQLiteOpenHelper`.
- OkHttp để gọi Gemini API.
- MPAndroidChart để vẽ biểu đồ.
- Gradle Kotlin DSL.

## Cấu hình Gemini API key

Tạo file `local.properties` ở thư mục gốc project dựa trên `local.properties.example`:

```properties
sdk.dir=YOUR_ANDROID_SDK_PATH
GEMINI_API_KEY=YOUR_GEMINI_API_KEY
```

Không commit `local.properties` vì file này chứa cấu hình riêng của máy và API key.

## Cách build

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

Nếu terminal chưa có Java, có thể cấu hình `JAVA_HOME` trỏ tới JDK hoặc JBR của Android Studio.

## Lưu ý khi nộp source

Không đưa `local.properties`, `build/`, `app/build/`, `.gradle/`, `.idea/`, file APK hoặc file AAB vào file ZIP source.

## Cách demo

1. Đăng ký tài khoản mới hoặc đăng nhập tài khoản có sẵn.
2. Tạo hồ sơ cá nhân.
3. Thêm bản ghi sức khỏe hôm nay.
4. Thử cộng nước, xem Home cập nhật tổng nước.
5. Thử ước tính calo hoặc phân tích AI sau khi đồng ý gửi dữ liệu.
6. Tạo reminder sau thời điểm hiện tại 2-3 phút để kiểm tra Notification.
7. Mở History và Statistics để xem dữ liệu đã lưu.

## Hạn chế

- Dữ liệu lưu local trên thiết bị bằng SQLite, chưa đồng bộ cloud.
- Ứng dụng chỉ hỗ trợ theo dõi và tham khảo, không chẩn đoán bệnh và không thay thế tư vấn y tế.
- API key đưa vào `BuildConfig` giúp source không chứa key thật, nhưng key trong APK không thể bảo mật tuyệt đối.
- Gemini có thể lỗi do mạng, quota hoặc API key; app vẫn cho phép nhập dữ liệu thủ công.
