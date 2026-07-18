# Bao Cao Ky Thuat Cuoi Cung - HealthCare Mini

## 1. Ket qua kiem tra source

- Nhanh Git hien tai: `Mil1`.
- `local.properties` khong duoc Git theo doi.
- `.gitignore` da ignore: `local.properties`, `.idea/`, `.gradle/`, `build/`, `app/build/`, `*.apk`, `*.aab`, `secrets.properties`, `.env`.
- Kiem tra file dang duoc Git theo doi: khong thay mau khoa Gemini that.
- Kiem tra source va tai lieu moi: `local.properties.example` chi co placeholder `sdk.dir=YOUR_ANDROID_SDK_PATH` va `GEMINI_API_KEY=YOUR_GEMINI_API_KEY`.
- Kiem tra lich su Git theo mau khoa Gemini: khong thay commit nao khop mau.
- Khong con `Constants.DEFAULT_FALLBACK_CALORIES`.
- Khong con logic `Math.max(logWater, recordWater)`.
- Da xoa cac method DAO khong con duoc goi sau khi dong bo luong nuoc va lam sach source:
  - `WaterLogDao.getTotalByDate()`
  - `WaterLogDao.getWaterLogsByUserIdAndDate()`
  - `HealthRecordDao.getTodayHealthRecord()`
  - `HealthRecordDao.getRecordsByUserId()`
  - `ReminderDao.getRemindersByUserId()`

## 2. Nhung loi da sua

### Bao mat cau hinh

- Loi cu: project co nguy co dua `local.properties`, APK, thu muc build hoac cau hinh IDE vao source nop bai.
- Da sua:
  - `.gitignore` chan file cau hinh rieng, output build, APK/AAB va file secret.
  - `local.properties.example` chi chua placeholder.
  - `app/build.gradle.kts` van doc `GEMINI_API_KEY` tu `local.properties` va dua vao `BuildConfig.GEMINI_API_KEY`.
  - `AIService` xu ly truong hop key rong bang thong bao loi de hieu, khong crash.

### Moi user chi co mot HealthRecord trong mot ngay

- Loi cu: `HealthRecord` co the trung `user_id` va `date`, lam Home, AI va Statistics doc du lieu khong nhat quan.
- Da sua:
  - `Constants.DATABASE_VERSION = 3`.
  - `DatabaseHelper.onCreate()` tao unique index `idx_health_record_user_date` tren `HealthRecord(user_id, date)`.
  - `DatabaseHelper.onUpgrade()` voi `oldVersion < 3` goi `removeDuplicateHealthRecords()` de giu ban ghi co `MAX(id)`, sau do goi `createHealthRecordUserDateIndex()`.
  - `HealthRecordDao.getRecordByDateExcludingId()` kiem tra trung ngay khi them hoac sua.
  - `AddHealthRecordActivity.saveRecord()` chan trung ngay truoc khi insert/update va hien dialog "Ngay nay da co ban ghi suc khoe.".

### Dong bo luong nuoc

- Loi cu: tong nuoc co the bi lech vi Home/AI/WaterTracker co luc doc WaterLog, co luc doc HealthRecord va dung `Math.max`.
- Da sua:
  - `HealthRecord.water_ml` la tong nuoc chinh thuc cua ngay.
  - `WaterTrackerActivity.addWater()` chi cong nuoc khi hom nay da co `HealthRecord`.
  - `WaterTrackerActivity.refresh()` doc truc tiep `HealthRecord.water_ml`.
  - `HomeActivity.refreshDashboard()` doc nuoc tu `todayRecord.getWaterMl()`.
  - `AIInsightActivity.getWaterForDate()` tra ve `record.getWaterMl()`.
  - `StatisticsActivity` giu nguyen vi da dung `HealthRecord.water_ml`.
  - `WaterLogDao.insert()` chi ghi lich su sau khi cap nhat `HealthRecord` thanh cong.

### Vong doi Reminder

