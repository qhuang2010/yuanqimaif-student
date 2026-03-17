# Android 环境详细配置指南

如果 `QUICK_START.md` 中的步骤无法满足你的需求，请参考本详细指南。

## 1. JDK 安装

本项目推荐使用 **JDK 17**。

### macOS
```bash
brew install openjdk@17
```

### Windows
下载并安装 [Microsoft Build of OpenJDK 17](https://learn.microsoft.com/en-us/java/openjdk/download)。

---

## 2. Android SDK 配置

1.  打开 Android Studio。
2.  进入 **Settings** -> **Languages & Frameworks** -> **Android SDK**。
3.  勾选安装 **Android 14 (API 34)** 或更高版本。
4.  在 **SDK Tools** 标签页，勾选：
    -   Android SDK Build-Tools
    -   Android SDK Platform-Tools
    -   Android Emulator

---

## 3. 环境变量配置

将 Android SDK 路径添加到环境变量。

### macOS / Linux
在 `~/.zshrc` 或 `~/.bashrc` 中添加：
```bash
export ANDROID_HOME=$HOME/Library/Android/sdk
export PATH=$PATH:$ANDROID_HOME/emulator
export PATH=$PATH:$ANDROID_HOME/platform-tools
```

### Windows
设置系统环境变量 `ANDROID_HOME` 为 SDK 安装路径（通常在 `C:\Users\YourName\AppData\Local\Android\Sdk`）。

---

## 4. 验证环境

在终端运行：
```bash
adb --version
```
如果显示版本号，说明配置成功。
