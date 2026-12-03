# YARI RATION - سیستم فرمولاسیون علمی و اقتصادی جیره دام و طیور

<div dir="rtl">

## 📋 درباره پروژه

**یاری راشن** یک برنامه اندروید آفلاین برای فرمولاسیون علمی و اقتصادی جیره دام و طیور است که با استفاده از الگوریتم‌های بهینه‌سازی Linear Programming، کم‌هزینه‌ترین جیره متناسب با نیازهای غذایی دام را محاسبه می‌کند.

### ویژگی‌های کلیدی

✅ **فرمولاسیون خودکار** - بهینه‌سازی با LP Simplex Algorithm  
✅ **بانک جامع مواد اولیه** - 25+ ماده اولیه با اطلاعات تغذیه‌ای کامل  
✅ **استانداردهای معتبر** - NRC, NASEM, Ross, Hy-Line  
✅ **محاسبه دقیق هزینه** - قیمت‌گذاری تومانی با تاریخچه قیمت  
✅ **بررسی ایمنی** - محدودیت‌های سخت و نرم برای هر گونه  
✅ **گزارش‌دهی** - خروجی PDF و Excel  
✅ **رابط فارسی** - UI کاملاً فارسی با پشتیبانی RTL  
✅ **کاملاً آفلاین** - بدون نیاز به اینترنت  

### گونه‌های پشتیبانی‌شده

- 🐄 گاو شیری (هلشتاین)
- 🐂 گاو گوشتی (رشد)
- 🐑 گوسفند (بره و بالغ)
- 🐔 مرغ تخم‌گذار (80-95% تولید)
- 🐓 جوجه گوشتی (3 مرحله رشد)

</div>

---

## 🏗️ Architecture

**Clean Architecture** با سه لایه:

```
├── Data Layer (Room + Repository)
├── Domain Layer (Use Cases + Models)  
└── Presentation Layer (Compose + MVVM)
```

**تکنولوژی‌ها:**
- **Language:** Kotlin 1.9.0
- **UI:** Jetpack Compose (Material3)
- **Database:** Room 2.6.0 + SQLite
- **Optimization:** Apache Commons Math3 (Simplex Solver)
- **Export:** iText 7 (PDF), Apache POI (Excel)

---

## 📱 صفحات برنامه / Screens

1. **Home** - منوی اصلی با 8 گزینه
2. **Formulation** - فرمولاسیون جیره (دستی/خودکار)
3. **Ingredients** - مدیریت مواد اولیه و قیمت‌ها
4. **Animal Info** - مدیریت پروفایل دام‌ها
5. **History** - تاریخچه جیره‌های ذخیره شده
6. **Reports** - خروجی PDF و Excel
7. **Backup** - پشتیبان‌گیری و بازیابی
8. **Settings** - تنظیمات برنامه

---

## 🚀 نحوه ساخت / Build Instructions

### پیش‌نیازها
- JDK 17+
- Android SDK (API 33+)
- Gradle 8.1+

### دستورات

```bash
# کلون پروژه
cd YariRation

# ساخت پروژه
./gradlew build

# تولید APK Debug
./gradlew assembleDebug

# تولید APK Release
./gradlew assembleRelease

# نصب روی دستگاه
./gradlew installDebug
```

**مستندات کامل:** [`BUILD_INSTRUCTIONS.md`](BUILD_INSTRUCTIONS.md)

---

## 📊 ساختار پایگاه داده / Database Schema

### Entities (6)

1. **Ingredient** - مواد اولیه (نام، ترکیبات تغذیه‌ای، قیمت، محدودیت‌ها)
2. **AnimalInfo** - اطلاعات دام (نوع، وزن، سن، تولید)
3. **Ration** - جیره‌های فرمول‌بندی شده
4. **RationIngredient** - ترکیبات هر جیره
5. **NutritionalRequirement** - نیازهای غذایی استاندارد
6. **PriceHistory** - تاریخچه قیمت مواد

### داده‌های اولیه / Seed Data

**25+ ماده اولیه:**
- غلات: ذرت، جو، گندم، برنج
- سبوس‌ها: سبوس گندم، سبوس برنج
- پروتئین‌ها: کنجاله سویا، کنجاله کلزا، گلوتن ذرت
- کلسیم‌ها: کربنات کلسیم، دای‌کلسیم فسفات
- افزودنی‌ها: نمک، پرمیکس، آنزیم، اسید

**6+ استاندارد گونه:**
- گاو شیری هلشتاین (600-650 کیلو، 30+ لیتر شیر)
- گاو گوشتی (300-500 کیلو، رشد)
- گوسفند بره (20-40 کیلو)
- گوسفند بالغ (60+ کیلو)
- مرغ تخم‌گذار (80-95% تولید)
- جوجه گوشتی (Starter, Grower, Finisher)