- Loi cu:
  - Logout huy alarm nhung login lai khong lap lich lai.
  - Reboot thiet bi co the lam mat alarm.
  - Reminder `one_time` chay xong nhung van active.
  - `getNextActive()` sap xep theo chuoi gio, chua tinh lan kich hoat gan nhat so voi hien tai.
- Da sua:
  - `ReminderDao.getAllActive()` lay tat ca reminder active cua dung user.
  - `ReminderDao.setActive()` chi update khi `id` va `user_id` cung khop.
  - `ReminderDao.getNextActive()` tinh bang `DateUtils.nextTriggerMillis()`.
  - `ReminderScheduler.rescheduleAll()` lap lich lai tat ca reminder active cua user dang dang nhap.
  - `ReminderScheduler.buildPendingIntent()` truyen `reminder_id`, `user_id`, `repeat_type`, `title`, `type`.
  - `ReminderReceiver.markOneTimeReminderInactive()` chuyen one-time reminder sang inactive sau khi nhan broadcast.
  - `LoginActivity.login()` reschedule sau `sessionManager.saveLoginSession(user)`.
  - `SplashActivity` chi reschedule sau khi session hop le va `UserDao.getUserById(userId)` con ton tai.
  - `BootReceiver.onReceive()` reschedule sau reboot neu session con dang dang nhap.
  - `HomeActivity.logout()` va `ProfileActivity.logout()` huy alarm truoc khi clear session.

### Do tin cay AI va quyen rieng tu

- Loi cu: khi uoc tinh calo loi co the tu dien 400 kcal, gay sai du lieu nguoi dung.
- Da sua:
  - `AddHealthRecordActivity.estimateCalories()` giu nguyen gia tri calo dang nhap khi API loi.
  - `AddHealthRecordActivity.isValidAiCalories()` chi chap nhan calo tu 1 den 10000.
  - `showInvalidAiCalories()` va `showCalorieEstimateError()` thong bao loi, khong luu ket qua AI khong hop le.
  - `PreferenceManager.hasAcceptedAiDataSharing()` va `setAiDataSharingAccepted()` luu trang thai dong y.
  - `AIConsentHelper.runWithConsent()` hien dialog truoc khi goi AI lan dau.
  - `AddHealthRecordActivity` goi consent truoc `estimateCalories()`.
  - `AIInsightActivity` goi consent truoc `runAiInsight()`.
  - `AIInsightActivity.generateFallbackInsight()` ghi ro day la logic local, khong phai ket qua Gemini.

### Unit test

- Da xoa test mac dinh `ExampleUnitTest.addition_isCorrect`.
- Da them:
  - `BmiUtilsTest`: kiem tra tinh BMI va phan loai BMI.
  - `DateUtilsTest`: kiem tra ngay hop le, ngay sai, chuoi rong, `null`, ngay nhuan.
  - `PasswordUtilsTest`: kiem tra hash va verify password theo co che hien tai.

### Trai nghiem su dung

- `AddHealthRecordActivity.showDatePicker()` them DatePicker cho truong ngay, van ghi ve dinh dang `yyyy-MM-dd`.
- `AddHealthRecordActivity.validateRecordInput()` van giu `DateUtils.isValidDate()`.
- `WaterTrackerActivity.showNoTodayRecordState()` hien trang thai de hieu khi hom nay chua co record.
- Cac chuoi moi duoc dua vao `strings.xml`.
- `README.md` huong dan gioi thieu project, cong nghe, cau hinh Gemini, build, demo va han che.

## 3. File va method lien quan

### Cau hinh va tai lieu

- `.gitignore`: ignore file local, thu muc build, IDE, APK/AAB va secret.
- `local.properties.example`: file mau cho may moi, chi co placeholder.
- `docs/SOURCE_SUBMISSION_GUIDE.md`: huong dan nop source va them Gemini key.
- `README.md`: huong dan ngan de build va demo.
- `docs/CHANGELOG_STUDENT.md`: ghi lai cac giai doan da sua.

