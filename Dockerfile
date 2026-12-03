FROM ubuntu:22.04

# تنظیم متغیرهای محیطی
ENV DEBIAN_FRONTEND=noninteractive
ENV JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
ENV ANDROID_HOME=/opt/android-sdk
ENV PATH=$JAVA_HOME/bin:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools:$PATH

# نصب وابستگی‌ها
RUN apt-get update && apt-get install -y --no-install-recommends \
    openjdk-17-jdk \
    openjdk-17-jre \
    wget \
    curl \
    unzip \
    git \
    gradle \
    && rm -rf /var/lib/apt/lists/*

# دانلود و نصب Android SDK
RUN mkdir -p $ANDROID_HOME && \
    wget -q https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip -O /tmp/cmdline-tools.zip && \
    unzip -q /tmp/cmdline-tools.zip -d $ANDROID_HOME && \
    mkdir -p $ANDROID_HOME/cmdline-tools/latest && \
    mv $ANDROID_HOME/cmdline-tools/* $ANDROID_HOME/cmdline-tools/latest/ 2>/dev/null || true && \
    rm /tmp/cmdline-tools.zip

# نصب SDK Platforms و Build Tools
RUN yes | $ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager \
    "platforms;android-34" \
    "platforms;android-33" \
    "platforms;android-31" \
    "build-tools;34.0.0" \
    "tools" \
    "platform-tools" \
    2>/dev/null || true

# کپی پروژه
WORKDIR /app
COPY YariRation /app/

# دسترسی اجرایی برای gradlew
RUN chmod +x gradlew

# Build APK
RUN ./gradlew assembleDebug --no-daemon 2>&1 | tee build.log

# خروجی
RUN cp app/build/outputs/apk/debug/app-debug.apk /app/yariration-debug.apk

EXPOSE 8000

CMD ["/bin/bash"]
