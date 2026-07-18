# Hướng Dẫn Nộp Source HealthCare Mini

## 1. File cần giữ khi nộp source

- Toàn bộ thư mục `app/src/`.
- Các file Gradle của project:
  - `settings.gradle.kts`
  - `build.gradle.kts`
  - `app/build.gradle.kts`
  - `gradle.properties`
  - `gradle/libs.versions.toml`
  - `gradle/wrapper/gradle-wrapper.jar`
  - `gradle/wrapper/gradle-wrapper.properties`
  - `gradlew`
  - `gradlew.bat`
- File cấu hình mẫu `local.properties.example`.
- File `.gitignore`.
- Thư mục `docs/` nếu cần nộp kèm ghi chú kỹ thuật.

## 2. Thư mục và file cần loại bỏ khỏi file ZIP

- `local.properties`
- `.idea/`
- `.gradle/`
- `build/`
- `app/build/`
- File APK hoặc AAB đã build, ví dụ `*.apk`, `*.aab`
- `secrets.properties`
- `.env`
- Các file tạm của hệ điều hành như `.DS_Store`, `Thumbs.db`

## 3. Cách thêm Gemini API key trên máy mới

1. Tạo file `local.properties` ở thư mục gốc project.
2. Sao chép nội dung từ `local.properties.example`.
3. Sửa `sdk.dir` theo đường dẫn Android SDK trên máy mới.
4. Sửa `GEMINI_API_KEY` bằng API key lấy từ Google AI Studio.
5. Build lại project bằng Android Studio hoặc lệnh:

```powershell
.\gradlew.bat assembleDebug
```

Không commit file `local.properties` lên Git vì file này chứa thông tin riêng của máy và API key.

## 4. Lưu ý về BuildConfig và API key

Project đọc `GEMINI_API_KEY` từ `local.properties` trong `app/build.gradle.kts`, sau đó đưa vào `BuildConfig.GEMINI_API_KEY` để `AIService` gọi Gemini API.

Cách này giúp source nộp đi không chứa API key thật, nhưng `BuildConfig` không bảo vệ hoàn toàn API key trong file APK. Khi build APK, key có thể bị trích xuất bằng công cụ phân tích APK. Nếu ứng dụng đưa lên môi trường thật, nên dùng backend riêng để gọi API thay vì gọi trực tiếp từ app.

## 5. Kiểm tra nhanh trước khi nén ZIP

Chạy các lệnh sau để kiểm tra file nhạy cảm không nằm trong Git:

```powershell
git ls-files -- local.properties
git ls-files | Select-String -Pattern "build/|app/build/|.idea/|.gradle/|.apk|.aab|secrets.properties|.env"
```

Nếu lệnh đầu tiên không in ra gì và lệnh thứ hai không tìm thấy file cần loại bỏ, source đã gọn hơn để nộp.