### Database va DAO

- `Constants.DATABASE_VERSION`: tang len 3.
- `DatabaseHelper.onCreate()`: tao bang va unique index HealthRecord.
- `DatabaseHelper.onUpgrade()`: migration version 3 khong drop database.
- `DatabaseHelper.removeDuplicateHealthRecords()`: xoa HealthRecord trung, giu id lon nhat.
- `DatabaseHelper.createHealthRecordUserDateIndex()`: tao unique index `idx_health_record_user_date`.
- `HealthRecordDao.insert()`: tra `-1` neu insert loi.
- `HealthRecordDao.update()`: tra `false` neu update loi.
- `HealthRecordDao.getRecordByDateExcludingId()`: tim record trung ngay nhung bo qua record dang sua.
- `HealthRecordDao.updateWaterForDate()`: cap nhat `water_ml` cua record theo user va ngay.
- `WaterLogDao.insert()`: ghi lich su bam nut cong nuoc, tra `-1` neu loi.
- `ReminderDao.getAllActive()`: lay reminder active cua user.
- `ReminderDao.setActive()`: bat/tat reminder theo `user_id` va `id`.
- `ReminderDao.getNextActive()`: chon reminder gan nhat bang `DateUtils.nextTriggerMillis()`.

### Activity, Service, Receiver, Utility

- `AddHealthRecordActivity.setupListeners()`: gan DatePicker va AI consent cho nut uoc tinh calo.
- `AddHealthRecordActivity.saveRecord()`: validate, check trung ngay, insert/update theo ket qua DAO.
- `AddHealthRecordActivity.showDuplicateRecordDialog()`: cho phep mo record da co.
- `AddHealthRecordActivity.openExistingRecord()`: chuyen Activity sang che do sua record da ton tai.
- `AddHealthRecordActivity.estimateCalories()`: goi Gemini de uoc tinh calo nhung khong dien fallback gia.
- `AddHealthRecordActivity.isValidAiCalories()`: chan ket qua AI ngoai khoang 1-10000.
- `WaterTrackerActivity.addWater()`: cap nhat `HealthRecord.water_ml` truoc, ghi `WaterLog` sau.
- `WaterTrackerActivity.refresh()`: doc tong nuoc tu `HealthRecord.water_ml`.
- `WaterTrackerActivity.showMissingTodayRecordDialog()`: huong dan tao record hom nay.
- `WaterTrackerActivity.showNoTodayRecordState()`: hien trang thai chua co record.
- `HomeActivity.refreshDashboard()`: doc nuoc, calo, ngu, reminder va AI insight theo user hien tai.
- `AIInsightActivity.runAiInsight()`: tao input AI sau khi consent, khong gui email, ten hoac user id.
- `AIInsightActivity.getWaterForDate()`: tra ve `record.getWaterMl()`.
- `AIInsightActivity.generateFallbackInsight()`: tao goi y local va ghi ro khong phai Gemini.
- `ReminderScheduler.scheduleReminder()`: lap alarm daily hoac one-time.
- `ReminderScheduler.rescheduleAll()`: lap lich lai reminder active cua user.
- `ReminderScheduler.buildPendingIntent()`: dua du extra can thiet vao broadcast.
- `ReminderReceiver.onReceive()`: hien notification va xu ly one-time.
- `ReminderReceiver.markOneTimeReminderInactive()`: tat one-time reminder sau khi chay.
- `BootReceiver.onReceive()`: xu ly `ACTION_BOOT_COMPLETED` va reschedule reminder cho user dang dang nhap.
- `LoginActivity.login()`: reschedule reminder sau khi luu session.
- `SplashActivity.onCreate()`: kiem tra session va user ton tai truoc khi reschedule.
- `HomeActivity.logout()` va `ProfileActivity.logout()`: huy alarm cua user hien tai khi dang xuat.
- `PreferenceManager.hasAcceptedAiDataSharing()`: doc trang thai dong y AI.
- `PreferenceManager.setAiDataSharingAccepted()`: luu trang thai dong y AI.
- `AIConsentHelper.runWithConsent()`: hien dialog dong y truoc khi chay tac vu AI.

