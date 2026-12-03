#!/bin/bash

# رنگ‌ها برای خروجی
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}╔════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   YariRation APK Builder Script   ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════╝${NC}"
echo ""

# متغیرها
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$PROJECT_DIR/app/build"
APK_OUTPUT="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"
FINAL_APK="$PROJECT_DIR/yariration-debug.apk"

# بررسی الزامات
echo -e "${YELLOW}📋 بررسی الزامات...${NC}"

# چک JDK
if ! command -v java &> /dev/null; then
    echo -e "${RED}❌ Java نصب نیست!${NC}"
    echo "   دستور: sudo apt-get install openjdk-17-jdk"
    exit 1
fi
JAVA_VERSION=$(java -version 2>&1 | grep -oP 'version "\K[^"]*')
echo -e "${GREEN}✅ Java: $JAVA_VERSION${NC}"

# چک Gradle
if ! command -v gradle &> /dev/null && [ ! -f "$PROJECT_DIR/gradlew" ]; then
    echo -e "${RED}❌ Gradle نصب نیست!${NC}"
    echo "   دستور: sudo apt-get install gradle"
    exit 1
fi
echo -e "${GREEN}✅ Gradle OK${NC}"

# چک ANDROID_HOME
if [ -z "$ANDROID_HOME" ]; then
    echo -e "${YELLOW}⚠️  ANDROID_HOME تنظیم نشده است${NC}"
    echo "   تنظیم خودکار فرض می‌شود..."
fi

echo ""

# پاک‌سازی Build قدیمی
echo -e "${YELLOW}🧹 پاک‌سازی Build های قدیمی...${NC}"
rm -rf "$BUILD_DIR"
echo -e "${GREEN}✅ پاک شد${NC}"
echo ""

# Build
echo -e "${YELLOW}🔨 شروع Build...${NC}"
echo "   این کار ۳-۱۰ دقیقه طول می‌کشد..."
echo ""

cd "$PROJECT_DIR"

if [ -f "$PROJECT_DIR/gradlew" ]; then
    chmod +x "$PROJECT_DIR/gradlew"
    ./gradlew assembleDebug --no-daemon
    BUILD_STATUS=$?
else
    gradle assembleDebug
    BUILD_STATUS=$?
fi

echo ""

# بررسی نتیجه
if [ $BUILD_STATUS -eq 0 ]; then
    echo -e "${GREEN}✅ Build موفق!${NC}"
    echo ""
    
    if [ -f "$APK_OUTPUT" ]; then
        # کپی به موقعیت نهایی
        cp "$APK_OUTPUT" "$FINAL_APK"
        APK_SIZE=$(du -h "$FINAL_APK" | cut -f1)
        
        echo -e "${BLUE}📦 APK فایل:${NC}"
        echo -e "   📍 مسیر: ${GREEN}$FINAL_APK${NC}"
        echo -e "   📏 حجم: ${GREEN}$APK_SIZE${NC}"
        echo ""
        
        echo -e "${BLUE}📱 نصب APK:${NC}"
        echo ""
        echo -e "   ${YELLOW}روش 1: adb (اگر Android Emulator یا گوشی وصل است)${NC}"
        echo -e "   ${GREEN}adb install -r \"$FINAL_APK\"${NC}"
        echo ""
        echo -e "   ${YELLOW}روش 2: انتقال فایل${NC}"
        echo -e "   ${GREEN}cp \"$FINAL_APK\" ~/Desktop/${NC}"
        echo "   و سپس روی گوشی نصب کنید"
        echo ""
        
        echo -e "${GREEN}═══════════════════════════════════${NC}"
        echo -e "${GREEN}      ✅ APK آماده است!${NC}"
        echo -e "${GREEN}═══════════════════════════════════${NC}"
        
        # پرسش از کاربر
        echo ""
        read -p "آیا می‌خواهید APK را اکنون نصب کنید؟ (y/n): " choice
        case "$choice" in
            y|Y)
                if command -v adb &> /dev/null; then
                    adb install -r "$FINAL_APK"
                    if [ $? -eq 0 ]; then
                        echo -e "${GREEN}✅ APK نصب شد!${NC}"
                        echo "   App را روی گوشی یا Emulator بازکنید"
                    else
                        echo -e "${RED}❌ نصب ناموفق${NC}"
                        echo "   مطمئن شوید گوشی/Emulator وصل است"
                    fi
                else
                    echo -e "${YELLOW}⚠️  adb دستیاب نیست${NC}"
                    echo "   دستور: sudo apt-get install android-tools-adb"
                fi
                ;;
            *)
                echo "خوب، بعداً می‌تونید این دستور را اجرا کنید:"
                echo "adb install -r \"$FINAL_APK\""
                ;;
        esac
    else
        echo -e "${RED}❌ APK فایل یافت نشد!${NC}"
        echo "   مسیر مورد انتظار: $APK_OUTPUT"
        exit 1
    fi
else
    echo -e "${RED}❌ Build ناموفق!${NC}"
    echo ""
    echo -e "${YELLOW}راهنمای رفع مشکل:${NC}"
    echo "1. مطمئن شوید JDK صحیح نصب است:"
    echo "   java -version"
    echo ""
    echo "2. ANDROID_HOME را تنظیم کنید:"
    echo "   export ANDROID_HOME=~/Android/Sdk"
    echo ""
    echo "3. SDK Platforms را نصب کنید:"
    echo "   ~/Android/Sdk/cmdline-tools/latest/bin/sdkmanager 'platforms;android-34'"
    echo ""
    echo "4. دوباره سعی کنید:"
    echo "   ./build.sh"
    exit 1
fi

echo ""
