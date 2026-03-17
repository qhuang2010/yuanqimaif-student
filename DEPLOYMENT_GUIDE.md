# 部署指南

本文档介绍如何部署中医脉象九宫格OCR识别系统的后端服务和 Android 移动应用。

## 目录

1.  [项目背景](#项目背景)
2.  [环境准备](#环境准备)
3.  [后端部署](#后端部署)
4.  [Android 应用构建与分发](#android-应用构建与分发)
5.  [常见问题](#常见问题)

---

## 项目背景

本系统旨在解决中医经验传承中的痛点，通过数字化手段提升中医带教的效率和精准度。

*   **精细化录入**：采用九宫格（寸/关/尺 × 浮/中/沉）记录脉象，还原老师经验。
*   **AI 标准化**：利用 LLM 将自然语言描述转化为标准结构化数据。
*   **辅助开方**：学生录入信息后，系统自动匹配名医历史病历，提供用药建议。

---

## 环境准备

### 必需软件

*   **Python**: 3.9+
*   **Android Studio**: Android 开发环境
*   **Java JDK**: 17+
*   **Git**: 版本控制

---

## 后端部署

### 方式1: 本地开发/测试环境

1.  **安装依赖**
    ```bash
    cd zhongyimedic
    pip3 install -r requirements.txt
    ```

2.  **初始化数据库**
    ```bash
    python3 scripts/seed_data.py
    ```

3.  **启动服务**
    ```bash
    python3 web/app.py
    ```
    后端将在 `http://localhost:8000` 运行。

### 方式2: Docker 部署（推荐）

1.  **创建 Dockerfile** (如果尚未创建)
    ```dockerfile
    FROM python:3.9-slim
    WORKDIR /app
    COPY requirements.txt .
    RUN pip install --no-cache-dir -r requirements.txt
    COPY . .
    CMD ["python3", "web/app.py"]
    EXPOSE 8000
    ```

2.  **构建并运行**
    ```bash
    docker build -t zhongyimedic-api .
    docker run -d -p 8000:8000 -v $(pwd)/sql_app.db:/app/sql_app.db zhongyimedic-api
    ```

---

## Android 应用构建与分发

### 1. 准备工作

*   安装 **Android Studio**。
*   打开 `android_app` 目录。
*   确保 `local.properties` 中配置了 `sdk.dir`。

### 2. 构建 APK (Debug)

用于测试和调试。

```bash
cd android_app
./gradlew assembleDebug
```
输出路径: `android_app/app/build/outputs/apk/debug/app-debug.apk`

### 3. 构建 APK (Release)

用于分发给用户。

1.  **生成签名密钥** (如果尚未生成)
    ```bash
    keytool -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-key-alias
    ```

2.  **配置签名**
    在 `android_app/app/build.gradle` 中配置 `signingConfigs`。

3.  **构建 Release 包**
    ```bash
    ./gradlew assembleRelease
    ```
    输出路径: `android_app/app/build/outputs/apk/release/app-release.apk`

---

## 常见问题

### 1. 模拟器无法连接后端
**原因**: Android 模拟器的 `localhost` 指向模拟器自身。
**解决**: 使用 `http://10.0.2.2:8000` 访问宿主机服务。

### 2. 真机无法连接后端
**原因**: 手机和电脑不在同一局域网，或电脑防火墙拦截。
**解决**:
1. 确保手机和电脑连接同一 WiFi。
2. 电脑端关闭防火墙或允许 8000 端口。
3. 在 App 设置中输入电脑的局域网 IP (如 `http://192.168.1.5:8000`)。

### 3. Gradle 构建慢
**解决**: 配置国内镜像源 (阿里云等) 在 `build.gradle` 或 `~/.gradle/init.gradle` 中。