## 4. Luong hoat dong moi

### Cau hinh Gemini

1. May dev tao `local.properties`.
2. `app/build.gradle.kts` doc `GEMINI_API_KEY` tu file nay.
3. Gradle tao `BuildConfig.GEMINI_API_KEY`.
4. `AIService` lay key tu `BuildConfig`; neu rong thi callback loi "Chua cau hinh GEMINI_API_KEY trong local.properties".

### Luu HealthRecord

1. User mo `AddHealthRecordActivity`.
2. `saveRecord()` doc ngay, can nang, nuoc, ngu, calo.
3. `validateRecordInput()` kiem tra dinh dang va gia tri.
4. `HealthRecordDao.getRecordByDateExcludingId()` kiem tra record trung ngay cua cung user.
5. Neu trung, `showDuplicateRecordDialog()` hien nut "Mo ban ghi" va "Huy".
6. Neu chon "Mo ban ghi", `openExistingRecord()` gan `editingRecordId` va `loadRecord()`.
7. Neu khong trung, `saveValidatedRecord()` insert hoac update va chi bao thanh cong khi DAO tra ket qua thanh cong.

### Theo doi nuoc

1. User bam `+100ml`, `+250ml` hoac `+500ml` trong `WaterTrackerActivity`.
2. `addWater()` lay HealthRecord hom nay bang `HealthRecordDao.getLatestByDate()`.
3. Neu chua co record, `showMissingTodayRecordDialog()` huong dan tao record, khong insert `WaterLog`.
4. Neu co record, app tinh `newTotal = todayRecord.getWaterMl() + amountMl`.
5. `HealthRecordDao.updateWaterForDate()` cap nhat tong nuoc chinh thuc.
6. Chi khi cap nhat thanh cong, `WaterLogDao.insert()` moi ghi lich su bam nut.
7. `HomeActivity`, `AIInsightActivity` va `StatisticsActivity` cung doc tong nuoc tu `HealthRecord.water_ml`.

### Reminder

1. `ReminderActivity` tao/sua reminder nhu luong hien co.
2. `ReminderScheduler.scheduleReminder()` dat AlarmManager.
3. Khi login thanh cong, `LoginActivity.login()` goi `rescheduleAll()`.
4. Khi mo app qua Splash, `SplashActivity` kiem tra session hop le va user ton tai roi goi `rescheduleAll()`.
5. Sau reboot, `BootReceiver.onReceive()` chi xu ly `ACTION_BOOT_COMPLETED` va reschedule reminder active cua user dang dang nhap.
6. Khi alarm chay, `ReminderReceiver.onReceive()` hien notification.
7. Neu `repeat_type` la `one_time`, `markOneTimeReminderInactive()` goi `ReminderDao.setActive(userId, reminderId, false)`.
8. Khi logout trong Home hoac Profile, app huy alarm cua user hien tai roi moi clear session.

### AI va consent

1. User bam uoc tinh calo hoac phan tich AI.
2. `AIConsentHelper.runWithConsent()` kiem tra `PreferenceManager.hasAcceptedAiDataSharing()`.
3. Neu chua dong y, dialog hien noi dung canh bao du lieu gui den Gemini.
4. Bam "Huy" thi khong goi API.
5. Bam "Dong y va tiep tuc" thi luu flag bang `setAiDataSharingAccepted(true)` va chay action AI.
6. Lan sau khong hien dialog lai.
7. `AddHealthRecordActivity.estimateCalories()` chi cap nhat calo neu AI tra ve 1-10000.
8. `AIInsightActivity.runAiInsight()` gui du lieu suc khoe trong ngay, khong gui email, ten hoac user id.

## 5. Ket qua test va build

- Lenh: `.\gradlew.bat clean`
  - Ket qua: `BUILD SUCCESSFUL`.
