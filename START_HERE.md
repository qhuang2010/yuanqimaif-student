# 欢迎使用中医脉象九宫格OCR识别系统

本系统旨在通过数字化手段传承中医脉诊经验，实现更高效、精准的中医带教。

## 项目背景与核心价值

基于贵州省名中医 **王春团队** 的临床实践，本系统致力于：

*   **精细化还原**：通过九宫格记录脉象层次信息。
*   **标准化转换**：利用 AI 消除主观描述差异。
*   **智能辅助**：提供基于名医经验的诊断和用药建议。
*   **加速成才**：将学生临床成才周期缩短至 **2个月**。

---

## 快速开始

### 1. 启动后端

```bash
python3 web/app.py
```

### 2. 运行移动端 (Android)

使用 Android Studio 打开 `android_app` 目录，连接设备并运行。

---

## 文档导航

*   **[快速开始指南](QUICK_START.md)**: 10分钟快速运行项目。
*   **[部署指南](DEPLOYMENT_GUIDE.md)**: 详细的服务器和应用部署说明。
*   **[API 文档](API_DOCUMENTATION.md)**: 后端接口详细说明。

---

## 项目结构

```
zhongyimedic/
├── android_app/           # Android 原生应用源码
├── web/                   # Python FastAPI 后端源码
├── scripts/               # 实用工具脚本
├── docs/                  # 项目文档
├── data/                  # 示例数据与模型
├── requirements.txt       # Python 依赖
└── README.md              # 项目主说明
```

---

## 获取帮助

如有问题，请查阅文档或提交 Issue。
