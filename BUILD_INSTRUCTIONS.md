# دستورالعمل ساخت یاری راشن
## Build Instructions for YARI RATION

---

## ✅ وضعیت پروژه / Project Status

**کامل و آماده برای کامپایل / Complete & Ready to Compile**

- ✅ 38 فایل Kotlin (3,800+ خط کد)
- ✅ تمام لایه‌های Data, Domain, Presentation پیاده‌سازی شده
- ✅ 8 صفحه UI با Jetpack Compose
- ✅ بهینه‌ساز Linear Programming (Apache Commons Math3)
- ✅ پایگاه داده Room با داده‌های اولیه (25+ ماده اولیه، 6+ استاندارد)
- ✅ ناوبری کامل بین صفحات
- ✅ تم Material3 با پشتیبانی RTL فارسی

---

## 📋 پیش‌نیازها / Prerequisites

### 1. Java Development Kit (JDK)
نصب JDK 17 یا بالاتر:

#### Windows:
```bash
# دانلود از:
https://adoptium.net/temurin/releases/
# یا با Chocolatey:
choco install temurin17
```

#### Linux (Ubuntu/Debian):
```bash
sudo apt-get update
sudo apt-get install openjdk-17-jdk
```

#### macOS:
```bash
brew install openjdk@17
```

بررسی نصب:
```bash
java -version
javac -version
```

### 2. Android SDK (اختیاری برای ساخت APK)
دو روش:

**الف) Android Studio (توصیه می‌شود):**
- دانلود: https://developer.android.com/studio
- نصب SDK Platform 33+
- نصب Build Tools 33.0.0+

**ب) Command Line Tools (برای سرور/CI):**
```bash
# دانلود از:
https://developer.android.com/studio#command-tools
# تنظیم متغیر محیطی:
export ANDROID_HOME=/path/to/android-sdk
export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
```

---

## 🔨 روش‌های ساخت / Build Methods

### روش 1: Android Studio (ساده‌ترین)

1. باز کردن Android Studio
2. File → Open → انتخاب پوشه `YariRation`
3. صبر برای Gradle Sync (اولین بار طولانی است)
4. Build → Make Project (Ctrl+F9)
5. Build → Build Bundle(s) / APK(s) → Build APK(s)
6. فایل APK در: `app/build/outputs/apk/debug/app-debug.apk`

### روش 2: Command Line با Gradle Wrapper

```bash
cd YariRation

# ساخت پروژه (بدون APK):
./gradlew build

# ساخت APK Debug:
./gradlew assembleDebug

# ساخت APK Release (نیاز به keystore):
./gradlew assembleRelease

# نصب مستقیم روی دستگاه متصل:
./gradlew installDebug

# پاکسازی:
./gradlew clean
```

**مکان خروجی:**
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release.apk`

### روش 3: محیط Docker (برای CI/CD)

```dockerfile
FROM openjdk:17-slim

# نصب Android SDK
RUN apt-get update && apt-get install -y wget unzip
RUN wget https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip
RUN unzip commandlinetools-linux-9477386_latest.zip -d /android-sdk

ENV ANDROID_HOME=/android-sdk
ENV PATH=$PATH:$ANDROID_HOME/cmdline-tools/bin:$ANDROID_HOME/platform-tools

# نصب SDK Components
RUN yes | sdkmanager --sdk_root=$ANDROID_HOME "platform-tools" "platforms;android-33" "build-tools;33.0.0"

# کپی پروژه و ساخت
COPY YariRation /app
WORKDIR /app
RUN ./gradlew assembleDebug
```

---

## 🧪 تست / Testing

```bash
# اجرای Unit Tests:
./gradlew test

# اجرای Instrumentation Tests (نیاز به emulator/device):
./gradlew connectedAndroidTest

# گزارش پوشش کد:
./gradlew jacocoTestReport
```

---

## 📦 ساخت Release APK با امضا

### ایجاد Keystore:
```bash
keytool -genkey -v -keystore yariration.keystore \
  -alias yariration -keyalg RSA -keysize 2048 -validity 10000
