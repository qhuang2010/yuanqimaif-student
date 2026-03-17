# 中医临床助手 Android App

## 项目说明

这是一个基于 Kotlin + Jetpack Compose 开发的中医临床助手 Android 应用。

## 技术栈

- **语言**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **架构**: MVVM + Repository Pattern
- **依赖注入**: Hilt
- **网络**: Retrofit + OkHttp
- **异步**: Kotlin Coroutines + Flow

## 功能特性

1. **患者搜索**: 按姓名或电话搜索患者
2. **病历查看**: 查看患者的最新病历信息
3. **方剂显示**: 显示处方中的中药及用量
4. **脉象数据**: 展示脉象诊断数据

## 项目结构

```
app/src/main/java/com/tcm/clinical/
├── data/
│   ├── remote/
│   │   ├── api/          # API 接口定义
│   │   └── dto/          # 数据传输对象
│   └── repository/       # 数据仓库层
├── di/                   # 依赖注入模块
├── ui/
│   ├── navigation/       # 导航配置
│   ├── screen/           # 页面
│   │   ├── search/       # 搜索页面
│   │   └── detail/       # 详情页面
│   └── theme/            # 主题配置
├── MainActivity.kt       # 主 Activity
└── TcmApplication.kt     # Application 类
```

## 后端 API

默认连接到本地后端: `http://10.0.2.2:8000/`

### API 端点

- `GET /api/patients/search?query={query}` - 搜索患者
- `GET /api/patients/by_date?start_date={date}&end_date={date}` - 按日期查询
- `GET /api/patients/{patient_id}/latest_record` - 获取最新病历

## 如何使用

### 1. 在 Android Studio 中打开项目

```bash
cd ~/Desktop/mook/chinesemed/android_app
```

然后在 Android Studio 中打开此目录。

### 2. 确保后端运行

确保后端服务运行在 `http://localhost:8000`

### 3. 运行应用

- 连接 Android 设备或启动模拟器
- 点击 Run 按钮或按 Shift+F10

## 编译 APK

```bash
./gradlew assembleRelease
```

生成的 APK 位于: `app/build/outputs/apk/release/app-release.apk`

## 安装到设备

```bash
adb install app/build/outputs/apk/release/app-release.apk
```

## 注意事项

1. Android 模拟器访问本机服务使用 `10.0.2.2` 而不是 `localhost`
2. 需要 Android SDK API 26+ (Android 8.0+)
3. 需要网络权限访问后端 API

## 开发环境

- Android Studio Hedgehog | 2023.1.1+
- Gradle 8.2
- Kotlin 1.9.20
- JDK 17

## 许可证

MIT License