- Lenh: `.\gradlew.bat testDebugUnitTest`
  - Ket qua: `BUILD SUCCESSFUL`.
  - Tong test: 16.
  - Pass: 16.
  - Failures: 0.
  - Errors: 0.
  - Skipped: 0.
- Lenh: `.\gradlew.bat assembleDebug`
  - Ket qua: `BUILD SUCCESSFUL`.

## 6. Huong dan demo

### Demo cau hinh source sach

1. Mo `.gitignore` va chi ra cac dong ignore file local, IDE, build va APK/AAB.
2. Mo `local.properties.example` de thay chi co placeholder.
3. Mo `app/build.gradle.kts` de thay key duoc doc tu `local.properties`.
4. Nhac lai: `local.properties` khong dua vao file ZIP nop source.

### Demo HealthRecord khong trung ngay

1. Dang nhap user A.
2. Them HealthRecord cho ngay hom nay, luu thanh cong.
3. Them lai ngay do, app hien dialog "Ngay nay da co ban ghi suc khoe.".
4. Bam "Mo ban ghi", Activity load record cu va chuyen sang che do sua.
5. Sua noi dung va luu, app update record cu thay vi tao dong moi.
6. Dang nhap user B va tao record cung ngay, van thanh cong vi unique index gom ca `user_id`.

### Demo nuoc uong

1. Voi user chua co record hom nay, mo `WaterTrackerActivity` va bam `+250ml`.
2. App hien thong bao can tao record hom nay, khong ghi WaterLog.
3. Tao record hom nay voi `water_ml = 500`.
4. Quay lai WaterTracker va bam `+250ml`.
5. Tong nuoc thanh 750ml; Home, AIInsight va Statistics cung doc 750ml tu HealthRecord.
6. Sua thu cong record thanh 900ml; Home va AIInsight hien 900ml.

### Demo Reminder

1. Tao daily reminder sau thoi diem hien tai 2-3 phut.
2. Tao one-time reminder sau thoi diem hien tai 2-3 phut.
3. Cho notification hien.
4. Kiem tra one-time reminder da inactive, daily reminder van active.
5. Logout va xac nhan alarm bi huy.
6. Login lai cung user, `LoginActivity.login()` goi `rescheduleAll()`.
7. Dong mo app de di qua `SplashActivity`, khong loi session.
8. Reboot emulator, BootReceiver reschedule active reminder cua user dang dang nhap.
9. Dang nhap user B va xac nhan reminder user A khong duoc schedule.

### Demo AI

1. Lan dau bam uoc tinh calo hoac phan tich AI, app hien dialog "Su dung du lieu voi AI".
2. Bam "Huy" thi khong goi Gemini.
3. Bam "Dong y va tiep tuc" thi moi goi Gemini.
4. Khi key rong, `AIService` tra loi loi cau hinh, app khong crash.
5. Khi AI uoc tinh calo loi hoac quota, `editCalories` giu nguyen gia tri dang nhap.
6. Khi AI tra calo ngoai khoang 1-10000, `editCalories` khong bi cap nhat.

### Demo unit test

1. Chay `.\gradlew.bat testDebugUnitTest`.
2. Trinh bay 3 nhom test:
  - `BmiUtilsTest` cho tinh BMI va phan loai.
  - `DateUtilsTest` cho ngay hop le, ngay sai va ngay nhuan.
  - `PasswordUtilsTest` cho hash va verify password.

## 7. Han che con lai

- Du lieu luu SQLite local tren may, chua dong bo nhieu thiet bi.
- Gemini API key dua vao `BuildConfig` giup tranh commit key vao source, nhung khong bao mat tuyet doi trong APK.
- Ung dung khong chan duoc viec nguoi dung giai nen APK de xem key.
- Reminder daily dung `AlarmManager.setInexactRepeating()`, nen co the bi Android tri hoan de tiet kiem pin.
- Reboot chi reschedule reminder cua user dang co session tren may.
- `WaterLog` hien chi luu lich su nut cong nuoc, chua co man hinh rieng de xem chi tiet log.
- AIInsight co fallback local khi Gemini loi, day la goi y tham khao va khong phai ket qua Gemini.
- App khong chan doan benh va khong thay the tu van y te.
- Unit test khong goi Gemini that vi phu thuoc mang va quota.
- Migration version 3 giu ban ghi moi nhat theo `MAX(id)`, khong tron noi dung cua cac ban ghi trung cu.

