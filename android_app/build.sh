#!/bin/bash

echo "======================================"
echo "中医临床助手 Android App 编译脚本"
echo "======================================"
echo ""

# 检查是否在项目目录
if [ ! -f "settings.gradle" ]; then
    echo "错误: 请在项目根目录运行此脚本"
    exit 1
fi

# 检查后端是否运行
echo "检查后端服务..."
if curl -s http://localhost:8000/ > /dev/null 2>&1; then
    echo "✓ 后端服务正在运行"
else
    echo "⚠ 警告: 后端服务未运行，请先启动后端"
    echo "  cd ~/Desktop/mook/chinesemed"
    echo "  source venv/bin/activate"
    echo "  python src/main.py"
fi

echo ""
echo "选择操作:"
echo "1) 编译 Debug APK"
echo "2) 编译 Release APK"
echo "3) 安装到设备/模拟器"
echo "4) 编译并安装"
echo "5) 清理项目"
read -p "请选择 (1-5): " choice

case $choice in
    1)
        echo "正在编译 Debug APK..."
        ./gradlew assembleDebug
        echo "APK 位置: app/build/outputs/apk/debug/app-debug.apk"
        ;;
    2)
        echo "正在编译 Release APK..."
        ./gradlew assembleRelease
        echo "APK 位置: app/build/outputs/apk/release/app-release.apk"
        ;;
    3)
        echo "正在安装到设备..."
        adb install -r app/build/outputs/apk/debug/app-debug.apk
        ;;
    4)
        echo "正在编译并安装..."
        ./gradlew installDebug
        ;;
    5)
        echo "正在清理项目..."
        ./gradlew clean
        ;;
    *)
        echo "无效选择"
        exit 1
        ;;
esac

echo ""
echo "完成!"
