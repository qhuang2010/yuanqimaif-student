from __future__ import annotations

import secrets
import shutil
import subprocess
import sys
from pathlib import Path


ROOT_DIR = Path(__file__).resolve().parent.parent
ENV_PATH = ROOT_DIR / ".env"
ENV_EXAMPLE_PATH = ROOT_DIR / ".env.example"


def run(cmd: list[str], check: bool = True) -> subprocess.CompletedProcess[str]:
    result = subprocess.run(cmd, cwd=ROOT_DIR, text=True, capture_output=True, check=False)
    if check and result.returncode != 0:
        details = "\n".join(
            part for part in [result.stdout.strip(), result.stderr.strip()] if part
        )
        raise RuntimeError(f"命令执行失败: {' '.join(cmd)}\n{details}")
    return result


def load_env(path: Path) -> dict[str, str]:
    data: dict[str, str] = {}
    if not path.exists():
        return data
    for line in path.read_text(encoding="utf-8").splitlines():
        stripped = line.strip()
        if not stripped or stripped.startswith("#") or "=" not in stripped:
            continue
        key, value = stripped.split("=", 1)
        data[key.strip()] = value.strip()
    return data


def write_env(path: Path, data: dict[str, str]) -> None:
    existing_lines = path.read_text(encoding="utf-8").splitlines() if path.exists() else []
    written_keys: set[str] = set()
    output_lines: list[str] = []

    for line in existing_lines:
        stripped = line.strip()
        if not stripped or stripped.startswith("#") or "=" not in line:
            output_lines.append(line)
            continue
        key = line.split("=", 1)[0].strip()
        if key in data:
            output_lines.append(f"{key}={data[key]}")
            written_keys.add(key)
        else:
            output_lines.append(line)

    for key, value in data.items():
        if key not in written_keys and key not in {l.split("=", 1)[0].strip() for l in existing_lines if "=" in l}:
            output_lines.append(f"{key}={value}")

    path.write_text("\n".join(output_lines).rstrip() + "\n", encoding="utf-8")


def ensure_env_file() -> dict[str, str]:
    if not ENV_PATH.exists():
        if not ENV_EXAMPLE_PATH.exists():
            raise RuntimeError("未找到 .env.example，无法生成 .env")
        shutil.copyfile(ENV_EXAMPLE_PATH, ENV_PATH)

    env_data = load_env(ENV_PATH)
    pg_password = env_data.get("POSTGRES_PASSWORD", "")
    if (not pg_password) or ("replace_" in pg_password):
        pg_password = secrets.token_hex(16)
        env_data["POSTGRES_PASSWORD"] = pg_password

    secret_key = env_data.get("SECRET_KEY", "")
    if (not secret_key) or ("replace_" in secret_key):
        secret_key = secrets.token_urlsafe(48)
        env_data["SECRET_KEY"] = secret_key

    db_url = env_data.get("DATABASE_URL", "")
    if (not db_url) or ("replace_password" in db_url):
        env_data["DATABASE_URL"] = f"postgresql://postgres:{pg_password}@127.0.0.1:55432/chinesemed"

    write_env(ENV_PATH, env_data)
    return env_data


def check_dependencies() -> None:
    try:
        run(["docker", "--version"])
        run(["docker", "compose", "version"])
        run(["docker", "info"])
    except Exception as exc:
        raise RuntimeError("请先安装并启动 Docker Desktop（需支持 docker compose）") from exc


def main() -> int:
    try:
        check_dependencies()
        env_data = ensure_env_file()
        print("已准备 .env 配置")
        print("开始构建并启动容器，请稍候...")

        up_result = run(["docker", "compose", "up", "-d", "--build"])
        print(up_result.stdout.strip())
        if up_result.stderr.strip():
            print(up_result.stderr.strip())

        init_result = run(["docker", "compose", "exec", "-T", "api", "python", "scripts/init_admin.py"], check=False)
        if init_result.stdout.strip():
            print(init_result.stdout.strip())
        if init_result.stderr.strip():
            print(init_result.stderr.strip())

        print("")
        print("一键安装完成")
        print("访问地址:")
        print("  Web: http://localhost")
        print("  API文档: http://localhost/docs")
        print("默认数据库端口:")
        print("  127.0.0.1:55432")
        print("如需停止服务:")
        print("  docker compose down")
        print("")
        print("当前 .env 关键项:")
        print(f"  POSTGRES_PASSWORD={env_data.get('POSTGRES_PASSWORD', '')}")
        return 0
    except Exception as exc:
        print(f"安装失败: {exc}")
        return 1


if __name__ == "__main__":
    sys.exit(main())
