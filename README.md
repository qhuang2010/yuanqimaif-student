# 中医临床助手（教学版）

本仓库用于学生本地下载、运行与二次开发，包含：
- FastAPI 后端服务（`web/` + `src/`）
- React 前端（`web/frontend/`）
- Android 原生应用（`android_app/`）

## 1. 项目目录

```text
.
├── android_app/            # Android 客户端（Kotlin + Compose）
├── src/                    # 后端核心业务逻辑
├── web/                    # FastAPI 应用与路由
├── tests/                  # Python 测试
├── docs/                   # 项目文档
├── docker-compose.yml      # 本地容器编排（Postgres + API + Nginx）
├── Dockerfile              # API 镜像构建
├── requirements.txt        # 全量依赖（含模型相关）
├── requirements-deploy.txt # 轻量部署依赖
└── .env.example            # 环境变量模板
```

## 2. 环境要求

- Python 3.10+
- Node.js 20+（用于前端）
- npm 10+
- Android Studio（用于移动端）
- 可选：Docker / Docker Compose

## 3. 一键安装（推荐给学生）

仅需安装 Docker Desktop，即可一键拉起后端 + 数据库 + Web 页面。

macOS / Linux：

```bash
chmod +x one_click_install.sh
./one_click_install.sh
```

Windows：

```bat
one_click_install.bat
```

脚本会自动完成：
- 自动生成 `.env`（如果不存在）
- 自动填充 `POSTGRES_PASSWORD` 和 `SECRET_KEY`
- 自动构建镜像并启动 PostgreSQL、API、Nginx
- 自动初始化管理员账号

启动完成后访问：
- Web：`http://localhost`
- API 文档：`http://localhost/docs`
- 数据库端口：`127.0.0.1:55432`

### 3.1 使用步骤（学生版）

1. 安装并启动 Docker Desktop
2. 打开项目根目录
3. 执行一键安装脚本（macOS/Linux 用 `./one_click_install.sh`，Windows 用 `one_click_install.bat`）
4. 等待终端出现“`一键安装完成`”
5. 浏览器打开 `http://localhost` 开始使用

### 3.2 常用运维命令

停止服务：

```bash
docker compose down
```

重新启动：

```bash
docker compose up -d
```

查看日志：

```bash
docker compose logs -f api
```

### 3.3 常见问题（FAQ）

1. 报错“请先安装并启动 Docker Desktop（需支持 docker compose）”
   - 先确认 Docker Desktop 已安装并处于运行状态
   - 可执行 `docker info` 验证 Docker daemon 是否可用

2. 浏览器打不开 `http://localhost`
   - 先执行 `docker compose ps` 确认 `nginx`、`api`、`postgres` 均为运行中
   - 再执行 `docker compose logs -f nginx` 和 `docker compose logs -f api` 查看错误日志

3. 提示端口 80 或 55432 被占用
   - 先停止占用端口的本地服务，再执行 `docker compose up -d`
   - 如仍冲突，可在 `docker-compose.yml` 中调整端口映射后重试

4. 想重置数据库重新开始
   - 执行 `docker compose down -v` 删除容器和数据库卷
   - 再执行一键安装脚本重新初始化

## 4. 本地配置说明

### 4.1 环境变量

先复制模板文件：

```bash
cp .env.example .env
```

然后按需修改 `.env`：
- `SECRET_KEY`：替换为随机强密钥
- `POSTGRES_PASSWORD`：本地数据库密码（与 `docker-compose.yml` 一致）
- `DATABASE_URL`：数据库连接串
- `OCR_API_KEY` / `LLM_API_KEY`：如需真实 AI 服务请填写

### 4.2 Python 依赖安装

```bash
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

### 4.3 启动后端

```bash
python3 web/app.py
```

启动后访问：
- API 首页：`http://localhost:8000`
- API 文档：`http://localhost:8000/docs`

### 4.4 启动前端（可选）

```bash
cd web/frontend
npm install
npm run dev
```

前端开发地址通常为 `http://localhost:5173`。

### 4.5 Android 运行（可选）

1. 用 Android Studio 打开 `android_app/`
2. 等待 Gradle Sync 完成
3. 连接设备或启动模拟器后运行

## 5. Docker 启动（可选）

```bash
cp .env.example .env
docker compose up -d --build
```

如需仅本地访问数据库，默认映射为 `127.0.0.1:55432`。

## 6. 上传到 GitHub（给学生下载）

### 6.1 在 GitHub 创建新仓库

仓库建议命名：`tcm-clinical-teaching`（可自定义）。

### 6.2 本地初始化并推送

在项目根目录执行：

```bash
git init
git add .
git commit -m "chore: initialize teaching project"
git branch -M main
git remote add origin <你的GitHub仓库地址>
git push -u origin main
```

### 6.3 学生下载方式

```bash
git clone <你的GitHub仓库地址>
cd <仓库目录名>
```

## 7. 开发建议

- 新功能请走分支开发，例如 `feature/student-experiment-1`
- 合并前先跑测试，避免影响全班基础环境
- 不要提交 `.env`、数据库备份、系统缓存文件

## 8. 许可证

MIT License