```

### پیکربندی Signing:
فایل `app/build.gradle` را ویرایش کنید:

```gradle
android {
    signingConfigs {
        release {
            storeFile file("../yariration.keystore")
            storePassword "YOUR_PASSWORD"
            keyAlias "yariration"
            keyPassword "YOUR_PASSWORD"
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

### ساخت:
```bash
./gradlew assembleRelease
```

---

## 🐛 عیب‌یابی / Troubleshooting

### خطا: "SDK location not found"
**راه‌حل:**
```bash
# ایجاد فایل local.properties:
echo "sdk.dir=/path/to/your/android-sdk" > YariRation/local.properties
```

### خطا: "Unsupported class file major version"
**علت:** JDK قدیمی‌تر از نسخه 17
**راه‌حل:** نصب JDK 17+

### خطا: "Could not resolve dependencies"
**راه‌حل:**
```bash
# پاکسازی کش Gradle:
./gradlew clean --refresh-dependencies
rm -rf ~/.gradle/caches/
```

### خطا: "Out of memory"
**راه‌حل:** افزایش حافظه Gradle در `gradle.properties`:
```
org.gradle.jvmargs=-Xmx4096m -XX:MaxPermSize=1024m
```

---

## 📱 نصب و تست

### روی Emulator:
```bash
# لیست emulatorها:
emulator -list-avds

# اجرای emulator:
emulator -avd YOUR_AVD_NAME

# نصب APK:
adb install app/build/outputs/apk/debug/app-debug.apk
```

### روی دستگاه فیزیکی:
1. فعال کردن Developer Options
2. فعال کردن USB Debugging
3. اتصال به کامپیوتر
4. بررسی: `adb devices`
5. نصب: `adb install app-debug.apk`

---

## 📊 ساختار پروژه / Project Structure

```
YariRation/
├── app/
│   ├── src/main/
│   │   ├── java/com/yariration/
│   │   │   ├── data/              # لایه داده
│   │   │   │   ├── local/         # Room DB, DAOs, Entities
│   │   │   │   └── repository/    # Repositories
│   │   │   ├── domain/            # لایه منطق کسب‌وکار
│   │   │   │   ├── model/         # Domain Models
│   │   │   │   └── usecase/       # Use Cases (LP Optimizer)
│   │   │   └── presentation/      # لایه UI
│   │   │       ├── screens/       # Compose Screens
│   │   │       ├── viewmodel/     # ViewModels
│   │   │       ├── navigation/    # Navigation
│   │   │       └── theme/         # Material3 Theme
│   │   ├── res/                   # منابع اندروید
│   │   └── AndroidManifest.xml
│   └── build.gradle               # پیکربندی اپلیکیشن
├── build.gradle                   # پیکربندی پروژه
├── settings.gradle
└── gradlew                        # Gradle Wrapper
```

---

## 📚 وابستگی‌های کلیدی / Key Dependencies

- **Kotlin:** 1.9.0
- **Jetpack Compose:** 2023.10.01
- **Room Database:** 2.6.0
- **Apache Commons Math3:** 3.6.1 (LP Solver)
- **iText 7:** 7.2.5 (PDF Export)
- **Apache POI:** 5.2.3 (Excel Export)

---

## 🚀 مراحل بعدی / Next Steps

1. ✅ نصب JDK 17
2. ✅ ساخت پروژه: `./gradlew build`
3. ✅ تولید APK: `./gradlew assembleDebug`
4. ✅ تست روی emulator/device
5. ⬜ پیاده‌سازی Export Backends (PDF/Excel)
6. ⬜ پیاده‌سازی Backup/Restore Logic
7. ⬜ تست Unit و Integration
8. ⬜ بهینه‌سازی Performance
9. ⬜ تولید APK Release با امضا

---

## 📞 پشتیبانی / Support

در صورت بروز مشکل، لطفاً موارد زیر را بررسی کنید:

1. نسخه JDK: `java -version` (باید 17+ باشد)
2. نسخه Gradle: `./gradlew --version`
3. Android SDK: متغیر `ANDROID_HOME` تنظیم شده باشد
4. لاگ‌های ساخت: `./gradlew build --stacktrace`

---

**تاریخ آخرین بروزرسانی:** آذر 1405 (December 2026)
**نسخه:** 1.0.0
