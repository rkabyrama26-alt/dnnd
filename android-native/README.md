# نجم الشاشات — تطبيق Android Native (Kotlin + Media3 ExoPlayer)

تطبيق أندرويد أصلي بالكامل (بدون WebView) مبني بلغة Kotlin وتخطيطات XML ومكتبة **AndroidX Media3 ExoPlayer 1.5.0**.

## طريقة الرفع على GitHub واستخراج ملف APK تلقائياً

1. أنشئ مستودعاً جديداً على GitHub (أو ادفع المشروع عبر زر GitHub).
2. ارفع جميع ملفات هذا المجلد (`app/`، `gradle/`، `.github/`، `.gitignore`، `build.gradle.kts`، `settings.gradle.kts`، `gradle.properties`).
3. بمجرد الرفع إلى فرع `main`، سيقوم مسار **GitHub Actions** المرفق (`.github/workflows/build-apk.yml`) ببناء التطبيق تلقائياً وإتاحة ملف `app-debug.apk` للتحميل من تبويب **Actions**.

## التشغيل محلياً عبر Android Studio

1. افتح هذا المجلد في **Android Studio Ladybug** أو أحدث.
2. انتظر انتهاء مزامنة Gradle (يستخدم Gradle 8.9 و Android SDK 35 مع JDK 17).
3. اضغط **Run** على هاتف Android (API 24+) أو محاكي، أو شغّل:

```bash
gradle testDebugUnitTest assembleDebug
```
