# 开始开发指南

本指南将帮助你快速搭建开发环境并开始贡献代码。

## 环境要求

1.  **操作系统**: Windows / macOS / Linux
2.  **Android Studio**: 最新稳定版
3.  **Python**: 3.9+
4.  **Git**: 版本控制

---

## 项目初始化

### 1. 克隆项目

```bash
git clone https://github.com/qhuang2010/zhongyimedic.git
cd zhongyimedic
```

### 2. 后端开发

1.  **安装依赖**: `pip install -r requirements.txt`
2.  **启动服务**: `python web/app.py`
3.  **API 文档**: 访问 `http://localhost:8000/docs`

### 3. Android 开发

1.  打开 **Android Studio**。
2.  导入 `zhongyimedic/android_app` 项目。
3.  等待 Gradle Sync 完成。
4.  连接设备，点击 **Run**。

---

## 核心开发任务

### 1. 完善脉象录入界面
-   **目标**: 优化九宫格交互体验。
-   **文件**: `android_app/app/src/main/java/com/tcm/clinical/ui/pulse/PulseGrid.kt` (示例路径)

### 2. 优化 AI 分析逻辑
-   **目标**: 提升分析准确度。
-   **文件**: `src/services/analysis_service.py`

---

## 代码规范

-   **Python**: 遵循 PEP 8。
-   **Kotlin**: 遵循 Kotlin Coding Conventions。
-   **提交信息**: 使用 Conventional Commits (如 `feat: add pulse grid`, `fix: login bug`)。

---

## 获取帮助

如有疑问，请提交 Issue 或联系项目维护者。