## 8. Cau hoi giang vien co the hoi va cau tra loi

1. Hoi: Vi sao khong commit `local.properties`?
   Tra loi: File nay chua `sdk.dir` cua may rieng va Gemini API key, nen chi giu local va ignore bang `.gitignore`.

2. Hoi: `BuildConfig.GEMINI_API_KEY` co bao mat key tuyet doi khong?
   Tra loi: Khong. No chi giup khong hard-code key trong source; key van co the bi trich xuat tu APK.

3. Hoi: Vi sao tang database version len 3?
   Tra loi: De kich hoat migration tao unique index cho `HealthRecord(user_id, date)` ma khong drop database cu.

4. Hoi: Neu database version 2 da co du lieu trung ngay thi sao?
   Tra loi: `DatabaseHelper.removeDuplicateHealthRecords()` xoa cac dong trung va giu dong co `MAX(id)`, tuc dong moi nhat.

5. Hoi: Vi sao can unique index trong SQLite khi Activity da check trung?
   Tra loi: Activity giup hien thong bao than thien, con unique index la lop bao ve cuoi o database.

6. Hoi: User A va user B co tao record cung ngay duoc khong?
   Tra loi: Duoc, vi unique index gom ca `user_id` va `date`, nen chi chan trung trong cung mot user.

7. Hoi: `getRecordByDateExcludingId()` dung de lam gi?
   Tra loi: No tim record cung ngay cua user, nhung bo qua record dang sua de khong tu nhan chinh no la trung.

8. Hoi: Vi sao tong nuoc chinh thuc nam o `HealthRecord.water_ml`?
   Tra loi: De Home, AI va Statistics cung doc mot nguon du lieu, tranh lech so voi WaterLog.

9. Hoi: WaterLog con dung lam gi?
   Tra loi: `WaterLogDao.insert()` luu lich su moi lan bam `+100ml`, `+250ml` hoac `+500ml`; no khong con la nguon tinh tong.

10. Hoi: Vi sao WaterTracker khong tu tao HealthRecord rong?
    Tra loi: HealthRecord can can nang, giac ngu, calo va cac thong tin suc khoe trong ngay; tao rong de gay du lieu thieu va kho giai thich.

11. Hoi: Reminder duoc lap lich lai khi nao?
    Tra loi: Sau login trong `LoginActivity.login()`, khi session hop le trong `SplashActivity`, va sau reboot trong `BootReceiver.onReceive()`.

12. Hoi: One-time reminder tu inactive bang cach nao?
    Tra loi: `ReminderScheduler.buildPendingIntent()` gui `repeat_type`, `reminder_id`, `user_id`; `ReminderReceiver.markOneTimeReminderInactive()` nhan extra va goi `ReminderDao.setActive(false)`.

13. Hoi: Vi sao khong dung WorkManager?
    Tra loi: Yeu cau mon hoc dang dung Activity, DAO va AlarmManager don gian; `AlarmManager` phu hop reminder theo gio va de giai thich hon.

14. Hoi: Consent AI nam o dau?
    Tra loi: `AIConsentHelper.runWithConsent()` kiem tra flag trong `PreferenceManager`; chi khi bam "Dong y va tiep tuc" moi chay `estimateCalories()` hoac `runAiInsight()`.

15. Hoi: Vi sao khong test Gemini API that?
    Tra loi: Goi Gemini phu thuoc mang, quota va key rieng; unit test chi kiem tra logic on dinh nhu BMI, DateUtils va PasswordUtils.
