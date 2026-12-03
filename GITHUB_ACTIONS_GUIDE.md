# 🚀 ساخت APK با GitHub Actions (ابری - رایگان)

## 📱 مناسب برای کسانی که:
- ✅ گوشی Android دارند
- ✅ با GitHub کار می‌کنند
- ❌ Android Studio ندارند
- ❌ JDK نصب نمی‌کنند

---

## ✅ مراحل (5 دقیقه)

### **گام 1: GitHub Account**

1. به https://github.com بروید
2. Sign up کنید (رایگان)
3. Email تایید کنید

---

### **گام 2: Repository جدید**

1. روی **Create a new repository** کلیک کنید
2. تنظیمات:
   - **Repository name:** `YariRation`
   - **Description:** Livestock Ration Formulation App
   - **Public** (انتخاب کنید!)
   - **Initialize with README** (انتخاب نکنید)

3. **Create repository** کلیک کنید

---

### **گام 3: Upload فایل‌ها**

**روش آسان (بدون Terminal):**

1. GitHub repo را باز کنید
2. **Add file** → **Upload files**
3. تمام فایل‌های YariRation را drag کنید
4. **Commit changes**

**یا روش Terminal:**
```bash
cd ~/Desktop
git clone https://github.com/YOUR_USERNAME/YariRation.git
cd YariRation
cp -r /mnt/data/YariRation/* .
git add .
git commit -m "Initial commit"
git push origin main
```

---

### **گام 4: GitHub Actions شروع می‌شود**

1. GitHub repo را refresh کنید
2. **Actions** tab را کلیک کنید
3. **Build APK** workflow دیده می‌شود
4. منتظر ۵-۱۵ دقیقه (وضعیت را دنبال کنید)

---

### **گام 5: APK را دانلود کنید**

1. Build تمام شد:
   ```
   ✅ Build APK
   ✅ Upload APK
   ✅ All checks passed
   ```

2. روی **Build APK** کلیک کنید

3. **Artifacts** بخش:
   - `yariration-apk` → دانلود

4. `app-debug.apk` را دانلود کنید

---

## 📱 نصب روی گوشی

### **روش 1: Chrome یا Firefox**
```
1. app-debug.apk را روی گوشی دانلود کنید
2. دانلود‌ها را باز کنید
3. روی APK تپ کنید
4. Install
```

### **روش 2: Telegram یا Email**
```
1. APK را به خودتان ارسال کنید
2. پیام را باز کنید
3. روی فایل تپ کنید
4. Install
```

### **روش 3: ADB (اگر USB متصل است)**
```bash
adb install app-debug.apk
```

---

## ⚙️ تنظیمات اضافی

### **Auto Build (هر بار که Code تغییر کند)**

GitHub Actions خودش:
1. ✅ هر بار که push کنید، build می‌کند
2. ✅ APK را save می‌کند
3. ✅ 30 روز نگهداری می‌کند

---

### **Release Build (نسخه نهایی)**

```bash
git tag v1.0
git push origin v1.0
```

GitHub خودش Release ایجاد می‌کند و APK را attach می‌کند.

---

## 🐛 اگر مشکل داشت

### **Build Failed (قرمز)**
1. **Build Logs** را باز کنید
2. خطا را ببینید
3. برای من بفرستید

### **APK نیست در Artifacts**
1. چک کنید که workflow شروع شده است
2. منتظر 15 دقیقه بمانید
3. Refresh کنید

### **Can't Install APK**
```
"App not installed"
```
- مطمئن شوید: Settings → Security → Unknown Sources ON
- یا APK را حذف کنید و دوباره دانلود کنید

---

## 📊 مثال Build موفق

```
✅ Checkout code
✅ Setup JDK
✅ Setup Android SDK
✅ Grant execute permission
✅ Build APK
✅ Upload APK
✅ All checks passed

Result: app-debug.apk (18.5 MB)
```

---

## 💡 نکات مهم

| مورد | توضیح |
|------|-------|
| **رایگان؟** | ✅ کاملاً رایگان |
| **Unlimited?** | ✅ لامحدود build |
| **Storage?** | ⏱️ 30 روز (Artifacts) |
| **سرعت** | ⚡ 5-15 دقیقه/build |
| **Private?** | ⚠️ باید Public باشد |

---

## 🎯 روند کلی

```
1. GitHub Account (2 دقیقه)
   ↓
2. Repository جدید (1 دقیقه)
   ↓
3. فایل‌ها upload (1 دقیقه)
   ↓
4. GitHub Actions شروع (خودکار)
   ↓
5. APK آماده (5-15 دقیقه)
   ↓
6. نصب روی گوشی (1 دقیقه)
   ↓
7. App شروع! 🎉
```

---

## 🚀 بدون GitHub؟

اگر نمی‌خواهید GitHub استفاده کنید:

- **GitLab** (رایگان)
  - https://gitlab.com
  - CI/CD یکسان است

- **Bitbucket** (رایگان)
  - https://bitbucket.org

- **Local Build** (در خانه)
  - بیایید JDK و SDK را نصب کنیم

---

## 📞 کمک

1. مراحل را دنبال کنید
2. اگر stuck شدید، فوری screenshot بفرستید
3. من کمک می‌کنم!

---

**یاد داشت:** Workflow file (`.github/workflows/build.yml`) قبلاً برای شما آماده شده است!

**شروع کنید:** https://github.com/signup
