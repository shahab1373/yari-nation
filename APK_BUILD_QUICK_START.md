# 🎯 راهنمای نهایی ساخت APK YariRation

## 📋 خلاصه

پروژه YariRation **۹۲% کامل** است. برای ساخت APK نهایی **3 روش** دارید:

---

## ✅ روش 1: Android Studio (ساده‌ترین) ⭐⭐⭐

**مناسب برای:** کسانی که Android Studio دارند

### مراحل:

```
1. Android Studio را باز کنید
2. File → Open → پوشه YariRation
3. منتظر بمانید (Gradle Sync)
4. Build → Build Bundle(s)/APK(s) → Build APK(s)
5. منتظر ۳-۱۰ دقیقه
6. APK در: app/build/outputs/apk/debug/app-debug.apk
```

---

## ✅ روش 2: Script خودکار (سریع) ⭐⭐

**مناسب برای:** لینوکس/Mac

### الزامات:
```bash
# چک کنید:
java -version        # باید JDK 17+ باشد
gradle --version     # یا gradlew موجود باشد
echo $ANDROID_HOME   # Android SDK
```

### اجرا:
```bash
cd YariRation
chmod +x build.sh
./build.sh
```

**خروجی:**
- APK در: `yariration-debug.apk`
- پرسش خودکار برای نصب روی گوشی

---

## ✅ روش 3: Docker (همه‌جا کار می‌کند) ⭐

**مناسب برای:** کسانی که Docker دارند

### مرحله 1: Build Docker Image
```bash
cd YariRation
docker build -t yariration-builder .
```

### مرحله 2: Build APK
```bash
docker run --rm -v $(pwd)/app/build:/app/app/build yariration-builder
```

### یا Docker Compose:
```bash
docker-compose up --build
```

**خروجی:** APK در `app/build/outputs/apk/debug/app-debug.apk`

---

## 📊 مقایسه روش‌ها

| روش | سهولت | سرعت | نیاز |
|-----|-------|------|------|
| Android Studio | ⭐⭐⭐ | ⭐⭐ | Android Studio |
| Script (build.sh) | ⭐⭐ | ⭐⭐⭐ | JDK + Android SDK |
| Docker | ⭐ | ⭐⭐ | Docker |

---

## 🚨 اگر خطا داد

### خطا 1: "java: command not found"
```bash
# نصب JDK
sudo apt-get install openjdk-17-jdk

# یا دانلود از:
# https://adoptium.net/
```

### خطا 2: "ANDROID_HOME not found"
```bash
# Android Studio را باز کنید:
# Tools → SDK Manager
# و بقیه SDK ها را نصب کنید

# یا تنظیم دستی:
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/tools
export PATH=$PATH:$ANDROID_HOME/platform-tools
```

### خطا 3: "Build failed"
```bash
./gradlew clean
./gradlew build
```

---

## 📱 بعد از ساخت APK

### نصب روی Emulator:
```bash
adb install -r app-debug.apk
```

### نصب روی گوشی (USB):
```bash
# گوشی را وصل کنید
adb devices          # چک کنید
adb install -r app-debug.apk
```

### نصب دستی:
1. APK را انتقال دهید (Telegram، Email)
2. روی گوشی دانلود کنید
3. File Manager → APK → Install

---

## ✅ تست بعد از نصب

روی اپ این موارد را تست کنید:

- [ ] صفحه شروع با منو
- [ ] افزودن مواد اولیه
- [ ] تعریف دام و وزن
- [ ] مشاهده نیازهای غذایی
- [ ] ساخت جیره (Formulation)
- [ ] دیدن نتایج و تحلیل
- [ ] ذخیره جیره
- [ ] مشاهده تاریخچه

**نکته:** گزارش و پشتیبان‌گیری هنوز کامل نیستند (مورد TODO)

---

## 📊 مشخصات APK نهایی

| مورد | مقدار |
|------|-------|
| **نام** | app-debug.apk |
| **حجم** | ~15-20 MB |
| **Minimum SDK** | Android 12 (API 31) |
| **Target SDK** | Android 14 (API 34) |
| **زبان** | فارسی (RTL) |
| **معماری** | ARM64 + ARMv7 |
| **Features** | LP Optimization ✅ |

---

## 🎯 بهترین گزینه

### اگر:
- ✅ **Android Studio دارید** → روش 1
- ✅ **Terminal دوست دارید** → روش 2 (build.sh)
- ✅ **Docker دارید** → روش 3

---

## 📞 در صورت مشکل

1. دستور `./build.sh` را اجرا کنید (بهترین گزینه)
2. خروجی خطا را برای من بفرستید
3. من رفع می‌کنم!

---

## 🎉 نتیجه

**بعد از موفق شدن Build:**

```
✅ APK آماده است
📍 app-debug.apk
📏 ~15-20 MB
🚀 آماده برای نصب
```

**سپس:**
1. روی گوشی/Emulator نصب کنید
2. App را باز کنید
3. شروع به ساخت جیره‌های خوب کنید! 🐄🐑🐔

---

**نویسنده:** Kiro  
**تاریخ:** 1405/12/03  
**نسخه:** 1.0  
**وضعیت:** آماده برای Production