---

## 🧮 الگوریتم بهینه‌سازی / LP Optimization

**محدودیت‌ها:**
- جمع درصد مواد = 100%
- محدوده هر ماده اولیه (min-max %)
- نیازهای غذایی (CP, ME, NE, Ca, P, NDF, ADF, Lys, Met)
- محدودیت‌های ایمنی (اوره در غیر نشخوارکنندگان، پروتئین حیوانی در گاو)

**خروجی:**
- درصد بهینه هر ماده
- هزینه کل جیره (تومان/تن)
- تحلیل تغذیه‌ای کامل
- هشدارهای ایمنی

---

## 📁 ساختار فایل‌ها / File Structure

```
YariRation/
├── app/
│   ├── src/main/
│   │   ├── java/com/yariration/
│   │   │   ├── MainActivity.kt
│   │   │   ├── YariRationApp.kt
│   │   │   ├── data/
│   │   │   │   ├── local/
│   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   ├── entities/      (6 files)
│   │   │   │   │   └── dao/           (6 files)
│   │   │   │   └── repository/        (4 files)
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   │   └── RationModels.kt
│   │   │   │   └── usecase/           (4 files)
│   │   │   └── presentation/
│   │   │       ├── screens/           (8 screens)
│   │   │       ├── viewmodel/         (3 files)
│   │   │       ├── navigation/
│   │   │       └── theme/
│   │   ├── res/
│   │   │   ├── values/
│   │   │   │   └── strings.xml        (Persian UI strings)
│   │   │   └── ...
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
├── BUILD_INSTRUCTIONS.md
└── README.md
```

**آمار کد:**
- 38 فایل Kotlin
- 3,800+ خط کد
- 25+ مواد اولیه
- 6+ استاندارد گونه
- 100+ رشته‌ فارسی

---

## 🔬 تست / Testing

```bash
# Unit Tests
./gradlew test

# Integration Tests
./gradlew connectedAndroidTest

# Code Coverage
./gradlew jacocoTestReport
```

---

## 📄 مجوز / License

این پروژه تحت مجوز MIT منتشر شده است.

---

## 🤝 مشارکت / Contributing

<div dir="rtl">

برای مشارکت در توسعه:

1. Fork کنید
2. یک branch جدید بسازید (`git checkout -b feature/amazing-feature`)
3. تغییرات را commit کنید (`git commit -m 'Add amazing feature'`)
4. Push به branch (`git push origin feature/amazing-feature`)
5. Pull Request باز کنید

</div>

---

## 📞 تماس / Contact

<div dir="rtl">

برای گزارش باگ یا پیشنهادات، لطفاً Issue باز کنید.

</div>

---

## 🎯 نقشه راه / Roadmap

### فاز 1: MVP ✅
- [x] ساختار پروژه و معماری
- [x] پایگاه داده و داده‌های اولیه
- [x] الگوریتم LP Optimizer
- [x] UI اصلی و ناوبری
- [x] فرمولاسیون دستی و خودکار

### فاز 2: در حال انجام 🚧
- [x] صفحات History و Reports
- [x] صفحه Backup
- [ ] پیاده‌سازی Export Backend (PDF/Excel)
- [ ] پیاده‌سازی Backup/Restore Logic
- [ ] تست‌های Unit و Integration

### فاز 3: بهبود ⏳
- [ ] بهینه‌سازی Performance
- [ ] افزودن گونه‌های بیشتر
- [ ] گزارش‌های پیشرفته
- [ ] چارت‌ها و نمودارها
- [ ] مقایسه جیره‌ها

### فاز 4: Release 🎉
- [ ] تست کامل روی دستگاه‌های مختلف
- [ ] تولید APK Release
- [ ] مستندات کاربر
- [ ] انتشار در Google Play (اختیاری)

---

**نسخه:** 1.0.0-beta  
**تاریخ:** آذر 1405 (December 2026)  
**وضعیت:** ⚠️ کد کامل، نیازمند تکمیل 4 بخش و بیلد

> **توجه:** کد اصلی و معماری کامل است، اما 4 بخش نیازمند پیاده‌سازی backend دارند:
> - خروجی PDF (ReportsScreen)
> - خروجی Excel (ReportsScreen)  
> - پشتیبان‌گیری و بازیابی (BackupScreen)
> - پاک کردن داده‌ها (SettingsScreen)
> 
> برای جزئیات کامل: [`IMPLEMENTATION_STATUS.md`](IMPLEMENTATION_STATUS.md)

---

Made with ❤️ for Iranian Livestock & Poultry Industry
