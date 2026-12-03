# راهنمای ساخت APK نهایی YariRation

## 🎯 هدف
ساخت APK نهایی برای نصب روی گوشی‌های Android

---

## ✅ روش 1: Android Studio (ساده‌ترین) ⭐⭐⭐

### مراحل:

1. **Android Studio را دانلود و نصب کنید**
   - https://developer.android.com/studio
   - یا اگر نصب شده است، باز کنید

2. **پروژه را باز کنید**
   - File → Open
   - پوشه `YariRation` را انتخاب کنید
   - منتظر بمانید تا Gradle sync شود (۲-۵ دقیقه)

3. **قبل از Build چک کنید:**
   - Tools → SDK Manager → SDK Platforms
   - **حتما نصب کنید:**
     - Android 14 (API 34)
     - Android 13 (API 33)
     - Android 12 (API 31) - minimum
   - Tools → SDK Manager → SDK Tools
     - Android SDK Build-Tools 34.0.0+
     - Android SDK Platform-Tools

4. **Build کنید:**
   - Build → Build Bundle(s) / APK(s) → Build APK(s)
   - منتظر بمانید (۳-۱۰ دقیقه)

5. **APK کجا قرار می‌گیرد:**
   ```
   YariRation/app/build/outputs/apk/debug/app-debug.apk
   ```

6. **روی گوشی یا Emulator نصب کنید:**
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

---

## ✅ روش 2: خط فرمان (Linux/Mac)

### الزامات:
```bash
# 1. JDK 17+ نصب شده باشد
java -version

# 2. Android SDK نصب شده باشد
echo $ANDROID_HOME

# 3. اگر نیست، دانلود کنید:
# https://developer.android.com/studio/command-line-tools
```

### Build:
```bash
cd YariRation

# تست compile
./gradlew build

# یا مستقیم APK
./gradlew assembleDebug

# APK در اینجا قرار می‌گیرد:
# app/build/outputs/apk/debug/app-debug.apk
```

---

## ✅ روش 3: GitHub Actions (خودکار)

اگر پروژه روی GitHub است:

1. `.github/workflows/build.yml` بسازید:
```yaml
name: Build APK

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Setup JDK
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      - name: Setup Android SDK
        uses: android-actions/setup-android@v2
      - name: Build APK
        run: |
          cd YariRation
          chmod +x gradlew
          ./gradlew assembleDebug
      - name: Upload APK
        uses: actions/upload-artifact@v2
        with:
          name: app-debug.apk
          path: YariRation/app/build/outputs/apk/debug/app-debug.apk
```

2. Push کنید و GitHub خودش APK را build می‌کند
3. APK را از Artifacts دانلود کنید

---

## 📱 نصب APK بر روی گوشی

### روش 1: دانگ USB
```bash
adb devices  # مطمئن شوید گوشی متصل است
adb install app-debug.apk
```

### روش 2: انتقال فایلی
1. APK را به گوشی انتقال دهید (Telegram، Email، فلش درایو)
2. روی گوشی، File Manager باز کنید
3. روی APK تپ کنید
4. Install کنید

### روش 3: Emulator
```bash
emulator -avd Pixel_5  # Emulator را شروع کنید
adb install app-debug.apk
```

---

## ⚙️ کنفیگ‌های اختیاری

### اگر می‌خواهید Release APK (برای Google Play):

```bash
./gradlew assembleRelease
```

**نیاز دارد:**
- Keystore file
- Signing configuration

(در ابتدا Debug APK کافی است)

---

## 🐛 اگر خطا داشت

### خطای "SDK location not found"
```bash
# Android/local.properties بسازید:
echo "sdk.dir=/path/to/android/sdk" > YariRation/local.properties
```

### خطای "Gradle version not supported"
```bash
./gradlew wrapper --gradle-version=8.1.0
```

### خطای "Build tools version not found"
```bash
# build.gradle را باز کنید:
# buildToolsVersion = "34.0.0"  # یا نسخه‌ای که نصب دارید
```

---

## ✅ خروجی موفق

بعد از Build موفق:
```
BUILD SUCCESSFUL in XXs
📦 app-debug.apk ← اینجا است!
```

---

## 📊 مشخصات APK

| ویژگی | مقدار |
|-------|-------|
| Minimum SDK | 31 (Android 12) |
| Target SDK | 34 (Android 14) |
| کمپریس | LZ4 |
| حجم | ~15-20 MB |
| زبان | Persian (فارسی) |
| RTL | ✅ فعال |

---

## 🎯 بعد از نصب، تست این موارد:

- ✅ صفحه اول با دکمه‌های منو
- ✅ افزودن مواد اولیه
- ✅ تعریف دام و وزن
- ✅ مشاهده نیازهای غذایی
- ✅ ساخت جیره (Formulation)
- ✅ دیدن نتایج و تحلیل

---

## 📞 اگر مشکلی داشتید

1. چک کنید: Android Studio version 2023.1+
2. چک کنید: Gradle version 8.1.0+
3. Build → Clean Project
4. Build → Rebuild Project
5. اگر باز هم مشکل بود، خطای دقیق را برای من بفرستید

---

**نویسنده:** Kiro AI Assistant  
**تاریخ:** 1405/12/03  
**نسخه:** 1.0
